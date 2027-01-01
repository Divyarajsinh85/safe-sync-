package app.safesync;
import android.content.Context;
import android.view.View;
import android.graphics.*;
import android.text.*;
import android.widget.*;
public class Ui {
  static final int BG = 0xff1b1f2a;
  static Paint paint(int color, float blur, float dx, float dy, int shadow) {
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setColor(color);
    if (blur > 0) p.setShadowLayer(blur, dx, dy, shadow);
    return p;
  }
  static class Logo extends ImageView {
    Bitmap icon;
    Logo(Context c) { super(c); icon = BitmapFactory.decodeResource(getResources(), R.drawable.icon); }
    protected void onDraw(Canvas c) {
      float m = getWidth() / 2f, t = (System.currentTimeMillis() % 4000) / 4000f * 6.2832f;
      boolean flash = System.currentTimeMillis() / 450 % 2 == 0;
      int[] color = {flash ? 0xffff1744 : 0x77ff1744, flash ? 0x772979ff : 0xff2979ff, flash ? 0xeeff1744 : 0xee2979ff};
      Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      for (int i = 0; i < 3; i++) {
        double a = t + i * 2.0944;
        float x = m + (float) Math.cos(a) * m * .2f, y = m + (float) Math.sin(a) * m * .2f, r = m * (.72f + .07f * (float) Math.sin(2 * t + i));
        p.setShader(new RadialGradient(x, y, r, new int[]{color[i], color[i], color[i] & 0x00ffffff}, new float[]{0, .55f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
      }
      float r = m * .56f;
      c.drawCircle(m, m, r, paint(-1, 0, 0, 0, 0));
      float in = r * .82f;
      c.drawBitmap(icon, null, new RectF(m - in, m - in, m + in, m + in), new Paint(Paint.FILTER_BITMAP_FLAG));
      postInvalidateDelayed(33);
    }
  }
  static class Sos extends Button {
    Sos(Context c) { super(c); setLayerType(LAYER_TYPE_SOFTWARE, null); setBackground(null); setStateListAnimator(null); }
    protected void drawableStateChanged() { super.drawableStateChanged(); invalidate(); }
    protected void onDraw(Canvas c) {
      float m = getWidth() / 2f, r = m * .70f;
      boolean down = isPressed();
      float d = down ? 6 : 22, blur = down ? 12 : 42;
      c.drawCircle(m, m, r + 24, paint(BG, blur, -d, -d, 0xff343b4f));
      c.drawCircle(m, m, r + 24, paint(BG, blur, d, d, 0xff07090d));
      Paint red = paint(-1, down ? 60 : 24, 0, 0, down ? 0xffff1744 : 0x99ff1744);
      red.setShader(new LinearGradient(m - r, m - r, m + r, m + r, down ? 0xff9b0018 : 0xffff5260, down ? 0xffe0152f : 0xffb3001b, Shader.TileMode.CLAMP));
      c.drawCircle(m, m, down ? r - 8 : r, red);
      Paint t = paint(-1, 6, 3, 3, 0x88000000); t.setTextSize(r * .55f); t.setTextAlign(Paint.Align.CENTER); t.setFakeBoldText(true); t.setTypeface(Typeface.createFromAsset(getContext().getAssets(), "r.ttf"));
      c.drawText("SOS", m, m - (t.ascent() + t.descent()) / 2, t);
    }
  }
  static class Field extends EditText {
    Field(Context c) {
      super(c); setLayerType(LAYER_TYPE_SOFTWARE, null); setBackground(null);
      setTextColor(-1); setHintTextColor(0xff8b93a7); setPadding(48, 48, 48, 48);
      addTextChangedListener(new TextWatcher() {
        public void beforeTextChanged(CharSequence s, int a, int b, int d) {}
        public void afterTextChanged(Editable s) {}
        public void onTextChanged(CharSequence s, int a, int b, int d) {
          if (hasFocus()) { setScaleX(1.03f); setScaleY(1.03f); animate().scaleX(1).scaleY(1).setDuration(160); }
        }
      });
    }
    protected void onDraw(Canvas c) {
      RectF box = new RectF(getScrollX() + 16, getScrollY() + 16, getScrollX() + getWidth() - 16, getScrollY() + getHeight() - 16);
      if (hasFocus()) c.drawRoundRect(box, 36, 36, paint(0xff232938, 16, 0, 0, 0xffff1744));
      else {
        c.drawRoundRect(box, 36, 36, paint(0xff232938, 12, -6, -6, 0xff30374a));
        c.drawRoundRect(box, 36, 36, paint(0xff232938, 12, 6, 6, 0xff0a0c11));
      }
      super.onDraw(c);
    }
  }
  static class Title extends View {
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    Title(Context c) { super(c); p.setTypeface(Typeface.createFromAsset(c.getAssets(), "r.ttf")); }
    protected void onDraw(Canvas c) {
      String s = "SafeSync"; long now = System.currentTimeMillis();
      float w = getWidth(), h = getHeight(), t = (now % 4000) / 4000f * 6.2832f;
      boolean flash = now / 450 % 2 == 0;
      int[] color = {flash ? 0xaaff1744 : 0x33ff1744, flash ? 0x332979ff : 0xaa2979ff, flash ? 0x77ff1744 : 0x772979ff};
      for (int i = 0; i < 3; i++) {
        float x = w / 2 + (float) Math.cos(t + i * 2.0944) * h * .6f, y = h / 2 + (float) Math.sin(t + i * 2.0944) * h * .1f, r = h * .6f;
        p.setShader(new RadialGradient(x, y, r, color[i], color[i] & 0x00ffffff, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
      }
      p.setShader(null); p.setColor(-1); p.setTextSize(h * .46f);
      float x = (w - p.measureText(s)) / 2, base = h * .62f, frac = (now % 350) / 350f;
      int on = (int) (now / 350 % s.length());
      float barX = 0, barW = 0;
      for (int i = 0; i < s.length(); i++) {
        String ch = s.substring(i, i + 1); float cw = p.measureText(ch);
        float lift = i == on ? (float) Math.sin(Math.PI * frac) * h * .1f : 0;
        c.drawText(ch, x, base - lift, p);
        c.drawCircle(x + cw / 2, base + h * .2f, 4, p);
        if (i == on) { barX = x; barW = cw; }
        x += cw;
      }
      p.setColor(flash ? 0xffff1744 : 0xff2979ff);
      float jump = (float) Math.sin(Math.PI * frac) * h * .08f, y = base + h * .2f - jump;
      c.drawRoundRect(new RectF(barX, y - 5, barX + barW, y + 5), 5, 5, p);
      postInvalidateDelayed(16);
    }
  }
  static class Share extends View {
    int res = R.drawable.plane;
    Share(Context c, int r) { this(c); res = r; }
    Share(Context c) { super(c); setLayerType(LAYER_TYPE_SOFTWARE, null); setClickable(true); }
    protected void drawableStateChanged() { super.drawableStateChanged(); invalidate(); }
    protected void onDraw(Canvas c) {
      float w = getWidth(), d = isPressed() ? 2 : 7;
      RectF box = new RectF(18, 18, w - 18, w - 18);
      c.drawRoundRect(box, 30, 30, paint(0xff232938, 14, -d, -d, 0xff3a4358));
      c.drawRoundRect(box, 30, 30, paint(0xff232938, 14, d, d, 0xff07090d));
      android.graphics.drawable.Drawable icon = getContext().getDrawable(res);
      int in = (int) (w * .28f); icon.setBounds(in, in, (int) w - in, (int) w - in); icon.draw(c);
    }
  }
}
