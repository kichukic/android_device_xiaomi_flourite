package com.flourite.dolby;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Insets;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends Activity {
    // Order follows the preset ids in the phone's dax-default.xml; 0 is off
    private static final String[] EQUALIZERS = {"Off", "Detailed", "Balanced", "Warm"};
    private static final int MAX_DIALOGUE = 16;
    private static final int MIN_WIDTH = 4;
    private static final int MAX_WIDTH = 64;
    private static final int PRESETS_PER_ROW = 3;
    private static final String[][] PRESETS = {
            {"Flat", "0,0,0,0,0,0,0,0,0,0"},
            {"Bass", "96,72,40,8,0,0,0,0,0,0"},
            {"Rock", "64,40,8,-16,-16,0,24,40,48,48"},
            {"Pop", "24,32,24,8,0,8,24,32,32,24"},
            {"Vocal", "-32,-24,0,24,48,56,48,24,0,-16"},
            {"Treble", "0,0,0,0,0,8,24,48,72,88"},
    };

    private final List<ProfileTab> tabs = new ArrayList<>();
    private final List<TextView> equalizers = new ArrayList<>();
    private final Map<Setting, Switch> switches = new EnumMap<>(Setting.class);
    private float dp;
    private boolean present;
    private boolean refreshing;
    private Switch power;
    private WaveView wave;
    private TextView title;
    private TextView detail;
    private LinearLayout controls;
    private SeekBar dialogue;
    private SeekBar width;
    private LinearLayout widthRow;
    private LinearLayout bassCard;
    private EqualizerView equalizer;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        dp = getResources().getDisplayMetrics().density;
        present = Dap.isPresent();

        LinearLayout root = column();
        root.addView(header(), wide(0));
        root.addView(tabRow(), wide(14));
        wave = new WaveView(this);
        root.addView(wave, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, px(200)));
        title = label("", 28, Palette.TEXT);
        title.setGravity(Gravity.CENTER);
        root.addView(title, wide(0));
        detail = label("", 14, Palette.TEXT_DIM);
        detail.setGravity(Gravity.CENTER);
        detail.setTextIsSelectable(true);
        root.addView(detail, wide(4));

        controls = column();
        bassCard = card(toggle("Bass boost", "Deeper and fuller low notes", Setting.BASS));
        controls.addView(bassCard, wide(0));
        controls.addView(graphicCard(), wide(12));
        controls.addView(equalizerCard(), wide(12));
        controls.addView(surroundCard(), wide(12));
        controls.addView(dialogueCard(), wide(12));
        controls.addView(card(
                toggle("Volume leveler", "Keeps loud and quiet parts closer", Setting.VOLUME_LEVELER)),
                wide(12));
        TextView reset = label("Reset this profile", 15, Palette.ACCENT);
        reset.setGravity(Gravity.CENTER);
        reset.setPadding(0, px(16), 0, px(16));
        reset.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
            DolbyService.resetProfile(this);
        });
        controls.addView(reset, wide(8));
        root.addView(controls, wide(24));

        TextView device = label(Build.DEVICE + "  ·  Android " + Build.VERSION.RELEASE
                + "  ·  " + Build.DISPLAY, 11, Palette.TEXT_DIM);
        device.setGravity(Gravity.CENTER);
        root.addView(device, wide(8));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Palette.BACKGROUND);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(root);
        getWindow().setDecorFitsSystemWindows(false);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, 0);
            root.setPadding(px(20), px(16), px(20), bars.bottom + px(20));
            return WindowInsets.CONSUMED;
        });
        setContentView(scroll);
        if (saved == null) {
            addContentView(new SplashView(this), new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
        }
    }

    private LinearLayout header() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(label("Dolby Atmos", 24, Palette.TEXT),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        power = styledSwitch("Dolby Atmos");
        power.setEnabled(present);
        power.setOnCheckedChangeListener((view, on) -> {
            if (refreshing) return;
            DolbyService.setWanted(this, on);
            refresh();
        });
        row.addView(power);
        return row;
    }

    private LinearLayout tabRow() {
        LinearLayout row = new LinearLayout(this);
        for (Profile profile : Profile.values()) {
            ProfileTab tab = new ProfileTab(this, profile);
            tab.setEnabled(present);
            tab.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
                DolbyService.setProfile(this, profile);
                refresh();
            });
            tabs.add(tab);
            row.addView(tab, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        }
        return row;
    }

    private LinearLayout equalizerCard() {
        LinearLayout row = new LinearLayout(this);
        for (int i = 0; i < EQUALIZERS.length; i++) {
            int value = i;
            TextView chip = label(EQUALIZERS[i], 13, Palette.TEXT);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setPadding(0, px(12), 0, px(12));
            chip.setContentDescription("Equalizer " + EQUALIZERS[i]);
            chip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
                DolbyService.setSetting(this, Setting.EQUALIZER, value);
            });
            LinearLayout.LayoutParams size =
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            if (i > 0) size.setMarginStart(px(8));
            row.addView(chip, size);
            equalizers.add(chip);
        }
        LinearLayout box = column();
        box.addView(label("Intelligent equalizer", 16, Palette.TEXT));
        box.addView(row, wide(12));
        box.setPadding(0, px(12), 0, px(12));
        return card(box);
    }

    private LinearLayout graphicCard() {
        equalizer = new EqualizerView(this, gains -> DolbyService.setGains(this, gains));
        LinearLayout rows = column();
        LinearLayout row = null;
        for (int i = 0; i < PRESETS.length; i++) {
            if (i % PRESETS_PER_ROW == 0) {
                row = new LinearLayout(this);
                rows.addView(row, wide(8));
            }
            int[] gains = Gains.read(PRESETS[i][1]);
            TextView chip = label(PRESETS[i][0], 13, Palette.TEXT);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setPadding(0, px(12), 0, px(12));
            chip.setBackground(round(Palette.CHIP, 14));
            chip.setContentDescription("Preset " + PRESETS[i][0]);
            chip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
                equalizer.show(gains);
                DolbyService.setGains(this, gains);
            });
            LinearLayout.LayoutParams size =
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            if (i % PRESETS_PER_ROW > 0) size.setMarginStart(px(8));
            row.addView(chip, size);
        }
        LinearLayout box = column();
        box.setPadding(0, px(12), 0, px(12));
        box.addView(label("Graphic equalizer", 16, Palette.TEXT));
        LinearLayout.LayoutParams size = wide(8);
        size.height = px(230);
        box.addView(equalizer, size);
        box.addView(rows, wide(0));
        return card(box);
    }

    private LinearLayout dialogueCard() {
        dialogue = slider("Dialogue strength", 1, MAX_DIALOGUE, Setting.DIALOGUE_AMOUNT);
        LinearLayout box = card(toggle("Dialogue enhancer", "Makes voices easier to hear", Setting.DIALOGUE));
        box.addView(dialogue, wide(0));
        return box;
    }

    private LinearLayout surroundCard() {
        width = slider("Headphone width", MIN_WIDTH, MAX_WIDTH, Setting.HEADPHONE_WIDTH);
        LinearLayout box = card(
                toggle("Surround on speakers", "Wider sound from the phone", Setting.SPEAKER_SURROUND),
                toggle("Surround on headphones", "Sound from all around you", Setting.HEADPHONE_SURROUND));
        widthRow = column();
        widthRow.addView(label("Headphone width", 13, Palette.TEXT_DIM), wide(4));
        widthRow.addView(width, wide(0));
        box.addView(widthRow, wide(0));
        return box;
    }

    private SeekBar slider(String name, int min, int max, Setting setting) {
        SeekBar view = new SeekBar(this);
        view.setMin(min);
        view.setMax(max);
        view.setContentDescription(name);
        view.setProgressTintList(ColorStateList.valueOf(Palette.ACCENT));
        view.setThumbTintList(ColorStateList.valueOf(Palette.TEXT));
        view.setPadding(px(8), px(8), px(8), px(16));
        view.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {}

            @Override
            public void onStartTrackingTouch(SeekBar bar) {}

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                DolbyService.setSetting(MainActivity.this, setting, bar.getProgress());
            }
        });
        return view;
    }

    private LinearLayout toggle(String name, String summary, Setting setting) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, px(12), 0, px(12));
        LinearLayout texts = column();
        texts.addView(label(name, 16, Palette.TEXT));
        texts.addView(label(summary, 13, Palette.TEXT_DIM));
        row.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        Switch toggle = styledSwitch(name);
        toggle.setOnCheckedChangeListener((view, on) -> {
            if (!refreshing) DolbyService.setSetting(this, setting, on ? 1 : 0);
        });
        switches.put(setting, toggle);
        row.addView(toggle);
        return row;
    }

    private Switch styledSwitch(String name) {
        int[][] states = {{android.R.attr.state_checked}, {}};
        Switch view = new Switch(this);
        view.setContentDescription(name);
        view.setThumbTintList(new ColorStateList(states, new int[] {Palette.TEXT, Palette.TEXT_DIM}));
        view.setTrackTintList(new ColorStateList(states, new int[] {Palette.ACCENT, Palette.LINE}));
        return view;
    }

    private LinearLayout card(LinearLayout... rows) {
        LinearLayout card = column();
        card.setPadding(px(18), px(6), px(18), px(6));
        card.setBackground(round(Palette.CARD, 20));
        for (LinearLayout row : rows) card.addView(row, wide(0));
        return card;
    }

    @Override
    protected void onStart() {
        super.onStart();
        DolbyService.listener = this::refresh;
        if (present && DolbyService.isWanted(this)) DolbyService.update(this);
        refresh();
    }

    @Override
    protected void onStop() {
        DolbyService.listener = null;
        super.onStop();
    }

    private void refresh() {
        refreshing = true;
        boolean wanted = present && DolbyService.isWanted(this);
        boolean failed = wanted && DolbyService.error != null;
        boolean running = wanted && DolbyService.active != null;
        Profile profile = DolbyService.savedProfile(this);

        power.setChecked(wanted);
        wave.show(running, profile);
        for (ProfileTab tab : tabs) tab.setSelected(tab.profile == profile);

        title.setText(profile.title);
        detail.setTextColor(failed || !present ? Palette.ERROR : Palette.TEXT_DIM);
        if (!present) {
            detail.setText("This ROM does not have the Dolby sound engine");
        } else if (failed) {
            detail.setText(DolbyService.error);
        } else {
            detail.setText(wanted ? profile.summary : "Dolby is off");
        }

        if (!equalizer.isTouched()) equalizer.show(DolbyService.savedGains(this));
        controls.setAlpha(running ? 1f : 0.4f);
        bassCard.setVisibility(supported(running, Setting.BASS));
        widthRow.setVisibility(supported(running, Setting.HEADPHONE_WIDTH));
        for (int i = 0; i < equalizers.size(); i++) {
            TextView chip = equalizers.get(i);
            boolean selected = running && value(Setting.EQUALIZER) == i;
            chip.setBackground(round(selected ? Palette.TEXT : Palette.CHIP, 14));
            chip.setTextColor(selected ? Palette.BACKGROUND : Palette.TEXT);
            chip.setSelected(selected);
        }
        for (Map.Entry<Setting, Switch> entry : switches.entrySet()) {
            entry.getValue().setChecked(value(entry.getKey()) > 0);
        }
        dialogue.setProgress(value(Setting.DIALOGUE_AMOUNT));
        width.setProgress(value(Setting.HEADPHONE_WIDTH));
        enable(controls, running);
        dialogue.setEnabled(running && value(Setting.DIALOGUE) > 0);
        width.setEnabled(running && value(Setting.HEADPHONE_SURROUND) > 0);
        refreshing = false;
    }

    private static int supported(boolean running, Setting setting) {
        return running && !DolbyService.values.containsKey(setting) ? View.GONE : View.VISIBLE;
    }

    private static int value(Setting setting) {
        Integer value = DolbyService.values.get(setting);
        return value != null ? value : 0;
    }

    private static void enable(LinearLayout group, boolean on) {
        for (int i = 0; i < group.getChildCount(); i++) {
            if (group.getChildAt(i) instanceof LinearLayout && !(group.getChildAt(i) instanceof EqualizerView)) {
                enable((LinearLayout) group.getChildAt(i), on);
            } else {
                group.getChildAt(i).setEnabled(on);
            }
        }
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(px(radius));
        return shape;
    }

    private LinearLayout column() {
        LinearLayout view = new LinearLayout(this);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }

    private int px(int value) {
        return Math.round(value * dp);
    }

    private TextView label(String text, int sp, int color) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(sp);
        view.setTextColor(color);
        return view;
    }

    private LinearLayout.LayoutParams wide(int topMargin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = px(topMargin);
        return params;
    }
}
