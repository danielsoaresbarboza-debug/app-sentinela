package br.sentinela.ofdia;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;

/** Widget 1×1: um ícone que abre o app direto numa parte (alteração, chaves, senhas, pronto, presos). */
public abstract class WidgetIcone extends AppWidgetProvider {
  abstract String acao(); abstract String rotulo(); abstract int icone(); abstract int fundo(); abstract int req();
  @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
    RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.wg_icone);
    v.setImageViewResource(R.id.ic_img, icone());
    v.setInt(R.id.ic_img, "setBackgroundResource", fundo());
    v.setTextViewText(R.id.ic_txt, rotulo());
    v.setOnClickPendingIntent(R.id.ic_root, acao().equals("alteracao") ? Widgets.lancar(c, "alt", req()) : acao().equals("verbal") ? Widgets.lancar(c, "verb", req()) : Widgets.abrir(c, acao(), req()));
    for (int id : ids) m.updateAppWidget(id, v);
  }
  public static class Alteracao extends WidgetIcone { String acao(){return "alteracao";} String rotulo(){return "+ Alteração";} int icone(){return R.drawable.wi_alert;} int fundo(){return R.drawable.wg_c_alt;} int req(){return 31;} }
  public static class Chaves extends WidgetIcone { String acao(){return "chaves";} String rotulo(){return "Chaves e senhas";} int icone(){return R.drawable.wi_key;} int fundo(){return R.drawable.wg_c_chav;} int req(){return 32;} }
  public static class Senhas extends WidgetIcone { String acao(){return "senhas";} String rotulo(){return "Senhas";} int icone(){return R.drawable.wi_lock;} int fundo(){return R.drawable.wg_c_senh;} int req(){return 33;} }
  public static class Mensagens extends WidgetIcone { String acao(){return "mensagens";} String rotulo(){return "Mensagens";} int icone(){return R.drawable.wi_msg;} int fundo(){return R.drawable.wg_c_msg;} int req(){return 37;} }
  public static class Pronto extends WidgetIcone { String acao(){return "pronto";} String rotulo(){return "Pronto Armt";} int icone(){return R.drawable.wi_shield;} int fundo(){return R.drawable.wg_c_pron;} int req(){return 34;} }
  public static class Presos extends WidgetIcone { String acao(){return "presos";} String rotulo(){return "Presos";} int icone(){return R.drawable.wi_lock;} int fundo(){return R.drawable.wg_c_pres;} int req(){return 35;} }
  public static class Verbal extends WidgetIcone { String acao(){return "verbal";} String rotulo(){return "+ Verbal";} int icone(){return R.drawable.wi_mega;} int fundo(){return R.drawable.wg_c_verb;} int req(){return 36;} }
}
