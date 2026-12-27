package com.flourite.dolby;

import java.util.Arrays;

/** Equalizer gains in the engine's unit, 1/16 dB. The screen has 10 bands, the engine 20. */
final class Gains {
    static final int BANDS = 10;
    static final int ENGINE_BANDS = 20;
    static final int DB = 16;
    static final int MAX = 10 * DB;
    static final String[] LABELS =
            {"47", "234", "469", "844", "1.3k", "2.3k", "3.8k", "5.8k", "9k", "14k"};

    private Gains() {}

    /** Every second engine band is a screen band, the ones between get the average. */
    static int[] toEngine(int[] bands) {
        int[] out = new int[ENGINE_BANDS];
        for (int i = 0; i < BANDS; i++) {
            int next = i + 1 < BANDS ? bands[i + 1] : bands[i];
            out[i * 2] = bands[i];
            out[i * 2 + 1] = (bands[i] + next) / 2;
        }
        return out;
    }

    static String write(int[] bands) {
        StringBuilder text = new StringBuilder();
        for (int b : bands) text.append(text.length() > 0 ? "," : "").append(b);
        return text.toString();
    }

    static int[] read(String text) {
        int[] bands = new int[BANDS];
        if (text == null) return bands;
        String[] parts = text.split(",");
        if (parts.length != BANDS) return bands;
        try {
            for (int i = 0; i < BANDS; i++) {
                bands[i] = Math.max(-MAX, Math.min(MAX, Integer.parseInt(parts[i])));
            }
        } catch (NumberFormatException e) {
            Arrays.fill(bands, 0);
        }
        return bands;
    }
}
