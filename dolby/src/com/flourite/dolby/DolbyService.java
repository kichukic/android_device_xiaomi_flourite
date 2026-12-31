package com.flourite.dolby;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

public class DolbyService extends Service {
    private static final String TAG = "FlouriteDolby";
    private static final String CHANNEL = "dolby";
    private static final String PREF_ON = "on";
    private static final String PREF_PROFILE = "profile";
    private static final String PREF_GAINS = "gains";
    private static final String EXTRA_RESET = "reset";
    private static final int CHECK_DELAY_MS = 100;
    private static final int CHECK_TRIES = 15;

    /** Profile the engine reported back, or null while Dolby is off. */
    static Profile active;
    /** Settings the engine reported back for the active profile. */
    static final Map<Setting, Integer> values = new EnumMap<>(Setting.class);
    static String error;
    static Runnable listener;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Dap dap;

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("dolby", MODE_PRIVATE);
    }

    private static String key(Profile profile, Setting setting) {
        return profile.name() + "." + setting.name();
    }

    /** Custom keeps the key from the time it was the only profile with an equalizer. */
    private static String gainsKey(Profile profile) {
        return profile == Profile.CUSTOM ? PREF_GAINS : profile.name() + "." + PREF_GAINS;
    }

    static boolean isWanted(Context context) {
        return prefs(context).getBoolean(PREF_ON, true);
    }

    static Profile savedProfile(Context context) {
        Profile p = Profile.byId(prefs(context).getInt(PREF_PROFILE, 0));
        return p != null ? p : Profile.DYNAMIC;
    }

    static void setWanted(Context context, boolean on) {
        prefs(context).edit().putBoolean(PREF_ON, on).apply();
        update(context);
    }

    static void setProfile(Context context, Profile profile) {
        prefs(context).edit().putInt(PREF_PROFILE, profile.id).apply();
        update(context);
    }

    static void setSetting(Context context, Setting setting, int value) {
        prefs(context).edit().putInt(key(savedProfile(context), setting), value).apply();
        update(context);
    }

    static int[] savedGains(Context context) {
        return Gains.read(prefs(context).getString(gainsKey(savedProfile(context)), null));
    }

    static void setGains(Context context, int[] gains) {
        prefs(context).edit().putString(gainsKey(savedProfile(context)), Gains.write(gains)).apply();
        update(context);
    }

    static void resetProfile(Context context) {
        SharedPreferences.Editor editor = prefs(context).edit();
        for (Setting s : Setting.values()) editor.remove(key(savedProfile(context), s));
        editor.remove(gainsKey(savedProfile(context)));
        editor.apply();
        context.startForegroundService(
                new Intent(context, DolbyService.class).putExtra(EXTRA_RESET, true));
    }

    static void update(Context context) {
        Intent intent = new Intent(context, DolbyService.class);
        if (isWanted(context)) {
            context.startForegroundService(intent);
        } else if (!context.stopService(intent)) {
            report(null, null);
        }
    }

    private static void report(Profile profile, String problem) {
        active = profile;
        error = problem;
        if (listener != null) listener.run();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Profile profile = savedProfile(this);
        startForeground(1, notification(profile));
        handler.removeCallbacksAndMessages(null);
        try {
            apply(profile, intent != null && intent.getBooleanExtra(EXTRA_RESET, false));
            handler.post(() -> confirm(profile, CHECK_TRIES));
        } catch (Exception e) {
            fail(e);
        }
        return START_STICKY;
    }

    private void apply(Profile profile, boolean reset) throws Exception {
        if (dap != null && !dap.hasControl()) release();
        if (dap == null) dap = new Dap();
        if (!dap.hasControl()) throw new Exception("another app controls Dolby");
        if (!dap.isOn()) dap.setOn(true);
        if (dap.getProfile() != profile.id) dap.setProfile(profile.id);
        if (reset) dap.resetProfile(profile.id);
        for (Setting s : Setting.values()) {
            String key = key(profile, s);
            if (prefs(this).contains(key)) dap.setSetting(profile.id, s, prefs(this).getInt(key, 0));
        }
        if (hasSavedGains(profile)) dap.setGains(profile.id, Gains.toEngine(savedGains(this)));
    }

    private boolean hasSavedGains(Profile profile) {
        return prefs(this).contains(gainsKey(profile));
    }

    /** The engine applies changes a moment later while sound is playing, so read back until they match. */
    private void confirm(Profile profile, int triesLeft) {
        try {
            String wrong = mismatch(profile);
            if (wrong == null) {
                Log.i(TAG, "on, " + profile.title + " " + values);
                report(profile, null);
            } else if (triesLeft > 0) {
                handler.postDelayed(() -> confirm(profile, triesLeft - 1), CHECK_DELAY_MS);
            } else {
                throw new Exception("Dolby did not accept: " + wrong);
            }
        } catch (Exception e) {
            fail(e);
        }
    }

    private String mismatch(Profile profile) throws Exception {
        if (!dap.isOn()) return "on";
        int id = dap.getProfile();
        if (id != profile.id) return profile.title + " (still " + id + ")";
        for (Setting s : Setting.values()) {
            int value;
            try {
                value = dap.getSetting(profile.id, s);
            } catch (Exception e) {
                if (!s.optional) throw e;
                values.remove(s);
                continue;
            }
            values.put(s, value);
            if (prefs(this).getInt(key(profile, s), value) != value) return s + " (still " + value + ")";
        }
        if (hasSavedGains(profile)) {
            int[] gains = dap.getGains(profile.id);
            if (!Arrays.equals(gains, Gains.toEngine(savedGains(this)))) {
                return "equalizer (still " + Arrays.toString(gains) + ")";
            }
        }
        return null;
    }

    private void fail(Exception e) {
        Log.e(TAG, "Could not apply Dolby", e);
        report(null, e.getMessage());
    }

    private void release() {
        if (dap != null) {
            dap.release();
            dap = null;
        }
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (dap != null) {
            try {
                dap.setOn(false);
            } catch (Exception e) {
                Log.w(TAG, "Could not turn Dolby off", e);
            }
            release();
        }
        Log.i(TAG, "off");
        report(null, null);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private Notification notification(Profile profile) {
        getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(CHANNEL, "Dolby", NotificationManager.IMPORTANCE_LOW));
        PendingIntent open = PendingIntent.getActivity(this, 0,
                new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_note)
                .setContentTitle("Dolby Atmos is on")
                .setContentText(profile.title)
                .setContentIntent(open)
                .setOngoing(true)
                .build();
    }
}
