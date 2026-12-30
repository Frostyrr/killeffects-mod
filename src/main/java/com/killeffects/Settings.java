package com.killeffects;

import java.io.*;
import java.util.Properties;

final class Settings {
  static final String[] KEYS = {
    "Duration",
    "Effect scale",
    "Quality",
    "Intensity",
    "Simultaneous effects",
    "Sound",
    "Preview background",
    "Performance mode",
    "Preview scale",
    "Equipped",
    "Enabled"
  };
  static final String[][] VALUES = {
    {"0.5x", "0.75x", "1x", "1.25x", "1.5x", "2x"},
    {"0.6x", "0.8x", "1x", "1.2x", "1.4x"},
    {"Low", "Medium", "High"},
    {"40%", "65%", "85%", "100%"},
    {"1", "2", "3", "4", "5", "6", "7", "8"},
    {"Off", "On"},
    {"Midnight", "Slate", "Dusk"},
    {"Off", "On"},
    {"0.6x", "0.8x", "1x", "1.2x", "1.4x"}
  };
  private static final int[] DEFAULT = {2, 2, 2, 3, 3, 1, 0, 0, 2, 2, 1};
  final int[] v = DEFAULT.clone();
  final File file;

  Settings(File f) {
    file = f;
    if (!f.exists()) return;
    Properties p = new Properties();
    try (InputStream in = new FileInputStream(f)) {
      p.load(in);
      for (int i = 0; i < v.length; i++) {
        try {
          int x = Integer.parseInt(p.getProperty(KEYS[i], ""));
          if (x >= 0 && x < (i == 9 ? 101 : i == 10 ? 2 : VALUES[i].length)) v[i] = x;
        } catch (NumberFormatException ignored) {
        }
      }
    } catch (IOException | IllegalArgumentException ex) {
      ex.printStackTrace();
    }
  }

  void save() {
    Properties p = new Properties();
    for (int i = 0; i < v.length; i++) p.setProperty(KEYS[i], "" + v[i]);
    try (OutputStream out = new FileOutputStream(file)) {
      p.store(out, "Kill Effects");
    } catch (IOException ex) {
      ex.printStackTrace();
    }
  }

  void change(int index, int step) {
    if (index == 9) System.arraycopy(DEFAULT, 0, v, 0, 9);
    else v[index] = (v[index] + step + VALUES[index].length) % VALUES[index].length;
    save();
  }

  boolean enabled() {
    return v[10] == 1 && v[9] > 0;
  }

  int limit() {
    return Math.min(v[4] + 1, v[7] == 1 ? 2 : 8);
  }

  int quality() {
    return v[7] == 1 ? 1 : v[2] + 1;
  }

  double intensity() {
    return v[3] == 0 ? .4 : v[3] == 1 ? .65 : v[3] == 2 ? .85 : 1;
  }

  int duration(int id) {
    return Catalog.ALL[id].millis * (v[0] == 5 ? 8 : v[0] + 2) / 4;
  }

  double scale(int index) {
    return .6 + .2 * v[index];
  }
}
