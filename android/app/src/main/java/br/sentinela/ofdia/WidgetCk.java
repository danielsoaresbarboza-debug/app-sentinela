package br.sentinela.ofdia;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;
import org.json.JSONObject;

/** Checklist completo na tela inicial (com rolagem): atrasadas, próximas e feitas; ✓ marca como feita sem abrir o app. */
public class WidgetCk extends AppWidgetProvider {
  static RemoteViews montar(Context c, int wid) {
    RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_ck);
    String t = "Checklist do serviço", sub = "Abra o Sentinela uma vez para carregar";
    try {
      JSONObject j = new JSONObject(Widgets.sp(c).getString("dados", "{}"));
      if (j.has("todos")) {
        int[] n = CkService.contar(j); sub = n[1] + " de " + n[0] + " feitas" + (n[2] > 0 ? " · " + n[2] + " atrasada" + (n[2] > 1 ? "s" : "") : " · em dia");
        String svc = j.optString("svc", ""); if (svc.length() == 10) t = "Checklist · serviço de " + svc.substring(8, 10) + "/" + svc.substring(5, 7);
      }
    } catch (Exception e) {}
    v.setTextViewText(R.id.ck_t, t); v.setTextViewText(R.id.ck_s, sub);
    Intent svc = new Intent(c, CkService.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid);
    svc.setData(Uri.parse(svc.toUri(Intent.URI_INTENT_SCHEME)));
    v.setRemoteAdapter(R.id.ck_list, svc); v.setEmptyView(R.id.ck_list, R.id.ck_vazio);
    v.setOnClickPendingIntent(R.id.ck_head, Widgets.abrir(c, "checklist", 60));
    v.setOnClickPendingIntent(R.id.ck_add, Widgets.lancar(c, "alt", 61));
    Intent mk = new Intent(c, CkMarcar.class).setAction("sentinela.ck.marcar");
    v.setPendingIntentTemplate(R.id.ck_list, PendingIntent.getBroadcast(c, 62, mk, PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
    return v;
  }
  @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
    for (int id : ids) { m.updateAppWidget(id, montar(c, id)); m.notifyAppWidgetViewDataChanged(id, R.id.ck_list); }
    Widgets.agendar(c);
  }
}
