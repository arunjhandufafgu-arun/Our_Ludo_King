package com.vinaykpro.ludoking;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Pure native-resolution vector Canvas renderer for the modern Ludo King curved blue-and-gold
 * top menu bar with the signature dipped left pocket housing the player avatar and XP bar.
 */
public class HomeTopBarView extends View {
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint goldStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint topHighlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path fillPath = new Path();
    private final Path bottomCurvePath = new Path();
    private final Path shadowPath = new Path();

    public HomeTopBarView(@NonNull Context context) {
        super(context);
        init();
    }

    public HomeTopBarView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public HomeTopBarView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        shadowPaint.setStyle(Paint.Style.STROKE);
        shadowPaint.setStrokeCap(Paint.Cap.ROUND);
        shadowPaint.setStrokeJoin(Paint.Join.ROUND);
        shadowPaint.setColor(Color.parseColor("#5C000D24"));

        fillPaint.setStyle(Paint.Style.FILL);

        goldStrokePaint.setStyle(Paint.Style.STROKE);
        goldStrokePaint.setStrokeCap(Paint.Cap.ROUND);
        goldStrokePaint.setStrokeJoin(Paint.Join.ROUND);
        goldStrokePaint.setColor(Color.parseColor("#F5C527"));

        topHighlightPaint.setStyle(Paint.Style.STROKE);
        topHighlightPaint.setColor(Color.parseColor("#E6C235"));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            fillPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[]{
                            Color.parseColor("#1D6FD8"),
                            Color.parseColor("#1255B8"),
                            Color.parseColor("#0B3D8C")
                    },
                    new float[]{0f, 0.52f, 1f},
                    Shader.TileMode.CLAMP
            ));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        float strokeW = Math.max(1.8f, 1.8f * density);
        float pocketY = h - 3.0f * density;
        float mainBarY = h * 0.62f;
        float curveStartX = Math.max(46f * density, w * 0.128f);
        float curveEndX = curveStartX + Math.max(15f * density, w * 0.042f);
        float midX = (curveStartX + curveEndX) * 0.5f;

        // Build bottom contour path
        bottomCurvePath.reset();
        bottomCurvePath.moveTo(0f, pocketY);
        bottomCurvePath.lineTo(curveStartX, pocketY);
        bottomCurvePath.cubicTo(
                midX, pocketY,
                midX, mainBarY,
                curveEndX, mainBarY
        );
        bottomCurvePath.lineTo(w, mainBarY);

        // Build closed blue fill path
        fillPath.reset();
        fillPath.moveTo(0f, 0f);
        fillPath.lineTo(w, 0f);
        fillPath.lineTo(w, mainBarY);
        fillPath.lineTo(curveEndX, mainBarY);
        fillPath.cubicTo(
                midX, mainBarY,
                midX, pocketY,
                curveStartX, pocketY
        );
        fillPath.lineTo(0f, pocketY);
        fillPath.close();

        // Soft drop shadow along the bottom gold rim
        shadowPath.reset();
        shadowPath.addPath(bottomCurvePath, 0f, 1.8f * density);
        shadowPaint.setStrokeWidth(strokeW + 2.2f * density);
        canvas.drawPath(shadowPath, shadowPaint);

        // Glossy royal-blue gradient body
        canvas.drawPath(fillPath, fillPaint);

        // Crisp golden top trim line matching reference header
        topHighlightPaint.setStrokeWidth(Math.max(1f, 1.1f * density));
        canvas.drawLine(0f, topHighlightPaint.getStrokeWidth() * 0.5f, w, topHighlightPaint.getStrokeWidth() * 0.5f, topHighlightPaint);

        // Signature golden curved bottom trim
        goldStrokePaint.setStrokeWidth(strokeW);
        canvas.drawPath(bottomCurvePath, goldStrokePaint);
    }
}
