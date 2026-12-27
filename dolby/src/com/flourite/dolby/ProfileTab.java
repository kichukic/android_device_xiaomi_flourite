package com.flourite.dolby;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

public class ProfileTab extends LinearLayout {
    final Profile profile;
    private final ImageView icon;
    private final TextView name;
    private final View marker;

    public ProfileTab(Context context, Profile profile) {
        super(context);
        this.profile = profile;
        float dp = getResources().getDisplayMetrics().density;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setPadding(0, Math.round(12 * dp), 0, Math.round(8 * dp));
        setClickable(true);
        setFocusable(true);
        setContentDescription(profile.title);
        setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, null));

        icon = new ImageView(context);
        icon.setImageResource(profile.icon);
        addView(icon, new LayoutParams(Math.round(26 * dp), Math.round(26 * dp)));

        name = new TextView(context);
        name.setText(profile.title);
        name.setTextSize(13);
        name.setSingleLine(true);
        name.setPadding(0, Math.round(6 * dp), 0, Math.round(8 * dp));
        addView(name, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        GradientDrawable bar = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] {profile.from, profile.to});
        bar.setCornerRadius(2 * dp);
        marker = new View(context);
        marker.setBackground(bar);
        addView(marker, new LayoutParams(Math.round(28 * dp), Math.round(3 * dp)));
        setSelected(false);
    }

    @Override
    public void setSelected(boolean selected) {
        super.setSelected(selected);
        int color = selected ? Palette.TEXT : Palette.TEXT_DIM;
        icon.setImageTintList(ColorStateList.valueOf(color));
        name.setTextColor(color);
        marker.setVisibility(selected ? VISIBLE : INVISIBLE);
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName(RadioButton.class.getName());
        info.setCheckable(true);
        info.setChecked(isSelected());
    }
}
