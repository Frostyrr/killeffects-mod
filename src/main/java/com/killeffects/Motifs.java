package com.killeffects;

import static java.lang.Math.*;

/** Reusable animated models. Each caller controls its own local clock. */
class Motifs extends Canvas {
  void ripple(double u, int color) {
    if (u <= 0 || u >= 1) return;
    ring(.06, 2.5 * u, .065 * (1 - u), color, 1 - u);
    ring(.09, 2.1 * u, .015, WHITE, 1 - u);
    light(0, .2, 0, 1.5 * (1 - u), color, 1 - u);
  }

  void flash(double x, double y, double s) {
    light(x, y, 0, 2 * s, c, .68);
    sprite(61, x, y, 0, 2.3 * s, 1.6 * s, t, WHITE, s);
  }

  void column(double y, double height, double width, int col, double power) {
    sprite(45 + frame, 0, y, 0, width, height, 0, col, power);
    sprite(60, 0, y, 0, width * .32, height, 0, WHITE, power);
  }

  void swarm(
      int tile,
      int count,
      double radius,
      double y,
      double rise,
      double twist,
      double size,
      int color,
      double alpha) {
    for (int i = 0; i < count * (q + 1) / 4 + 1; i++) {
      double u = (t + i * .618) % 1, a = i * 2.4 + twist * u, r = radius * (.4 + .6 * rand(i));
      sprite(
          tile,
          r * cos(a),
          y + rise * u,
          r * sin(a),
          size,
          size * 1.3,
          a,
          color,
          alpha * sin(PI * u));
    }
  }

  void burst(double u, int count, double radius, double gravity, int tile) {
    for (int i = 0; i < count * (q + 1) / 4; i++) {
      double a = i * 2.4,
          r = radius * u * (.4 + rand(i) * .6),
          x = r * cos(a),
          y = 1.5 + r * sin(a) - gravity * u * u,
          z = r * (rand(i + 33) - .5);
      int col = i % 3 == 0 ? b : c;
      sprite(tile, x, y, z, .12, .12, a + u * 5, col, 1 - u);
      line(
          x,
          y,
          z,
          x * .83,
          y - .18 * r * sin(a) + gravity * u * .15,
          z * .83,
          .014,
          col,
          (1 - u) * .9);
    }
  }

  void bolt(double x, double y, double X, double Y, double u, int seed) {
    double px = x, py = y;
    for (int i = 1; i <= 16; i++) {
      double k = min(i / 16., u), j = (rand(seed + i + frame * 17) - .5) * sin(k * PI);
      double nx = x + (X - x) * k + j * .58, ny = y + (Y - y) * k + j * .24;
      line(px, py, 0, nx, ny, 0, .055, c, .48);
      line(px, py, 0, nx, ny, 0, .015, WHITE, .97);
      if (i % 4 == 0) line(nx, ny, 0, nx + j, ny - .38, 0, .012, b, .85);
      px = nx;
      py = ny;
      if (k >= u) break;
    }
    light(px, py, 0, .43, b, 1);
  }

  void seal(double r, double y, int n, double a) {
    ring(y, r, .025, c, .9);
    ring(y, .79 * r, .012, b, .9);
    arc(0, y, 0, r * .68, .014, 0, a, TAU, n, c, 1);
    for (int i = 0; i < n; i++) {
      double k = a + TAU * i / n, x = r * cos(k), z = r * sin(k);
      arc(x, y + .08, z, .14, .015, PI / 2, k, TAU, 3 + i % 4, b, 1);
      line(x, y, z, x * .65, y + .1 + .16 * sin(i + a), z * .65, .018, c, .8);
    }
  }

  void helix(double r, double y, double h, double spins, double a, int col) {
    double x = r * cos(a), z = r * sin(a), v = y;
    for (int i = 1; i <= 48; i++) {
      double u = i / 48., k = a + spins * TAU * u, X = r * cos(k), Z = r * sin(k), Y = y + u * h;
      line(x, v, z, X, Y, Z, .032 * sin(PI * u), col, .9);
      x = X;
      v = Y;
      z = Z;
    }
  }

  void chain(double x, double y, double z, double X, double Y, double Z, double u) {
    for (int i = 0; i < 16 * u; i++) {
      double k = i / 16.;
      arc(
          x + k * (X - x),
          y + k * (Y - y) - .38 * sin(k * PI) * (1 - u),
          z + k * (Z - z),
          .115,
          .024,
          i % 2 == 0 ? 1.4 : .42,
          t * 4,
          TAU,
          8,
          i % 2 == 0 ? c : b,
          1);
    }
  }

  void blade(double x, double y, double a, double s, int col) {
    double u = s * sin(a), v = s * cos(a);
    line(x, y, 0, x + u, y + v, 0, .065 * s, col, 1);
    line(x, y, 0, x + u, y + v, 0, .019 * s, WHITE, .95);
    line(x - .2 * v, y + .2 * u, 0, x + .2 * v, y - .2 * u, 0, .04 * s, b, 1);
    line(x, y, 0, x - .24 * u, y - .24 * v, 0, .036 * s, b, 1);
    light(x + u, y + v, 0, .22 * s, col, .9);
  }

  void slash(double a, double u, double size) {
    double x = cos(a) * size, y = sin(a) * size;
    line(-x, 1.4 - y, 0, x * (2 * u - 1), 1.4 + y * (2 * u - 1), 0, .11, c, .55);
    line(-x, 1.4 - y, 0, x * (2 * u - 1), 1.4 + y * (2 * u - 1), 0, .025, WHITE, 1);
    flash(x * (2 * u - 1), 1.4 + y * (2 * u - 1), .52);
  }

  void wings(double y, double span, double flap) {
    for (int s = -1; s <= 1; s += 2)
      for (int i = 0; i < 16; i++) {
        double f = i / 15.,
            x = s * span * (.42 + .58 * f),
            v = y + span * (.6 * sin(f * 2.4) + flap * f);
        line(x * .18, y, 0, x, v, .4 * f, .035, c, .85);
        gem(x * .83, v - .27, .4 * f, .09, (.23 + .36 * f) * span, i % 3 == 0 ? b : c, .92);
        light(x, v, .4 * f, .18, WHITE, .8);
      }
  }

  void dragon(double u, double radius, double rise) {
    for (int i = 34; i >= 0; i--) {
      double f = i / 34.,
          a = 10 * u - f * 5,
          r = radius * (1 - .46 * f),
          x = r * cos(a),
          y = .3 + rise * u + .45 * sin(a * 2) - .55 * f,
          z = r * sin(a),
          s = .24 * (1 - .86 * f);
      gem(x, y, z, s, s * 1.6, i % 4 == 0 ? b : c, 1);
      light(x, y, z, s * 1.8, c, .55);
      if (i == 0)
        for (int d = -1; d <= 1; d += 2) {
          line(x + d * .09, y, z, x + d * .27, y + .53, z - .2, .044, b, 1);
          light(x + d * .1, y + .06, z + .2, .09, WHITE, 1);
          line(x, y, z, x + d * .52, y - .14, z + .24, .013, c, 1);
        }
    }
  }

  void figure(double x, double y, double size, int col) {
    gem(x, y + size * .7, 0, size * .22, size * .26, col, 1);
    sprite(45 + frame, x, y, 0, .65 * size, .91 * size, 0, col, .95);
    for (int d = -1; d <= 1; d += 2)
      line(x, y + size * .42, 0, x + d * .43 * size, y - .36 * size, 0, .08 * size, col, .95);
  }

  void reaper(double x, double y, double swing) {
    figure(x, y, 1.3, DARK);
    line(x - .58, y - .9, 0, x + .64, y + 1.48, 0, .048, b, 1);
    arc(x + .55, y + .55, 0, 1, .059, PI / 2, 1.5 + swing, 2.2, 24, c, 1);
    for (int d = -1; d <= 1; d += 2) light(x + .1 * d, y + .94, 0, .085, c, 1);
  }

  void bloom(double x, double y, double z, double size, int n, double a) {
    for (int i = 0; i < n; i++) {
      double k = i * TAU / n + a;
      sprite(
          60,
          x + size * .52 * cos(k),
          y + size * .52 * sin(k),
          z,
          size * .63,
          size * .31,
          k,
          i % 2 == 0 ? c : b,
          .95);
    }
    light(x, y, z, size * .4, WHITE, 1);
  }

  void branch(double x, double y, double a, double length, int depth, double growth) {
    double X = x + length * sin(a) * growth, Y = y + length * cos(a) * growth;
    line(x, y, 0, X, Y, 0, .024 * (depth + 1), b, .98);
    if (depth == 0) {
      bloom(X, Y, 0, .24 * growth, 5, a + t);
      return;
    }
    if (growth > .35)
      for (int s = -1; s <= 1; s += 2)
        branch(
            X,
            Y,
            a + s * (.32 + .11 * sin(y + t * 3)),
            length * .72,
            depth - 1,
            clamp((growth - .35) * 1.54));
  }

  void pixel(double x, double y, double z, double s, int col, double a) {
    sprite(63, x, y, z, s, s, 0, col, a);
  }

  void clock(double r, double spin) {
    arc(0, 1.6, 0, r, .032, PI / 2, 0, TAU, 60, c, 1);
    for (int i = 0; i < 12; i++) {
      double a = i * TAU / 12;
      line(
          .84 * r * cos(a), 1.6 + .84 * r * sin(a), 0, r * cos(a), 1.6 + r * sin(a), 0, .028, b, 1);
    }
    for (int i = 1; i <= 2; i++)
      line(
          0,
          1.6,
          0,
          .43 * i * r * cos(spin * i),
          1.6 + .43 * i * r * sin(spin * i),
          0,
          .024,
          WHITE,
          1);
  }
}
