package br.sentinela.ofdia;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;

/** Widget grande (tela inteira, com rolagem): um guia escolhido ao adicionar — Parada, Pernoite, Regras de Engajamento, Recomendações… */
public class WidgetGuia extends AppWidgetProvider {
  static JSONObject guia(Context c, int wid) {
    try {
      String gid = Widgets.sp(c).getString("guia_" + wid, "parada");
      JSONArray g = new JSONObject(Widgets.sp(c).getString("guias", "{}")).optJSONArray("g");
      if (g != null) for (int i = 0; i < g.length(); i++) if (gid.equals(g.getJSONObject(i).optString("id"))) return g.getJSONObject(i);
    } catch (Exception e) {}
    return null;
  }
  static RemoteViews montar(Context c, int wid) {
    RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_guia);
    JSONObject g = guia(c, wid);
    v.setTextViewText(R.id.gu_t, g != null ? g.optString("t") : "Guia do serviço");
    v.setTextViewText(R.id.gu_s, g != null ? g.optString("s") : "Abra o Sentinela uma vez para carregar os guias");
    Intent svc = new Intent(c, GuiaService.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid);
    svc.setData(Uri.parse(svc.toUri(Intent.URI_INTENT_SCHEME)));
    v.setRemoteAdapter(R.id.gu_list, svc);
    v.setEmptyView(R.id.gu_list, R.id.gu_vazio);
    v.setOnClickPendingIntent(R.id.gu_head, Widgets.abrir(c, "guias", 50 + (wid % 1000)));
    return v;
  }
  @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
    for (int id : ids) { m.updateAppWidget(id, montar(c, id)); m.notifyAppWidgetViewDataChanged(id, R.id.gu_list); }
  }
  @Override public void onDeleted(Context c, int[] ids) { for (int id : ids) Widgets.sp(c).edit().remove("guia_" + id).apply(); }
}
