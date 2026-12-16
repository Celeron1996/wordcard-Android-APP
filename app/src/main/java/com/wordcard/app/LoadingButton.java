package com.wordcard.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/**
 * Button with a pressed scale animation, high-contrast bordered styles and an
 * inline loading spinner that replaces the label while a BLE operation runs.
 */
public class LoadingButton extends FrameLayout {

    public static final int STYLE_PRIMARY = 0;
    public static final int STYLE_SECONDARY = 1;
    public static final int STYLE_DANGER = 2;
    public static final int STYLE_SOFT = 3;

    private final TextView label;
    private final ProgressBar progress;
    private final int style;
    private float cornerRadiusDp = 10f;
    private boolean loading;
    private boolean enabledState = true;

    public LoadingButton(Context context, String text, int style) {
        super(context);
        this.style = style;
        setClickable(true);
        setFocusable(true);
        setMinimumHeight(dp(44));
        setPadding(dp(6), dp(6), dp(6), dp(6));

        label = new TextView(context);
        label.setText(text == null ? "" : text);
        label.setAllCaps(false);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(1);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setIncludeFontPadding(false);
        FrameLayout.LayoutParams labelLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        labelLp.gravity = Gravity.CENTER;
        addView(label, labelLp);

        progress = new ProgressBar(context, null,
                android.R.attr.progressBarStyleSmall);
        progress.setIndeterminate(true);
        progress.setVisibility(GONE);
        FrameLayout.LayoutParams progressLp = new FrameLayout.LayoutParams(
                dp(22), dp(22));
        progressLp.gravity = Gravity.CENTER;
        addView(progress, progressLp);

        applyStyle();
        setContentDescription(label.getText());
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void applyStyle() {
        int bgColor;
        int borderColor;
        int textColor;
        int spinnerColor;
        int rippleColor;
        if (!enabledState && !loading) {
            bgColor = 0xFFE5E7EB;
            borderColor = 0xFFCBD5E1;
            textColor = 0xFF9CA3AF;
            spinnerColor = 0xFF9CA3AF;
            rippleColor = 0x00000000;
        } else if (style == STYLE_PRIMARY) {
            bgColor = 0xFF2563EB;
            borderColor = 0xFF1E40AF;
            textColor = 0xFFFFFFFF;
            spinnerColor = 0xFFFFFFFF;
            rippleColor = 0x55FFFFFF;
        } else if (style == STYLE_DANGER) {
            bgColor = 0xFFFEF2F2;
            borderColor = 0xFFDC2626;
            textColor = 0xFFB91C1C;
            spinnerColor = 0xFFDC2626;
            rippleColor = 0x33DC2626;
        } else if (style == STYLE_SOFT) {
            bgColor = 0xFFDBEAFE;
            borderColor = 0xFF3B82F6;
            textColor = 0xFF1D4ED8;
            spinnerColor = 0xFF1D4ED8;
            rippleColor = 0x331D4ED8;
        } else {
            bgColor = 0xFFF8FAFC;
            borderColor = 0xFF64748B;
            textColor = 0xFF0F172A;
            spinnerColor = 0xFF2563EB;
            rippleColor = 0x220F172A;
        }
        int radius = dp(cornerRadiusDp);
        int stroke = Math.max(1, dp(1.5f));
        GradientDrawable content = new GradientDrawable();
        content.setColor(bgColor);
        content.setCornerRadius(radius);
        content.setStroke(stroke, borderColor);

        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(radius);
        RippleDrawable ripple = new RippleDrawable(
                ColorStateList.valueOf(rippleColor), content, mask);
        setBackground(ripple);

        label.setTextColor(textColor);
        progress.setIndeterminateTintList(ColorStateList.valueOf(spinnerColor));
    }

    public void setCornerRadius(float radiusDp) {
        cornerRadiusDp = radiusDp;
        applyStyle();
    }

    public void setText(CharSequence text) {
        label.setText(text == null ? "" : text);
        setContentDescription(label.getText());
    }

    public CharSequence getText() {
        return label.getText();
    }

    public void setTextSize(float sizeSp) {
        label.setTextSize(sizeSp);
    }

    public void setMinHeight(int minHeightPx) {
        setMinimumHeight(minHeightPx);
    }

    public void setMaxLines(int lines) {
        label.setMaxLines(lines);
        label.setEllipsize(TextUtils.TruncateAt.END);
    }

    public void setLoading(boolean value) {
        if (loading == value) {
            return;
        }
        loading = value;
        if (loading) {
            animate().cancel();
            setScaleX(1f);
            setScaleY(1f);
            label.setVisibility(INVISIBLE);
            progress.setVisibility(VISIBLE);
        } else {
            label.setVisibility(VISIBLE);
            progress.setVisibility(GONE);
        }
        applyStyle();
        updateInteractiveState();
    }

    public boolean isLoading() {
        return loading;
    }

    @Override
    public void setEnabled(boolean enabled) {
        if (enabledState == enabled) {
            super.setEnabled(enabled);
            return;
        }
        enabledState = enabled;
        super.setEnabled(enabled);
        applyStyle();
        updateInteractiveState();
    }

    private void updateInteractiveState() {
        boolean interactive = enabledState && !loading;
        setClickable(interactive);
        setFocusable(interactive);
        setAlpha(1f);
    }

    @Override
    public boolean performClick() {
        if (loading || !enabledState) {
            return false;
        }
        playSoundEffect(SoundEffectConstants.CLICK);
        return super.performClick();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (loading) {
            return true;
        }
        if (!enabledState) {
            return false;
        }
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            animate().cancel();
            animate().scaleX(0.96f).scaleY(0.96f)
                    .setDuration(70)
                    .start();
        } else if ((action == MotionEvent.ACTION_UP) ||
                (action == MotionEvent.ACTION_CANCEL)) {
            animate().cancel();
            animate().scaleX(1f).scaleY(1f)
                    .setDuration(140)
                    .setInterpolator(new OvershootInterpolator(1.8f))
                    .start();
        }
        return super.onTouchEvent(event);
    }
}
