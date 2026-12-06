package br.sentinela.ofdia;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

/** "Central do Of Dia": um widget com todas as consultas; toque abre o app direto naquela parte. */
public class WidgetCentral extends AppWidgetProvider {
  static RemoteViews montar(Context c, int wid) {
    RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_central);
    Intent svc = new Intent(c, CentralService.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid);
    svc.setData(Uri.parse(svc.toUri(Intent.URI_INTENT_SCHEME)));
    v.setRemoteAdapter(R.id.ce_list, svc);
    v.setOnClickPendingIntent(R.id.ce_head, Widgets.abrir(c, "checklist", 70));
    Intent ab = new Intent(c, MainActivity.class).setAction("sentinela.central").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    v.setPendingIntentTemplate(R.id.ce_list, PendingIntent.getActivity(c, 71, ab, PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
    return v;
  }
  @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
    for (int id : ids) { m.updateAppWidget(id, montar(c, id)); m.notifyAppWidgetViewDataChanged(id, R.id.ce_list); }
  }
}
