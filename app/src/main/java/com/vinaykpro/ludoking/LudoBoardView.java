package com.vinaykpro.ludoking;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;

/**
 * Pure native-resolution vector Canvas renderer for the authentic 15x15 Ludo King Classic board.
 * Matches exact Ludo King RGB colors, soft-gray grid lines, clean borderless colored home circles,
 * sleek chevron entry arrows, upright counter-rotated 5-pointed safe stars on the 4 white safe
 * squares, and exact 0/90/180/270 rotation alignment with track coordinates and Team A/B badges.
 */
public class LudoBoardView extends AppCompatImageView {
    public static final int COLOR_GREEN = Color.parseColor("#00A248");
    public static final int COLOR_YELLOW = Color.parseColor("#FFDD16");
    public static final int COLOR_RED = Color.parseColor("#EA1C24");
    public static final int COLOR_BLUE = Color.parseColor("#28ADFE");

    private static final int COLOR_GRID_LINE = Color.parseColor("#8A8A8A");
    private static final int COLOR_YARD_DIVIDER = Color.parseColor("#545454");
    private static final int COLOR_WHITE_BOX_BORDER = Color.parseColor("#38000000");
    private static final int COLOR_CENTER_LINE = Color.parseColor("#4A4A4A");
    private static final int COLOR_OUTER_BORDER = Color.parseColor("#383838");
    private static final int COLOR_SAFE_STAR_STROKE = Color.parseColor("#6E6E6E");

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint starFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint starStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path sharedPath = new Path();

    public LudoBoardView(@NonNull Context context) {
        super(context);
        init();
    }

    public LudoBoardView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public LudoBoardView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        fillPaint.setStyle(Paint.Style.FILL);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeJoin(Paint.Join.MITER);
        strokePaint.setStrokeCap(Paint.Cap.SQUARE);

        arrowPaint.setStyle(Paint.Style.STROKE);
        arrowPaint.setStrokeJoin(Paint.Join.ROUND);
        arrowPaint.setStrokeCap(Paint.Cap.ROUND);

        starFillPaint.setStyle(Paint.Style.FILL);
        starStrokePaint.setStyle(Paint.Style.STROKE);
        starStrokePaint.setStrokeJoin(Paint.Join.ROUND);
        starStrokePaint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    public void setRotation(float rotation) {
        if (getRotation() != rotation) {
            super.setRotation(rotation);
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h);
        if (size <= 0) {
            return;
        }

        float cell = size / 15f;
        float yardSize = cell * 6f;
        float gridStroke = Math.max(1.0f, size / 600f);
        float dividerStroke = Math.max(1.2f, size / 480f);
        float outerStroke = Math.max(1.4f, size / 420f);

        // 1. Crisp pure white full-board base
        fillPaint.setColor(Color.WHITE);
        canvas.drawRect(0f, 0f, size, size, fillPaint);

        // 2. Colored starting squares & 5-cell home-stretch lanes (exact 15x15 geometry)
        // Green (TL yard): start (1, 6), home lane (1..5, 7)
        fillCell(canvas, 1, 6, cell, COLOR_GREEN);
        for (int c = 1; c <= 5; c++) {
            fillCell(canvas, c, 7, cell, COLOR_GREEN);
        }

        // Yellow (TR yard): start (8, 1), home lane (7, 1..5)
        fillCell(canvas, 8, 1, cell, COLOR_YELLOW);
        for (int r = 1; r <= 5; r++) {
            fillCell(canvas, 7, r, cell, COLOR_YELLOW);
        }

        // Blue (BR yard): start (13, 8), home lane (9..13, 7)
        fillCell(canvas, 13, 8, cell, COLOR_BLUE);
        for (int c = 9; c <= 13; c++) {
            fillCell(canvas, c, 7, cell, COLOR_BLUE);
        }

        // Red (BL yard): start (6, 13), home lane (7, 9..13)
        fillCell(canvas, 6, 13, cell, COLOR_RED);
        for (int r = 9; r <= 13; r++) {
            fillCell(canvas, 7, r, cell, COLOR_RED);
        }

        // 3. Clean soft-gray 15x15 track grid lines on all 4 arms
        strokePaint.setColor(COLOR_GRID_LINE);
        strokePaint.setStrokeWidth(gridStroke);
        for (int c = 6; c <= 9; c++) {
            float x = c * cell;
            canvas.drawLine(x, 0f, x, yardSize, strokePaint);
            canvas.drawLine(x, cell * 9f, x, size, strokePaint);
        }
        for (int r = 0; r <= 6; r++) {
            float y = r * cell;
            canvas.drawLine(yardSize, y, cell * 9f, y, strokePaint);
        }
        for (int r = 9; r <= 15; r++) {
            float y = r * cell;
            canvas.drawLine(yardSize, y, cell * 9f, y, strokePaint);
        }
        for (int r = 6; r <= 9; r++) {
            float y = r * cell;
            canvas.drawLine(0f, y, yardSize, y, strokePaint);
            canvas.drawLine(cell * 9f, y, size, y, strokePaint);
        }
        for (int c = 0; c <= 6; c++) {
            float x = c * cell;
            canvas.drawLine(x, yardSize, x, cell * 9f, strokePaint);
        }
        for (int c = 9; c <= 15; c++) {
            float x = c * cell;
            canvas.drawLine(x, yardSize, x, cell * 9f, strokePaint);
        }

        // 4. Four corner 6x6 yards with exact 18% frame, 64% white box, and clean solid home circles
        drawYard(canvas, 0f, 0f, yardSize, COLOR_GREEN, dividerStroke);
        drawYard(canvas, cell * 9f, 0f, yardSize, COLOR_YELLOW, dividerStroke);
        drawYard(canvas, 0f, cell * 9f, yardSize, COLOR_RED, dividerStroke);
        drawYard(canvas, cell * 9f, cell * 9f, yardSize, COLOR_BLUE, dividerStroke);

        // 5. Center 3x3 home finish triangles (Green left, Yellow top, Blue right, Red bottom)
        drawCenterTriangles(canvas, cell * 6f, cell * 6f, cell * 3f, dividerStroke);

        // 6. Authentic Ludo King classic safe stars exclusively on the 4 white safe squares,
        //    counter-rotated against board rotation so every star always stands perfectly upright
        float starStroke = Math.max(1.4f, cell * 0.050f);
        drawStarInCell(canvas, 2, 8, cell, Color.WHITE, COLOR_SAFE_STAR_STROKE, starStroke);
        drawStarInCell(canvas, 6, 2, cell, Color.WHITE, COLOR_SAFE_STAR_STROKE, starStroke);
        drawStarInCell(canvas, 12, 6, cell, Color.WHITE, COLOR_SAFE_STAR_STROKE, starStroke);
        drawStarInCell(canvas, 8, 12, cell, Color.WHITE, COLOR_SAFE_STAR_STROKE, starStroke);

        // 7. Authentic sleek Ludo King chevron home-entry arrows
        drawEntryArrow(canvas, 0, 7, cell, 0f, COLOR_GREEN);                       // Right ->
        drawEntryArrow(canvas, 7, 0, cell, 90f, Color.parseColor("#E8B200"));      // Down  v (high-contrast gold on white)
        drawEntryArrow(canvas, 14, 7, cell, 180f, COLOR_BLUE);                     // Left  <-
        drawEntryArrow(canvas, 7, 14, cell, 270f, COLOR_RED);                      // Up    ^

        // 8. Clean perimeter border framing the full 15x15 board
        strokePaint.setColor(COLOR_OUTER_BORDER);
        strokePaint.setStrokeWidth(outerStroke);
        float half = outerStroke * 0.5f;
        canvas.drawRect(half, half, size - half, size - half, strokePaint);
    }

    private void fillCell(Canvas canvas, int col, int row, float cell, int color) {
        fillPaint.setColor(color);
        canvas.drawRect(col * cell, row * cell, (col + 1) * cell, (row + 1) * cell, fillPaint);
    }

    private void drawYard(Canvas canvas, float left, float top, float yardSize, int color, float borderStroke) {
        // Outer colored yard square
        fillPaint.setColor(color);
        canvas.drawRect(left, top, left + yardSize, top + yardSize, fillPaint);

        // Clean border separating yard from track arms
        strokePaint.setColor(COLOR_YARD_DIVIDER);
        strokePaint.setStrokeWidth(borderStroke);
        canvas.drawRect(left, top, left + yardSize, top + yardSize, strokePaint);

        // Exact 18%..82% inner pure white square (64% of yard, matching YardBlinkOverlayView & pos1..4)
        float inset = yardSize * 0.18f;
        float boxSize = yardSize * 0.64f;
        float boxLeft = left + inset;
        float boxTop = top + inset;
        fillPaint.setColor(Color.WHITE);
        canvas.drawRect(boxLeft, boxTop, boxLeft + boxSize, boxTop + boxSize, fillPaint);
        strokePaint.setColor(COLOR_WHITE_BOX_BORDER);
        strokePaint.setStrokeWidth(Math.max(1.0f, borderStroke * 0.85f));
        canvas.drawRect(boxLeft, boxTop, boxLeft + boxSize, boxTop + boxSize, strokePaint);

        // Four pure solid colored home circles centered identically to MainActivity pos1..pos4
        // Sized at 0.134f radius (26.8% of inner white box) to cleanly halo the maroon lower ring
        float circleRadius = boxSize * 0.134f;
        float nearOffset = boxSize * 0.245f;
        float farOffset = boxSize * (1f - 0.245f);
        float[] cx = {boxLeft + nearOffset, boxLeft + farOffset};
        float[] cy = {boxTop + nearOffset, boxTop + farOffset};

        fillPaint.setColor(color);
        strokePaint.setColor(Color.parseColor("#18000000"));
        strokePaint.setStrokeWidth(Math.max(1.0f, borderStroke * 0.65f));
        for (float yPos : cy) {
            for (float xPos : cx) {
                canvas.drawCircle(xPos, yPos, circleRadius, fillPaint);
                canvas.drawCircle(xPos, yPos, circleRadius - (strokePaint.getStrokeWidth() * 0.5f), strokePaint);
            }
        }
    }

    private void drawCenterTriangles(Canvas canvas, float left, float top, float size, float strokeWidth) {
        float right = left + size;
        float bottom = top + size;
        float cx = left + size * 0.5f;
        float cy = top + size * 0.5f;

        drawTriangle(canvas, left, top, left, bottom, cx, cy, COLOR_GREEN);
        drawTriangle(canvas, left, top, right, top, cx, cy, COLOR_YELLOW);
        drawTriangle(canvas, right, top, right, bottom, cx, cy, COLOR_BLUE);
        drawTriangle(canvas, left, bottom, right, bottom, cx, cy, COLOR_RED);

        strokePaint.setColor(COLOR_CENTER_LINE);
        strokePaint.setStrokeWidth(strokeWidth);
        canvas.drawRect(left, top, right, bottom, strokePaint);
        canvas.drawLine(left, top, right, bottom, strokePaint);
        canvas.drawLine(right, top, left, bottom, strokePaint);
    }

    private void drawTriangle(Canvas canvas, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        sharedPath.reset();
        sharedPath.moveTo(x1, y1);
        sharedPath.lineTo(x2, y2);
        sharedPath.lineTo(x3, y3);
        sharedPath.close();
        fillPaint.setColor(color);
        canvas.drawPath(sharedPath, fillPaint);
    }

    private void drawStarInCell(Canvas canvas, int col, int row, float cell, int fillColor, int strokeColor, float strokeWidth) {
        float cx = (col + 0.5f) * cell;
        float cy = (row + 0.5f) * cell;
        float outerR = cell * 0.39f;
        float innerR = outerR * 0.40f;

        // Counter-rotate by -getRotation() so all 4 stars always stand upright at 12 o'clock
        canvas.save();
        canvas.rotate(-getRotation(), cx, cy);

        float starCenterY = cy + cell * 0.02f;
        sharedPath.reset();
        for (int i = 0; i < 10; i++) {
            double angleRad = Math.toRadians(-90.0 + i * 36.0);
            float r = (i % 2 == 0) ? outerR : innerR;
            float px = cx + (float) (Math.cos(angleRad) * r);
            float py = starCenterY + (float) (Math.sin(angleRad) * r);
            if (i == 0) {
                sharedPath.moveTo(px, py);
            } else {
                sharedPath.lineTo(px, py);
            }
        }
        sharedPath.close();

        if (fillColor != Color.TRANSPARENT) {
            starFillPaint.setColor(fillColor);
            canvas.drawPath(sharedPath, starFillPaint);
        }
        starStrokePaint.setColor(strokeColor);
        starStrokePaint.setStrokeWidth(strokeWidth);
        canvas.drawPath(sharedPath, starStrokePaint);
        canvas.restore();
    }

    private void drawEntryArrow(Canvas canvas, int col, int row, float cell, float angleDeg, int color) {
        float cx = (col + 0.5f) * cell;
        float cy = (row + 0.5f) * cell;

        canvas.save();
        canvas.rotate(angleDeg, cx, cy);

        // Authentic sleek Ludo King line-and-chevron arrow pointing right
        arrowPaint.setColor(color);
        arrowPaint.setStrokeWidth(Math.max(1.5f, cell * 0.052f));

        float tailX = cx - cell * 0.29f;
        float tipX = cx + cell * 0.27f;
        float headBackX = cx + cell * 0.08f;
        float headHalfH = cell * 0.20f;

        canvas.drawLine(tailX, cy, tipX, cy, arrowPaint);
        sharedPath.reset();
        sharedPath.moveTo(headBackX, cy - headHalfH);
        sharedPath.lineTo(tipX, cy);
        sharedPath.lineTo(headBackX, cy + headHalfH);
        canvas.drawPath(sharedPath, arrowPaint);
        canvas.restore();
    }
}
