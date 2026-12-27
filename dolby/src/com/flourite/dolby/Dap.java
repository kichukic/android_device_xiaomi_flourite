package com.flourite.dolby;

import android.media.audiofx.AudioEffect;

import java.lang.reflect.InvocationTargetException;
import java.util.UUID;

final class Dap {
    static final UUID DOLBY = UUID.fromString("9d4921da-8225-4f29-aefa-39537a04bcaa");
    private static final UUID ANY_TYPE = UUID.fromString("ec7178ec-e5e1-4432-a3f4-4657e6795210");
    private static final int PRIORITY = 100;
    private static final int GRAPHIC_EQUALIZER = 110;

    private final AudioEffect effect;

    Dap() throws Exception {
        try {
            effect = AudioEffect.class
                    .getConstructor(UUID.class, UUID.class, int.class, int.class)
                    .newInstance(ANY_TYPE, DOLBY, PRIORITY, 0);
        } catch (InvocationTargetException e) {
            throw unwrap(e);
        }
    }

    static boolean isPresent() {
        AudioEffect.Descriptor[] all = AudioEffect.queryEffects();
        if (all != null) {
            for (AudioEffect.Descriptor d : all) {
                if (DOLBY.equals(d.uuid)) return true;
            }
        }
        return false;
    }

    boolean hasControl() {
        return effect.hasControl();
    }

    void setOn(boolean on) throws Exception {
        set(DapFormat.ENABLE, on ? 1 : 0);
        int status = effect.setEnabled(on);
        if (status != AudioEffect.SUCCESS) throw new Exception("setEnabled: " + status);
    }

    boolean isOn() throws Exception {
        return effect.getEnabled() && get(DapFormat.ENABLE) == 1;
    }

    void setProfile(int profile) throws Exception {
        set(DapFormat.PROFILE, profile);
    }

    int getProfile() throws Exception {
        return get(DapFormat.PROFILE);
    }

    void resetProfile(int profile) throws Exception {
        set(DapFormat.RESET_PROFILE, profile);
    }

    void setSetting(int profile, Setting setting, int value) throws Exception {
        send(DapFormat.setSetting(profile, setting.id, value), setting.name());
    }

    int getSetting(int profile, Setting setting) throws Exception {
        return read(DapFormat.getSetting(profile, setting.id));
    }

    void setGains(int profile, int[] gains) throws Exception {
        send(DapFormat.setSetting(profile, GRAPHIC_EQUALIZER, gains), "equalizer");
    }

    int[] getGains(int profile) throws Exception {
        byte[] value = new byte[(Gains.ENGINE_BANDS + 2) * 4];
        read(DapFormat.getSetting(profile, GRAPHIC_EQUALIZER), value);
        return DapFormat.readInts(value, Gains.ENGINE_BANDS);
    }

    void release() {
        effect.release();
    }

    private void set(int id, int value) throws Exception {
        send(DapFormat.setInt(id, value), Integer.toHexString(id));
    }

    private int get(int id) throws Exception {
        return read(DapFormat.getInt(id));
    }

    private void send(byte[] param, String name) throws Exception {
        byte[] reply = new byte[4];
        int status = invoke("command",
                new Class<?>[] {int.class, byte[].class, byte[].class},
                DapFormat.CMD_SET_PARAM, param, reply);
        int result = DapFormat.readInt(reply);
        if (status < 0 || result != 0) {
            throw new Exception("set " + name + ": " + status + "/" + result);
        }
    }

    private int read(int param) throws Exception {
        byte[] value = new byte[12];
        read(param, value);
        return DapFormat.readInt(value);
    }

    private void read(int param, byte[] value) throws Exception {
        int status = invoke("getParameter",
                new Class<?>[] {int[].class, byte[].class},
                new int[] {param}, value);
        if (status < 0) {
            throw new Exception("get " + Integer.toHexString(param) + ": " + status);
        }
    }

    private int invoke(String name, Class<?>[] types, Object... args) throws Exception {
        try {
            return (Integer) AudioEffect.class.getMethod(name, types).invoke(effect, args);
        } catch (InvocationTargetException e) {
            throw unwrap(e);
        }
    }

    private static Exception unwrap(InvocationTargetException e) {
        Throwable cause = e.getCause();
        return cause instanceof Exception ? (Exception) cause : e;
    }
}
