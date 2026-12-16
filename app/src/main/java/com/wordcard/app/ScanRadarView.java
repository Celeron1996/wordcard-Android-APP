package com.wordcard.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Simple animated radar/ring indicator for the device search screen. */
public class ScanRadarView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ValueAnimator animator;
    private float phase;

    public ScanRadarView(Context context) {
        super(context);
        paint.setStyle(Paint.Style.STROKE);
    }

    public void setScanning(boolean scanning) {
        if (scanning) {
            if ((animator == null) || !animator.isStarted()) {
                if (animator == null) {
                    animator = ValueAnimator.ofFloat(0f, 1f);
                    animator.setDuration(1400);
                    animator.setRepeatCount(ValueAnimator.INFINITE);
                    animator.setInterpolator(new LinearInterpolator());
                    animator.addUpdateListener(animation -> {
                        phase = (float) animation.getAnimatedValue();
                        invalidate();
                    });
                }
                animator.start();
            }
        } else {
            if (animator != null) {
                animator.cancel();
            }
            phase = 0f;
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float maxR = Math.min(cx, cy) - dp(10);

        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.rgb(17, 24, 39));
        paint.setAlpha(255);
        paint.setStrokeWidth(dp(10));
        canvas.drawCircle(cx, cy, maxR * 0.78f, paint);

        float pulse = (float) ((Math.sin(phase * Math.PI * 2f) + 1f) / 2f);
        float innerR = maxR * (0.16f + 0.24f * pulse);
        paint.setColor(Color.rgb(37, 99, 235));
        paint.setStrokeWidth(dp(3));
        paint.setAlpha((int) (255 * (0.35f + 0.55f * (1f - pulse))));
        canvas.drawCircle(cx, cy, innerR, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setAlpha(255);
        canvas.drawCircle(cx, cy, maxR * 0.09f, paint);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) {
            animator.cancel();
        }
    }
}
