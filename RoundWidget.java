package app.safesync;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.widget.RemoteViews;
public class RoundWidget extends Widget {
  public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
    RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_round);
    v.setOnClickPendingIntent(R.id.w, sos(c));
    m.updateAppWidget(ids, v);
  }
}
