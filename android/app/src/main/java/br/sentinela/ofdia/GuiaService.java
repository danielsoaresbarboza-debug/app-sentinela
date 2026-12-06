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
    final Context c; final int wid; final List<String> L = new ArrayList<>();
    Fab(Context c, int wid) { this.c = c; this.wid = wid; }
    public void onCreate() {}
    public void onDataSetChanged() {
      L.clear(); JSONObject g = WidgetGuia.guia(c, wid);
      if (g != null) { JSONArray a = g.optJSONArray("i"); if (a != null) for (int k = 0; k < a.length(); k++) L.add(a.optString(k)); }
    }
    public void onDestroy() {}
    public int getCount() { return L.size(); }
    public RemoteViews getViewAt(int p) {
      RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_guia_item);
      String t = L.get(p); boolean cab = t.startsWith("▸ ");
      v.setTextViewText(R.id.gi_n, cab ? "" : String.valueOf(numero(p)));
      v.setTextViewText(R.id.gi_t, cab ? t.substring(2).toUpperCase() : t);
      v.setTextColor(R.id.gi_t, cab ? 0xFFE6C675 : 0xFFEEF0E6);
      return v;
    }
    int numero(int p) { int n = 0; for (int k = 0; k <= p; k++) { if (L.get(k).startsWith("▸ ")) n = 0; else n++; } return n; }
    public RemoteViews getLoadingView() { return null; }
    public int getViewTypeCount() { return 1; }
    public long getItemId(int p) { return p; }
    public boolean hasStableIds() { return false; }
  }
}
