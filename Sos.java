package app.safesync;
import android.app.*;
import android.content.*;
import android.location.*;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.*;
import java.net.*;
import java.util.Scanner;
public class Sos extends Service {
  final Handler h = new Handler(); int taps; boolean busy;
  LocationManager lm; LocationListener listener;
  public IBinder onBind(Intent i) { return null; }
  Notification note(String text, PendingIntent tap) {
    Notification.Builder b = Receiver.builder(this, "sending", 2).setContentTitle("SafeSync SOS").setContentText(text);
    if (tap != null) b.setContentIntent(tap);
    return b.build();
  }
  void show(String text) { ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).notify(5, note(text, null)); }
  void finish(String text) { h.removeCallbacksAndMessages(null); if (listener != null) lm.removeUpdates(listener); busy = false; taps = 0; show(text); stopForeground(true); stopSelf(); }
  public int onStartCommand(Intent i, int f, int id) {
    PendingIntent cancel = PendingIntent.getService(this, 4, new Intent(this, Sos.class).setAction("CANCEL"), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    if (i != null && "CANCEL".equals(i.getAction())) { finish("Alert cancelled"); return START_NOT_STICKY; }
    if (!busy) taps = Math.min(taps + 1, 3);
    try { startForeground(4, note(busy ? "Already sending" : "Contact " + taps + " in 3 seconds. Tap here to cancel", cancel)); }
    catch (Exception e) { show("Open SafeSync once and allow location"); stopSelf(); return START_NOT_STICKY; }
    if (busy) return START_NOT_STICKY;
    ((Vibrator) getSystemService(VIBRATOR_SERVICE)).vibrate(250, new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_ALARM).build());
    h.removeCallbacksAndMessages(null);
    h.postDelayed(new Runnable() { public void run() { locate(taps); } }, 3000);
    return START_NOT_STICKY;
  }
  void locate(final int n) {
    final SharedPreferences p = getSharedPreferences("s", 0);
    if (p.getString("e" + (n - 1), "").length() == 0) { finish("No email saved for contact " + n); return; }
    busy = true;
    MediaPlayer m = MediaPlayer.create(this, n == 1 ? R.raw.tap1 : n == 2 ? R.raw.tap2 : R.raw.tap3);
    if (m != null) m.start();
    lm = (LocationManager) getSystemService(LOCATION_SERVICE);
    try {
      listener = new LocationListener() {
        public void onLocationChanged(Location x) { lm.removeUpdates(this); h.removeCallbacksAndMessages(null); post(n, x); }
        public void onStatusChanged(String s, int a, Bundle c) {}
        public void onProviderEnabled(String s) {}
        public void onProviderDisabled(String s) {}
      };
      for (String pr : new String[]{"gps", "network"}) if (lm.isProviderEnabled(pr)) lm.requestLocationUpdates(pr, 0, 0, listener);
      h.postDelayed(new Runnable() { public void run() {
        lm.removeUpdates(listener);
        try {
          Location x = lm.getLastKnownLocation("network"); if (x == null) x = lm.getLastKnownLocation("gps");
          if (x != null && System.currentTimeMillis() - x.getTime() < 600000) post(n, x); else finish("NOT SENT: no location. Turn Location on");
        } catch (SecurityException e) { finish("NOT SENT: allow location"); }
      } }, 15000);
    } catch (SecurityException e) { finish("NOT SENT: allow location"); }
  }
  void post(final int n, final Location x) {
    Main.log(this, "Sent by " + getSharedPreferences("s", 0).getString("name", "me"), "" + x.getLatitude(), "" + x.getLongitude());
    final SharedPreferences p = getSharedPreferences("s", 0);
    new Thread(new Runnable() { public void run() {
      String r;
      try {
        String u = Main.URL_ + "?to=" + Uri.encode(p.getString("e" + (n - 1), "")) + "&lat=" + x.getLatitude() + "&lng=" + x.getLongitude()
          + "&m=" + Uri.encode(p.getString("msg", "I need help.")) + "&name=" + Uri.encode(p.getString("name", ""))
          + "&reply=" + Uri.encode(p.getString("mine", "")) + "&code=" + Uri.encode(p.getString("c" + (n - 1), "").toUpperCase());
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setConnectTimeout(15000); c.setReadTimeout(20000);
        r = new Scanner(c.getInputStream(), "UTF-8").useDelimiter("\\A").next();
        if (r.length() > 100) r = "NOT SENT: server error";
      } catch (Exception e) { r = "NOT SENT: check internet"; }
      final String out = "Contact " + n + ": " + r;
      h.post(new Runnable() { public void run() { finish(out); } });
    } }).start();
  }
}
