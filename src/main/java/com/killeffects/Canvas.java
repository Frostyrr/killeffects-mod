package com.killeffects;

import static java.lang.Math.*;
import static org.lwjgl.opengl.GL11.*;

/** Coordinates are blocks, +Y up. All primitives share a single atlas binding. */
class Canvas {
  static final double TAU = 2 * PI;
  static final int WHITE = 0xfffaff, DARK = 0x130d24;
  double t, fade, tilt, ct, st, opacity;
  int c, b, q, frame;

  static double clamp(double v) {
    return max(0, min(1, v));
  }

  double phase(double a, double z) {
    double u = clamp((t - a) / (z - a));
    return u * u * (3 - 2 * u);
  }

  double pulse(double a, double z) {
    return sin(PI * phase(a, z));
  }

  static double rand(int i) {
    double x = sin(i * 78.233 + 1.73) * 43758.5453;
    return x - floor(x);
  }

  void begin(double time, double pitch, int quality, double power) {
    t = time;
    q = quality;
    tilt = pitch;
    ct = cos(pitch);
    st = -sin(pitch);
    fade = phase(0, .095) * (1 - phase(.77, 1)) * power;
    frame = (int) (time * 45) % 15;
    glPushAttrib(GL_ALL_ATTRIB_BITS);
    glDisable(GL_LIGHTING);
    glDisable(GL_FOG);
    glDisable(GL_ALPHA_TEST);
    glDisable(GL_CULL_FACE);
    glEnable(GL_BLEND);
    glEnable(GL_TEXTURE_2D);
    glDepthMask(false);
    blend(false);
  }

  void blend(boolean add) {
    glBlendFunc(GL_SRC_ALPHA, add ? GL_ONE : GL_ONE_MINUS_SRC_ALPHA);
  }

  void ink(int col, double a) {
    glColor4d(
        (col >> 16 & 255) / 255., (col >> 8 & 255) / 255., (col & 255) / 255., clamp(a * fade));
  }

  void uv(int tile, double u, double v) {
    glTexCoord2d((tile % 8 + .006 + .988 * u) / 8, (tile / 8 + .006 + .988 * v) / 8);
  }

  void point(double x, double y, double z) {
    glVertex3d(x, y, z);
  }

  void flat(int col, double a) {
    ink(col, a);
    uv(63, .5, .5);
  }

  void sprite(
      int tile,
      double x,
      double y,
      double z,
      double w,
      double h,
      double angle,
      int col,
      double alpha) {
    if (alpha <= .001 || w <= 0 || h <= 0) return;
    double u = cos(angle) * w, v = sin(angle) * w, l = -sin(angle) * h, k = cos(angle) * h;
    ink(col, alpha);
    glBegin(GL_QUADS);
    uv(tile, 0, 0);
    point(x - u + l, y + ct * (k - v), z + st * (k - v));
    uv(tile, 1, 0);
    point(x + u + l, y + ct * (k + v), z + st * (k + v));
    uv(tile, 1, 1);
    point(x + u - l, y + ct * (v - k), z + st * (v - k));
    uv(tile, 0, 1);
    point(x - u - l, y - ct * (v + k), z - st * (v + k));
    glEnd();
  }

  void light(double x, double y, double z, double size, int col, double alpha) {
    sprite(60, x, y, z, size, size, 0, col, alpha);
  }

  void line(
      double x, double y, double z, double X, double Y, double Z, double w, int col, double alpha) {
    double dx = X - x,
        dy = (Y - y) * ct + (Z - z) * st,
        s = w / sqrt(.000001 + dx * dx + dy * dy),
        u = -dy * s,
        v = dx * s;
    flat(col, alpha);
    glBegin(GL_QUADS);
    point(x + u, y + v * ct, z + v * st);
    point(X + u, Y + v * ct, Z + v * st);
    point(X - u, Y - v * ct, Z - v * st);
    point(x - u, y - v * ct, z - v * st);
    glEnd();
  }

  void arc(
      double x,
      double y,
      double z,
      double r,
      double w,
      double pitch,
      double start,
      double length,
      int steps,
      int col,
      double alpha) {
    flat(col, alpha);
    glBegin(GL_QUAD_STRIP);
    for (int i = 0; i <= steps; i++) {
      double a = start + length * i / steps,
          u = cos(a),
          v = sin(a) * sin(pitch),
          s = sin(a) * cos(pitch);
      point(x + u * (r - w), y + v * (r - w), z + s * (r - w));
      point(x + u * (r + w), y + v * (r + w), z + s * (r + w));
    }
    glEnd();
  }

  void ring(double y, double r, double w, int col, double alpha) {
    arc(0, y, 0, r, w, 0, 0, TAU, 24 + q * 12, col, alpha);
  }

  void gem(double x, double y, double z, double w, double h, int col, double alpha) {
    for (int side = -1; side <= 1; side += 2) {
      glBegin(GL_TRIANGLE_FAN);
      flat(side > 0 ? WHITE : col, alpha);
      point(x, y + side * h, z);
      for (int i = 0; i <= 5; i++) {
        double a = i * TAU / 5 + t * 5;
        flat(col, alpha * (.7 + .25 * cos(a)));
        point(x + w * cos(a), y, z + w * sin(a));
      }
      glEnd();
    }
  }

  void end() {
    glPopAttrib();
  }
}
