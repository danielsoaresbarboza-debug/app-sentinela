package br.sentinela.ofdia;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;

/** Widget 4×2: próxima atividade do checklist, a seguinte e o andamento. Toque abre o Checklist; "+" lança alteração. */
public class WidgetChecklist extends AppWidgetProvider {
  @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
    for (int id : ids) m.updateAppWidget(id, Widgets.checklist(c));
    Widgets.agendar(c);
  }
}
