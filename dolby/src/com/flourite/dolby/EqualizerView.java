package com.flourite.dolby;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.SeekBar;

import java.util.Arrays;
import java.util.Locale;
import java.util.function.Consumer;

/** Ten vertical sliders joined by a curve. */
public class EqualizerView extends LinearLayout {
    private static final int LIVE_UPDATE_MS = 120;

    private final int[] gains = new int[Gains.BANDS];
    private final Consumer<int[]> onChange;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint curve = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rail = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knob = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Runnable send = this::send;
    private final float dp;
    private int touched = -1;
    private boolean pending;

    public EqualizerView(Context context, Consumer<int[]> onChange) {
        super(context);
        this.onChange = onChange;
        dp = getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        rail.setColor(Palette.LINE);
        rail.setStrokeWidth(2 * dp);
        rail.setStrokeCap(Paint.Cap.ROUND);
        curve.setStyle(Paint.Style.STROKE);
        curve.setStrokeWidth(2.5f * dp);
        knob.setColor(Palette.TEXT);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(11 * getResources().getDisplayMetrics().scaledDensity);
        for (int i = 0; i < Gains.BANDS; i++) {
            addView(new Band(context, i), new LayoutParams(0, LayoutParams.MATCH_PARENT, 1));
        }
    }

    boolean isTouched() {
        return touched >= 0 || pending;
    }

    void show(int[] values) {
        if (Arrays.equals(values, gains)) return;
        System.arraycopy(values, 0, gains, 0, gains.length);
        invalidate();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        for (int i = 0; i < getChildCount(); i++) getChildAt(i).setEnabled(enabled);
    }

    private void change(int band, int value, boolean now) {
        int limited = Math.max(-Gains.MAX, Math.min(Gains.MAX, value));
        if (limited != gains[band]) {
            if (limited == 0) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            gains[band] = limited;
            invalidate();
            if (!pending) {
                pending = true;
                postDelayed(send, LIVE_UPDATE_MS);
            }
        }
        if (now && pending) send();
    }

    private void send() {
        removeCallbacks(send);
        pending = false;
        onChange.accept(gains.clone());
    }

    @Override
    protected void onDetachedFromWindow() {
        if (pending) send();
        super.onDetachedFromWindow();
    }

    private float top() {
        return 30 * dp;
    }

    private float bottom() {
        return getHeight() - 34 * dp;
    }

    private float x(int band) {
        return getWidth() * (band + 0.5f) / Gains.BANDS;
    }

    private float y(int gain) {
        return top() + (bottom() - top()) * (Gains.MAX - gain) / (2f * Gains.MAX);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        int from = Profile.CUSTOM.from;
        int to = Profile.CUSTOM.to;
        curve.setShader(new LinearGradient(0, 0, w, 0, from, to, Shader.TileMode.CLAMP));
        fill.setShader(new LinearGradient(0, top(), 0, bottom(),
                (to & 0xFFFFFF) | 0x66000000, to & 0xFFFFFF, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        for (int i = 0; i < Gains.BANDS; i++) canvas.drawLine(x(i), top(), x(i), bottom(), rail);
        canvas.drawLine(x(0), y(0), x(Gains.BANDS - 1), y(0), rail);

        path.rewind();
        path.moveTo(x(0), y(gains[0]));
        for (int i = 1; i < Gains.BANDS; i++) {
            float middle = (x(i - 1) + x(i)) / 2;
            path.cubicTo(middle, y(gains[i - 1]), middle, y(gains[i]), x(i), y(gains[i]));
        }
        canvas.drawPath(path, curve);
        path.lineTo(x(Gains.BANDS - 1), bottom());
        path.lineTo(x(0), bottom());
        path.close();
        canvas.drawPath(path, fill);

        for (int i = 0; i < Gains.BANDS; i++) {
            canvas.drawCircle(x(i), y(gains[i]), (i == touched ? 10 : 7) * dp, knob);
            text.setColor(i == touched ? Palette.TEXT : Palette.TEXT_DIM);
            canvas.drawText(db(gains[i]), x(i), 14 * dp, text);
            text.setColor(Palette.TEXT_DIM);
            canvas.drawText(Gains.LABELS[i], x(i), getHeight() - 8 * dp, text);
        }
    }

    private static String db(int gain) {
        int whole = Math.round(gain / (float) Gains.DB);
        return whole > 0 ? "+" + whole : String.valueOf(whole);
    }

    private class Band extends View {
        private final int index;

        Band(Context context, int index) {
            super(context);
            this.index = index;
            setFocusable(true);
            setContentDescription("Equalizer band " + Gains.LABELS[index] + " hertz");
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (!isEnabled()) return false;
            int value = Math.round(Gains.MAX - (event.getY() - top()) / (bottom() - top()) * 2 * Gains.MAX);
            if (Math.abs(value) < Gains.DB / 2) value = 0;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    touched = index;
                    getParent().requestDisallowInterceptTouchEvent(true);
                    change(index, value, false);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    change(index, value, false);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    touched = -1;
                    change(index, gains[index], true);
                    EqualizerView.this.invalidate();
                    return true;
                default:
                    return false;
            }
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName(SeekBar.class.getName());
            info.setStateDescription(String.format(Locale.US, "%s decibels", db(gains[index])));
            if (isEnabled()) {
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
            }
        }

        @Override
        public boolean performAccessibilityAction(int action, Bundle arguments) {
            if (isEnabled() && (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                    || action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) {
                int step = action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ? Gains.DB : -Gains.DB;
                change(index, gains[index] + step, true);
                return true;
            }
            return super.performAccessibilityAction(action, arguments);
        }
    }
}
