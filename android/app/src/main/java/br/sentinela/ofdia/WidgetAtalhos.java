package br.sentinela.ofdia;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;

/** Widget 4×1: lançar alteração, ordem verbal, chaves, senhas e pronto. Cada botão abre o app direto no lugar certo. */
public class WidgetAtalhos extends AppWidgetProvider {
  @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
    for (int id : ids) m.updateAppWidget(id, Widgets.atalhos(c));
  }
}
