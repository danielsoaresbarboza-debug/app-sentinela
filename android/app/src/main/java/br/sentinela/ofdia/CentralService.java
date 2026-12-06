package br.sentinela.ofdia;

import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class CentralService extends RemoteViewsService {
  @Override public RemoteViewsFactory onGetViewFactory(Intent i) { return new Fab(getApplicationContext()); }
  static class Fab implements RemoteViewsFactory {
    final Context c; final List<String[]> L = new ArrayList<>();
    Fab(Context c) { this.c = c; }
    public void onCreate() {}
    public void onDataSetChanged() {
      L.clear();
      L.add(new String[]{"cab", "SERVIÇO", ""});
      L.add(new String[]{"pronto", "Pronto do armamento", "Fuzis e pistolas por posto · senha do dia"});
      L.add(new String[]{"checklist", "Checklist", "Atividades por horário"});
      L.add(new String[]{"mensagens", "Mensagens padrão", "WhatsApp prontas para enviar"});
      L.add(new String[]{"relatorio", "Relatório da passagem", "Texto pronto para o WhatsApp"});
      L.add(new String[]{"chaves", "Chaves e senhas", "Claviculário por OM"});
      L.add(new String[]{"presos", "Procedimentos com presos", "Anexo P · prender, visitas, liberação"});
      L.add(new String[]{"cab", "GUIAS DE FALA E RECOMENDAÇÕES", ""});
      try {
        JSONArray g = new JSONObject(Widgets.sp(c).getString("guias", "{}")).optJSONArray("g");
        if (g != null) for (int i = 0; i < g.length(); i++) { JSONObject o = g.getJSONObject(i); if (o.optString("id").equals("recwa")) continue; L.add(new String[]{"guia:" + o.optString("id"), o.optString("t"), o.optString("s")}); }
      } catch (Exception e) {}
      L.add(new String[]{"cab", "CONSULTA", ""});
      L.add(new String[]{"normas", "Normas (NGA + RISG)", "Busca nas normas"});
      L.add(new String[]{"procs", "Procedimentos", "Flagrante, preso, fichas"});
    }
    public void onDestroy() {}
    public int getCount() { return L.size(); }
    public RemoteViews getViewAt(int p) {
      String[] x = L.get(p);
      if (x[0].equals("cab")) { RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_ck_cab); v.setTextViewText(R.id.cc_t, x[1]); v.setTextColor(R.id.cc_t, 0xFFE6C675); return v; }
      RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_central_item);
      v.setTextViewText(R.id.ce_t, x[1]); v.setTextViewText(R.id.ce_s, x[2]);
      v.setOnClickFillInIntent(R.id.ce_root, new Intent().putExtra("acao", x[0]));
      return v;
    }
    public RemoteViews getLoadingView() { return null; }
    public int getViewTypeCount() { return 2; }
    public long getItemId(int p) { return p; }
    public boolean hasStableIds() { return false; }
  }
}
