package app.safesync;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.location.*;
import android.media.MediaPlayer;
import android.net.Uri;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.net.*;
import java.util.Scanner;
public class Main extends Activity {
  static final String URL_ = "https://script.google.com/macros/s/AKfycbxJSSDMFD4RTta12HyDNeyd2VmOknpQdinsYM1xuq1cee4liztZs_JbE9ty-H3BsJBe/exec";
  final Handler h = new Handler();
  final EditText[] mail = new EditText[3];
  TextView status; Button sos; EditText name, mine, msg; boolean useOwn; String code = ""; final EditText[] ids = new EditText[3]; int taps; boolean busy;
  LocationManager lm; LocationListener listener; Runnable pending;

  public void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
    LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48,48,48,48);
    FrameLayout top = new FrameLayout(this);
    top.addView(new Ui.Title(this), new FrameLayout.LayoutParams(-1, 220));
    ImageButton inv = new ImageButton(this); inv.setImageResource(R.drawable.invite); inv.setBackground(box(0xff2a3142, 100));
    inv.setContentDescription("Invite friends");
    inv.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
      startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,
        "I use SafeSync to share my location with people I trust. Get it here: https://github.com/Divyarajsinh85/safe-sync-/releases/latest/download/SafeSync.apk"), "Invite a friend"));
    } });
    top.addView(inv, new FrameLayout.LayoutParams(140, 140, Gravity.RIGHT | Gravity.CENTER_VERTICAL));
    top.addView(new Ui.Logo(this), new FrameLayout.LayoutParams(190, 190, Gravity.LEFT | Gravity.CENTER_VERTICAL));
    l.addView(top);
    sos = new Ui.Sos(this);
    LinearLayout.LayoutParams round = new LinearLayout.LayoutParams(680, 680); round.gravity = Gravity.CENTER; round.setMargins(0,20,0,10);
    l.addView(sos, round);
    status = text("1 tap: parent | 2 taps: health | 3 taps: campus", 17); status.setGravity(Gravity.CENTER); l.addView(status);
    Button cancel = button("Cancel alert"); l.addView(cancel);
    final SharedPreferences p = getSharedPreferences("s", 0);
    String[] hint = {"Parent's email", "Health contact email", "Campus security email"};
    TextView glass = text("Receiver", 26); glass.setGravity(Gravity.CENTER); glass.setPadding(70,16,70,20);
    GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0x55ffffff, 0x14ffffff, 0x26ffffff});
    g.setCornerRadius(60); g.setStroke(3, 0x77ffffff); glass.setBackground(g);
    LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-2, -2); gp.gravity = Gravity.CENTER; gp.setMargins(0,30,0,20);
    l.addView(glass, gp);
    for (int i = 0; i < 3; i++) {
      l.addView(mail[i] = field(hint[i], p.getString("e" + i, ""), 33));
      l.addView(ids[i] = field("Their SafeSync code", p.getString("c" + i, ""), 4097));
    }
    l.addView(text("About you and your message", 18));
    l.addView(name = field("Your name", p.getString("name", ""), 8193));
    l.addView(mine = field("Your email (replies come here)", p.getString("mine", ""), 33));
    l.addView(msg = field("Alert message", p.getString("msg", "Hi, I could use your help. Please contact me when you can."), 0x24001));
    if (!p.contains("mycode")) {
      String abc = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789", c = ""; java.security.SecureRandom r = new java.security.SecureRandom();
      for (int i = 0; i < 8; i++) c += abc.charAt(r.nextInt(abc.length()));
      p.edit().putString("mycode", c).apply();
    }
    LinearLayout codeRow = new LinearLayout(this); codeRow.setGravity(Gravity.CENTER_VERTICAL);
    codeRow.addView(text("Receive alerts. My code: " + p.getString("mycode", ""), 18), new LinearLayout.LayoutParams(0, -2, 1));
    l.addView(codeRow);
    final Button rx = button(p.getBoolean("rx", false) ? "Receiving: ON" : "Receiving: OFF"); l.addView(rx);
    final String my = p.getString("mycode", "");
    Ui.Share share = new Ui.Share(this); share.setContentDescription("Share my code"); codeRow.addView(share, 160, 160);
    share.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
      startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "My SafeSync code: " + my), "Share code"));
    } });
    rx.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
      boolean on = !p.getBoolean("rx", false); p.edit().putBoolean("rx", on).apply();
      rx.setText(on ? "Receiving: ON" : "Receiving: OFF");
      Intent i = new Intent(Main.this, Receiver.class);
      if (on) startService(i); else stopService(i);
    } });
    if (p.getBoolean("rx", false)) startService(new Intent(this, Receiver.class));
    Button hist = button("My location history"); l.addView(hist);
    hist.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
      String all = getSharedPreferences("s", 0).getString("history2", "");
      String[] rows = all.length() == 0 ? new String[0] : all.split("\n");
      String[] labels = new String[rows.length]; final String[] links = new String[rows.length];
      for (int i = 0; i < rows.length; i++) { String[] f = rows[i].split("\t"); labels[i] = f[0] + "\n" + f[1] + "\nOpen in Google Maps"; links[i] = f[2]; }
      AlertDialog.Builder d = new AlertDialog.Builder(Main.this).setTitle(rows.length == 0 ? "No history yet" : "Location history").setPositiveButton("Close", null)
        .setNegativeButton("Clear", new DialogInterface.OnClickListener() { public void onClick(DialogInterface x, int w) { getSharedPreferences("s", 0).edit().remove("history2").remove("history").apply(); } });
      if (rows.length > 0) d.setItems(labels, new DialogInterface.OnClickListener() { public void onClick(DialogInterface x, int w) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(links[w]))); }
        catch (ActivityNotFoundException e) { status.setText(links[w]); }
      } });
      d.show();
    } });
    wide(rx); wide(hist);
    TextView dev = text("Developers", 18); dev.setGravity(Gravity.CENTER); dev.setPadding(0,60,0,20); l.addView(dev);
    font(l, Typeface.createFromAsset(getAssets(), "r.ttf"));
    Typeface it = Typeface.createFromAsset(getAssets(), "i.ttf"); dev.setTypeface(it);
    dev.setGravity(Gravity.LEFT);
    LinearLayout team = new LinearLayout(this); team.setOrientation(LinearLayout.VERTICAL); l.addView(team, -1, -2);
    person(team, it, "DIVYARAJSINH GOHIL", "https://www.linkedin.com/in/divyarajsinh-gohil-76551836b", "https://github.com/Divyarajsinh85");
    person(team, it, "ANGHAN HET", "https://www.linkedin.com/in/het-anghn-486450373", "https://github.com/anghanhet12-kgf");
    ScrollView sv = new ScrollView(this); sv.setBackgroundColor(Ui.BG); sv.setFitsSystemWindows(true); sv.addView(l); setContentView(sv);
    lm = (LocationManager) getSystemService(LOCATION_SERVICE);
    sos.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { taps = Math.min(taps + 1, 3); status.setText("Taps: " + taps); queue(new Runnable() { public void run() { int n = taps; taps = 0; useOwn = false; siren(n); send(n); } }, 900); } });
    cancel.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { stop(); status.setText("Cancelled"); } });
    if (Build.VERSION.SDK_INT >= 23) requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, "android.permission.POST_NOTIFICATIONS"}, 1);
    notifySos();
    if (b == null) handle(getIntent());
  }
  GradientDrawable box(int color, int radius) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(radius); return g; }
  TextView text(String t, int size) { TextView v = new TextView(this); v.setText(t); v.setTextSize(size); v.setTextColor(-1); v.setPadding(0,18,0,12); return v; }
  Button button(String t) { Button v = new Button(this); v.setText(t); v.setTextColor(-1); v.setBackground(box(0xff2a3142, 40)); return v; }
  EditText field(String hint, String value, int type) {
    EditText v = new Ui.Field(this); v.setHint(hint); v.setInputType(type); v.setText(value);
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0,0,0,0); v.setLayoutParams(lp); return v;
  }
  void siren(int n) {
    MediaPlayer m = MediaPlayer.create(this, n == 1 ? R.raw.tap1 : n == 2 ? R.raw.tap2 : R.raw.tap3);
    if (m != null) { m.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { public void onCompletion(MediaPlayer x) { x.release(); } }); m.start(); }
  }
  void person(LinearLayout list, Typeface t, String n, String in, String git) {
    LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
    TextView v = text(n, 17); v.setTypeface(t); row.addView(v, new LinearLayout.LayoutParams(0, -2, 1));
    link(row, "in", in); link(row, "git", git);
    list.addView(row, -1, -2);
  }
  void link(LinearLayout row, String label, final String url) {
    TextView b = text(label, 22); b.setGravity(Gravity.CENTER); b.setPadding(0,0,0,8); b.setTypeface(Typeface.createFromAsset(getAssets(), "r.ttf"));
    glassRed(b); b.setContentDescription(label.equals("in") ? "LinkedIn" : "GitHub");
    b.setOnClickListener(new View.OnClickListener() { public void onClick(View x) {
      try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
      catch (ActivityNotFoundException e) { Toast.makeText(Main.this, "No browser found", Toast.LENGTH_SHORT).show(); }
    } });
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(170, 110); lp.setMargins(20,12,0,12); row.addView(b, lp);
  }
  void glassRed(View v) {
    GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0x40ff5260, 0x14ffffff, 0x26ff1744});
    g.setCornerRadius(100); g.setStroke(3, 0xaaff5260); v.setBackground(g);
  }
  void wide(Button b) {
    glassRed(b); b.setAllCaps(false); b.setTextSize(20); b.setStateListAnimator(null);
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 130); lp.setMargins(0,14,0,14); b.setLayoutParams(lp);
  }
  void font(View v, Typeface t) {
    if (v instanceof TextView) ((TextView) v).setTypeface(t);
    if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) font(((ViewGroup) v).getChildAt(i), t);
  }
  protected void onNewIntent(Intent i) { super.onNewIntent(i); handle(i); }
  protected void onPause() { super.onPause(); save(); }
  void save() {
    SharedPreferences.Editor e = getSharedPreferences("s", 0).edit();
    for (int i = 0; i < 3; i++) e.putString("e" + i, mail[i].getText().toString().trim()).putString("c" + i, ids[i].getText().toString().trim());
    e.putString("name", name.getText().toString().trim()).putString("mine", mine.getText().toString().trim()).putString("msg", msg.getText().toString().trim());
    e.apply();
  }
  void handle(Intent i) {
    if ("ALERT".equals(i.getAction())) {
      Receiver.stopSiren();
      try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(i.getStringExtra("map")))); }
      catch (ActivityNotFoundException e) { status.setText(i.getStringExtra("map")); }
      return;
    }
    if (!"SOS".equals(i.getAction())) return;
    useOwn = false; siren(1); status.setText("Sending in 3 seconds. Tap Cancel to stop");
    queue(new Runnable() { public void run() { send(1); } }, 3000);
  }
  void queue(Runnable r, int ms) { if (pending != null) h.removeCallbacks(pending); pending = r; h.postDelayed(r, ms); }
  void stop() {
    taps = 0; busy = false; h.removeCallbacksAndMessages(null);
    if (listener != null) lm.removeUpdates(listener);
  }
  void send(int n) {
    save();
    final String to = mail[n - 1].getText().toString().trim();
    if (to.isEmpty()) { status.setText("Add email number " + n); return; }
    if (busy) return;
    code = ids[n - 1].getText().toString().trim().toUpperCase();
    try {
      listener = new LocationListener() {
        public void onLocationChanged(Location x) { lm.removeUpdates(this); h.removeCallbacksAndMessages(null); if (useOwn) compose(to, x); else post(to, x); }
        public void onStatusChanged(String s, int a, Bundle c) {}
        public void onProviderEnabled(String s) {}
        public void onProviderDisabled(String s) {}
      };
      boolean any = false;
      for (String pr : new String[]{"gps", "network"})
        if (lm.isProviderEnabled(pr)) { lm.requestLocationUpdates(pr, 0, 0, listener); any = true; }
      if (!any) { status.setText("Turn on Location and try again"); return; }
      busy = true; status.setText("Getting location...");
      h.postDelayed(new Runnable() { public void run() { stop(); status.setText("No location found. Try again near a window"); } }, 20000);
    } catch (SecurityException e) { status.setText("Allow location permission, then try again"); }
  }
  static synchronized void log(Context c, String who, String lat, String lng) {
    SharedPreferences p = c.getSharedPreferences("s", 0);
    String[] old = p.getString("history2", "").split("\n");
    StringBuilder b = new StringBuilder(who.replaceAll("[\\t\\n]", " ") + "\t"
      + new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a").format(new java.util.Date())
      + "\thttps://maps.google.com/?q=" + lat + "," + lng);
    for (int i = 0; i < old.length && i < 9; i++) if (old[i].length() > 0) b.append("\n").append(old[i]);
    p.edit().putString("history2", b.toString()).apply();
  }
  void compose(String to, Location x) {
    busy = false;
    String body = msg.getText() + "\nhttps://maps.google.com/?q=" + x.getLatitude() + "," + x.getLongitude();
    Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + Uri.encode(to) + "?subject=" + Uri.encode("SafeSync emergency alert") + "&body=" + Uri.encode(body)));
    try { startActivity(i); status.setText("Press Send in your email app"); }
    catch (ActivityNotFoundException e) { status.setText("No email app found"); }
  }
  void post(String to, Location x) {
    log(this, "Sent by " + (name.getText().length() > 0 ? name.getText().toString() : "me"), "" + x.getLatitude(), "" + x.getLongitude());
    final String extra = "&m=" + Uri.encode(msg.getText().toString().trim()) + "&name=" + Uri.encode(name.getText().toString().trim()) + "&reply=" + Uri.encode(mine.getText().toString().trim()) + "&code=" + Uri.encode(code);
    status.setText("Sending...");
    new Thread(new Runnable() { public void run() {
      String r;
      try {
        HttpURLConnection c = (HttpURLConnection) new URL(URL_ + "?to=" + URLEncoder.encode(to, "UTF-8") + "&lat=" + x.getLatitude() + "&lng=" + x.getLongitude() + extra).openConnection();
        c.setConnectTimeout(15000); c.setReadTimeout(20000);
        r = new Scanner(c.getInputStream(), "UTF-8").useDelimiter("\\A").next();
        if (r.length() > 100) r = "Server error. Check deployment";
      } catch (Exception e) { r = "Not sent. Check internet"; }
      final String out = r;
      runOnUiThread(new Runnable() { public void run() { busy = false; status.setText(out); } });
    } }).start();
  }
  public void onRequestPermissionsResult(int c, String[] p, int[] g) { notifySos(); }
  void notifySos() {
    NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
    Notification.Builder nb = new Notification.Builder(this);
    try {
      Class<?> ch = Class.forName("android.app.NotificationChannel");
      Object channel = ch.getConstructor(String.class, CharSequence.class, int.class).newInstance("sos", "SOS", 4);
      NotificationManager.class.getMethod("createNotificationChannel", ch).invoke(nm, channel);
      Notification.Builder.class.getMethod("setChannelId", String.class).invoke(nb, "sos");
    } catch (Exception e) { status.setText("Lock screen alert unavailable"); }
    Notification n = nb.setSmallIcon(R.drawable.icon).setContentTitle("SafeSync SOS")
      .setContentText("Tap 1, 2 or 3 times to send").setContentIntent(Widget.sos(this)).setOngoing(true)
      .setVisibility(Notification.VISIBILITY_PUBLIC).setPriority(Notification.PRIORITY_MAX).build();
    nm.notify(1, n);
  }
}
