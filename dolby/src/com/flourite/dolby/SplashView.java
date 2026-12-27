package com.flourite.dolby;

import android.content.Context;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Opening screen. Fades out by itself, or at once when tapped. */
public class SplashView extends LinearLayout {
    private static final int SHOW_MS = 1800;
    private static final int FADE_MS = 350;

    private final Runnable close = this::close;
    private final WaveView wave;
    private final TextView title;
    private final TextView author;

    public SplashView(Context context) {
        super(context);
        float dp = getResources().getDisplayMetrics().density;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setBackgroundColor(Palette.BACKGROUND);
        setOnClickListener(v -> close());

        wave = new WaveView(context);
        addView(wave, new LayoutParams(LayoutParams.MATCH_PARENT, Math.round(180 * dp)));
        title = text("DOLBY ATMOS", 32, 0.18f, Palette.TEXT);
        title.setPadding(0, Math.round(20 * dp), 0, Math.round(10 * dp));
        addView(title);
        author = text("COMMUNITY BUILD BY HIJACK", 13, 0.2f, Palette.TEXT_DIM);
        addView(author);
    }

    private TextView text(String value, int sp, float spacing, int color) {
        TextView view = new TextView(getContext());
        view.setText(value);
        view.setTextSize(sp);
        view.setLetterSpacing(spacing);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER);
        view.setSingleLine(true);
        view.setAlpha(0f);
        return view;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        wave.show(true, Profile.DYNAMIC);
        title.animate().alpha(1f).setDuration(500);
        author.animate().alpha(1f).setStartDelay(400).setDuration(500);
        postDelayed(close, SHOW_MS);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(close);
        super.onDetachedFromWindow();
    }

    private void close() {
        removeCallbacks(close);
        setClickable(false);
        animate().alpha(0f).setDuration(FADE_MS).withEndAction(() -> {
            if (getParent() != null) ((ViewGroup) getParent()).removeView(this);
        });
    }
}
