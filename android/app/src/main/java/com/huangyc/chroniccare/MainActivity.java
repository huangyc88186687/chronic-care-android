package com.huangyc.chroniccare;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private DbHelper db;
    private String currentType = "bp";
    private LinearLayout[] pages = new LinearLayout[5];
    private TextView[] tabs = new TextView[5];
    private LinearLayout[] forms = new LinearLayout[4];
    private TextView[] typeChips = new TextView[4];
    private GlassBackdrop backdrop;

    private EditText bpSys, bpDia, bpPulse, bpNote;
    private Spinner bpCondition;
    private EditText glValue, glNote;
    private Spinner glPeriod;
    private EditText medName, medDose, medNote;
    private EditText weightValue, weightNote;

    private LinearLayout summaryBox, alertBox, historyBox, trendBox;
    private LinearLayout bpGradeBox, metricBox, periodBox, glPeriodBox;
    private double setSys, setDia, setGl;

    private String[] TYPE_NAMES = {"血压","血糖","用药","体重"};

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = new DbHelper(this);
        loadSettings();

        Ui.applySystemBars(this);

        LinearLayout root = Ui.vert(this);
        backdrop = new GlassBackdrop(this);
        root.setBackground(backdrop);

        LinearLayout header = Ui.vert(this);
        header.setPadding(Ui.dp(this, 20), Ui.dp(this, 18), Ui.dp(this, 20), 0);
        header.addView(Ui.pageTitle(this, "慢病管家"));
        TextView subTitle = Ui.tv(this,
                "血压、血糖、用药、体重——复诊时直接给医生看。", 13, Ui.MUTED);
        subTitle.setPadding(0, Ui.dp(this, 5), 0, 0);
        header.addView(subTitle);
        root.addView(header);

        LinearLayout tabBar = Ui.segmentBar(this);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.setMargins(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 6));
        tabBar.setLayoutParams(barLp);
        String[] tabNames = {"记录", "概览", "历史", "趋势", "设置"};
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            TextView t = Ui.tv(this, tabNames[i], 12.5f, Ui.MUTED);
            t.setGravity(Gravity.CENTER);
            t.setMinHeight(Ui.dp(this, 38));
            t.setPadding(Ui.dp(this, 2), Ui.dp(this, 10), Ui.dp(this, 2), Ui.dp(this, 10));
            t.setClickable(true);
            t.setFocusable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.setMargins(Ui.dp(this, 2), 0, Ui.dp(this, 2), 0);
            t.setLayoutParams(lp);
            Ui.styleTab(this, t, i == 0);
            t.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { switchPage(idx); }
            });
            tabs[i] = t;
            tabBar.addView(t);
        }
        root.addView(tabBar);

        pages[0] = buildRecordPage();
        pages[1] = buildOverviewPage();
        pages[2] = buildHistoryPage();
        pages[3] = buildTrendPage();
        pages[4] = buildSettingsPage();
        for (int i = 0; i < 5; i++) {
            root.addView(pages[i], new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            pages[i].setVisibility(i == 0 ? View.VISIBLE : View.GONE);
        }
        setContentView(root);
        refreshAll();
    }

    private void loadSettings() {
        setSys = db.setting("sys", 140);
        setDia = db.setting("dia", 90);
        setGl = db.setting("gl", 7.0);
    }

    private String nowDate() { return new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(new Date()); }
    private String nowTime() { return new SimpleDateFormat("HH:mm", Locale.CHINA).format(new Date()); }

    private void switchPage(int idx) {
        for (int i = 0; i < 5; i++) {
            pages[i].setVisibility(i == idx ? View.VISIBLE : View.GONE);
            Ui.styleTab(this, tabs[i], i == idx);
        }
        if (idx == 1) renderOverview();
        if (idx == 2) renderHistory();
        if (idx == 3) renderTrend();
        if (idx == 4) loadSettings();
    }

    @Override protected void onResume() {
        super.onResume();
        if (backdrop != null) backdrop.start();
    }

    @Override protected void onPause() {
        super.onPause();
        if (backdrop != null) backdrop.stop();
    }

    private void refreshAll() {
        renderOverview(); renderHistory(); renderTrend();
    }

    private LinearLayout buildRecordPage() {
        ScrollView sv = new ScrollView(this);
        LinearLayout p = Ui.vert(this);
        p.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 24));
        LinearLayout card = Ui.card(this);
        card.addView(Ui.h2(this, "记一笔"));
        card.addView(Ui.hint(this, "选择类型，填好数字，一秒存好。数据只存本机。"));

        LinearLayout typeRow = Ui.segmentBar(this);
        typeRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final String[] types = {"bp", "gl", "med", "weight"};
        for (int i = 0; i < 4; i++) {
            final String ty = types[i];
            TextView b = Ui.tv(this, TYPE_NAMES[i], 13, Ui.MUTED);
            b.setGravity(Gravity.CENTER);
            b.setMinHeight(Ui.dp(this, 38));
            b.setPadding(Ui.dp(this, 4), Ui.dp(this, 10), Ui.dp(this, 4), Ui.dp(this, 10));
            b.setClickable(true);
            b.setFocusable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.setMargins(Ui.dp(this, 2), 0, Ui.dp(this, 2), 0);
            b.setLayoutParams(lp);
            Ui.styleSeg(this, b, i == 0);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    currentType = ty;
                    showForm(ty);
                }
            });
            typeChips[i] = b;
            typeRow.addView(b);
        }
        card.addView(typeRow);

        LinearLayout bpForm = Ui.vert(this);
        LinearLayout row1 = Ui.horiz(this);
        bpSys = numField("收缩压 mmHg", "120", row1);
        bpDia = numField("舒张压 mmHg", "80", row1);
        bpForm.addView(row1);
        LinearLayout row2 = Ui.horiz(this);
        bpPulse = numField("脉搏", "72", row2);
        bpCondition = spinner(new String[]{"静息","运动后","餐后","情绪激动","刚起床"}, row2);
        bpForm.addView(row2);
        bpNote = noteField(bpForm, "备注（选填）");
        card.addView(bpForm);
        forms[0] = bpForm;

        LinearLayout glForm = Ui.vert(this);
        LinearLayout glRow = Ui.horiz(this);
        glValue = numField("血糖 mmol/L", "5.6", glRow);
        glPeriod = spinner(new String[]{"空腹","餐后2小时","餐前","睡前","随机"}, glRow);
        glForm.addView(glRow);
        glNote = noteField(glForm, "备注（选填）");
        card.addView(glForm);
        forms[1] = glForm;

        LinearLayout medForm = Ui.vert(this);
        LinearLayout medRow = Ui.horiz(this);
        medName = textField("药品名称", "如：二甲双胍", medRow);
        medDose = textField("剂量", "如：1片", medRow);
        medForm.addView(medRow);
        medNote = noteField(medForm, "备注（选填）");
        card.addView(medForm);
        forms[2] = medForm;

        LinearLayout wForm = Ui.vert(this);
        LinearLayout wRow = Ui.horiz(this);
        weightValue = numField("体重 kg", "65.5", wRow);
        wForm.addView(wRow);
        weightNote = noteField(wForm, "备注（选填）");
        card.addView(wForm);
        forms[3] = wForm;
        showForm("bp");

        TextView save = Ui.btn(this, "保存记录", true);
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { saveRecord(); }
        });
        card.addView(save);
        p.addView(card);
        sv.addView(p);
        LinearLayout wrapper = Ui.vert(this);
        wrapper.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return wrapper;
    }

    private EditText numField(String label, String hint, LinearLayout parent) {
        LinearLayout box = Ui.vert(this);
        box.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        box.addView(Ui.tv(this, label, 13, Ui.MUTED));
        EditText e = Ui.input(this, hint, 1);
        e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        box.addView(e);
        parent.addView(box);
        return e;
    }
    private EditText textField(String label, String hint, LinearLayout parent) {
        LinearLayout box = Ui.vert(this);
        box.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        box.addView(Ui.tv(this, label, 13, Ui.MUTED));
        EditText e = Ui.input(this, hint, 1);
        box.addView(e);
        parent.addView(box);
        return e;
    }
    private Spinner spinner(String[] items, LinearLayout parent) {
        LinearLayout box = Ui.vert(this);
        box.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        box.addView(Ui.tv(this, "时段/状态", 13, Ui.MUTED));
        Spinner s = new Spinner(this);
        s.setBackground(Glass.panel(this, Ui.dp(this, Ui.RADIUS_BTN)));
        s.setPadding(Ui.dp(this, 8), 0, Ui.dp(this, 8), 0);
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(ad);
        box.addView(s);
        parent.addView(box);
        return s;
    }
    private EditText noteField(LinearLayout parent, String label) {
        parent.addView(Ui.tv(this, label, 13, Ui.MUTED));
        EditText e = Ui.input(this, "选填", 2);
        parent.addView(e);
        return e;
    }

    private void saveRecord() {
        DbHelper.Record r = new DbHelper.Record();
        r.ts = System.currentTimeMillis();
        r.date = nowDate();
        r.time = nowTime();
        r.type = currentType;
        if ("bp".equals(currentType)) {
            String a = bpSys.getText().toString(), b = bpDia.getText().toString();
            if (a.isEmpty() || b.isEmpty()) { Toast.makeText(this,"请填高压和低压",Toast.LENGTH_SHORT).show(); return; }
            r.v1 = Double.parseDouble(a); r.v2 = Double.parseDouble(b);
            r.v3 = bpPulse.getText().toString().isEmpty() ? 0 : Double.parseDouble(bpPulse.getText().toString());
            r.extra = bpCondition.getSelectedItem().toString();
            r.note = bpNote.getText().toString().trim();
        } else if ("gl".equals(currentType)) {
            String a = glValue.getText().toString();
            if (a.isEmpty()) { Toast.makeText(this,"请填血糖值",Toast.LENGTH_SHORT).show(); return; }
            r.v1 = Double.parseDouble(a);
            r.extra = glPeriod.getSelectedItem().toString();
            r.note = glNote.getText().toString().trim();
        } else if ("med".equals(currentType)) {
            String a = medName.getText().toString().trim();
            if (a.isEmpty()) { Toast.makeText(this,"请填药品名称",Toast.LENGTH_SHORT).show(); return; }
            r.extra = a;
            r.note = (medDose.getText().toString().trim() + " " + medNote.getText().toString().trim()).trim();
        } else {
            String a = weightValue.getText().toString();
            if (a.isEmpty()) { Toast.makeText(this,"请填体重",Toast.LENGTH_SHORT).show(); return; }
            r.v1 = Double.parseDouble(a);
            r.note = weightNote.getText().toString().trim();
        }
        try {
            db.insert(r);
        } catch (NumberFormatException e) {
            Toast.makeText(this,"请输入有效数字",Toast.LENGTH_SHORT).show(); return;
        }
        Toast.makeText(this, "已保存", Toast.LENGTH_SHORT).show();
        bpSys.setText(""); bpDia.setText(""); bpPulse.setText(""); bpNote.setText("");
        glValue.setText(""); glNote.setText("");
        medName.setText(""); medDose.setText(""); medNote.setText("");
        weightValue.setText(""); weightNote.setText("");
        refreshAll();
    }

    private LinearLayout buildOverviewPage() {
        ScrollView sv = new ScrollView(this);
        LinearLayout p = Ui.vert(this);
        p.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 24));
        LinearLayout card = Ui.card(this);
        card.addView(Ui.h2(this, "最近一次记录"));
        card.addView(Ui.hint(this, "不用翻记录，先看关键数字。"));
        summaryBox = Ui.horiz(this);
        card.addView(summaryBox);
        alertBox = Ui.vert(this);
        card.addView(alertBox);
        p.addView(card);
        sv.addView(p);
        LinearLayout wrapper = Ui.vert(this);
        wrapper.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return wrapper;
    }

    private void renderOverview() {
        summaryBox.removeAllViews();
        alertBox.removeAllViews();
        DbHelper.Record bp = db.latest("bp"), gl = db.latest("gl"), wt = db.latest("weight");
        summaryBox.addView(summaryCard(bp == null ? "—" : (int) bp.v1 + "/" + (int) bp.v2, "mmHg",
                "血压 · " + (bp == null ? "无" : bp.date.substring(5)),
                bp != null && (bp.v1 >= setSys || bp.v2 >= setDia)));
        summaryBox.addView(summaryCard(gl == null ? "—" : String.format("%.1f", gl.v1), "mmol/L",
                "血糖 · " + (gl == null ? "无" : gl.extra),
                gl != null && (("空腹".equals(gl.extra) && gl.v1 >= setGl) || gl.v1 < 3.9)));
        summaryBox.addView(summaryCard(wt == null ? "—" : String.format("%.1f", wt.v1), "kg",
                "体重 · " + (wt == null ? "无" : wt.date.substring(5)), false));

        long week = System.currentTimeMillis() - 7L * 24 * 3600 * 1000;
        List<String> issues = new ArrayList<>();
        for (DbHelper.Record r : db.all()) {
            if (r.ts < week) continue;
            if ("bp".equals(r.type) && (r.v1 >= setSys || r.v2 >= setDia))
                issues.add(r.date.substring(5) + " 血压 " + (int) r.v1 + "/" + (int) r.v2 + " 偏高");
            if ("gl".equals(r.type) && "空腹".equals(r.extra) && r.v1 >= setGl)
                issues.add(r.date.substring(5) + " 空腹血糖 " + String.format("%.1f", r.v1) + " 偏高");
            if ("gl".equals(r.type) && r.v1 < 3.9)
                issues.add(r.date.substring(5) + " 血糖 " + String.format("%.1f", r.v1) + " 偏低");
        }
        int color = issues.isEmpty() ? Ui.OK : (issues.size() >= 3 ? Ui.DANGER : Color.parseColor("#D97706"));
        StringBuilder sb = new StringBuilder();
        if (issues.isEmpty()) sb.append(db.all().isEmpty() ? "还没有记录，去「记录」记第一笔吧。" : "近 7 天记录都在参考范围内。继续保持。");
        else {
            sb.append("近 7 天有 ").append(issues.size()).append(" 次异常：\n");
            for (int i = 0; i < Math.min(5, issues.size()); i++) sb.append(issues.get(i)).append("\n");
            sb.append("建议带记录去复诊。");
        }
        LinearLayout alert = Ui.horiz(this);
        alert.setBackground(Glass.panel(this, Ui.dp(this, 16),
                tint(0x1F, color), tint(0x0D, color)));
        alert.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));

        android.view.View stripe = new android.view.View(this);
        GradientDrawable sg = new GradientDrawable();
        sg.setColor(color);
        sg.setCornerRadius(Ui.dp(this, 2));
        stripe.setBackground(sg);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                Ui.dp(this, 4), ViewGroup.LayoutParams.MATCH_PARENT);
        slp.setMargins(0, 0, Ui.dp(this, 12), 0);
        alert.addView(stripe, slp);

        TextView t = Ui.tv(this, sb.toString(), 14, color);
        t.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        alert.addView(t);
        alertBox.addView(alert);
    }

    private LinearLayout summaryCard(String num, String unit, String cap, boolean alert) {
        LinearLayout box = Ui.vert(this);
        box.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        box.setBackground(Glass.panel(this, Ui.dp(this, 16)));
        box.setElevation(Ui.dp(this, 2));
        box.setPadding(Ui.dp(this, 12), Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20));
        TextView n = Ui.tv(this, num, 21, alert ? Ui.DANGER : Ui.TEXT);
        n.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        n.setGravity(android.view.Gravity.CENTER);
        box.addView(n);
        TextView u = Ui.tv(this, unit, 11, Ui.MUTED);
        u.setGravity(android.view.Gravity.CENTER);
        box.addView(u);
        TextView c = Ui.tv(this, cap, 11, Ui.MUTED);
        c.setGravity(android.view.Gravity.CENTER);
        box.addView(c);
        return box;
    }

    private LinearLayout buildHistoryPage() {
        ScrollView sv = new ScrollView(this);
        LinearLayout p = Ui.vert(this);
        p.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 24));
        LinearLayout card = Ui.card(this);
        card.addView(Ui.h2(this, "历史记录"));
        card.addView(Ui.hint(this, "按日期倒序，红色标记为超出参考范围。"));
        historyBox = Ui.vert(this);
        card.addView(historyBox);
        p.addView(card);
        sv.addView(p);
        LinearLayout wrapper = Ui.vert(this);
        wrapper.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return wrapper;
    }

    private void renderHistory() {
        historyBox.removeAllViews();
        List<DbHelper.Record> rs = db.all();
        if (rs.isEmpty()) {
            historyBox.addView(Ui.tv(this, "还没有记录", 14, Ui.MUTED));
            return;
        }
        for (final DbHelper.Record r : rs) {
            LinearLayout item = Ui.horiz(this);
            item.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 16));
            TextView date = Ui.tv(this, r.date.substring(5) + " " + r.time, 12, Ui.MUTED);
            date.setWidth(Ui.dp(this, 140));
            item.addView(date);
            String tag = recordTag(r);
            boolean high = ("bp".equals(r.type) && (r.v1 >= setSys || r.v2 >= setDia)) ||
                    ("gl".equals(r.type) && (("空腹".equals(r.extra) && r.v1 >= setGl) || r.v1 < 3.9));
            TextView tt = Ui.tv(this, tag, 13, high ? Ui.DANGER : Ui.TEXT);
            tt.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            item.addView(tt);
            TextView del = Ui.btn(this, "×", false);
            del.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    new AlertDialog.Builder(MainActivity.this).setTitle("删除记录")
                            .setMessage("删除这条记录？")
                            .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                                @Override public void onClick(DialogInterface d, int w) {
                                    db.delete(r.id); refreshAll(); Toast.makeText(MainActivity.this,"已删除",Toast.LENGTH_SHORT).show();
                                }
                            }).setNegativeButton("取消", null).show();
                }
            });
            item.addView(del);
            historyBox.addView(item);
            View sep = new View(this);
            sep.setBackgroundColor(Ui.BORDER);
            sep.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 1));
            historyBox.addView(sep);
        }
    }

    private String recordTag(DbHelper.Record r) {
        if ("bp".equals(r.type)) return "血压 " + (int) r.v1 + "/" + (int) r.v2 + (r.v3 > 0 ? " 脉搏" + (int) r.v3 : "");
        if ("gl".equals(r.type)) return "血糖 " + String.format("%.1f", r.v1) + " (" + r.extra + ")";
        if ("med".equals(r.type)) return "💊 " + r.extra + " " + (r.note == null ? "" : r.note);
        return "体重 " + String.format("%.1f", r.v1) + " kg";
    }

    private LinearLayout buildTrendPage() {
        ScrollView sv = new ScrollView(this);
        LinearLayout p = Ui.vert(this);
        p.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 24));
        LinearLayout card = Ui.card(this);
        card.addView(Ui.h2(this, "趋势分析"));
        card.addView(Ui.hint(this, "最近 30 条记录，看数字往哪个方向走。"));
        trendBox = Ui.vert(this);
        card.addView(trendBox);
        p.addView(card);

        LinearLayout gradeCard = Ui.card(this);
        gradeCard.addView(Ui.h2(this, "血压分级分布"));
        gradeCard.addView(Ui.hint(this, "按指南分级：≥140/90 为 1 级，≥160/100 为 2 级，≥180/110 为 3 级。只反映记录时的水平，不构成诊断。"));
        bpGradeBox = Ui.vert(this);
        gradeCard.addView(bpGradeBox);
        p.addView(gradeCard);

        LinearLayout metricCard = Ui.card(this);
        metricCard.addView(Ui.h2(this, "关键指标"));
        metricBox = Ui.vert(this);
        metricCard.addView(metricBox);
        p.addView(metricCard);

        LinearLayout periodCard = Ui.card(this);
        periodCard.addView(Ui.h2(this, "时段对比"));
        periodCard.addView(Ui.hint(this, "按记录时刻分组。清晨血压偏高是需要告知医生的信息。"));
        periodBox = Ui.vert(this);
        periodCard.addView(periodBox);
        p.addView(periodCard);

        LinearLayout glCard = Ui.card(this);
        glCard.addView(Ui.h2(this, "血糖分时段"));
        glCard.addView(Ui.hint(this, "空腹和餐后分开看平均值，混在一起算没有意义。"));
        glPeriodBox = Ui.vert(this);
        glCard.addView(glPeriodBox);
        p.addView(glCard);

        sv.addView(p);
        LinearLayout wrapper = Ui.vert(this);
        wrapper.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return wrapper;
    }

    private void renderTrend() {
        trendBox.removeAllViews();
        bpGradeBox.removeAllViews();
        metricBox.removeAllViews();
        periodBox.removeAllViews();
        glPeriodBox.removeAllViews();

        List<DbHelper.Record> bpAll = db.byType("bp", 100000);
        List<DbHelper.Record> glAll = db.byType("gl", 100000);

        renderBpGrade(bpAll);
        renderMetrics(bpAll);
        renderPeriods(bpAll);
        renderGlPeriods(glAll);

        // 折线只取最近 30 条，点位太密反而看不出走向
        List<DbHelper.Record> bp = last30(bpAll);
        List<DbHelper.Record> gl = last30(glAll);
        if (bp.isEmpty() && gl.isEmpty()) {
            trendBox.addView(Ui.tv(this, "还没有血压或血糖数据", 14, Ui.MUTED));
            return;
        }
        if (!bp.isEmpty()) {
            trendBox.addView(Ui.tv(this, "血压趋势（最近 " + bp.size() + " 次）", 15, Ui.TEXT));
            TrendView v1 = new TrendView(this);
            v1.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 220));
            List<DbHelper.Record> dia = new ArrayList<>();
            for (DbHelper.Record r : bp) { DbHelper.Record c = new DbHelper.Record(); c.date = r.date; c.v1 = r.v2; dia.add(c); }
            v1.setData(bp, dia, setSys, 50, 200);
            trendBox.addView(v1);
            TextView lg = Ui.tv(this, "● 高压   ● 低压   ··· 参考上限", 11, Ui.MUTED);
            lg.setPadding(0, 0, 0, Ui.dp(this, 24));
            trendBox.addView(lg);
        }
        if (!gl.isEmpty()) {
            trendBox.addView(Ui.tv(this, "血糖趋势（最近 " + gl.size() + " 次）", 15, Ui.TEXT));
            TrendView v2 = new TrendView(this);
            v2.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 220));
            v2.setData(gl, null, setGl, 2, 16);
            trendBox.addView(v2);
        }
    }

    private LinearLayout buildSettingsPage() {
        ScrollView sv = new ScrollView(this);
        LinearLayout p = Ui.vert(this);
        p.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 24));

        LinearLayout card = Ui.card(this);
        card.addView(Ui.h2(this, "参考范围"));
        card.addView(Ui.hint(this, "仅用于标记异常，不代表医学诊断标准。按医生建议调整。"));
        final EditText sys = cfgField(card, "收缩压上限", String.valueOf((int) setSys));
        final EditText diaF = cfgField(card, "舒张压上限", String.valueOf((int) setDia));
        final EditText glF = cfgField(card, "空腹血糖上限", String.format("%.1f", setGl));
        TextView save = Ui.btn(this, "保存设置", false);
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    db.setSetting("sys", Double.parseDouble(sys.getText().toString()));
                    db.setSetting("dia", Double.parseDouble(diaF.getText().toString()));
                    db.setSetting("gl", Double.parseDouble(glF.getText().toString()));
                    loadSettings(); refreshAll();
                    Toast.makeText(MainActivity.this,"设置已保存",Toast.LENGTH_SHORT).show();
                } catch (Exception e) { Toast.makeText(MainActivity.this,"请输入有效数字",Toast.LENGTH_SHORT).show(); }
            }
        });
        card.addView(save);
        p.addView(card);

        LinearLayout card2 = Ui.card(this);
        card2.addView(Ui.h2(this, "数据管理"));
        LinearLayout row = Ui.horiz(this);
        TextView exp = Ui.btn(this, "导出给医生", true);
        exp.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        exp.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { exportCsv(); }
        });
        TextView clr = Ui.btn(this, "清空数据", false);
        clr.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        clr.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                new AlertDialog.Builder(MainActivity.this).setTitle("清空数据")
                        .setMessage("确定删除全部记录？不可恢复。")
                        .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int w) {
                                db.clear(); refreshAll(); Toast.makeText(MainActivity.this,"已清空",Toast.LENGTH_SHORT).show();
                            }
                        }).setNegativeButton("取消", null).show();
            }
        });
        row.addView(exp); row.addView(clr);
        card2.addView(row);
        TextView note = Ui.tv(this,
                "数据保存在本机，不上传任何服务器。\n更换手机或卸载前请先导出。\n本工具仅用于日常记录，不提供医疗诊断建议。", 12, Ui.MUTED);
        note.setPadding(0, Ui.dp(this, 20), 0, 0);
        card2.addView(note);
        p.addView(card2);

        sv.addView(p);
        LinearLayout wrapper = Ui.vert(this);
        wrapper.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return wrapper;
    }

    private EditText cfgField(LinearLayout parent, String label, String value) {
        parent.addView(Ui.tv(this, label, 13, Ui.MUTED));
        EditText e = new EditText(this);
        e.setText(value);
        e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        parent.addView(e);
        return e;
    }

    private void exportCsv() {
        StringBuilder sb = new StringBuilder("日期,时间,类型,数值,备注\n");
        List<DbHelper.Record> rs = db.all();
        for (int i = rs.size() - 1; i >= 0; i--) {
            DbHelper.Record r = rs.get(i);
            String v = ("bp".equals(r.type)) ? (int) r.v1 + "/" + (int) r.v2 :
                    ("gl".equals(r.type)) ? String.format("%.1f", r.v1) + " " + r.extra :
                    ("med".equals(r.type)) ? r.extra : String.format("%.1f", r.v1) + "kg";
            String note = (r.note == null ? "" : r.note).replace(",", "，").replace("\n", " ");
            sb.append(r.date).append(",").append(r.time).append(",")
                    .append(typeName(r.type)).append(",").append(v).append(",").append(note).append("\n");
        }
        try {
            File dir = getExternalFilesDir(null);
            if (dir == null) dir = getFilesDir();
            File f = new File(dir, "慢病管家记录_" + nowDate() + ".csv");
            FileWriter fw = new FileWriter(f, false);
            fw.write("\ufeff" + sb.toString());
            fw.close();
            Toast.makeText(this, "已导出：" + f.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "导出失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /** 按类型只显示对应表单，避免四套字段同时堆在屏幕上 */
    private void showForm(String ty) {
        int target = "bp".equals(ty) ? 0 : "gl".equals(ty) ? 1 : "med".equals(ty) ? 2 : 3;
        for (int i = 0; i < 4; i++) {
            if (forms[i] != null) forms[i].setVisibility(i == target ? View.VISIBLE : View.GONE);
            if (typeChips[i] != null) Ui.styleSeg(this, typeChips[i], i == target);
        }
    }

    /** 把颜色按 alpha 铺在白底上，作为玻璃染色 */
    private static int tint(int alpha, int color) {
        int r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;
        int bg = 0xFF;
        float f = alpha / 255f;
        int rr = Math.round(r * f + bg * (1 - f));
        int gg = Math.round(g * f + bg * (1 - f));
        int bb = Math.round(b * f + bg * (1 - f));
        return 0xFF000000 | (rr << 16) | (gg << 8) | bb;
    }

    private String typeName(String t) {
        if ("bp".equals(t)) return "血压";
        if ("gl".equals(t)) return "血糖";
        if ("med".equals(t)) return "用药";
        return "体重";
    }

    // ---- 分析图表 ----

    private static final String[] GRADE_NAMES = {"正常", "正常高值", "1 级", "2 级", "3 级"};
    private static final int[] GRADE_COLORS = {
            Color.parseColor("#2F9E6B"), Color.parseColor("#E0A83A"),
            Color.parseColor("#E2833F"), Color.parseColor("#D2453F"),
            Color.parseColor("#9E2C28")
    };

    /** 指南分级：收缩压与舒张压取更高的那一级 */
    private static int bpGrade(double sys, double dia) {
        if (sys >= 180 || dia >= 110) return 4;
        if (sys >= 160 || dia >= 100) return 3;
        if (sys >= 140 || dia >= 90) return 2;
        if (sys >= 120 || dia >= 80) return 1;
        return 0;
    }

    private static List<DbHelper.Record> last30(List<DbHelper.Record> all) {
        if (all.size() <= 30) return all;
        return all.subList(all.size() - 30, all.size());
    }

    private void renderBpGrade(List<DbHelper.Record> bpAll) {
        if (bpAll.isEmpty()) {
            bpGradeBox.addView(Ui.tv(this, "还没有血压记录", 13, Ui.MUTED));
            return;
        }
        int total = bpAll.size();
        int[] counts = new int[5];
        for (DbHelper.Record r : bpAll) counts[bpGrade(r.v1, r.v2)]++;

        LinearLayout row = Ui.horiz(this);
        row.setGravity(Gravity.CENTER_VERTICAL);

        DonutChartView donut = new DonutChartView(this);
        row.addView(donut, new LinearLayout.LayoutParams(
                Ui.dp(this, 134), Ui.dp(this, 134)));
        donut.setData(counts, GRADE_COLORS, String.valueOf(total), "次记录");

        LinearLayout legend = Ui.vert(this);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        llp.setMargins(Ui.dp(this, Ui.GAP_L), 0, 0, 0);
        row.addView(legend, llp);

        for (int i = 0; i < 5; i++) {
            LinearLayout lr = Ui.horiz(this);
            lr.setGravity(Gravity.CENTER_VERTICAL);
            lr.setPadding(0, Ui.dp(this, 3), 0, Ui.dp(this, 3));

            android.view.View dot = new android.view.View(this);
            GradientDrawable dg = new GradientDrawable();
            dg.setShape(GradientDrawable.OVAL);
            dg.setColor(GRADE_COLORS[i]);
            dot.setBackground(dg);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                    Ui.dp(this, 8), Ui.dp(this, 8));
            dlp.setMargins(0, 0, Ui.dp(this, 8), 0);
            lr.addView(dot, dlp);

            TextView nm = Ui.tv(this, GRADE_NAMES[i], 12, Ui.TEXT_SUB);
            nm.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            lr.addView(nm);

            int pct = Math.round(counts[i] * 100f / total);
            lr.addView(Ui.tv(this, counts[i] + "次 · " + pct + "%", 11, Ui.MUTED));
            legend.addView(lr);
        }
        bpGradeBox.addView(row);
    }

    private void renderMetrics(List<DbHelper.Record> bpAll) {
        if (bpAll.isEmpty()) {
            metricBox.addView(Ui.tv(this, "还没有血压记录", 13, Ui.MUTED));
            return;
        }
        int n = bpAll.size();
        double sumSys = 0, sumDia = 0, maxSys = 0;
        int ok = 0;
        for (DbHelper.Record r : bpAll) {
            sumSys += r.v1;
            sumDia += r.v2;
            if (r.v1 > maxSys) maxSys = r.v1;
            if (r.v1 < setSys && r.v2 < setDia) ok++;
        }

        LinearLayout top = Ui.horiz(this);
        top.addView(metricCell("平均血压",
                String.format(Locale.US, "%.0f/%.0f", sumSys / n, sumDia / n)));
        top.addView(metricCell("达标率（<" + (int) setSys + "/" + (int) setDia + "）",
                Math.round(ok * 100f / n) + "%"));
        metricBox.addView(top);

        LinearLayout bottom = Ui.horiz(this);
        bottom.addView(metricCell("最高收缩压", String.format(Locale.US, "%.0f", maxSys)));
        bottom.addView(metricCell("累计记录", n + " 次"));
        metricBox.addView(bottom);
    }

    private LinearLayout metricCell(String label, String value) {
        LinearLayout c = Ui.vert(this);
        c.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        c.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 6));
        c.addView(Ui.tv(this, label, 11, Ui.MUTED));
        TextView v = Ui.tv(this, value, 19, Ui.TEXT);
        v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        v.setPadding(0, Ui.dp(this, 2), 0, 0);
        c.addView(v);
        return c;
    }

    private static final String[] PERIOD_NAMES = {"清晨 5–9", "日间 9–18", "夜间 18–5"};

    private static int periodIndex(String time) {
        if (time == null || time.length() < 2) return 1;
        int h;
        try {
            h = Integer.parseInt(time.substring(0, 2));
        } catch (NumberFormatException e) {
            return 1;
        }
        if (h >= 5 && h < 9) return 0;
        if (h >= 9 && h < 18) return 1;
        return 2;
    }

    private void renderPeriods(List<DbHelper.Record> bpAll) {
        if (bpAll.isEmpty()) {
            periodBox.addView(Ui.tv(this, "还没有血压记录", 13, Ui.MUTED));
            return;
        }
        int[] cnt = new int[3];
        double[] sumSys = new double[3], sumDia = new double[3];
        for (DbHelper.Record r : bpAll) {
            int i = periodIndex(r.time);
            cnt[i]++;
            sumSys[i] += r.v1;
            sumDia[i] += r.v2;
        }

        for (int i = 0; i < 3; i++) {
            if (cnt[i] == 0) continue;
            double avgSys = sumSys[i] / cnt[i];
            double avgDia = sumDia[i] / cnt[i];

            LinearLayout row = Ui.horiz(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, Ui.dp(this, 7), 0, Ui.dp(this, 7));

            TextView name = Ui.tv(this, PERIOD_NAMES[i], 12, Ui.TEXT_SUB);
            name.setWidth(Ui.dp(this, 78));
            row.addView(name);

            int pct = (int) Math.round((avgSys - 90) / 90.0 * 100);
            pct = Math.max(4, Math.min(100, pct));
            LinearLayout bar = Ui.progressBar(this, pct, avgSys >= setSys ? Ui.DANGER : Ui.OK);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    0, Ui.dp(this, 6), 1);
            blp.setMargins(Ui.dp(this, 4), 0, Ui.dp(this, 10), 0);
            row.addView(bar, blp);

            row.addView(Ui.tv(this, String.format(Locale.US, "%.0f/%.0f · %d次",
                    avgSys, avgDia, cnt[i]), 11, Ui.MUTED));
            periodBox.addView(row);
        }
    }

    private void renderGlPeriods(List<DbHelper.Record> glAll) {
        if (glAll.isEmpty()) {
            glPeriodBox.addView(Ui.tv(this, "还没有血糖记录", 13, Ui.MUTED));
            return;
        }
        String[] order = {"空腹", "餐后2小时", "餐前", "睡前", "随机"};
        for (String period : order) {
            double sum = 0, max = 0;
            int cnt = 0;
            for (DbHelper.Record r : glAll) {
                if (!period.equals(r.extra)) continue;
                sum += r.v1;
                cnt++;
                if (r.v1 > max) max = r.v1;
            }
            if (cnt == 0) continue;
            double avg = sum / cnt;

            LinearLayout row = Ui.horiz(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, Ui.dp(this, 7), 0, Ui.dp(this, 7));

            TextView name = Ui.tv(this, period, 12, Ui.TEXT_SUB);
            name.setWidth(Ui.dp(this, 78));
            row.addView(name);

            int pct = (int) Math.round((avg - 3) / 10.0 * 100);
            pct = Math.max(4, Math.min(100, pct));
            boolean high = "空腹".equals(period) && avg >= setGl;
            LinearLayout bar = Ui.progressBar(this, pct, high ? Ui.DANGER : Ui.PRIMARY);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    0, Ui.dp(this, 6), 1);
            blp.setMargins(Ui.dp(this, 4), 0, Ui.dp(this, 10), 0);
            row.addView(bar, blp);

            row.addView(Ui.tv(this, String.format(Locale.US, "%.1f · 最高 %.1f · %d次",
                    avg, max, cnt), 11, Ui.MUTED));
            glPeriodBox.addView(row);
        }
    }
}
