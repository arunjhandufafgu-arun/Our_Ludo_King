package com.vinaykpro.ludoking;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Draws the exact 18% outer colored yard frame darkening overlay used by Ludo King during a
 * player's active turn, keeping the inner 64% white token box completely bright and untouched
 * across every Android density and API level.
 */
public class YardBlinkOverlayView extends View {
    private static final float YARD_FRAME_RATIO = 0.18f;
    private final Paint overlayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public YardBlinkOverlayView(@NonNull Context context) {
        super(context);
        init();
    }

    public YardBlinkOverlayView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public YardBlinkOverlayView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        overlayPaint.setStyle(Paint.Style.FILL);
        overlayPaint.setColor(Color.parseColor("#8C000000"));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) {
            return;
        }
        float bw = w * YARD_FRAME_RATIO;
        float bh = h * YARD_FRAME_RATIO;

        // Top and bottom full-width strips
        canvas.drawRect(0f, 0f, w, bh, overlayPaint);
        canvas.drawRect(0f, h - bh, w, h, overlayPaint);
        // Left and right inner strips (no double-drawn overlap at corners)
        canvas.drawRect(0f, bh, bw, h - bh, overlayPaint);
        canvas.drawRect(w - bw, bh, w, h - bh, overlayPaint);
    }
}
