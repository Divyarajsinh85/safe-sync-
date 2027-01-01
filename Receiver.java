package app.safesync;
import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import java.net.*;
import java.util.Scanner;
import org.json.JSONObject;
public class Receiver extends Service {
  static MediaPlayer siren;
  final Handler h = new Handler(); PowerManager.WakeLock lock;
  static void stopSiren() { if (siren != null) { siren.release(); siren = null; } }
  static Notification.Builder builder(Context c, String id, int importance) {
    Notification.Builder b = new Notification.Builder(c).setSmallIcon(R.drawable.icon);
    try {
      Class<?> ch = Class.forName("android.app.NotificationChannel");
      Object o = ch.getConstructor(String.class, CharSequence.class, int.class).newInstance(id, id.equals("watch") ? "Waiting for alerts" : "Incoming alerts", importance);
      NotificationManager.class.getMethod("createNotificationChannel", ch).invoke(c.getSystemService(NOTIFICATION_SERVICE), o);
      Notification.Builder.class.getMethod("setChannelId", String.class).invoke(b, id);
    } catch (Exception e) { android.util.Log.e("SafeSync", "channel", e); }
    return b;
  }
  final Runnable poll = new Runnable() { public void run() {
    new Thread(new Runnable() { public void run() { check(); } }).start();
    h.postDelayed(this, 20000);
  } };
  public IBinder onBind(Intent i) { return null; }
  public int onStartCommand(Intent i, int f, int id) {
    startForeground(2, builder(this, "watch", 2).setContentTitle("SafeSync is waiting for alerts").build());
    if (lock == null) { lock = ((PowerManager) getSystemService(POWER_SERVICE)).newWakeLock(1, "safesync:poll"); lock.acquire(); }
    h.removeCallbacks(poll); h.post(poll);
    return START_STICKY;
  }
  public void onDestroy() { h.removeCallbacksAndMessages(null); stopSiren(); if (lock != null) lock.release(); }
  void check() {
    try {
      SharedPreferences p = getSharedPreferences("s", 0);
      HttpURLConnection c = (HttpURLConnection) new URL(Main.URL_ + "?poll=" + p.getString("mycode", "")).openConnection();
      c.setConnectTimeout(15000); c.setReadTimeout(15000);
      final JSONObject a = new JSONObject(new Scanner(c.getInputStream(), "UTF-8").useDelimiter("\\A").next());
      if (a.optString("id").length() == 0 || a.optString("id").equals(p.getString("last", ""))) return;
      p.edit().putString("last", a.optString("id")).apply();
      Main.log(Receiver.this, "From " + a.optString("name"), a.optString("lat"), a.optString("lng"));
      h.post(new Runnable() { public void run() { alarm(a); } });
    } catch (Exception e) { android.util.Log.w("SafeSync", "poll", e); }
  }
  void alarm(JSONObject a) {
    Intent i = new Intent(this, Main.class).setAction("ALERT").putExtra("map", "https://maps.google.com/?q=" + a.optString("lat") + "," + a.optString("lng")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
    String text = a.optString("text");
    Notification n = builder(this, "incoming", 4).setContentTitle(a.optString("name") + " needs your help").setContentText(text)
      .setStyle(new Notification.BigTextStyle().bigText(text + "\nTap to see their location"))
      .setContentIntent(PendingIntent.getActivity(this, 3, i, PendingIntent.FLAG_UPDATE_CURRENT | 0x04000000))
      .setVisibility(Notification.VISIBILITY_PUBLIC).setAutoCancel(true).build();
    ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).notify(3, n);
    try {
      stopSiren(); siren = new MediaPlayer();
      siren.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
      siren.setDataSource(this, Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.tap1));
      siren.setLooping(true); siren.prepare(); siren.start();
      h.postDelayed(new Runnable() { public void run() { stopSiren(); } }, 30000);
    } catch (Exception e) { android.util.Log.e("SafeSync", "siren", e); }
  }
}
