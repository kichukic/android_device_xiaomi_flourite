package com.flourite.dolby;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Flowing ribbons in the profile's colours. Decorative only, it does not follow the music. */
public class WaveView extends View {
    private static final int RIBBONS = 7;
    private static final ArgbEvaluator MIX = new ArgbEvaluator();

    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint();
    private final Path path = new Path();
    private final ValueAnimator loop = ValueAnimator.ofFloat(0f, (float) (2 * Math.PI));
    private final float dp = getResources().getDisplayMetrics().density;

    private ValueAnimator change;
    private int from = Palette.LINE;
    private int to = Palette.LINE;
    private int targetFrom = from;
    private int targetTo = to;
    private float level;
    private float targetLevel;
    private float phase;

    public WaveView(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        loop.setDuration(8000);
        loop.setRepeatCount(ValueAnimator.INFINITE);
        loop.setInterpolator(new LinearInterpolator());
        loop.addUpdateListener(a -> {
            phase = (float) a.getAnimatedValue();
            invalidate();
        });
    }

    void show(boolean on, Profile profile) {
        int newFrom = on ? profile.from : Palette.LINE;
        int newTo = on ? profile.to : Palette.LINE;
        float newLevel = on ? 1f : 0f;
        if (newFrom == targetFrom && newTo == targetTo && newLevel == targetLevel) return;
        targetFrom = newFrom;
        targetTo = newTo;
        targetLevel = newLevel;
        int oldFrom = from;
        int oldTo = to;
        float oldLevel = level;
        if (change != null) change.cancel();
        change = ValueAnimator.ofFloat(0f, 1f);
        change.setDuration(600);
        change.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            from = (int) MIX.evaluate(t, oldFrom, newFrom);
            to = (int) MIX.evaluate(t, oldTo, newTo);
            level = oldLevel + (newLevel - oldLevel) * t;
            updateShaders();
            updateLoop();
            invalidate();
        });
        change.start();
    }

    private void updateLoop() {
        boolean run = level > 0f && isAttachedToWindow() && getWindowVisibility() == VISIBLE;
        if (run && !loop.isStarted()) loop.start();
        if (!run && loop.isStarted()) loop.cancel();
    }

    private void updateShaders() {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;
        line.setShader(new LinearGradient(0, 0, w, 0,
                new int[] {from & 0xFFFFFF, from, to, to & 0xFFFFFF},
                new float[] {0f, 0.3f, 0.7f, 1f}, Shader.TileMode.CLAMP));
        int middle = (int) MIX.evaluate(0.5f, from, to);
        glow.setShader(new RadialGradient(w / 2f, h / 2f, w * 0.5f,
                (middle & 0xFFFFFF) | 0x66000000, middle & 0xFFFFFF, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        updateLoop();
    }

    @Override
    protected void onDetachedFromWindow() {
        loop.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        updateShaders();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        float middle = getHeight() / 2f;
        glow.setAlpha(Math.round(255 * level));
        canvas.save();
        canvas.scale(1f, middle * 2 / w, w / 2f, middle);
        canvas.drawRect(0, middle - w / 2f, w, middle + w / 2f, glow);
        canvas.restore();

        float height = middle * (0.06f + 0.74f * level);
        float step = 6 * dp;
        for (int i = 0; i < RIBBONS; i++) {
            float spread = 1f - i * 0.24f;
            path.rewind();
            for (float x = 0; x <= w + step; x += step) {
                double t = Math.min(1.0, x / w);
                double envelope = Math.sin(Math.PI * t);
                double wave = Math.sin(t * 9 + phase * 2 + i * 0.35) * 0.65
                        + Math.sin(t * 15 - phase * 3 + i * 0.5) * 0.35;
                float y = middle + (float) (envelope * envelope * wave * height * spread);
                if (x == 0) path.moveTo(x, y); else path.lineTo(x, y);
            }
            boolean main = i == 0;
            if (main && level > 0f) {
                line.setStrokeWidth(9 * dp);
                line.setAlpha(Math.round(50 * level));
                canvas.drawPath(path, line);
            }
            line.setStrokeWidth((main ? 2.5f : 1.3f) * dp);
            line.setAlpha(main ? 255 : 130 - i * 12);
            canvas.drawPath(path, line);
        }
    }
}
