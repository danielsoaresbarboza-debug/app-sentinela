package br.sentinela.ofdia;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Avisos das atividades do checklist pelo próprio Android (chegam com o app fechado). */
public class Alarmes extends BroadcastReceiver {
  static final String CANAL = "atividades";

  static void canal(Context c) {
    if (Build.VERSION.SDK_INT >= 26) {
      NotificationChannel ch = new NotificationChannel(CANAL, "Atividades do serviço", NotificationManager.IMPORTANCE_HIGH);
      ch.setDescription("Avisos do checklist do Of Dia"); ch.enableVibration(true); ch.setVibrationPattern(new long[]{0, 300, 120, 300, 120, 300});
      c.getSystemService(NotificationManager.class).createNotificationChannel(ch);
    }
  }
  public static void avisar(Context c, String tit, String txt, int id) {
    canal(c);
    Intent i = new Intent(c, MainActivity.class).setAction("sentinela.acao.checklist").putExtra("acao", "checklist").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    PendingIntent pi = PendingIntent.getActivity(c, 900, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CANAL) : new Notification.Builder(c);
    b.setSmallIcon(R.drawable.wi_alert).setContentTitle(tit).setContentText(txt).setStyle(new Notification.BigTextStyle().bigText(txt))
     .setAutoCancel(true).setContentIntent(pi).setVisibility(Notification.VISIBILITY_PRIVATE).setCategory(Notification.CATEGORY_REMINDER);
    if (Build.VERSION.SDK_INT < 26) b.setPriority(Notification.PRIORITY_HIGH).setDefaults(Notification.DEFAULT_ALL);
    try { c.getSystemService(NotificationManager.class).notify(id, b.build()); } catch (Exception e) {}
  }

  /** agenda o próximo aviso: "em X min" (antecedência de Ajustes) e "agora" */
  public static void agendar(Context c) {
    try {
      JSONObject j = new JSONObject(Widgets.sp(c).getString("dados", "{}")); JSONArray a = j.optJSONArray("todos"); if (a == null) return;
      long al = j.optLong("al", 0) * 60000L, now = System.currentTimeMillis(), best = Long.MAX_VALUE; String bid = null; boolean antes = false;
      for (int k = 0; k < a.length(); k++) {
        JSONObject o = a.getJSONObject(k); if (o.optInt("f") == 1) continue; long d = o.optLong("d");
        if (al > 0 && d - al > now + 5000 && d - al < best) { best = d - al; bid = o.optString("id"); antes = true; }
        if (d > now + 5000 && d < best) { best = d; bid = o.optString("id"); antes = false; }
      }
      Intent i = new Intent(c, Alarmes.class).setAction("sentinela.alarme");
      PendingIntent pi = PendingIntent.getBroadcast(c, 901, i.putExtra("id", bid).putExtra("antes", antes), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
      AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
      if (bid == null) { am.cancel(pi); return; }
      if (Build.VERSION.SDK_INT >= 23) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, best, pi); else am.set(AlarmManager.RTC_WAKEUP, best, pi);
    } catch (Exception e) {}
  }

  @Override public void onReceive(Context c, Intent in) {
    if (Intent.ACTION_BOOT_COMPLETED.equals(in.getAction())) { agendar(c); Widgets.atualizarTodos(c); return; }
    try {
      String id = in.getStringExtra("id"); boolean antes = in.getBooleanExtra("antes", false);
      JSONObject j = new JSONObject(Widgets.sp(c).getString("dados", "{}")); JSONArray a = j.optJSONArray("todos");
      if (a != null && id != null) for (int k = 0; k < a.length(); k++) {
        JSONObject o = a.getJSONObject(k); if (!id.equals(o.optString("id")) || o.optInt("f") == 1) continue;
        String hm = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(o.optLong("d")));
        avisar(c, antes ? "Em " + j.optLong("al") + " min: " + o.optString("t") : "Agora: " + o.optString("t"), hm + " · Sentinela", (id + (antes ? "a" : "")).hashCode());
      }
    } catch (Exception e) {}
    Widgets.atualizarTodos(c);
    agendar(c);
  }
}
