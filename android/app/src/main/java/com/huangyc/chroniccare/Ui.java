package com.huangyc.chroniccare;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * 统一设计系统：尺寸全部走 dp，材质走 Glass（液态玻璃）。
 * 慢病场景以蓝青为主色，配大字号适老。
 */
public class Ui {
    public static final int PRIMARY = Color.parseColor("#2A6BE0");
    public static final int PRIMARY_DARK = Color.parseColor("#1B54B8");
    public static final int PRIMARY_SOFT = Color.parseColor("#E7F1FE");
    public static final int TEXT = Color.parseColor("#14202E");
    public static final int TEXT_SUB = Color.parseColor("#37475B");
    public static final int MUTED = Color.parseColor("#66788C");
    public static final int BORDER = Color.parseColor("#DCE6F0");
    public static final int BG = Color.parseColor("#F7FBFF");
    public static final int DANGER = Color.parseColor("#D2453F");
    public static final int OK = Color.parseColor("#17845B");

    public static final int GAP_XS = 4;
    public static final int GAP_S = 8;
    public static final int GAP_M = 12;
    public static final int GAP_L = 16;
    public static final int GAP_XL = 20;
    public static final int RADIUS_CARD = 20;
    public static final int RADIUS_BTN = 14;

    public static float density(Context c) {
        return c.getResources().getDisplayMetrics().density;
    }

    public static int dp(Context c, float value) {
        return Math.round(value * density(c));
    }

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

    public static TextView tv(Context c, String text, float sp, int color) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setLineSpacing(dp(c, 3), 1f);
        return t;
    }

    public static TextView pageTitle(Context c, String text) {
        TextView t = tv(c, text, 24, TEXT);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    public static TextView h2(Context c, String text) {
        TextView t = tv(c, text, 17, TEXT);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    public static TextView hint(Context c, String text) {
        TextView t = tv(c, text, 13, MUTED);
        t.setPadding(0, dp(c, 6), 0, dp(c, 14));
        return t;
    }

    public static TextView label(Context c, String text) {
        TextView t = tv(c, text, 13, MUTED);
        t.setPadding(0, dp(c, 14), 0, dp(c, 8));
        return t;
    }

    // ---- 玻璃卡片 ----
    public static LinearLayout card(Context c) {
        LinearLayout l = vert(c);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(c, GAP_L);
        l.setLayoutParams(lp);
        l.setBackground(Glass.card(c));
        l.setElevation(dp(c, 3));
        l.setPadding(dp(c, GAP_XL), dp(c, GAP_L), dp(c, GAP_XL), dp(c, GAP_XL));
        return l;
    }

    // ---- 按钮 ----
    public static TextView btn(Context c, String text, boolean primary) {
        TextView b = new TextView(c);
        b.setText(text);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        b.setTextColor(primary ? Color.WHITE : TEXT);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(c, 46));
        b.setPadding(dp(c, GAP_L), dp(c, GAP_M), dp(c, GAP_L), dp(c, GAP_M));
        b.setClickable(true);
        b.setFocusable(true);
        styleButton(c, b, primary);
        return b;
    }

    public static TextView btnQuiet(Context c, String text) {
        TextView b = btn(c, text, false);
        b.setTextColor(PRIMARY);
        b.setBackground(Glass.pressable(Glass.accent(c, dp(c, RADIUS_BTN))));
        return b;
    }

    public static void styleButton(Context c, TextView b, boolean primary) {
        b.setBackground(Glass.pressable(
                primary ? Glass.primaryButton(c) : Glass.softButton(c)));
    }

    /** 类型选择块：选中填品牌色玻璃，未选中白玻璃 */
    public static void styleSeg(Context c, TextView b, boolean selected) {
        if (selected) {
            b.setTextColor(Color.WHITE);
            b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            b.setBackground(Glass.pressable(Glass.primaryButton(c)));
        } else {
            b.setTextColor(MUTED);
            b.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            GradientDrawable clear = new GradientDrawable();
            clear.setColor(Color.TRANSPARENT);
            clear.setCornerRadius(dp(c, RADIUS_BTN));
            b.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(0x1A2A6BE0), clear, null));
        }
    }

    // ---- 输入框 ----
    public static android.widget.EditText input(Context c, String hint, int minLines) {
        android.widget.EditText e = new android.widget.EditText(c);
        e.setHint(hint);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        e.setTextColor(TEXT);
        e.setHintTextColor(Color.parseColor("#A3B2C2"));
        e.setBackground(Glass.panel(c, dp(c, RADIUS_BTN)));
        e.setPadding(dp(c, GAP_L), dp(c, GAP_M), dp(c, GAP_L), dp(c, GAP_M));
        e.setMinHeight(dp(c, 48));
        if (minLines > 1) {
            e.setMinLines(minLines);
            e.setGravity(Gravity.TOP | Gravity.START);
        }
        return e;
    }

    // ---- 分段控件 ----
    public static LinearLayout segmentBar(Context c) {
        LinearLayout l = horiz(c);
        l.setBackground(Glass.panel(c, dp(c, 16), 0x8CFFFFFF, 0x5CFFFFFF));
        l.setPadding(dp(c, GAP_XS), dp(c, GAP_XS), dp(c, GAP_XS), dp(c, GAP_XS));
        return l;
    }

    public static void styleTab(Context c, TextView b, boolean selected) {
        styleSeg(c, b, selected);
    }

    // ---- 进度条 ----
    public static LinearLayout progressBar(Context c, int percent, int color) {
        LinearLayout bar = horiz(c);
        GradientDrawable track = new GradientDrawable();
        track.setColor(0x1F2A6BE0);
        track.setCornerRadius(dp(c, 3));
        bar.setBackground(track);
        int p = Math.max(0, Math.min(100, percent));
        android.view.View fill = new android.view.View(c);
        GradientDrawable fg = new GradientDrawable();
        fg.setColor(color);
        fg.setCornerRadius(dp(c, 3));
        fill.setBackground(fg);
        bar.addView(fill, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(p, 0.5f)));
        android.view.View rest = new android.view.View(c);
        bar.addView(rest, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(100 - p, 0.5f)));
        return bar;
    }

    public static android.view.View divider(Context c) {
        android.view.View v = new android.view.View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 1))));
        v.setBackgroundColor(0x1F2A6BE0);
        return v;
    }

    public static void applySystemBars(android.app.Activity a) {
        android.view.Window w = a.getWindow();
        w.setStatusBarColor(Color.parseColor("#EAF2FE"));
        w.setNavigationBarColor(Color.parseColor("#F7FBFF"));
        android.view.View dv = w.getDecorView();
        dv.setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }
}
