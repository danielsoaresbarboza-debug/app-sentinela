package br.sentinela.ofdia;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Calendar;

/** Widget "Instrução do dia": um procedimento ou recomendação, trocado 6 vezes por dia (2 de manhã, 2 à tarde, 2 à noite). */
public class WidgetDica extends AppWidgetProvider {
  static final int[] HORAS = {6, 9, 13, 16, 19, 22};
  static int fatia(Calendar c) { int h = c.get(Calendar.HOUR_OF_DAY), f = HORAS.length - 1; for (int i = 0; i < HORAS.length; i++) if (h >= HORAS[i]) f = i; return h < HORAS[0] ? -1 : f; }
  @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
    RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_dica);
    v.setOnClickPendingIntent(R.id.dc_root, Widgets.abrir(c, "guias", 41));
    try {
      JSONArray tips = new JSONObject(Widgets.sp(c).getString("guias", "{}")).optJSONArray("tips");
      if (tips == null || tips.length() == 0) throw new Exception();
      Calendar k = Calendar.getInstance(); int f = fatia(k);
      if (f < 0) { k.add(Calendar.DAY_OF_MONTH, -1); f = HORAS.length - 1; }
      long seed = (k.get(Calendar.YEAR) * 400L + k.get(Calendar.DAY_OF_YEAR)) * 7 + f;
      int i = (int) ((seed * 2654435761L) % tips.length()); if (i < 0) i += tips.length();
      JSONObject t = tips.getJSONObject(i);
      String[] p = {"MANHÃ", "MANHÃ", "TARDE", "TARDE", "NOITE", "NOITE"};
      v.setTextViewText(R.id.dc_k, "INSTRUÇÃO DO DIA · " + p[f]);
      v.setTextViewText(R.id.dc_t, t.optString("t"));
      v.setTextViewText(R.id.dc_x, t.optString("x"));
    } catch (Exception e) {
      v.setTextViewText(R.id.dc_k, "INSTRUÇÃO DO DIA");
      v.setTextViewText(R.id.dc_t, "Sentinela");
      v.setTextViewText(R.id.dc_x, "Abra o Sentinela uma vez para carregar as instruções.");
    }
    for (int id : ids) m.updateAppWidget(id, v);
    agendar(c);
  }
  static void agendar(Context c) {
    Calendar n = Calendar.getInstance(), x = (Calendar) n.clone(); x.set(Calendar.MINUTE, 0); x.set(Calendar.SECOND, 5);
    int h = n.get(Calendar.HOUR_OF_DAY), prox = -1; for (int hh : HORAS) if (hh > h) { prox = hh; break; }
    if (prox < 0) { x.add(Calendar.DAY_OF_MONTH, 1); prox = HORAS[0]; } x.set(Calendar.HOUR_OF_DAY, prox);
    Intent i = new Intent(c, WidgetDica.class).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
      .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, WidgetDica.class)));
    PendingIntent pi = PendingIntent.getBroadcast(c, 78, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).set(AlarmManager.RTC, x.getTimeInMillis(), pi);
  }
}
