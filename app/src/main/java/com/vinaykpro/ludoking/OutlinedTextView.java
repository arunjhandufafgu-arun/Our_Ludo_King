package com.vinaykpro.ludoking;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;

/**
 * Renders bold white board labels with a crisp proportional black stroke outline and subtle
 * depth shadow matching authentic Ludo King typography at every screen size.
 */
public class OutlinedTextView extends AppCompatTextView {
    private float outlineWidthPx = -1f;
    private int outlineColor = Color.BLACK;
    private boolean isDrawingOutline = false;

    public OutlinedTextView(@NonNull Context context) {
        super(context);
        init();
    }

    public OutlinedTextView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public OutlinedTextView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setIncludeFontPadding(false);
    }

    public void setOutlineWidthPx(float widthPx) {
        this.outlineWidthPx = widthPx;
        invalidate();
    }

    @Override
    public void invalidate() {
        if (!isDrawingOutline) {
            super.invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float strokeWidth = (outlineWidthPx >= 0f)
                ? outlineWidthPx
                : Math.max(2.2f, getTextSize() * 0.20f);
        if (strokeWidth <= 0f) {
            super.onDraw(canvas);
            return;
        }
        int originalTextColor = getCurrentTextColor();
        Paint paint = getPaint();
        Paint.Style originalStyle = paint.getStyle();
        float originalStrokeWidth = paint.getStrokeWidth();
        Paint.Join originalJoin = paint.getStrokeJoin();
        Paint.Cap originalCap = paint.getStrokeCap();

        isDrawingOutline = true;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(strokeWidth);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);

        // Subtle crisp drop-shadow offset behind outline
        canvas.save();
        canvas.translate(0f, Math.max(1f, strokeWidth * 0.22f));
        setTextColor(Color.argb(140, 0, 0, 0));
        super.onDraw(canvas);
        canvas.restore();

        // Crisp solid black outline stroke
        setTextColor(outlineColor);
        super.onDraw(canvas);

        paint.setStyle(originalStyle);
        paint.setStrokeWidth(originalStrokeWidth);
        paint.setStrokeJoin(originalJoin);
        paint.setStrokeCap(originalCap);
        setTextColor(originalTextColor);
        isDrawingOutline = false;

        // Crisp bright white fill on top
        super.onDraw(canvas);
    }
}
