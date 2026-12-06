package br.sentinela.ofdia;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;

/** Janela por cima da tela inicial para escrever uma alteração ou ordem verbal sem abrir o app.
 *  Fica numa fila no armazenamento privado e entra no Sentinela na próxima vez que ele abrir. */
public class Lancar extends Activity {
  String tipo, cat = "Outros", origem = "ChEM";
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
    tipo = "verb".equals(getIntent().getStringExtra("tipo")) ? "verb" : "alt";
    LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL); col.setPadding(dp(18), dp(18), dp(18), dp(14));
    GradientDrawable bg = new GradientDrawable(); bg.setColor(0xFF141B10); bg.setCornerRadius(dp(22)); bg.setStroke(dp(1), 0x66E6C675); col.setBackground(bg);
    TextView h = txt(tipo.equals("verb") ? "Nova ordem verbal" : "Nova alteração", 20, Color.WHITE); h.setTypeface(null, 1); col.addView(h);
    TextView sub = txt(tipo.equals("verb") ? "Vale para todos os serviços. Entra no Sentinela quando ele abrir." : "Hora registrada agora. Entra no Sentinela quando ele abrir.", 12, 0xFFA9B09A);
    sub.setPadding(0, dp(2), 0, dp(10)); col.addView(sub);
    String[] ops = tipo.equals("verb") ? new String[]{"ChEM", "Cmt Art Ex", "Sup Dia", "Of Dia anterior", "Aj G", "Outro"} : new String[]{"Pessoal", "Material", "Instalações", "Segurança", "Viatura", "Outros"};
    if (tipo.equals("alt")) cat = "Outros";
    LinearLayout chips = new LinearLayout(this); chips.setOrientation(LinearLayout.HORIZONTAL);
    final TextView[] tv = new TextView[ops.length];
    for (int i = 0; i < ops.length; i++) {
      final String o = ops[i]; TextView c = txt(o, 13, Color.WHITE); c.setPadding(dp(12), dp(7), dp(12), dp(7));
      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.rightMargin = dp(6); c.setLayoutParams(lp); tv[i] = c;
      c.setOnClickListener(x -> { if (tipo.equals("verb")) origem = o; else cat = o; pinta(tv, o); });
      chips.addView(c);
    }
    pinta(tv, tipo.equals("verb") ? origem : cat);
    HorizontalScrollView hs = new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false); hs.addView(chips); col.addView(hs);
    final EditText ed = new EditText(this); ed.setMinLines(3); ed.setMaxLines(8); ed.setGravity(Gravity.TOP); ed.setTextColor(Color.WHITE); ed.setHintTextColor(0xFF7D856F);
    ed.setHint(tipo.equals("verb") ? "Ex.: Reforçar o controle no Portão das Armas após as 22h" : "Ex.: lâmpada da guarita do P3 queimada");
    ed.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    GradientDrawable eb = new GradientDrawable(); eb.setColor(0xFF0B0F0A); eb.setCornerRadius(dp(14)); eb.setStroke(dp(1), 0x44FFFFFF); ed.setBackground(eb); ed.setPadding(dp(12), dp(10), dp(12), dp(10));
    LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-1, -2); elp.topMargin = dp(12); ed.setLayoutParams(elp); col.addView(ed);
    LinearLayout bt = new LinearLayout(this); bt.setOrientation(LinearLayout.HORIZONTAL); bt.setGravity(Gravity.END); bt.setPadding(0, dp(12), 0, 0);
    Button cancel = new Button(this); cancel.setText("Cancelar"); cancel.setOnClickListener(x -> finish()); bt.addView(cancel);
    Button ok = new Button(this); ok.setText("Lançar"); ok.setTextColor(0xFF1B1608);
    GradientDrawable ob = new GradientDrawable(); ob.setColor(0xFFE6C675); ob.setCornerRadius(dp(12)); ok.setBackground(ob);
    ok.setOnClickListener(x -> {
      String t = ed.getText().toString().trim(); if (t.isEmpty()) { ed.setError("Escreva o texto"); return; }
      try {
        JSONArray f = new JSONArray(Widgets.sp(this).getString("fila", "[]"));
        JSONObject o = new JSONObject().put("tipo", tipo).put("txt", t).put("ts", System.currentTimeMillis()).put("cat", cat).put("origem", origem);
        f.put(o); Widgets.sp(this).edit().putString("fila", f.toString()).apply();
        Widgets.atualizarTodos(this);
        Toast.makeText(this, tipo.equals("verb") ? "Ordem verbal lançada" : "Alteração lançada", Toast.LENGTH_SHORT).show();
      } catch (Exception e) { Toast.makeText(this, "Não foi possível salvar", Toast.LENGTH_LONG).show(); }
      finish();
    });
    LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(-2, -2); olp.leftMargin = dp(8); ok.setLayoutParams(olp); bt.addView(ok);
    col.addView(bt);
    LinearLayout wrap = new LinearLayout(this); wrap.setGravity(Gravity.CENTER); wrap.setPadding(dp(16), dp(16), dp(16), dp(16));
    wrap.addView(col, new LinearLayout.LayoutParams(-1, -2));
    setContentView(wrap);
    getWindow().setLayout(-1, -2);
    ed.requestFocus();
    getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
  }
  void pinta(TextView[] tv, String sel) {
    for (TextView c : tv) { GradientDrawable g = new GradientDrawable(); g.setCornerRadius(dp(20));
      boolean on = c.getText().toString().equals(sel); g.setColor(on ? 0xFFE6C675 : 0x14FFFFFF); g.setStroke(dp(1), on ? 0xFFE6C675 : 0x33FFFFFF);
      c.setBackground(g); c.setTextColor(on ? 0xFF1B1608 : Color.WHITE); }
  }
  TextView txt(String s, int sp, int cor) { TextView t = new TextView(this); t.setText(s); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); t.setTextColor(cor); return t; }
  int dp(int x) { return (int) (x * getResources().getDisplayMetrics().density + .5f); }
}
