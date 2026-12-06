package br.sentinela.ofdia;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;

/** Ao pôr o widget grande na tela, escolhe qual guia ele mostra. */
public class GuiaConfig extends Activity {
  int wid;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    setResult(RESULT_CANCELED);
    wid = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
    if (wid == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return; }
    LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL); col.setPadding(dp(18), dp(28), dp(18), dp(18));
    col.setBackgroundColor(0xFF0B0F0A);
    TextView h = txt("Qual guia este widget mostra?", 20, 0xFFE6C675); h.setPadding(0, 0, 0, dp(14)); col.addView(h);
    col.addView(op("__arm", "🔒 Pronto do armamento (fuzis e pistolas)"));
    col.addView(op("__msg", "✉ Mensagens padrão (toque para copiar)"));
    col.addView(op("__esc", "📋 Escala de serviço (hoje, amanhã, depois)"));
    col.addView(op("__ord", "📌 Ordens em vigor (com Ciente)"));
    col.addView(op("__tel", "📞 Telefones dos postos (toque para ligar)"));
    String[][] pad = {{"parada","Parada Diária"},{"pernoite","Pernoite"},{"re","Regras de Engajamento"},{"recwa","Recomendações do serviço"}};
    JSONArray g = null;
    try { g = new JSONObject(Widgets.sp(this).getString("guias", "{}")).optJSONArray("g"); } catch (Exception e) {}
    if (g == null || g.length() == 0) {
      col.addView(txt("Abra o Sentinela uma vez (com a senha do dia) para carregar os guias. Por enquanto, escolha um destes:", 14, 0xFFA9B09A));
      for (String[] p : pad) col.addView(op(p[0], p[1]));
    } else for (int i = 0; i < g.length(); i++) { JSONObject o = g.optJSONObject(i); if (o != null) col.addView(op(o.optString("id"), o.optString("t"))); }
    ScrollView sv = new ScrollView(this); sv.addView(col); setContentView(sv);
  }
  TextView op(String id, String t) {
    TextView v = txt(t, 17, Color.WHITE); v.setPadding(dp(16), dp(16), dp(16), dp(16));
    v.setBackgroundColor(0xFF1C2614); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = dp(8); v.setLayoutParams(lp);
    v.setOnClickListener(x -> {
      Widgets.sp(this).edit().putString("guia_" + wid, id).apply();
      AppWidgetManager m = AppWidgetManager.getInstance(this);
      m.updateAppWidget(wid, WidgetGuia.montar(this, wid)); m.notifyAppWidgetViewDataChanged(wid, R.id.gu_list);
      setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid)); finish();
    });
    return v;
  }
  TextView txt(String s, int sp, int cor) { TextView t = new TextView(this); t.setText(s); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); t.setTextColor(cor); t.setGravity(Gravity.START); return t; }
  int dp(int x) { return (int) (x * getResources().getDisplayMetrics().density + .5f); }
}
