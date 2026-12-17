package com.wordcard.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Small outlined battery icon whose fill follows the reported battery level. */
public class BatteryIconView extends View {

    private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int level = 0;

    public BatteryIconView(Context context) {
        super(context);
        outlinePaint.setStyle(Paint.Style.STROKE);
        outlinePaint.setColor(0xFF374151);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(0xFF16A34A);
    }

    public void setLevel(int percent) {
        int clamped = Math.max(0, Math.min(100, percent));
        if (clamped == level) {
            return;
        }
        level = clamped;
        fillPaint.setColor((level <= 20) ? 0xFFDC2626 : 0xFF16A34A);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float density = getResources().getDisplayMetrics().density;
        float stroke = 1.5f * density;
        float nubWidth = 2.5f * density;
        float bodyLeft = stroke / 2f;
        float bodyRight = getWidth() - nubWidth;
        float bodyTop = stroke / 2f;
        float bodyBottom = getHeight() - stroke / 2f;
        float bodyHeight = bodyBottom - bodyTop;
        if (bodyRight <= bodyLeft || bodyHeight <= 0f) {
            return;
        }
        float radius = 2.5f * density;

        outlinePaint.setStrokeWidth(stroke);
        canvas.drawRoundRect(new RectF(bodyLeft, bodyTop, bodyRight, bodyBottom),
                radius, radius, outlinePaint);

        float nubHeight = bodyHeight * 0.42f;
        float nubTop = bodyTop + (bodyHeight - nubHeight) / 2f;
        fillPaint.setColor(0xFF374151);
        canvas.drawRoundRect(new RectF(bodyRight - stroke / 2f, nubTop,
                getWidth(), nubTop + nubHeight), stroke / 2f, stroke / 2f, fillPaint);

        fillPaint.setColor((level <= 20) ? 0xFFDC2626 : 0xFF16A34A);
        float innerPad = stroke + 1.2f * density;
        float innerLeft = bodyLeft + innerPad;
        float innerRight = bodyRight - innerPad;
        float innerTop = bodyTop + innerPad;
        float innerBottom = bodyBottom - innerPad;
        float innerWidth = innerRight - innerLeft;
        if ((innerWidth <= 0f) || (innerBottom <= innerTop) || (level <= 0)) {
            return;
        }
        float fillWidth = innerWidth * level / 100f;
        if (fillWidth < Math.max(1f, density)) {
            fillWidth = Math.max(1f, density);
        }
        if (fillWidth > innerWidth) {
            fillWidth = innerWidth;
        }
        float fillRadius = Math.min(radius * 0.5f, Math.min(innerWidth, innerBottom - innerTop) / 2f);
        canvas.drawRoundRect(new RectF(innerLeft, innerTop, innerLeft + fillWidth, innerBottom),
                fillRadius, fillRadius, fillPaint);
    }
}
