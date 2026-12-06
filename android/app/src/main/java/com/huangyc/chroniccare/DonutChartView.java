package com.huangyc.chroniccare;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * 环形占比图，用于血压分级分布。
 * 用描边弧线而非实心扇形：中间留白放总次数，环本身也更细、更贴近卡片的轻量感。
 */
public class DonutChartView extends View {
    private int[] values = new int[0];
    private int[] colors = new int[0];
    private String centerMain = "";
    private String centerSub = "";

    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    public DonutChartView(Context c) {
        super(c);
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeCap(Paint.Cap.BUTT);
        text.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(int[] values, int[] colors, String centerMain, String centerSub) {
        this.values = values == null ? new int[0] : values;
        this.colors = colors == null ? new int[0] : colors;
        this.centerMain = centerMain == null ? "" : centerMain;
        this.centerSub = centerSub == null ? "" : centerSub;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int total = 0;
        for (int v : values) total += v;

        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float size = Math.min(getWidth(), getHeight());
        float stroke = size * 0.17f;
        float radius = size / 2f - stroke / 2f - Ui.dp(getContext(), 2);
        oval.set(cx - radius, cy - radius, cx + radius, cy + radius);

        arc.setStrokeWidth(stroke);

        if (total == 0) {
            arc.setColor(0x1A2A6BE0);
            canvas.drawCircle(cx, cy, radius, arc);
        } else {
            float start = -90f;
            for (int i = 0; i < values.length && i < colors.length; i++) {
                if (values[i] <= 0) continue;
                float sweep = 360f * values[i] / total;
                arc.setColor(colors[i]);
                // 单一段占满整环时不切开，否则会出现一道假缝
                if (values[i] == total) {
                    canvas.drawArc(oval, 0, 360, false, arc);
                } else {
                    float gap = Math.min(2f, sweep * 0.18f);
                    canvas.drawArc(oval, start + gap / 2f, Math.max(0.5f, sweep - gap), false, arc);
                }
                start += sweep;
            }
        }

        text.setColor(Ui.TEXT);
        text.setTextSize(Ui.dp(getContext(), 22));
        canvas.drawText(centerMain, cx, cy + Ui.dp(getContext(), 4), text);

        text.setColor(Ui.MUTED);
        text.setTextSize(Ui.dp(getContext(), 11));
        canvas.drawText(centerSub, cx, cy + Ui.dp(getContext(), 22), text);
    }
}
