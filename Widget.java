package app.safesync;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
public class Widget extends AppWidgetProvider {
  static PendingIntent sos(Context c) {
    return PendingIntent.getForegroundService(c, 1, new Intent(c, Sos.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
  }
  public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
    RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
    v.setOnClickPendingIntent(R.id.w, sos(c));
    m.updateAppWidget(ids, v);
  }
}
