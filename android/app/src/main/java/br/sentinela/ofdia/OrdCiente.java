package br.sentinela.ofdia;

import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import org.json.JSONArray;
import org.json.JSONObject;

/** "Ciente" no widget de ordens: marca na hora e o app registra ao abrir. */
public class OrdCiente extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i) {
    String k = i.getStringExtra("k"); if (k == null) return;
    try {
      JSONObject x = new JSONObject(Widgets.sp(c).getString("extras", "{}")); JSONArray o = x.optJSONArray("ord");
      if (o != null) for (int n = 0; n < o.length(); n++) if (k.equals(o.getJSONObject(n).optString("k"))) o.getJSONObject(n).put("ok", 1);
      JSONArray f = new JSONArray(Widgets.sp(c).getString("ordfila", "[]")); f.put(new JSONObject().put("k", k));
      Widgets.sp(c).edit().putString("extras", x.toString()).putString("ordfila", f.toString()).apply();
      AppWidgetManager m = AppWidgetManager.getInstance(c);
      m.notifyAppWidgetViewDataChanged(m.getAppWidgetIds(new ComponentName(c, WidgetGuia.class)), R.id.gu_list);
    } catch (Exception e) {}
  }
}
