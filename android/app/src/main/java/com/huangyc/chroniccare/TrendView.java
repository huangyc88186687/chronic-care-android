package com.huangyc.chroniccare;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

import java.util.List;

public class TrendView extends View {
    private List<DbHelper.Record> list1, list2;
    private double threshold;
    private double min, max;
    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public TrendView(Context c) { super(c); }

    public void setData(List<DbHelper.Record> l1, List<DbHelper.Record> l2,
                        double threshold, double min, double max) {
        this.list1 = l1; this.list2 = l2; this.threshold = threshold;
        this.min = min; this.max = max;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (list1 == null || list1.isEmpty()) return;
        int w = getWidth(), h = getHeight();
        float d = getResources().getDisplayMetrics().density;
        int padL = (int) (38 * d), padR = (int) (12 * d), padT = (int) (12 * d), padB = (int) (26 * d);
        int pw = w - padL - padR, ph = h - padT - padB;

        paint.setTextSize(10 * d);
        for (int i = 0; i <= 4; i++) {
            double v = min + (max - min) * i / 4.0;
            float y = padT + ph - (float) i / 4 * ph;
            paint.setColor(Color.parseColor("#E2E8F0"));
            canvas.drawLine(padL, y, w - padR, y, paint);
            paint.setColor(Ui.MUTED);
            paint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(String.format("%.0f", v), padL - 6 * d, y + 4 * d, paint);
        }

        if (threshold > min && threshold < max) {
            float ty = padT + ph - (float) ((threshold - min) / (max - min)) * ph;
            paint.setColor(Color.parseColor("#FCA5A5"));
            paint.setStrokeWidth(1.5f * d);
            canvas.drawLine(padL, ty, w - padR, ty, paint);
        }

        drawSeries(canvas, list1, Color.parseColor("#2563EB"), padL, padT, pw, ph, d);
        if (list2 != null) drawSeries(canvas, list2, Color.parseColor("#60A5FA"), padL, padT, pw, ph, d);

        paint.setColor(Ui.MUTED);
        paint.setTextAlign(Paint.Align.CENTER);
        int n = list1.size();
        int[] idx = {0, n / 2, n - 1};
        for (int i : idx) {
            float x = n == 1 ? padL + pw / 2f : padL + (float) i / (n - 1) * pw;
            canvas.drawText(list1.get(i).date.substring(5), x, h - 6 * d, paint);
        }
    }

    private void drawSeries(Canvas canvas, List<DbHelper.Record> list, int color,
                            int padL, int padT, int pw, int ph, float d) {
        int n = list.size();
        float[] xs = new float[n], ys = new float[n];
        for (int i = 0; i < n; i++) {
            DbHelper.Record r = list.get(i);
            xs[i] = n == 1 ? padL + pw / 2f : padL + (float) i / (n - 1) * pw;
            double v = Math.max(min, Math.min(max, r.v1));
            ys[i] = padT + ph - (float) ((v - min) / (max - min)) * ph;
        }
        paint.setColor(color);
        paint.setStrokeWidth(2 * d);
        for (int i = 1; i < n; i++) canvas.drawLine(xs[i - 1], ys[i - 1], xs[i], ys[i], paint);
        for (int i = 0; i < n; i++) {
            boolean high = list.get(i).v1 >= threshold;
            paint.setColor(high ? Ui.DANGER : color);
            canvas.drawCircle(xs[i], ys[i], 3.5f * d, paint);
        }
    }
}
