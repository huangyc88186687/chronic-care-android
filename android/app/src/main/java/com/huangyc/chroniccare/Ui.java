package com.huangyc.chroniccare;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class Ui {
    public static final int PRIMARY = Color.parseColor("#2563EB");
    public static final int TEXT = Color.parseColor("#1F2933");
    public static final int MUTED = Color.parseColor("#64748B");
    public static final int BORDER = Color.parseColor("#E2E8F0");
    public static final int BG = Color.parseColor("#F4F6F8");
    public static final int DANGER = Color.parseColor("#DC2626");
    public static final int OK = Color.parseColor("#059669");

    public static LinearLayout vert(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }
    public static LinearLayout horiz(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        return l;
    }
    public static TextView tv(Context c, String text, int size, int color) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }
    public static TextView h2(Context c, String text) {
        TextView t = tv(c, text, 18, TEXT);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }
    public static TextView hint(Context c, String text) {
        TextView t = tv(c, text, 13, MUTED);
        t.setPadding(0, 4, 0, 16);
        return t;
    }
    public static Button btn(Context c, String text, boolean primary) {
        Button b = new Button(c);
        b.setText(text);
        b.setTextSize(14);
        b.setTextColor(primary ? Color.WHITE : TEXT);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(primary ? PRIMARY : Color.WHITE);
        gd.setCornerRadius(12);
        gd.setStroke(1, primary ? PRIMARY : BORDER);
        b.setBackground(gd);
        return b;
    }
    public static LinearLayout card(Context c) {
        LinearLayout l = vert(c);
        l.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.WHITE);
        gd.setCornerRadius(20);
        gd.setStroke(1, BORDER);
        l.setBackground(gd);
        l.setPadding(32, 32, 32, 32);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 24);
        l.setLayoutParams(lp);
        return l;
    }
}
