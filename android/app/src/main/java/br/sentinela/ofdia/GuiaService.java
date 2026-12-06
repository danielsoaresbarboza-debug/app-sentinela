package br.sentinela.ofdia;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/** Lista com rolagem do widget grande. */
public class GuiaService extends RemoteViewsService {
  @Override public RemoteViewsFactory onGetViewFactory(Intent i) { return new Fab(getApplicationContext(), i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0)); }
  static class Fab implements RemoteViewsFactory {
    final Context c; final int wid; final List<String> L = new ArrayList<>(); boolean copia, semNum; String tipo = "";
    Fab(Context c, int wid) { this.c = c; this.wid = wid; }
    public void onCreate() {}
    public void onDataSetChanged() {
      L.clear(); JSONObject g = WidgetGuia.guia(c, wid); copia = g != null && g.optBoolean("copia"); semNum = g != null && g.optBoolean("semNum"); tipo = g != null ? g.optString("tipo", "") : "";
      if (g != null) { JSONArray a = g.optJSONArray("i"); if (a != null) for (int k = 0; k < a.length(); k++) L.add(a.optString(k)); }
    }
    public void onDestroy() {}
    public int getCount() { return L.size(); }
    public RemoteViews getViewAt(int p) {
      String t = L.get(p);
      if (!tipo.isEmpty()) { RemoteViews m = new RemoteViews(c.getPackageName(), R.layout.wg_msg_item);
        try { org.json.JSONObject o = new org.json.JSONObject(t);
          m.setTextViewText(R.id.mi_t, o.optString("t")); m.setTextViewText(R.id.mi_x, o.optString("x"));
          if (tipo.equals("ord")) { boolean ok = o.optInt("ok") == 1; m.setTextViewText(R.id.mi_b, ok ? "✓ Ciente" : "Ciente"); m.setInt(R.id.mi_b, "setBackgroundResource", ok ? R.drawable.wg_btn_ok : R.drawable.wg_btn_brass);
            if (!ok && !o.optString("k").startsWith("c_")) m.setOnClickFillInIntent(R.id.mi_b, new Intent().putExtra("k", o.optString("k")));
            if (o.optString("k").startsWith("c_")) m.setTextViewText(R.id.mi_b, "Passagem"); }
          else { m.setTextViewText(R.id.mi_b, "Ligar"); m.setOnClickFillInIntent(R.id.gi_root, new Intent().putExtra("txt", o.optString("x"))); }
        } catch (Exception e) {}
        return m; }
      if (copia) { int q = t.indexOf("\n"); RemoteViews m = new RemoteViews(c.getPackageName(), R.layout.wg_msg_item);
        m.setTextViewText(R.id.mi_t, q > 0 ? t.substring(0, q) : ""); m.setTextViewText(R.id.mi_x, q > 0 ? t.substring(q + 1) : t);
        m.setOnClickFillInIntent(R.id.gi_root, new Intent().putExtra("txt", q > 0 ? t.substring(q + 1) : t)); return m; }
      RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_guia_item); boolean cab = t.startsWith("▸ ");
      v.setTextViewText(R.id.gi_n, cab || semNum ? "" : String.valueOf(numero(p)));
      v.setTextViewText(R.id.gi_t, cab ? t.substring(2).toUpperCase() : t);
      v.setTextColor(R.id.gi_t, cab ? 0xFFE6C675 : 0xFFEEF0E6);
      if (copia) { int q = t.indexOf("\n"); v.setTextViewText(R.id.gi_n, "⧉"); v.setOnClickFillInIntent(R.id.gi_root, new Intent().putExtra("txt", q > 0 ? t.substring(q + 1) : t)); }
      return v;
    }
    int numero(int p) { int n = 0; for (int k = 0; k <= p; k++) { if (L.get(k).startsWith("▸ ")) n = 0; else n++; } return n; }
    public RemoteViews getLoadingView() { return null; }
    public int getViewTypeCount() { return 2; }
    public long getItemId(int p) { return p; }
    public boolean hasStableIds() { return false; }
  }
}
