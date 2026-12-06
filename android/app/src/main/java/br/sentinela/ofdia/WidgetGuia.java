package br.sentinela.ofdia;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.app.PendingIntent;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;

/** Widget grande (tela inteira, com rolagem): um guia escolhido ao adicionar — Parada, Pernoite, Regras de Engajamento, Recomendações… */
public class WidgetGuia extends AppWidgetProvider {
  static JSONObject guia(Context c, int wid) {
    try {
      String gid = Widgets.sp(c).getString("guia_" + wid, "parada");
      if (gid.equals("__arm")) {
        long exp = 0; try { exp = Long.parseLong(Widgets.sp(c).getString("armExp", "0")); } catch (Exception e) {}
        JSONObject a = new JSONObject(Widgets.sp(c).getString("arm", "{}"));
        if (System.currentTimeMillis() > exp || !a.has("i")) return new JSONObject().put("t", "Pronto do armamento").put("s", "🔒 Abra o Sentinela com a senha do dia e a do armamento").put("i", new JSONArray());
        return a;
      }
      if (gid.equals("__esc") || gid.equals("__ord") || gid.equals("__tel")) {
        JSONObject x = new JSONObject(Widgets.sp(c).getString("extras", "{}"));
        if (gid.equals("__esc")) return new JSONObject().put("t", "Escala de serviço").put("s", "Hoje, amanhã e depois · da planilha").put("i", x.optJSONArray("esc") != null ? x.optJSONArray("esc") : new JSONArray()).put("semNum", true);
        JSONArray a = x.optJSONArray(gid.equals("__ord") ? "ord" : "tel"); JSONArray it = new JSONArray();
        if (a != null) for (int i = 0; i < a.length(); i++) it.put(a.getJSONObject(i).toString());
        return new JSONObject().put("t", gid.equals("__ord") ? "Ordens em vigor" : "Telefones dos postos").put("s", gid.equals("__ord") ? "Toque em Ciente depois de ler" : "Toque para abrir o discador").put("i", it).put("tipo", gid.substring(2));
      }
      if (gid.equals("__msg")) {
        JSONArray m = new JSONArray(Widgets.sp(c).getString("msgs", "[]")); JSONArray it = new JSONArray();
        for (int i = 0; i < m.length(); i++) it.put(m.getJSONObject(i).optString("t") + "\n" + m.getJSONObject(i).optString("x"));
        return new JSONObject().put("t", "Mensagens padrão").put("s", "Toque numa mensagem para copiar").put("i", it).put("copia", true);
      }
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
    String tp = g != null ? g.optString("tipo", "") : "";
    if (tp.equals("ord")) v.setPendingIntentTemplate(R.id.gu_list, PendingIntent.getBroadcast(c, 3000 + (wid % 1000), new Intent(c, OrdCiente.class), PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
    else if (tp.equals("tel")) v.setPendingIntentTemplate(R.id.gu_list, PendingIntent.getActivity(c, 4000 + (wid % 1000), new Intent(c, Discar.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_HISTORY), PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
    else { Intent cp = new Intent(c, Copiar.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_HISTORY);
      v.setPendingIntentTemplate(R.id.gu_list, PendingIntent.getActivity(c, 2000 + (wid % 1000), cp, PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT)); }
    return v;
  }
  @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
    for (int id : ids) { m.updateAppWidget(id, montar(c, id)); m.notifyAppWidgetViewDataChanged(id, R.id.gu_list); }
  }
  @Override public void onDeleted(Context c, int[] ids) { for (int id : ids) Widgets.sp(c).edit().remove("guia_" + id).apply(); }
}
