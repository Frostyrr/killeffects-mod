package com.killeffects;

import static com.killeffects.Catalog.*;
import static org.lwjgl.opengl.GL11.*;

import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

final class Browser extends GuiScreen {
  static final int TEXT = 0xfff5f4fc,
      MUTE = 0xffaaaabd,
      PURPLE = 0xffb79bff,
      PANEL = 0xff19191f,
      ACTIVE = 0xff352c4b;
  final Settings settings;
  final Scenes scenes;
  final Library lib = new Library();
  final float[] hover = new float[101];
  int w, h, side = 137, right, cols, rows, cw, ch, size, selected, mouseX, mouseY;
  double zoom, indicator = 55;
  boolean editing, stopped;
  long replay, prev;

  Browser(Settings s, Scenes renderer) {
    settings = s;
    scenes = renderer;
    selected = s.v[9] == 0 ? 2 : s.v[9];
    restart();
  }

  void restart() {
    stopped = false;
    replay = Client.now();
  }

  @Override
  public boolean func_73868_f() {
    return false;
  }

  @Override
  public void func_73866_w_() {
    zoom = Math.min(1, Math.min(field_146294_l / 594., field_146295_m / 352.));
    w = (int) (field_146294_l / zoom);
    h = (int) (field_146295_m / zoom);
    right = w - Math.min(246, Math.max(171, w / 4));
    cols = Math.max(2, (right - side - 14) / 120);
    rows = Math.max(2, (h - 105) / 98);
    cw = (right - side - 14) / cols;
    ch = (h - 105) / rows;
    size = cols * rows;
    lib.move(0, size);
  }

  boolean over(int x, int y, int width, int height) {
    return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
  }

  void box(int x, int y, int width, int height, int col) {
    func_73734_a(x, y, x + width, y + height, col);
  }

  void round(int x, int y, int width, int height, int col) {
    box(x + 2, y, width - 4, height, col);
    box(x, y + 2, 2, height - 4, col);
    box(x + width - 2, y + 2, 2, height - 4, col);
    box(x + 1, y + 1, 1, height - 2, col);
    box(x + width - 2, y + 1, 1, height - 2, col);
  }

  void label(String s, int x, int y, int color) {
    field_146289_q.func_78276_b(s, x, y, color);
  }

  void fit(String s, int x, int y, int width, int color) {
    double f = Math.min(1, width / (double) Math.max(1, field_146289_q.func_78256_a(s)));
    glPushMatrix();
    glTranslated(x, y, 0);
    glScaled(f, f, 1);
    label(s, 0, 0, color);
    glPopMatrix();
  }

  void button(String s, int x, int y, int width, boolean active) {
    boolean hot = over(x, y, width, 21);
    round(
        x,
        y,
        width,
        21,
        active ? (hot ? 0xffa780ff : 0xff8257d6) : (hot ? 0xff403952 : 0xff292930));
    label(s, x + (width - field_146289_q.func_78256_a(s)) / 2, y + 7, TEXT);
  }

  void preview(int id, double time, int x, int y, int width, int height, boolean large) {
    glPushAttrib(GL_ALL_ATTRIB_BITS);
    glPushMatrix();
    try {
      glEnable(GL_SCISSOR_TEST);
      double sx = field_146297_k.field_71443_c * zoom / field_146294_l,
          sy = field_146297_k.field_71440_d * zoom / field_146295_m;
      glScissor(
          (int) (x * sx),
          field_146297_k.field_71440_d - (int) ((y + height) * sy),
          (int) (width * sx),
          (int) (height * sy));
      glDisable(GL_DEPTH_TEST);
      double unit = Math.min(width / 5.4, height / 5.25) * (large ? settings.scale(8) : 1);
      glTranslated(x + width * .5, y + height * .5, 0);
      glScaled(unit, -unit, unit);
      glRotated(15, 1, 0, 0);
      glTranslated(0, -1.72, 0);
      field_146297_k.func_110434_K().func_110577_a(Client.ATLAS);

      scenes.begin(.45, Math.PI / 12, 1, 1);
      try {
        scenes.blend(true);
        scenes.light(0, 1.3, 0, 2.9, ALL[id].primary, .105);
        scenes.ring(0, 1.58, .016, ALL[id].primary, .35);
        scenes.ring(0, 1.67, .009, ALL[id].secondary, .24);
        if (large) {
          for (int i = 0; i < 45; i++) {
            double px = Canvas.rand(i + 5) * 6 - 3, py = Canvas.rand(i + 58) * 5 - .5;
            scenes.light(px, py, -.3, .018 + .034 * Canvas.rand(i + 120), ALL[id].secondary, .46);
          }
          for (int i = -4; i <= 4; i++) {
            scenes.line(i * .58, -.02, -2.5, i * .58, -.02, 2.5, .009, 0xb3b1df, .18);
            scenes.line(-2.5, -.02, i * .58, 2.5, -.02, i * .58, .009, 0xb3b1df, .18);
          }
        }
      } finally {
        scenes.end();
      }
      scenes.draw(
          id, time, Math.PI / 12, large ? settings.quality() : 1, large ? settings.intensity() : 1);
    } finally {
      glPopMatrix();
      glPopAttrib();
    }
  }

  int nav(int i) {
    return i == 10 ? h - 39 : 53 + i * Math.min(27, (h - 103) / 10);
  }

  @Override
  public void func_73863_a(int mx, int my, float partial) {
    long now = Client.now();
    double ease = 1 - Math.exp(-Math.max(1, now - prev) / 85.);
    prev = now;
    mouseX = (int) (mx / zoom);
    mouseY = (int) (my / zoom);
    glPushAttrib(GL_ALL_ATTRIB_BITS);
    glPushMatrix();
    try {
      glScaled(zoom, zoom, 1);
      glDisable(GL_DEPTH_TEST);
      glDisable(GL_LIGHTING);
      box(0, 0, w + 2, h + 2, 0xff101014);
      box(0, 0, side, h, PANEL);
      box(0, 0, w, 40, 0xff15151b);
      box(14, 14, 3, 12, PURPLE);
      label("\u00a7lKill Effects", 24, 16, TEXT);
      round(side + 9, 9, 150, 22, editing ? ACTIVE : 0xff24242d);
      fit(
          lib.query.isEmpty() && !editing ? "Search effects" : lib.query + (editing ? "_" : ""),
          side + 16,
          16,
          136,
          editing ? TEXT : MUTE);
      label("100 effects", side + 171, 16, MUTE);
      fit("Active  " + ALL[settings.v[9]].name, w - 209, 16, 135, TEXT);
      button(settings.v[10] == 1 ? "On" : "Off", w - 58, 9, 46, settings.v[10] == 1);
      indicator += (nav(lib.tab) - indicator) * ease;
      round(7, (int) indicator, side - 14, 21, ACTIVE);
      box(7, (int) indicator + 4, 2, 13, PURPLE);
      for (int i = 0; i < 11; i++)
        fit(
            CATEGORIES[i],
            15,
            nav(i) + 7,
            side - 26,
            i == lib.tab ? PURPLE : over(7, nav(i), side - 14, 21) ? TEXT : MUTE);
      if (lib.tab == 10) {
        options();
        return;
      }
      label(CATEGORIES[lib.tab], side + 10, 54, TEXT);
      button("None", right - 57, 47, 47, settings.v[9] == 0);
      if (lib.count == 0) label("No matches", side + 12, 93, MUTE);
      for (int n = 0; n < size && lib.page * size + n < lib.count; n++) {
        int i = lib.result[lib.page * size + n],
            x = side + 10 + n % cols * cw,
            y = 74 + n / cols * ch;
        boolean hot = over(x, y, cw - 6, ch - 6);
        hover[i] += ((hot ? 1 : 0) - hover[i]) * ease;
        y -= (int) (hover[i] * 3);
        round(x, y, cw - 6, ch - 6, i == selected ? ACTIVE : hot ? 0xff292931 : PANEL);
        int ph = ch - 39;
        round(x + 3, y + 3, cw - 12, ph, 0xff0b0b11);
        preview(
            i,
            hot && !stopped ? (now % ALL[i].millis) / (double) ALL[i].millis : .55,
            x + 3,
            y + 3,
            cw - 12,
            ph,
            false);
        fit(ALL[i].name, x + 7, y + ch - 31, cw - 20, TEXT);
        fit(CATEGORIES[ALL[i].category], x + 7, y + ch - 18, cw - 20, MUTE);
        if (i == settings.v[9]) {
          round(x + cw - 23, y + 7, 11, 11, 0xff8055dc);
          label("*", x + cw - 20, y + 10, TEXT);
        }
      }
      button("<", side + 10, h - 28, 28, false);
      button(">", right - 39, h - 28, 28, false);
      label((lib.page + 1) + " / " + lib.pages(size), (side + right) / 2 - 14, h - 21, MUTE);
      details(now);
    } finally {
      glPopMatrix();
      glPopAttrib();
    }
  }

  void details(long now) {
    int x = right + 10, width = w - right - 20, y = h - 134;
    Catalog entry = ALL[selected];
    box(right, 40, w - right, h - 40, PANEL);
    label("PREVIEW", x, 55, MUTE);
    int bg = settings.v[6];
    round(x, 74, width, y - 83, bg == 0 ? 0xff090912 : bg == 1 ? 0xff303947 : 0xff39243f);
    if (!stopped) {
      double t = ((now - replay) / (double) settings.duration(selected)) % 1.12;
      preview(selected, t, x, 74, width, y - 83, true);
      box(x, y - 11, (int) (width * Math.min(1, t)), 2, PURPLE);
    }
    fit("\u00a7l" + entry.name, x, y, width, TEXT);
    fit(
        CATEGORIES[entry.category] + "  /  " + settings.duration(selected) / 1000f + "s",
        x,
        y + 15,
        width,
        PURPLE);
    field_146289_q.func_78279_b(entry.description, x, y + 32, width, MUTE);
    button(settings.v[9] == selected ? "Equipped" : "Equip", x, h - 63, width, true);
    button("Replay", x, h - 36, width / 2 - 2, false);
    button("Stop", x + width / 2 + 2, h - 36, width / 2 - 2, false);
  }

  int optionY(int i) {
    return 78 + i * Math.min(32, (h - 85) / 10);
  }

  void options() {
    label("Settings", side + 14, 55, TEXT);
    for (int i = 0; i < 10; i++) {
      int y = optionY(i);
      if (i == 9) {
        button("Reset settings", side + 14, y, 116, false);
        continue;
      }
      label(Settings.KEYS[i], side + 14, y + 7, TEXT);
      button(Settings.VALUES[i][settings.v[i]], w - 146, y, 129, false);
    }
  }

  @Override
  protected void func_73864_a(int mx, int my, int key) {
    mouseX = (int) (mx / zoom);
    mouseY = (int) (my / zoom);
    editing = over(side + 9, 9, 150, 22);
    if (editing) {
      if (lib.tab == 10) lib.filter(0, "");
      return;
    }
    if (over(w - 58, 9, 46, 21)) {
      settings.v[10] ^= 1;
      settings.save();
      return;
    }
    for (int i = 0; i < 11; i++)
      if (over(7, nav(i), side - 14, 21)) {
        lib.filter(i, "");
        return;
      }
    if (lib.tab == 10) {
      for (int i = 0; i < 10; i++)
        if (over(i == 9 ? side + 14 : w - 146, optionY(i), i == 9 ? 116 : 129, 21)) {
          settings.change(i, key == 1 ? -1 : 1);
          restart();
          return;
        }
      return;
    }
    if (over(right - 57, 47, 47, 21)) {
      settings.v[9] = 0;
      settings.save();
      return;
    }
    if (over(side + 10, h - 28, 28, 21)) lib.move(-1, size);
    else if (over(right - 39, h - 28, 28, 21)) lib.move(1, size);
    else if (over(right + 10, h - 63, w - right - 20, 21)) {
      settings.v[9] = selected;
      settings.v[10] = 1;
      settings.save();
    } else if (over(right + 10, h - 36, w - right - 20, 21)) {
      if (mouseX < (right + w) / 2) restart();
      else stopped = true;
    } else
      for (int n = 0; n < size && lib.page * size + n < lib.count; n++)
        if (over(side + 10 + n % cols * cw, 74 + n / cols * ch, cw - 6, ch - 6)) {
          selected = lib.result[lib.page * size + n];
          restart();
          return;
        }
  }

  @Override
  public void func_146274_d() {
    super.func_146274_d();
    int wheel = Mouse.getEventDWheel();
    if (wheel != 0) lib.move(wheel < 0 ? 1 : -1, size);
  }

  @Override
  protected void func_73869_a(char ch, int key) {
    if (editing) {
      if (key == Keyboard.KEY_ESCAPE || key == Keyboard.KEY_RETURN) {
        editing = false;
        return;
      }
      if (key == Keyboard.KEY_BACK && !lib.query.isEmpty())
        lib.filter(lib.tab, lib.query.substring(0, lib.query.length() - 1));
      else if (ch >= 32 && ch < 127 && lib.query.length() < 32) lib.filter(lib.tab, lib.query + ch);
    } else super.func_73869_a(ch, key);
  }
}
