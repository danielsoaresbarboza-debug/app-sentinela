package br.sentinela.ofdia;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Funções comuns dos widgets: dados vindos do app (só horários, contagens e títulos das atividades). */
public class Widgets {
  static SharedPreferences sp(Context c) { return c.getSharedPreferences("widgets", Context.MODE_PRIVATE); }

  static PendingIntent abrir(Context c, String acao, int req) {
    Intent i = new Intent(c, MainActivity.class).setAction("sentinela.acao." + acao).putExtra("acao", acao)
      .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    return PendingIntent.getActivity(c, req, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
  }

  static PendingIntent lancar(Context c, String tipo, int req) {
    Intent i = new Intent(c, Lancar.class).setAction("sentinela.lancar." + tipo).putExtra("tipo", tipo)
      .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NO_HISTORY);
    return PendingIntent.getActivity(c, req, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
  }
  static int fila(Context c) { try { return new JSONArray(sp(c).getString("fila", "[]")).length(); } catch (Exception e) { return 0; } }

  /** recebe os dados do app e redesenha todos os widgets */
  public static void salvar(Context c, String json) {
    sp(c).edit().putString("dados", json).apply();
    atualizarTodos(c); Alarmes.agendar(c);
  }
  public static void atualizarTodos(Context c) {
    AppWidgetManager m = AppWidgetManager.getInstance(c);
    int[] a = m.getAppWidgetIds(new ComponentName(c, WidgetChecklist.class));
    for (int id : a) m.updateAppWidget(id, checklist(c));
    int[] b = m.getAppWidgetIds(new ComponentName(c, WidgetAtalhos.class));
    for (int id : b) m.updateAppWidget(id, atalhos(c));
    int[] ck = m.getAppWidgetIds(new ComponentName(c, WidgetCk.class));
    for (int id : ck) m.updateAppWidget(id, WidgetCk.montar(c, id));
    if (ck.length > 0) m.notifyAppWidgetViewDataChanged(ck, R.id.ck_list);
    int[] dc = m.getAppWidgetIds(new ComponentName(c, WidgetDica.class));
    if (dc.length > 0) new WidgetDica().onUpdate(c, m, dc);
    int[] gu = m.getAppWidgetIds(new ComponentName(c, WidgetGuia.class));
    if (gu.length > 0) new WidgetGuia().onUpdate(c, m, gu);
    agendar(c);
  }

  static RemoteViews checklist(Context c) {
    RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_checklist);
    v.setOnClickPendingIntent(R.id.wg_root, abrir(c, "checklist", 1));
    v.setOnClickPendingIntent(R.id.wg_alt, lancar(c, "alt", 2));
    String js = sp(c).getString("dados", null);
    if (js == null) {
      v.setTextViewText(R.id.wg_k, "SENTINELA · CHECKLIST");
      v.setTextViewText(R.id.wg_hora, "--:--");
      v.setTextViewText(R.id.wg_t, "Abra o Sentinela para carregar o serviço");
      v.setTextViewText(R.id.wg_sub, "");
      v.setTextViewText(R.id.wg_prog, "");
      v.setProgressBar(R.id.wg_bar, 100, 0, false);
      return v;
    }
    try {
      JSONObject j = new JSONObject(js);
      long now = System.currentTimeMillis(); JSONArray it = j.optJSONArray("itens");
      int tot = j.optInt("tot"), feitas = j.optInt("feitas"), late = 0; JSONObject nx = null, dep = null;
      JSONArray td = j.optJSONArray("todos"); String nxId = null;
      if (td != null) { for (int i = 0; i < td.length(); i++) { JSONObject o = td.getJSONObject(i); if (o.optInt("f") != 1 && o.optLong("d") >= now - 60000) { nxId = o.optString("id"); break; } }
        if (nxId == null) for (int i = 0; i < td.length(); i++) { JSONObject o = td.getJSONObject(i); if (o.optInt("f") != 1) { nxId = o.optString("id"); break; } } }
      if (nxId != null) { Intent mk = new Intent(c, CkMarcar.class).setAction("sentinela.ck.um." + nxId).putExtra("id", nxId).putExtra("svc", j.optString("svc")).putExtra("v", true);
        v.setOnClickPendingIntent(R.id.wg_ok, PendingIntent.getBroadcast(c, 500 + (nxId.hashCode() & 0xfff), mk, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT)); }
      if (it != null) for (int i = 0; i < it.length(); i++) {
        JSONObject o = it.getJSONObject(i); long d = o.optLong("d");
        if (d < now - 60000) late++;
        else if (nx == null) nx = o; else if (dep == null) dep = o;
      }
      SimpleDateFormat hm = new SimpleDateFormat("HH:mm", Locale.getDefault());
      if (nx != null) {
        long min = Math.max(0, (nx.optLong("d") - now) / 60000);
        v.setTextViewText(R.id.wg_k, "PRÓXIMA ATIVIDADE" + (min <= 1 ? " · AGORA" : ""));
        v.setTextViewText(R.id.wg_hora, hm.format(new Date(nx.optLong("d"))));
        v.setTextViewText(R.id.wg_t, nx.optString("t"));
        v.setTextViewText(R.id.wg_sub, dep != null ? "depois: " + hm.format(new Date(dep.optLong("d"))) + " " + dep.optString("t") : "");
      } else {
        v.setTextViewText(R.id.wg_k, "CHECKLIST");
        v.setTextViewText(R.id.wg_hora, late > 0 ? "!" : "✓");
        v.setTextViewText(R.id.wg_t, late > 0 ? "Atividades atrasadas" : "Tudo cumprido · gere o relatório");
        v.setTextViewText(R.id.wg_sub, "");
      }
      int alt = j.optInt("alt");
      v.setTextViewText(R.id.wg_prog, feitas + "/" + tot + (late > 0 ? " · " + late + " atrasada" + (late > 1 ? "s" : "") : "") + (alt > 0 ? " · " + alt + " alteração" + (alt > 1 ? "ões" : "") : ""));
      v.setProgressBar(R.id.wg_bar, Math.max(tot, 1), feitas, false);
      int fl = fila(c); if (fl > 0) v.setTextViewText(R.id.wg_prog, fl + " lançamento(s) aguardando · abra o Sentinela");
    } catch (Exception e) { v.setTextViewText(R.id.wg_t, "Abra o Sentinela"); }
    return v;
  }

  static RemoteViews atalhos(Context c) {
    RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_atalhos);
    v.setOnClickPendingIntent(R.id.at_alt, lancar(c, "alt", 11));
    v.setOnClickPendingIntent(R.id.at_verb, lancar(c, "verb", 12));
    v.setOnClickPendingIntent(R.id.at_chav, abrir(c, "chaves", 13));
    v.setOnClickPendingIntent(R.id.at_pron, abrir(c, "pronto", 15));
    return v;
  }

  /** redesenha o widget do checklist quando a próxima atividade vence (aproximado; o Android pode adiar um pouco) */
  static void agendar(Context c) {
    try {
      String js = sp(c).getString("dados", null); if (js == null) return;
      JSONArray it = new JSONObject(js).optJSONArray("itens"); if (it == null) return;
      long now = System.currentTimeMillis(), prox = 0;
      for (int i = 0; i < it.length(); i++) { long d = it.getJSONObject(i).optLong("d"); if (d > now) { prox = d; break; } }
      if (prox == 0) return;
      Intent i = new Intent(c, WidgetChecklist.class).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, WidgetChecklist.class)));
      Intent i2 = new Intent(c, WidgetCk.class).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, WidgetCk.class)));
      ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).set(AlarmManager.RTC, prox + 75000, PendingIntent.getBroadcast(c, 79, i2, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
      PendingIntent pi = PendingIntent.getBroadcast(c, 77, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
      ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).set(AlarmManager.RTC, prox + 70000, pi);
    } catch (Exception e) {}
  }
}
