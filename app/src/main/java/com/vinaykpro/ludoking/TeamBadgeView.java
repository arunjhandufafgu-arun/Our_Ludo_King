package com.vinaykpro.ludoking;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

/**
 * Pure anti-aliased vector canvas renderer for authentic Ludo King Team Up circular corner badges
 * ('A' / 'B'): crisp dark outer hairline rim, pure white border ring, rich flat partner-colored
 * disc matching the exact board palette, and bold dark-outlined white letter centered & rotated.
 */
public class TeamBadgeView extends View {
    private final Paint outerRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint whiteRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint discFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint discEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint letterStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint letterFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect textBounds = new Rect();

    private String teamLetter = "A";
    private int discColor = LudoBoardView.COLOR_GREEN;
    private int letterOutlineColor = Color.parseColor("#003B18");
    private float angleDegrees = 0f;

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
        outerRimPaint.setStyle(Paint.Style.FILL);
        outerRimPaint.setColor(Color.parseColor("#52000000"));

        whiteRingPaint.setStyle(Paint.Style.FILL);
        whiteRingPaint.setColor(Color.WHITE);

        discFillPaint.setStyle(Paint.Style.FILL);
        discFillPaint.setColor(discColor);

        discEdgePaint.setStyle(Paint.Style.STROKE);
        discEdgePaint.setColor(Color.parseColor("#141414"));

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
        letterStrokePaint.setColor(letterOutlineColor);
        letterStrokePaint.setTypeface(tf);
        letterStrokePaint.setTextAlign(Paint.Align.LEFT);

        letterFillPaint.setStyle(Paint.Style.FILL);
        letterFillPaint.setColor(Color.WHITE);
        letterFillPaint.setTypeface(tf);
        letterFillPaint.setTextAlign(Paint.Align.LEFT);
    }

    public void configure(String letter, int fillColor, int outlineColor, float angleDegrees) {
        this.teamLetter = (letter != null && !letter.isEmpty()) ? letter : "A";
        this.discColor = fillColor;
        this.letterOutlineColor = outlineColor;
        this.angleDegrees = angleDegrees;
        discFillPaint.setColor(fillColor);
        letterStrokePaint.setColor(outlineColor);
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
        float whiteRadius = size * 0.468f;
        float discRadius = size * 0.390f;
        float shadowOffset = Math.max(1.2f, size * 0.032f);

        // 1. Subtle soft drop shadow lifting the white outer rim cleanly off the yard
        canvas.drawCircle(cx + shadowOffset * 0.45f, cy + shadowOffset, whiteRadius, outerRimPaint);
        // 2. Pure white outermost border ring (matching reference video badges)
        canvas.drawCircle(cx, cy, whiteRadius, whiteRingPaint);
        // 3. Vibrant solid partner-colored disc with crisp black hairline border
        canvas.drawCircle(cx, cy, discRadius, discFillPaint);
        discEdgePaint.setStrokeWidth(Math.max(1.5f, size * 0.032f));
        canvas.drawCircle(cx, cy, discRadius, discEdgePaint);

        // 4. Chunky bold black-outlined pure white letter optically centered & rotated
        float textSize = size * 0.57f;
        letterStrokePaint.setTextSize(textSize);
        letterStrokePaint.setStrokeWidth(Math.max(2.6f, size * 0.095f));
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
