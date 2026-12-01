package com.mano.finalneed;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0A1020"), CARD = Color.parseColor("#141C33"), ACC = Color.parseColor("#38BDF8"),
            TXT = Color.parseColor("#EEF4FF"), SUB = Color.parseColor("#93A1C0"), GRN = Color.parseColor("#4ADE80"), RED = Color.parseColor("#F87171"), YEL = Color.parseColor("#FACC15");
    SharedPreferences sp; LinearLayout body; JSONArray arr = new JSONArray();

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String fmt(double d) { return d == Math.rint(d) ? String.valueOf((long) d) : String.format(java.util.Locale.US, "%.1f", d); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { arr = new JSONArray(sp.getString("c", "[]")); } catch (Exception e) { arr = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🎯 محتاج كام في الفاينل؟", 28, ACC, true));
        c.addView(tv("اعرف الدرجة اللي لازم تجيبها في الامتحان النهائي عشان توصل للتقدير اللي عايزه", 14, SUB, false));
        TextView add = tv("＋ مادة جديدة", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(ACC, 16)); add.setOnClickListener(v -> edit(-1)); c.addView(add, lp(14));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(6));
        setContentView(sv); render();
    }

    void save() { sp.edit().putString("c", arr.toString()).apply(); render(); }

    void render() {
        body.removeAllViews();
        if (arr.length() == 0) { body.addView(tv("أضف مادة: اكتب درجاتك لحد دلوقتي، ووزن الفاينل، والمجموع اللي عايز توصله. هيطلعلك المطلوب في الفاينل.", 14, SUB, false), lp(10)); return; }
        for (int i = 0; i < arr.length(); i++) {
            final int idx = i; JSONObject o = arr.optJSONObject(i); if (o == null) continue;
            double earned = o.optDouble("e"), w = o.optDouble("w"), t = o.optDouble("t"), fmax = o.optDouble("m", 100);
            double need = (t - earned) / w * fmax; // out of fmax
            double pct = (t - earned) / w * 100;
            String msg; int col;
            if (pct <= 0) { msg = "وصلت للهدف بالفعل، أي درجة تكفي ✅"; col = GRN; }
            else if (pct > 100) { msg = "مستحيل توصل للهدف حتى لو جبت الدرجة النهائية كاملة"; col = RED; }
            else { msg = "محتاج " + fmt(need) + " من " + fmt(fmax) + " (" + fmt(pct) + "%)"; col = pct > 85 ? YEL : GRN; }
            double maxTotal = earned + w, minTotal = earned;
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setBackground(bg(CARD, 14));
            c.addView(tv(o.optString("n"), 18, TXT, true));
            c.addView(tv("درجاتك الحالية " + fmt(earned) + " | وزن الفاينل " + fmt(w) + " | الهدف " + fmt(t), 12, SUB, false), lp(2));
            c.addView(tv(msg, 17, col, true), lp(8));
            c.addView(tv("نطاق مجموعك النهائي: من " + fmt(minTotal) + " إلى " + fmt(maxTotal), 12, SUB, false), lp(4));
            LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
            TextView ed = tv("تعديل", 13, ACC, true); ed.setPadding(0, dp(8), dp(18), 0); ed.setOnClickListener(v -> edit(idx));
            TextView del = tv("حذف", 13, RED, true); del.setPadding(0, dp(8), 0, 0); del.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage("حذف المادة؟").setPositiveButton("حذف", (x, y) -> { arr.remove(idx); save(); }).setNegativeButton("إلغاء", null).show());
            r.addView(ed); r.addView(del); c.addView(r);
            body.addView(c, lp(10));
        }
        body.addView(tv("الحساب: (الهدف − درجاتك الحالية) ÷ وزن الفاينل. اكتب درجاتك الحالية كنقاط من إجمالي (١٠٠ − وزن الفاينل). تقدير تقريبي، وقواعد الجامعة (حد أدنى في الفاينل مثلاً) قد تختلف.", 11, SUB, false), lp(14));
    }

    EditText field(LinearLayout f, String hint, String val, boolean num) {
        EditText e = new EditText(this); e.setHint(hint); e.setText(val); if (num) e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); f.addView(e); return e;
    }

    void edit(final int idx) {
        JSONObject o = idx >= 0 ? arr.optJSONObject(idx) : null;
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText n = field(f, "اسم المادة", o == null ? "" : o.optString("n"), false);
        final EditText e = field(f, "درجاتك الحالية (أعمال السنة)", o == null ? "" : fmt(o.optDouble("e")), true);
        final EditText w = field(f, "وزن الفاينل من المجموع (مثلاً 60)", o == null ? "" : fmt(o.optDouble("w")), true);
        final EditText t = field(f, "المجموع اللي عايز توصله (مثلاً 85)", o == null ? "" : fmt(o.optDouble("t")), true);
        final EditText m = field(f, "درجة الفاينل الكاملة (الافتراضي 100)", o == null ? "" : fmt(o.optDouble("m", 100)), true);
        new AlertDialog.Builder(this).setTitle("مادة").setView(f).setPositiveButton("حفظ", (x, y) -> {
            try {
                double ev = Double.parseDouble(e.getText().toString()), wv = Double.parseDouble(w.getText().toString()), tv = Double.parseDouble(t.getText().toString());
                String ms = m.getText().toString().trim(); double mv = ms.isEmpty() ? 100 : Double.parseDouble(ms);
                if (wv <= 0 || mv <= 0) { Toast.makeText(this, "الوزن والدرجة الكاملة لازم يكونوا أكبر من صفر", Toast.LENGTH_LONG).show(); return; }
                String nm = n.getText().toString().trim(); if (nm.isEmpty()) nm = "مادة";
                JSONObject j = new JSONObject(); j.put("n", nm); j.put("e", ev); j.put("w", wv); j.put("t", tv); j.put("m", mv);
                if (idx >= 0) arr.put(idx, j); else arr.put(j);
                save();
            } catch (Exception ex) { Toast.makeText(this, "تأكد من الأرقام", Toast.LENGTH_SHORT).show(); }
        }).setNegativeButton("إلغاء", null).show();
    }
}
