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
 * Pure native-resolution vector Canvas renderer for the authentic 15x15 Ludo King board.
 * Matches the exact base color orientation of ludofinalboard3 (TL=Green, TR=Yellow, BL=Red,
 * BR=Blue) so all 0/90/180/270 board rotations, track coordinates, home circles, YardBlinkOverlay,
 * and TeamBadgeView positions align to sub-pixel precision across every screen density.
 */
public class LudoBoardView extends AppCompatImageView {
    public static final int COLOR_GREEN = Color.parseColor("#00A348");
    public static final int COLOR_YELLOW = Color.parseColor("#FFDE17");
    public static final int COLOR_RED = Color.parseColor("#EA1C24");
    public static final int COLOR_BLUE = Color.parseColor("#29ADFF");

    private static final int COLOR_GRID_LINE = Color.parseColor("#3B3B3B");
    private static final int COLOR_DARK_BORDER = Color.parseColor("#222222");
    private static final int COLOR_WHITE_STAR_FILL = Color.parseColor("#F5F5F5");
    private static final int COLOR_WHITE_STAR_STROKE = Color.parseColor("#555555");

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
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

        starFillPaint.setStyle(Paint.Style.FILL);
        starStrokePaint.setStyle(Paint.Style.STROKE);
        starStrokePaint.setStrokeJoin(Paint.Join.ROUND);
        starStrokePaint.setStrokeCap(Paint.Cap.ROUND);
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
        float gridStroke = Math.max(1.0f, size / 520f);
        float heavyStroke = Math.max(1.4f, size / 360f);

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

        // 3. Crisp 15x15 track grid lines on all 4 arms
        strokePaint.setColor(COLOR_GRID_LINE);
        strokePaint.setStrokeWidth(gridStroke);
        // Top arm (cols 6..9, rows 0..6) & Bottom arm (cols 6..9, rows 9..15)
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
        // Left arm (cols 0..6, rows 6..9) & Right arm (cols 9..15, rows 6..9)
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

        // 4. Four corner 6x6 yards with exact 18% frame, 64% white box, and 4 home circles
        drawYard(canvas, 0f, 0f, yardSize, COLOR_GREEN, gridStroke);
        drawYard(canvas, cell * 9f, 0f, yardSize, COLOR_YELLOW, gridStroke);
        drawYard(canvas, 0f, cell * 9f, yardSize, COLOR_RED, gridStroke);
        drawYard(canvas, cell * 9f, cell * 9f, yardSize, COLOR_BLUE, gridStroke);

        // 5. Center 3x3 home finish triangles (Green left, Yellow top, Blue right, Red bottom)
        drawCenterTriangles(canvas, cell * 6f, cell * 6f, cell * 3f, heavyStroke);

        // 6. Authentic crisp 5-pointed safe stars:
        //    - White outlined stars on the 4 colored start squares
        //    - Subtle crisp gray-outlined stars on the 4 white safe squares
        float starStroke = Math.max(1.2f, cell * 0.048f);
        drawStarInCell(canvas, 1, 6, cell, Color.TRANSPARENT, Color.WHITE, starStroke);
        drawStarInCell(canvas, 8, 1, cell, Color.TRANSPARENT, Color.WHITE, starStroke);
        drawStarInCell(canvas, 13, 8, cell, Color.TRANSPARENT, Color.WHITE, starStroke);
        drawStarInCell(canvas, 6, 13, cell, Color.TRANSPARENT, Color.WHITE, starStroke);

        drawStarInCell(canvas, 2, 8, cell, COLOR_WHITE_STAR_FILL, COLOR_WHITE_STAR_STROKE, starStroke);
        drawStarInCell(canvas, 6, 2, cell, COLOR_WHITE_STAR_FILL, COLOR_WHITE_STAR_STROKE, starStroke);
        drawStarInCell(canvas, 12, 6, cell, COLOR_WHITE_STAR_FILL, COLOR_WHITE_STAR_STROKE, starStroke);
        drawStarInCell(canvas, 8, 12, cell, COLOR_WHITE_STAR_FILL, COLOR_WHITE_STAR_STROKE, starStroke);

        // 7. Authentic crisp geometric home-entry arrows
        drawEntryArrow(canvas, 0, 7, cell, 0f, COLOR_GREEN);     // Right ->
        drawEntryArrow(canvas, 7, 0, cell, 90f, COLOR_YELLOW);   // Down  v
        drawEntryArrow(canvas, 14, 7, cell, 180f, COLOR_BLUE);   // Left  <-
        drawEntryArrow(canvas, 7, 14, cell, 270f, COLOR_RED);    // Up    ^

        // 8. Crisp dark outer perimeter border framing the full 15x15 board
        strokePaint.setColor(COLOR_DARK_BORDER);
        strokePaint.setStrokeWidth(heavyStroke);
        float half = heavyStroke * 0.5f;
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

        // Crisp border separating yard from track arms
        strokePaint.setColor(COLOR_DARK_BORDER);
        strokePaint.setStrokeWidth(borderStroke);
        canvas.drawRect(left, top, left + yardSize, top + yardSize, strokePaint);

        // Exact 18%..82% inner pure white square (64% of yard, matching YardBlinkOverlayView & pos1..4)
        float inset = yardSize * 0.18f;
        float boxSize = yardSize * 0.64f;
        float boxLeft = left + inset;
        float boxTop = top + inset;
        fillPaint.setColor(Color.WHITE);
        canvas.drawRect(boxLeft, boxTop, boxLeft + boxSize, boxTop + boxSize, fillPaint);
        strokePaint.setColor(COLOR_DARK_BORDER);
        strokePaint.setStrokeWidth(borderStroke);
        canvas.drawRect(boxLeft, boxTop, boxLeft + boxSize, boxTop + boxSize, strokePaint);

        // Four home circles centered identically to MainActivity pos1..pos4:
        // top-left circle origin = box + 0.12*boxSize, diameter = 0.25*boxSize -> center = box + 0.245*boxSize
        float circleRadius = boxSize * 0.125f;
        float nearOffset = boxSize * 0.245f;
        float farOffset = boxSize * (1f - 0.245f);
        float[] cx = {boxLeft + nearOffset, boxLeft + farOffset};
        float[] cy = {boxTop + nearOffset, boxTop + farOffset};

        fillPaint.setColor(color);
        strokePaint.setColor(COLOR_DARK_BORDER);
        strokePaint.setStrokeWidth(Math.max(1.0f, borderStroke * 0.85f));
        for (float yPos : cy) {
            for (float xPos : cx) {
                canvas.drawCircle(xPos, yPos, circleRadius, fillPaint);
                canvas.drawCircle(xPos, yPos, circleRadius, strokePaint);
            }
        }
    }

    private void drawCenterTriangles(Canvas canvas, float left, float top, float size, float strokeWidth) {
        float right = left + size;
        float bottom = top + size;
        float cx = left + size * 0.5f;
        float cy = top + size * 0.5f;

        // Left triangle (Green)
        drawTriangle(canvas, left, top, left, bottom, cx, cy, COLOR_GREEN);
        // Top triangle (Yellow)
        drawTriangle(canvas, left, top, right, top, cx, cy, COLOR_YELLOW);
        // Right triangle (Blue)
        drawTriangle(canvas, right, top, right, bottom, cx, cy, COLOR_BLUE);
        // Bottom triangle (Red)
        drawTriangle(canvas, left, bottom, right, bottom, cx, cy, COLOR_RED);

        // Crisp dark outline & diagonals
        strokePaint.setColor(COLOR_DARK_BORDER);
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
        float cy = (row + 0.52f) * cell;
        float outerR = cell * 0.37f;
        float innerR = outerR * 0.42f;

        sharedPath.reset();
        for (int i = 0; i < 10; i++) {
            double angleRad = Math.toRadians(-90.0 + i * 36.0);
            float r = (i % 2 == 0) ? outerR : innerR;
            float px = cx + (float) (Math.cos(angleRad) * r);
            float py = cy + (float) (Math.sin(angleRad) * r);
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
    }

    private void drawEntryArrow(Canvas canvas, int col, int row, float cell, float angleDeg, int color) {
        float cx = (col + 0.5f) * cell;
        float cy = (row + 0.5f) * cell;

        canvas.save();
        canvas.rotate(angleDeg, cx, cy);

        // Crisp filled right-pointing arrow centered inside cell
        float shaftLeft = cx - cell * 0.32f;
        float shaftRight = cx + cell * 0.04f;
        float shaftHalfH = cell * 0.075f;
        float headBaseX = cx + cell * 0.02f;
        float headTipX = cx + cell * 0.34f;
        float headHalfH = cell * 0.22f;

        sharedPath.reset();
        sharedPath.moveTo(shaftLeft, cy - shaftHalfH);
        sharedPath.lineTo(headBaseX, cy - shaftHalfH);
        sharedPath.lineTo(headBaseX, cy - headHalfH);
        sharedPath.lineTo(headTipX, cy);
        sharedPath.lineTo(headBaseX, cy + headHalfH);
        sharedPath.lineTo(headBaseX, cy + shaftHalfH);
        sharedPath.lineTo(shaftLeft, cy + shaftHalfH);
        sharedPath.close();

        fillPaint.setColor(color);
        canvas.drawPath(sharedPath, fillPaint);
        canvas.restore();
    }
}
