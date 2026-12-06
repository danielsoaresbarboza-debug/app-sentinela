package br.sentinela.ofdia;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Linhas do widget do checklist: seções Atrasadas, Próximas e Feitas. */
public class CkService extends RemoteViewsService {
  @Override public RemoteViewsFactory onGetViewFactory(Intent i) { return new Fab(getApplicationContext()); }
  /** [total, feitas, atrasadas] */
  static int[] contar(JSONObject j) {
    JSONArray a = j.optJSONArray("todos"); int t = 0, f = 0, l = 0; long now = System.currentTimeMillis();
    if (a != null) for (int i = 0; i < a.length(); i++) { JSONObject o = a.optJSONObject(i); if (o == null) continue; t++; if (o.optInt("f") == 1) f++; else if (o.optLong("d") < now - 60000) l++; }
    return new int[]{t, f, l};
  }
  static class Fab implements RemoteViewsFactory {
    final Context c; final List<Object[]> L = new ArrayList<>(); String svc = "";
    Fab(Context c) { this.c = c; }
    public void onCreate() {}
    public void onDataSetChanged() {
      L.clear();
      try {
        JSONObject j = new JSONObject(Widgets.sp(c).getString("dados", "{}")); svc = j.optString("svc", "");
        JSONArray a = j.optJSONArray("todos"); if (a == null) return; long now = System.currentTimeMillis();
        List<JSONObject> late = new ArrayList<>(), prox = new ArrayList<>(), feit = new ArrayList<>();
        for (int i = 0; i < a.length(); i++) { JSONObject o = a.getJSONObject(i); if (o.optInt("f") == 1) feit.add(o); else if (o.optLong("d") < now - 60000) late.add(o); else prox.add(o); }
        if (!late.isEmpty()) { L.add(new Object[]{"cab", "ATRASADAS (" + late.size() + ")"}); for (JSONObject o : late) L.add(new Object[]{"late", o}); }
        if (!prox.isEmpty()) { L.add(new Object[]{"cab", "PRÓXIMAS (" + prox.size() + ")"}); boolean pri = true; for (JSONObject o : prox) { L.add(new Object[]{pri ? "next" : "fut", o}); pri = false; } }
        if (!feit.isEmpty()) { L.add(new Object[]{"cab", "FEITAS (" + feit.size() + ")"}); for (JSONObject o : feit) L.add(new Object[]{"done", o}); }
      } catch (Exception e) {}
    }
    public void onDestroy() {}
    public int getCount() { return L.size(); }
    public RemoteViews getViewAt(int p) {
      Object[] x = L.get(p); String k = (String) x[0];
      if (k.equals("cab")) { RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_ck_cab); v.setTextViewText(R.id.cc_t, (String) x[1]);
        v.setTextColor(R.id.cc_t, ((String) x[1]).startsWith("ATRAS") ? 0xFFF19A90 : ((String) x[1]).startsWith("FEIT") ? 0xFF8FE0A6 : 0xFFE6C675); return v; }
      JSONObject o = (JSONObject) x[1]; RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_ck_item);
      v.setTextViewText(R.id.ci_h, new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(o.optLong("d"))));
      v.setTextViewText(R.id.ci_t, o.optString("t"));
      String r = o.optString("r"); v.setTextViewText(R.id.ci_r, k.equals("late") ? "atrasada" + (r.isEmpty() ? "" : " · " + r) : k.equals("next") ? "próxima" + (r.isEmpty() ? "" : " · " + r) : r);
      v.setViewVisibility(R.id.ci_r, (k.equals("fut") || k.equals("done")) && r.isEmpty() ? View.GONE : View.VISIBLE);
      int cor = k.equals("late") ? 0xFFF19A90 : k.equals("next") ? 0xFFE6C675 : k.equals("done") ? 0xFF7D856F : 0xFFEEF0E6;
      v.setTextColor(R.id.ci_h, k.equals("done") ? 0xFF7D856F : cor); v.setTextColor(R.id.ci_t, k.equals("done") ? 0xFF7D856F : 0xFFEEF0E6);
      v.setTextColor(R.id.ci_r, cor);
      v.setInt(R.id.ci_ok, "setBackgroundResource", k.equals("done") ? R.drawable.wg_ok_on : k.equals("late") ? R.drawable.wg_ok_late : R.drawable.wg_ok_off);
      v.setTextViewText(R.id.ci_ok, k.equals("done") ? "✓" : "");
      v.setOnClickFillInIntent(R.id.ci_ok, new Intent().putExtra("id", o.optString("id")).putExtra("svc", svc).putExtra("v", !k.equals("done")));
      return v;
    }
    public RemoteViews getLoadingView() { return null; }
    public int getViewTypeCount() { return 2; }
    public long getItemId(int p) { return p; }
    public boolean hasStableIds() { return false; }
  }
}
