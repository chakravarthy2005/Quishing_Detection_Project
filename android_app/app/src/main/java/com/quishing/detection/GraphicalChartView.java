package com.quishing.detection;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class GraphicalChartView extends View {

    public enum ChartMode {
        DCT_SPECTRUM,
        HOP_CHAIN,
        LAYER_BREAKDOWN
    }

    private ChartMode mode = ChartMode.DCT_SPECTRUM;

    private Paint barPaint;
    private Paint linePaint;
    private Paint textPaint;
    private Paint bgPaint;
    private Paint nodePaint;

    private int[] frequencyBins = new int[]{15, 22, 28, 35, 30, 25, 20, 15, 12, 30, 55, 75, 88, 95, 84, 70};
    private List<String> hopNodes = new ArrayList<>();
    private int physicalScore = 30;
    private int networkScore = 45;
    private int sandboxScore = 85;

    public GraphicalChartView(Context context) {
        super(context);
        init();
    }

    public GraphicalChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public GraphicalChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setStrokeWidth(4f);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.parseColor("#8B949E"));
        textPaint.setTextSize(26f);

        bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(Color.parseColor("#161B22"));

        nodePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        hopNodes.add("H1: QR Payload");
        hopNodes.add("H2: Shortener");
        hopNodes.add("H3: Cloud Gateway");
        hopNodes.add("H4: Final Phishing Site");
    }

    public void setChartMode(ChartMode mode) {
        this.mode = mode;
        invalidate();
    }

    public void setFrequencyBins(int[] bins) {
        if (bins != null && bins.length > 0) {
            this.frequencyBins = bins;
            invalidate();
        }
    }

    public void setHopNodes(List<String> nodes) {
        if (nodes != null && !nodes.isEmpty()) {
            this.hopNodes = nodes;
            invalidate();
        }
    }

    public void setLayerBreakdown(int physical, int network, int sandbox) {
        this.physicalScore = physical;
        this.networkScore = network;
        this.sandboxScore = sandbox;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();

        // Background Box
        RectF bgRect = new RectF(0, 0, w, h);
        canvas.drawRoundRect(bgRect, 16f, 16f, bgPaint);

        if (mode == ChartMode.DCT_SPECTRUM) {
            drawDctSpectrum(canvas, w, h);
        } else if (mode == ChartMode.HOP_CHAIN) {
            drawHopChain(canvas, w, h);
        } else if (mode == ChartMode.LAYER_BREAKDOWN) {
            drawLayerBreakdown(canvas, w, h);
        }
    }

    private void drawDctSpectrum(Canvas canvas, int w, int h) {
        int count = frequencyBins.length;
        float barWidth = (w - 60f) / count;

        for (int i = 0; i < count; i++) {
            float val = frequencyBins[i];
            float barH = (val / 100f) * (h - 80f);
            float left = 30f + i * barWidth + 4f;
            float right = left + barWidth - 8f;
            float bottom = h - 40f;
            float top = bottom - barH;

            if (i >= 10 && val > 40) {
                barPaint.setColor(Color.parseColor("#FF3D00")); // Sticker overlay high freq noise highlight
            } else {
                barPaint.setColor(Color.parseColor("#00F2FE"));
            }

            RectF rect = new RectF(left, top, right, bottom);
            canvas.drawRoundRect(rect, 4f, 4f, barPaint);

            if (i % 2 == 0) {
                textPaint.setTextSize(22f);
                canvas.drawText(String.valueOf(i + 1), left + 2f, h - 15f, textPaint);
            }
        }
    }

    private void drawHopChain(Canvas canvas, int w, int h) {
        int count = Math.max(1, hopNodes.size());
        float stepX = (w - 80f) / Math.max(1, count - 1);
        float centerY = h / 2f;

        // Draw Hop Line
        linePaint.setColor(Color.parseColor("#00F2FE"));
        canvas.drawLine(40f, centerY, w - 40f, centerY, linePaint);

        for (int i = 0; i < count; i++) {
            float cx = count == 1 ? w / 2f : 40f + i * stepX;
            boolean isLast = (i == count - 1);

            nodePaint.setColor(isLast ? Color.parseColor("#FF3D00") : Color.parseColor("#00F2FE"));
            canvas.drawCircle(cx, centerY, 18f, nodePaint);

            textPaint.setTextSize(24f);
            textPaint.setColor(Color.WHITE);
            canvas.drawText("H" + (i + 1), cx - 12f, centerY + 8f, textPaint);

            textPaint.setTextSize(20f);
            textPaint.setColor(Color.parseColor("#8B949E"));
            String label = hopNodes.get(i);
            if (label.length() > 14) label = label.substring(0, 12) + "..";
            canvas.drawText(label, Math.max(10f, cx - 40f), centerY + 45f, textPaint);
        }
    }

    private void drawLayerBreakdown(Canvas canvas, int w, int h) {
        String[] labels = new String[]{"Physical Overlay", "Network Hops", "Sandbox Behavior"};
        int[] scores = new int[]{physicalScore, networkScore, sandboxScore};
        String[] colors = new String[]{"#00F2FE", "#FFD600", "#FF3D00"};

        float rowH = (h - 40f) / 3f;

        for (int i = 0; i < 3; i++) {
            float top = 20f + i * rowH;
            float barTop = top + 25f;
            float barH = 24f;

            textPaint.setTextSize(24f);
            textPaint.setColor(Color.parseColor("#F0F6FC"));
            canvas.drawText(labels[i] + ": " + scores[i] + "/100", 30f, top + 20f, textPaint);

            // Bar background
            barPaint.setColor(Color.parseColor("#0D1117"));
            RectF bgBar = new RectF(30f, barTop, w - 30f, barTop + barH);
            canvas.drawRoundRect(bgBar, 6f, 6f, barPaint);

            // Fill bar
            float fillW = ((w - 60f) * scores[i]) / 100f;
            barPaint.setColor(Color.parseColor(colors[i]));
            RectF fillBar = new RectF(30f, barTop, 30f + fillW, barTop + barH);
            canvas.drawRoundRect(fillBar, 6f, 6f, barPaint);
        }
    }
}
