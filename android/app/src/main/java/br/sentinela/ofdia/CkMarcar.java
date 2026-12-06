package br.sentinela.ofdia;

import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import org.json.JSONArray;
import org.json.JSONObject;

/** ✓ no widget: marca (ou desmarca) a atividade na hora e guarda para o app importar quando abrir. */
public class CkMarcar extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i) {
    String id = i.getStringExtra("id"); if (id == null) return; boolean v = i.getBooleanExtra("v", true);
    try {
      JSONObject j = new JSONObject(Widgets.sp(c).getString("dados", "{}")); JSONArray a = j.optJSONArray("todos");
      int feitas = 0;
      if (a != null) for (int k = 0; k < a.length(); k++) { JSONObject o = a.getJSONObject(k); if (id.equals(o.optString("id"))) o.put("f", v ? 1 : 0); if (o.optInt("f") == 1) feitas++; }
      j.put("feitas", feitas);
      JSONArray it = new JSONArray(); if (a != null) for (int k = 0; k < a.length(); k++) { JSONObject o = a.getJSONObject(k); if (o.optInt("f") != 1) it.put(new JSONObject().put("t", o.optString("t")).put("d", o.optLong("d"))); }
      j.put("itens", it);
      JSONArray f = new JSONArray(Widgets.sp(c).getString("ckfila", "[]"));
      f.put(new JSONObject().put("id", id).put("v", v).put("ts", System.currentTimeMillis()).put("svc", i.getStringExtra("svc")));
      Widgets.sp(c).edit().putString("dados", j.toString()).putString("ckfila", f.toString()).apply();
      Widgets.atualizarTodos(c); Alarmes.agendar(c);
      AppWidgetManager m = AppWidgetManager.getInstance(c);
      m.notifyAppWidgetViewDataChanged(m.getAppWidgetIds(new ComponentName(c, WidgetCk.class)), R.id.ck_list);
    } catch (Exception e) {}
  }
}
