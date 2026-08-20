package com.quishing.detection;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class RiskGaugeView extends View {

    private Paint backgroundArcPaint;
    private Paint progressArcPaint;
    private Paint textPaint;
    private Paint labelPaint;
    private RectF arcBounds;

    private int riskScore = 0;
    private int gaugeColor = Color.parseColor("#00E676");

    public RiskGaugeView(Context context) {
        super(context);
        init();
    }

    public RiskGaugeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public RiskGaugeView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        backgroundArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundArcPaint.setStyle(Paint.Style.STROKE);
        backgroundArcPaint.setStrokeWidth(22f);
        backgroundArcPaint.setColor(Color.parseColor("#21262D"));
        backgroundArcPaint.setStrokeCap(Paint.Cap.ROUND);

        progressArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressArcPaint.setStyle(Paint.Style.STROKE);
        progressArcPaint.setStrokeWidth(22f);
        progressArcPaint.setColor(gaugeColor);
        progressArcPaint.setStrokeCap(Paint.Cap.ROUND);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(64f);
        textPaint.setFakeBoldText(true);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(Color.parseColor("#8B949E"));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(24f);

        arcBounds = new RectF();
    }

    public void setScore(int score, String colorHex) {
        this.riskScore = Math.min(100, Math.max(0, score));
        try {
            this.gaugeColor = Color.parseColor(colorHex);
        } catch (Exception e) {
            if (this.riskScore >= 70) this.gaugeColor = Color.parseColor("#FF3D00");
            else if (this.riskScore >= 30) this.gaugeColor = Color.parseColor("#FFD600");
            else this.gaugeColor = Color.parseColor("#00E676");
        }
        progressArcPaint.setColor(this.gaugeColor);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        int padding = 30;

        arcBounds.set(padding, padding, width - padding, height - padding);

        canvas.drawArc(arcBounds, 150, 240, false, backgroundArcPaint);

        float sweepAngle = (riskScore / 100.0f) * 240.0f;
        canvas.drawArc(arcBounds, 150, sweepAngle, false, progressArcPaint);

        float centerX = width / 2.0f;
        float centerY = height / 2.0f;
        canvas.drawText(String.valueOf(riskScore), centerX, centerY + 15, textPaint);

        canvas.drawText("RISK SCORE", centerX, centerY + 55, labelPaint);
    }
}
