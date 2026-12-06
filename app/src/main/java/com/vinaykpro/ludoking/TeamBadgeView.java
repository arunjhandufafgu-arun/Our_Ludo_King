package com.vinaykpro.ludoking;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

/**
 * Pure anti-aliased vector canvas renderer for Ludo King Team Up circular corner badges ('A' / 'B').
 * Draws crisp outer dark ring, bright white border, subtle inner separator, glossy partner-colored
 * disc, and mathematically centered diagonally rotated outlined letter with zero text drift.
 */
public class TeamBadgeView extends View {
    private final Paint outerDarkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint whiteRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerSeparatorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint discFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint letterStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint letterFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect textBounds = new Rect();

    private String teamLetter = "A";
    private int discColor = Color.parseColor("#00A348");
    private float angleDegrees = 0f;
    private int lastMeasuredSize = -1;

    public TeamBadgeView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public TeamBadgeView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public TeamBadgeView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        outerDarkPaint.setStyle(Paint.Style.FILL);
        outerDarkPaint.setColor(Color.parseColor("#B0000000"));

        whiteRingPaint.setStyle(Paint.Style.FILL);
        whiteRingPaint.setColor(Color.WHITE);

        innerSeparatorPaint.setStyle(Paint.Style.FILL);
        innerSeparatorPaint.setColor(Color.parseColor("#66000000"));

        discFillPaint.setStyle(Paint.Style.FILL);
        discFillPaint.setColor(discColor);

        glossPaint.setStyle(Paint.Style.FILL);

        Typeface tf = null;
        try {
            tf = ResourcesCompat.getFont(context, R.font.rcbold);
        } catch (Throwable ignored) {
        }
        if (tf == null) {
            tf = Typeface.create(Typeface.DEFAULT, Typeface.BOLD);
        }

        letterStrokePaint.setStyle(Paint.Style.STROKE);
        letterStrokePaint.setStrokeJoin(Paint.Join.ROUND);
        letterStrokePaint.setStrokeCap(Paint.Cap.ROUND);
        letterStrokePaint.setColor(Color.BLACK);
        letterStrokePaint.setTypeface(tf);
        letterStrokePaint.setTextAlign(Paint.Align.LEFT);

        letterFillPaint.setStyle(Paint.Style.FILL);
        letterFillPaint.setColor(Color.WHITE);
        letterFillPaint.setTypeface(tf);
        letterFillPaint.setTextAlign(Paint.Align.LEFT);
    }

    public void configure(String letter, int fillColor, float angleDegrees) {
        this.teamLetter = (letter != null && !letter.isEmpty()) ? letter : "A";
        this.discColor = fillColor;
        this.angleDegrees = angleDegrees;
        discFillPaint.setColor(fillColor);
        lastMeasuredSize = -1;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h);
        if (size <= 0) {
            return;
        }

        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float outerRadius = size * 0.49f;
        float whiteRadius = size * 0.46f;
        float innerSepRadius = size * 0.385f;
        float discRadius = size * 0.365f;

        if (lastMeasuredSize != size) {
            lastMeasuredSize = size;
            glossPaint.setShader(new LinearGradient(
                    cx, cy - discRadius,
                    cx, cy + discRadius * 0.45f,
                    Color.argb(64, 255, 255, 255),
                    Color.argb(0, 255, 255, 255),
                    Shader.TileMode.CLAMP
            ));
        }

        // 1. Crisp outer dark border ring
        canvas.drawCircle(cx, cy, outerRadius, outerDarkPaint);
        // 2. Pure white ring
        canvas.drawCircle(cx, cy, whiteRadius, whiteRingPaint);
        // 3. Crisp hairline dark ring framing the colored disc
        canvas.drawCircle(cx, cy, innerSepRadius, innerSeparatorPaint);
        // 4. Partner-colored disc + subtle gloss highlight
        canvas.drawCircle(cx, cy, discRadius, discFillPaint);
        canvas.drawCircle(cx, cy, discRadius, glossPaint);

        // 5. Mathematically centered & rotated bold outlined team letter ('A' or 'B')
        float textSize = size * 0.50f;
        letterStrokePaint.setTextSize(textSize);
        letterStrokePaint.setStrokeWidth(Math.max(2.2f, size * 0.085f));
        letterFillPaint.setTextSize(textSize);
        letterFillPaint.getTextBounds(teamLetter, 0, teamLetter.length(), textBounds);

        float textX = cx - textBounds.exactCenterX();
        float textY = cy - textBounds.exactCenterY();

        canvas.save();
        canvas.rotate(angleDegrees, cx, cy);
        canvas.drawText(teamLetter, textX, textY, letterStrokePaint);
        canvas.drawText(teamLetter, textX, textY, letterFillPaint);
        canvas.restore();
    }
}
