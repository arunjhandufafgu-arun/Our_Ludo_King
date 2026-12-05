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
 * Renders bold white labels with a crisp solid black stroke outline matching Ludo King board text.
 */
public class OutlinedTextView extends AppCompatTextView {
    private float outlineWidthPx;
    private int outlineColor = Color.BLACK;
    private boolean isDrawingOutline = false;

    public OutlinedTextView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public OutlinedTextView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public OutlinedTextView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        outlineWidthPx = context.getResources().getDisplayMetrics().density * 2.4f;
    }

    public void setOutlineWidthPx(float widthPx) {
        this.outlineWidthPx = Math.max(0f, widthPx);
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
        if (outlineWidthPx <= 0f) {
            super.onDraw(canvas);
            return;
        }
        int originalTextColor = getCurrentTextColor();
        Paint paint = getPaint();
        Paint.Style originalStyle = paint.getStyle();
        float originalStrokeWidth = paint.getStrokeWidth();
        Paint.Join originalJoin = paint.getStrokeJoin();

        isDrawingOutline = true;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(outlineWidthPx);
        paint.setStrokeJoin(Paint.Join.ROUND);
        setTextColor(outlineColor);
        super.onDraw(canvas);

        paint.setStyle(originalStyle);
        paint.setStrokeWidth(originalStrokeWidth);
        paint.setStrokeJoin(originalJoin);
        setTextColor(originalTextColor);
        isDrawingOutline = false;

        super.onDraw(canvas);
    }
}
