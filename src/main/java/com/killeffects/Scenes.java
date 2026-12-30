package com.killeffects;

import static java.lang.Math.*;
import static org.lwjgl.opengl.GL11.*;

final class Scenes extends Motifs {
  // Approach, impact, exit, peak and remaining scale.
  double A, H, E, P, R;

  void draw(int id, double time, double pitch, int quality, double power) {
    if (id < 1 || time < 0 || time >= 1) return;
    Catalog entry = Catalog.ALL[id];
    c = entry.primary;
    b = entry.secondary;
    glPushMatrix();
    begin(time, pitch, quality, power);
    try {
      A = phase(0, .4);
      H = phase(.37, .73);
      E = phase(.63, .97);
      P = pulse(.24, .85);
      R = 1 - phase(.46, .91);
      switch (entry.category) {
        case 1:
          group1(id);
          break;
        case 2:
          group2(id);
          break;
        case 3:
          group3(id);
          break;
        case 4:
          group4(id);
          break;
        case 5:
          group5(id);
          break;
        case 6:
          group6(id);
          break;
        case 7:
          group7(id);
          break;
        case 8:
          group8(id);
          break;
        case 9:
          group9(id);
          break;
      }
      blend(true);
      light(0, .13, 0, .9 * A, c, .28 * R);
      if (q > 1) swarm(61, 12, 1.55, 0, 2, 2, .071, b, P * .82);
    } finally {
      end();
      glPopMatrix();
    }
  }

  void group1(int id) {
    switch (id) {
      case 1:
        { // Smoke
          ripple(A, c);
          for (int i = 0; i < 12; i++) {
            double u = clamp(t * 1.4 - i * .04);
            sprite(
                frame,
                cos(i * 2.4) * u,
                2.7 * u,
                sin(i) * u,
                .2 + u,
                .36 + u,
                i + u,
                c,
                .85 * (1 - u));
          }
          ring(.25 + H * 2, .25 + .7 * H, .035, b, P);
          break;
        }
      case 2:
        { // Lightning
          flash(0, 3.8, pulse(0, .37));
          if (t < .61) bolt(.3, 4.2, 0, .1, phase(.2, .42), 2);
          ripple(H, b);
          for (int i = 0; i < 5 && H > 0; i++) bolt(0, .1, cos(i * 4) * 1.6, .2 + rand(i), P, i);
          break;
        }
      case 3:
        { // Firework
          if (t < .4) {
            column(1.65 * A, 1.65 * A, .18, b, 1);
            flash(0, A * 3.3, .38);
          } else {
            glTranslated(0, 1.8 - H, 0);
            burst(H, 68, 2.3, 1, 61);
            arc(0, 1.5, 0, H * 1.4, .026, 1.3, t * 3, TAU, 10, b, 1 - E);
            burst(E, 40, 1.2, .7, 60);
          }
          break;
        }
      case 4:
        { // Flames
          for (int i = 0; i < 7; i++) {
            double a = i * TAU / 7 + t * 5;
            sprite(
                45 + frame,
                cos(a) * A * .6,
                .7 + P * .5,
                sin(a) * .6,
                .5,
                .7 + P,
                .25 * sin(a),
                i % 2 == 0 ? c : b,
                .82);
          }
          helix(.64 * R, 0, 3 * H, 2, t * 9, b);
          swarm(61, 32, .9, 0, 3, 4, .09, b, H);
          break;
        }
      case 5:
        { // Blood
          gem(0, 1.5, 0, .31 * A * R, .55 * A * R, c, 1);
          burst(H, 45, 1.5, 2.3, 60);
          for (int i = 1; i < 6; i++) ring(.025, i * .24 * E, .12 * E, c, .72);
          break;
        }
      case 6:
        { // Hearts
          for (int d = -1; d <= 1; d += 2)
            sprite(
                62,
                d * cos(t * 5) * .65,
                .4 + 2 * A,
                sin(t * 5) * d,
                .49 * R,
                .49 * R,
                d * .21,
                c,
                1);
          flash(0, 2.4, P);
          swarm(62, 25, 1.5, .25, 3, 4, .16, b, H);
          break;
        }
      case 7:
        { // Magic
          seal(1.35 * A, .06, 8, 6 * t);
          swarm(61, 32, 1.3, .1, 2, 12, .16, b, 1);
          column(2 * H, 2 * H, .65 * P, c, 1);
          ripple(E, b);
          break;
        }
      case 8:
        { // Soul
          figure(0, 1, .92 * R, c);
          figure(.53 * sin(t * 7) * H, 1 + 2.4 * H, .82, b);
          helix(.38, .1, 3 * H, 2, -8 * t, c);
          light(0, .7, 0, R, c, .65);
          break;
        }
    }
  }

  void group2(int id) {
    switch (id) {
      case 9:
        { // Inferno
          for (int i = 0; i < 12; i++) {
            double a = i * TAU / 12, r = 1.6 * (1 - H);
            sprite(45 + frame, r * cos(a), A, r * sin(a), .44, A * 1.3, 0, c, .8);
          }
          column(2, 2, 1.5 * P, b, H);
          ripple(E, c);
          swarm(61, 45, 1.4, 0, 4, 3, .08, b, H);
          break;
        }
      case 10:
        { // Frostbite
          for (int i = 0; i < 13; i++) {
            double a = i * 2.4, h = phase(.02 * i, .32 + .02 * i) * (.45 + rand(i)) * R;
            gem(cos(a) * (1 + E), h, sin(a), .31, h, c, .9);
          }
          arc(0, 1.4, 0, A * R, .04, 1.5, t, TAU, 6, b, 1);
          burst(E, 28, 2, .5, 61);
          break;
        }
      case 11:
        { // Thunderstorm
          for (int i = -1; i <= 1; i++) {
            sprite(frame, i, 3.6, 0, 1.4, .64, t, DARK, .9);
            double u = phase(.25 + i * .17, .48 + i * .17);
            if (u > 0 && u < 1) bolt(i, 3.6, i * .7, 0, min(1, u * 2), i);
            light(i * .7, .1, 0, u, b, sin(PI * u));
          }
          ripple(E, c);
          break;
        }
      case 12:
        { // Tornado
          for (int i = 0; i < 24; i++) {
            double u = (i / 24. + t) % 1, r = (.14 + 1.2 * u) * A;
            arc(
                .43 * sin(t * 6) * u,
                3.6 * u,
                0,
                r,
                .065,
                .15 * sin(i),
                14 * t + i,
                4,
                24,
                i % 3 == 0 ? b : c,
                .66);
            gem(r * cos(i + t * 12), 3 * u, r * sin(i + t * 12), .08, .09, b, H);
          }
          ripple(E, c);
          break;
        }
      case 13:
        { // Tsunami
          for (int i = 0; i < 24; i++) {
            double a = i * .108 * A,
                x = 2.4 * H - 1.4 + cos(a) * 1.24,
                y = (1 + sin(a)) * A * (1 - E);
            for (int j = -2; j <= 2; j++) light(x, y, j * .55, .72, i > 19 ? b : c, .8);
          }
          swarm(60, 55, 2, 0, 1, 2, .2, b, E);
          ripple(E, b);
          break;
        }
      case 14:
        { // Earthquake
          for (int i = 0; i < 9; i++) {
            double a = i * 2.4, r = 2 * A;
            line(0, .04, 0, r * cos(a), .04, r * sin(a), .037, b, 1);
            gem(r * cos(a), P * rand(i) * 1.7, r * sin(a), .32, .46, c, 1);
          }
          sprite(frame, 0, .3, 0, 2, H, 0, b, .5);
          break;
        }
      case 15:
        { // Meteor Shower
          for (int i = 0; i < 5; i++) {
            double u = phase(.11 * i, .37 + .11 * i), x = i * .7 - 1.4;
            glPushMatrix();
            glTranslated(x, 0, sin(i));
            if (u < 1) {
              gem(1 - u, 4 - 4 * u, 0, .2, .24, c, 1);
              sprite(45 + frame, 1.2 - u, 4.6 - 4 * u, 0, .38, 1, -.27, b, 1);
            }
            ripple(phase(.37 + .11 * i, .56 + .11 * i), c);
            glPopMatrix();
          }
          break;
        }
      case 16:
        { // Crystal Explosion
          gem(0, 1.4, 0, A * R, A * 1.5 * R, b, .84);
          for (int i = 0; i < 16; i++) {
            double a = i * 2.4 + t * 3;
            gem(2 * H * cos(a), 1.4 + H * (rand(i) * 3 - 1.4), 2 * H * sin(a), .17, .51 * R, c, H);
          }
          flash(0, 1.4, P);
          break;
        }
      case 17:
        { // Solar Flare
          light(0, 1.6, 0, 1.4 * A, b, 1);
          sprite(30 + frame, 0, 1.6, 0, 2 * A, 2 * A, t, c, 1);
          for (int i = 0; i < 9; i++)
            arc(cos(i * 2.4), 1.6 + sin(i * 2.4), 0, H, .04, i, 5 * t, 4, 28, b, P);
          flash(0, 1.6, E);
          break;
        }
      case 18:
        { // Blizzard
          for (int i = 0; i < 6; i++) {
            double a = i * PI / 3 + t;
            line(0, 1.6, 0, 1.3 * A * cos(a), 1.6 + 1.3 * A * sin(a), 0, .04, c, R);
            gem(A * cos(a), 1.6 + A * sin(a), 0, .14, .3, b, R);
          }
          swarm(61, 105, 2, 3.9, -4, 7, .11, c, H);
          ring(.1, H * 2, .09, b, H);
          break;
        }
      case 19:
        { // Sandstorm
          for (int i = 0; i < 8; i++)
            sprite(
                frame, 3 * t - 1.5 + cos(i * 4), .6 + rand(i), sin(i), 1.4, A + .4, t + i, c, .6);
          for (int i = 0; i < 3; i++) helix(1.7 * R, .2 * i, 2 * A, 1.4, t * 14 + i, b);
          swarm(63, 75, 2, .2, 2, 12, .044, b, H);
          break;
        }
      case 20:
        { // Volcanic Eruption
          for (int i = 0; i < 16; i++)
            ring(.055 * i * A, 1.33 - i * .064, .086, i % 4 == 0 ? c : DARK, 1);
          column(1.9, 1.6, P, b, 1);
          burst(H, 56, 2.1, 1.4, 45 + frame);
          sprite(frame, 0, 3.1, 0, H * 2, H, t, c, .6);
          break;
        }
    }
  }

  void group3(int id) {
    switch (id) {
      case 21:
        { // Arcane Circle
          seal(1.6 * A, .08, 12, t * 4);
          seal(.84 * A, .15 + H * 1.9, 6, -t * 6);
          for (int i = 0; i < 6; i++)
            line(
                .84 * cos(i * PI / 3),
                .1,
                .84 * sin(i * PI / 3),
                .84 * cos(i * PI / 3),
                2 * H,
                .84 * sin(i * PI / 3),
                .014,
                b,
                P);
          ripple(E, c);
          break;
        }
      case 22:
        { // Rune Awakening
          for (int i = 0; i < 7; i++) {
            double a = i * TAU / 7,
                x = 1.32 * cos(a),
                z = 1.32 * sin(a),
                u = phase(i * .04, .35 + i * .04);
            gem(x, u, z, .31, u, DARK, 1);
            arc(x, u * 1.4 + E, z + .25, .21, .029, PI / 2, a + H * PI, TAU, 3 + i % 4, b, u);
          }
          flash(0, 1, P);
          break;
        }
      case 23:
        { // Spellbound
          for (int i = 0; i < 2; i++)
            helix(1.5 - .98 * H, .1, 2.8 * A, 3, i * PI + 7 * t, i == 0 ? c : b);
          gem(0, 1.4, 0, H * .5, H, b, 1);
          burst(E, 22, 1.6, 0, 61);
          break;
        }
      case 24:
        { // Mystic Portal
          sprite(15 + frame, 0, 1.65, 0, 1.55 * A * R, 2 * A, t * 4, c, 1);
          for (int i = 0; i < 5; i++)
            arc(0, 1.65, -i * .2, A * R * (1.46 - i * .16), .034, 1.57, t * 6 + i, 5, 42, b, 1);
          swarm(61, 55, R * 2, 0, 3, -12, .1, b, H);
          break;
        }
      case 25:
        { // Enchanted Chains
          for (int i = 0; i < 4; i++)
            chain(i % 2 == 0 ? -1.9 : 1.9, i < 2 ? 0 : 3, 0, 0, 1.5, 0, A);
          arc(0, 1.5, 0, .44 * H, .057, 1.57, t * 8, TAU, 6, b, 1);
          gem(0, 1.5, 0, .21 * H, .33 * H, c, 1);
          burst(E, 20, 1, .6, 61);
          break;
        }
      case 26:
        { // Astral Projection
          seal(A, .1, 5, t);
          for (int i = -1; i <= 1; i++) {
            figure(i * H, 1 + H * (2 - abs(i)), .74, i == 0 ? b : c);
            line(0, 0, 0, i * H, 1 + H * (2 - abs(i)), 0, .016, b, R);
          }
          flash(0, 2, P);
          break;
        }
      case 27:
        { // Magical Constellation
          double x = 0, y = 1;
          for (int i = 0; i < 12; i++) {
            double X = (rand(i) - .5) * (3 + E),
                Y = .35 + rand(i + 15) * 3 + E,
                u = phase(i * .04, i * .04 + .14);
            line(x, y, 0, x + (X - x) * u, y + (Y - y) * u, 0, .014, c, R);
            sprite(61, X, Y, 0, .36, .36, t, b, u);
            x = X;
            y = Y;
          }
          arc(0, 1.7, 0, 1.72 * H, .014, 1.57, t, TAU, 64, c, P);
          break;
        }
      case 28:
        { // Energy Prison
          for (int i = 0; i < 6; i++) {
            double a = i * PI / 3, r = 1.25 * R;
            line(r * cos(a), 0, r * sin(a), r * cos(a), 3 * A, r * sin(a), .052, b, 1);
          }
          for (int i = 0; i <= 3; i++) arc(0, i * A, 0, 1.25 * R, .03, 0, 0, TAU, 6, c, 1);
          flash(0, 1.5, E);
          break;
        }
      case 29:
        { // Phantom Hands
          for (int d = -1; d <= 1; d += 2) {
            double x = d * (1.9 - 1.32 * A);
            gem(x, 1, 0, .4, .47, c, 1);
            for (int i = 0; i < 5; i++) {
              double X = x + d * (i - 2) * .18, Y = 1.56 + .28 * sin(i * .8);
              line(x, 1, 0, X, Y, 0, .054, c, 1);
              line(X, Y, 0, X - d * .48 * H, Y + .37 * R, 0, .047, b, 1);
            }
          }
          flash(0, 1.6, P);
          swarm(60, 24, .5, 1, 2, 5, .13, b, E);
          break;
        }
      case 30:
        { // Arcane Collapse
          for (int i = 0; i < 4; i++)
            seal((1.6 - i * .3) * R, 1.5 + (i - 1.5) * A * R, 5 + i, t * (i + 2));
          flash(0, 1.5, E);
          ripple(E, c);
          break;
        }
      case 31:
        { // Spell Explosion
          sprite(15 + frame, 0, 1.55, 0, A * R, A * R, t, c, 1);
          for (int i = 0; i < 5; i++) {
            double a = i * TAU / 5;
            glPushMatrix();
            glTranslated(1.4 * H * cos(a), 1.4 * H * sin(a), 0);
            flash(0, 1.5, .35 * H);
            burst(E, 12, .7, .23, 61);
            glPopMatrix();
          }
          break;
        }
      case 32:
        { // Ancient Summoning
          seal(1.7 * A, .09, 9, -4 * t);
          figure(0, 2 * H, 1.5 * H, c);
          for (int d = -1; d <= 1; d += 2) {
            gem(d * 1.32, A, 0, .32, 1.2 * A, b, 1);
            line(d * .24, 2.7 * H, 0, d * .61, 3.65 * H, 0, .08, b, H);
          }
          ripple(E, b);
          break;
        }
    }
  }

  void group4(int id) {
    switch (id) {
      case 33:
        { // Black Hole
          sprite(15 + frame, 0, 1.6, 0, 2 * A, 2 * A, t * 6, c, 1);
          arc(0, 1.6, 0, 1.7 * A, .096, .32, t, TAU, 60, b, 1);
          swarm(61, 58, 2 * R, 1, 1, 16, .14, b, 1);
          light(0, 1.6, 0, 1.34 * A * R, DARK, 1);
          flash(0, 1.6, E * .5);
          break;
        }
      case 34:
        { // Void Collapse
          for (int i = 0; i < 8; i++)
            arc(
                0,
                1.5,
                0,
                (1.72 - i * .12) * R,
                .06,
                i * .32 + t,
                t * 3,
                TAU,
                4,
                i % 2 == 0 ? DARK : c,
                A);
          column(1.5, 1.7, E * .37, b, 1);
          ripple(E, c);
          break;
        }
      case 35:
        { // Shadow Reaper
          sprite(frame, 0, 1, 0, 2, A, 0, DARK, 1);
          reaper(-1.7 + 1.7 * A, 1.25, -H * 3);
          if (H > 0) slash(-.68, H, 1.65);
          swarm(60, 30, 1, 1, -1, 7, .2, c, E);
          break;
        }
      case 36:
        { // Dark Dimension
          for (int i = 0; i < 14; i++) {
            double u = (i / 14. + t) % 1;
            arc(
                0,
                1.65,
                u * 3 - 2,
                .1 + 1.8 * u,
                .052,
                1.57,
                t * 4 + u * PI,
                TAU,
                4,
                i % 3 == 0 ? b : c,
                sin(PI * u));
          }
          sprite(15 + frame, 0, 1.65, 0, H, H, -t, DARK, 1);
          burst(E, 20, 2, 0, 63);
          break;
        }
      case 37:
        { // Abyssal Chains
          ring(.1, 1.3 * A, .15, c, 1);
          for (int i = 0; i < 5; i++) {
            double a = i * TAU / 5 + t * 4;
            chain(1.5 * cos(a), .1, 1.5 * sin(a), 0, 2.6 * R, 0, A);
          }
          figure(0, 2 * R, .75 * R, b);
          sprite(30 + frame, 0, .1, 0, 2, .28, 0, c, H);
          break;
        }
      case 38:
        { // Soul Consumption
          for (int i = 0; i < 6; i++) {
            double a = i * TAU / 6 + 6 * t;
            figure(1.65 * R * cos(a), 1.46 + R * sin(a), .48 * R, c);
          }
          sprite(15 + frame, 0, 1.46, 0, A, A, -5 * t, b, 1);
          gem(0, 1.46, 0, .45 * E, .66 * E, c, 1);
          break;
        }
      case 39:
        { // Phantom Disintegration
          figure(0, 1 + H, 1.18 * R, c);
          for (int i = 0; i < 48; i++) {
            double u = phase(.12 + rand(i) * .48, .96);
            gem((rand(i + 4) - .5) * u * 4, rand(i) * 2 + u, sin(i) * u, .075, .14, b, u);
          }
          helix(.76, 0, H * 3, 2, 5 * t, c);
          break;
        }
      case 40:
        { // Crimson Eclipse
          sprite(30 + frame, 0, 2, 0, 1.95 * A, 1.95 * A, t, c, 1);
          light(0, 2, 0, 1.43, b, .8);
          light(2 - 2 * phase(0, .55), 2, 0, 1.59, DARK, 1);
          ring(.1, H * 2, .063, c, 1);
          swarm(60, 40, 1.6, 2, -2, 1, .11, c, E);
          break;
        }
      case 41:
        { // Nightmare
          for (int d = -1; d <= 1; d += 2)
            arc(0, 2, 0, 1.15 * A, .07, 1.57, d * .25, d * 2.64, 32, c, 1);
          gem(0, 2, 0, .22 * P, .88 * P, b, 1);
          for (int i = 0; i < 11; i++)
            gem((i - 5) * .2, .61 + .013 * (i - 5) * (i - 5), 0, .11, .29 * H, c, 1);
          break;
        }
      case 42:
        { // Darkness Rising
          for (int i = 0; i < 18; i++) {
            double a = i * 2.4, h = A * (1 + rand(i) * 2);
            line(1.6 * cos(a), 0, 1.6 * sin(a), R * cos(a), h, R * sin(a), .095, DARK, 1);
            gem(R * cos(a), h, R * sin(a), .14, .56, c, 1);
          }
          column(1.6, 1.5, .6, b, E);
          break;
        }
      case 43:
        { // Void Corruption
          for (int i = 0; i < 10; i++) {
            double a = i * 2.4;
            for (int j = 1; j < 8; j++) {
              double r = j * .29, u = phase(j * .055, j * .055 + .25);
              gem(
                  r * cos(a + r),
                  .14,
                  r * sin(a + r),
                  .16 * u,
                  u * (.25 + .23 * sin(j + 14 * t)),
                  j % 3 == 0 ? c : b,
                  1);
            }
          }
          ripple(E, c);
          break;
        }
      case 44:
        { // Nether Rift
          for (int d = -1; d <= 1; d += 2) {
            double x = .72 * d * P;
            bolt(x, 0, x, 3.6, A, d);
          }
          column(1.7, 2, 1.25 * P, c, 1);
          swarm(45 + frame, 32, 1, 0, 3, 2, .18, b, H);
          ripple(E, c);
          break;
        }
    }
  }

  void group5(int id) {
    switch (id) {
      case 45:
        { // Dragon Slash
          dragon(A, 1.36, 1.6);
          if (H > 0) slash(.6, H, 2);
          arc(0, 1.4, 0, 1.8, .055, .9, 5 * t, 4 * H, 40, b, R);
          burst(E, 20, 2, 1, 61);
          break;
        }
      case 46:
        { // Cross Slash
          slash(.7, A, 2);
          c = b;
          if (H > 0) slash(-.7, H, 2);
          flash(0, 1.4, P);
          ripple(E, b);
          break;
        }
      case 47:
        { // Dimension Cut
          slash(0, A, 2.15);
          for (int d = -1; d <= 1; d += 2) {
            double y = 1.4 + d * .73 * H;
            line(-2, y, 0, 2, y, 0, .029, c, 1);
            sprite(15 + frame, 0, y, 0, 2, .64 * H, t, b, .63);
          }
          swarm(63, 32, 2, 1, 1, 1, .08, c, E);
          break;
        }
      case 48:
        { // Thousand Blades
          for (int i = 0; i < 28; i++) {
            double a = i * TAU / 28 + t * 2, u = phase(.19 + i * .015, .42 + i * .015);
            blade(
                (1.83 - u) * sin(a),
                1.55 + (1.83 - u) * cos(a),
                PI + a,
                .75 * A,
                i % 2 == 0 ? c : b);
          }
          flash(0, 1.55, E);
          break;
        }
      case 49:
        { // Final Strike
          seal(1.2 * A, .08, 4, t);
          blade(0, 3.94 - 2.42 * H, PI, 1.48, b);
          ripple(E, c);
          for (int i = 0; i < 7; i++) gem((i - 3) * .4, P * .6, 0, .13, P * rand(i), c, H);
          break;
        }
      case 50:
        { // Energy Beam
          flash(-1.6, 1.44, A * R);
          sprite(45 + frame, 2 * H - 1.6, 1.44, 0, .55 * P, 2.5 * H, PI / 2, c, 1);
          line(-1.6, 1.44, 0, 4 * H - 1.6, 1.44, 0, .061, b, P);
          flash(1.7, 1.44, E);
          break;
        }
      case 51:
        { // Rising Dragon
          ring(.1, A, .08, b, 1);
          dragon(phase(.05, .93), .85, 3.3);
          helix(.85, 0, 3.2 * H, 2, 8 * t, c);
          swarm(61, 34, 1, 0, 4, 7, .1, b, E);
          break;
        }
      case 52:
        { // Phantom Dash
          for (int i = 5; i >= 0; i--) {
            double u = phase(i * .05, .46 + i * .05);
            figure(4 * u - 2, .94 + .5 * sin(PI * u), .75 - i * .08, i == 0 ? b : c);
          }
          slash(.12, H, 2);
          burst(E, 22, 1.2, .6, 60);
          break;
        }
      case 53:
        { // Sword Impact
          blade(-.86, 3.9 - 2.35 * A, 2.63, 1.73, c);
          ripple(H, b);
          for (int i = 0; i < 17; i++) {
            double a = i * 2.4;
            gem(1.7 * H * cos(a), P * rand(i), 1.7 * H * sin(a), .17, .39, b, H);
          }
          sprite(frame, 0, .1, 0, 2, H, 0, c, P);
          break;
        }
      case 54:
        { // Spirit Bomb
          swarm(61, 46, 1.85 * R, .1, 3, 5, .17, b, A);
          double y = 3 - 2.4 * H;
          light(0, y, 0, 1.55 * A, c, 1);
          sprite(15 + frame, 0, y, 0, A, A, 6 * t, b, 1);
          ripple(E, b);
          burst(E, 44, 2.3, .6, 60);
          break;
        }
      case 55:
        { // Divine Katana
          blade(0, 1.45, -1.4 + 3 * H, 1.65, c);
          arc(0, 1.45, 0, 1.64, .058, 1.57, 2.97, -3 * H, 46, b, A);
          swarm(61, 22, 1.75, 3, -3, 2, .16, c, E);
          break;
        }
      case 56:
        { // Anime Awakening
          figure(0, 1, 1, DARK);
          for (int i = -3; i <= 3; i++)
            sprite(45 + frame, i * .29, 1, 0, .4, (2 - .28 * abs(i)) * A, -i * .18, c, P);
          if (H > 0) bolt(-1, 0, 1, 3, H, 17);
          ripple(E, b);
          break;
        }
    }
  }

  void group6(int id) {
    switch (id) {
      case 57:
        { // Divine Judgment
          seal(1.58 * A, 3.36, 8, t * 4);
          column(3.4 - 1.7 * H, 1.7 * H, 1.05 * P, b, 1);
          ripple(E, c);
          swarm(61, 36, 1.3, 3, -3, 1, .13, b, H);
          break;
        }
      case 58:
        { // Angelic Ascension
          double y = .9 + 2 * H;
          figure(0, y, .8, b);
          wings(y, 1.74 * A, .25 * sin(12 * t));
          ring(y + 1, .48, .036, c, 1);
          ring(.2 + E * 2, 1.4, .016, b, H);
          break;
        }
      case 59:
        { // Starfall
          for (int i = 0; i < 12; i++) {
            double u = phase(i * .048, i * .048 + .36), x = rand(i) * 3 - 1.5, y = 3.9 - 3.75 * u;
            line(x + 1 - u, y, 0, x + 1.4 - u, y + .86, 0, .031, c, sin(PI * u));
            sprite(61, x + 1 - u, y, 0, .4, .4, t, b, u);
            light(x, .14, 0, .56, c, u);
          }
          ripple(E, b);
          break;
        }
      case 60:
        { // Galaxy Explosion
          sprite(15 + frame, 0, 1.7, 0, 2 * A, 1.16 * A, t * 3, c, 1);
          for (int i = 0; i < 80; i++) {
            double r = i * .023 * (A + H), a = r * 4 + t * 6 + i % 3 * TAU / 3;
            light(r * cos(a), 1.7 + .48 * r * sin(a), r * sin(a), .102, b, R);
          }
          burst(E, 58, 2.3, 0, 61);
          break;
        }
      case 61:
        { // Celestial Wings
          wings(1.54, 2 * A, .42 * sin(7 * t));
          gem(0, 1.6, 0, .32, .62 * A, b, 1);
          flash(0, 1.6, P);
          swarm(61, 24, 2, 1.5, -1.6, 1, .15, c, E);
          break;
        }
      case 62:
        { // Heavenly Descent
          double y = 3.5 - 2.55 * phase(.1, .69);
          wings(y, 1.6 * R, .22 * cos(t * 16));
          figure(0, y, .82, c);
          seal(1.43 * A, .1, 6, -t);
          ripple(E, b);
          break;
        }
      case 63:
        { // Golden Revelation
          for (int d = -1; d <= 1; d += 2) {
            double x = d * (.58 + H);
            sprite(63, x, 1.65, 0, .56, 1.5 * A, 0, c, .44);
            arc(x, 1.65, 0, .51, .028, 1.57, t, TAU, 4, b, 1);
          }
          flash(0, 1.65, H);
          burst(E, 24, 2, 0, 61);
          break;
        }
      case 64:
        { // Cosmic Spiral
          for (int i = 0; i < 3; i++) {
            helix(A * R, .13, 3 * A, 1.5, t * 5 + TAU * i / 3, i == 0 ? c : b);
            arc(0, 2.8, 0, 1.2 * H, .04, .4 * i, t * 3 + i, 4, 32, b, H);
          }
          swarm(61, 40, 1, 0, 3, 10, .1, c, 1);
          break;
        }
      case 65:
        { // Supernova
          light(0, 1.55, 0, 1.6 * A * (1 - H), b, 1);
          flash(0, 1.55, P);
          for (int i = 0; i < 6; i++) arc(0, 1.55, 0, 2.19 * E, .026, i * .51, t, TAU, 40, c, H);
          burst(E, 80, 2.4, 0, 61);
          break;
        }
      case 66:
        { // Starlight Burial
          swarm(61, 52, 1.42, 3.7, -3.7, 2, .16, b, 1);
          for (int i = -3; i <= 3; i++) {
            double y = H * (1.3 - abs(i) * .27);
            gem(i * .34, y, 0, .24, y, c, 1);
          }
          ring(.08, 1.4 * R, .04, b, H);
          flash(0, 2.5, E * .46);
          break;
        }
      case 67:
        { // Moonlight Ritual
          seal(1.65 * A, .06, 7, t * 3);
          arc(0, 2.62, 0, .79, .14, 1.57, 1.45, 3.8 * A, 48, b, 1);
          for (int i = 1; i <= 4; i++) ring(.17 * i, 1.73 * H / i, .026, c, H);
          swarm(61, 23, 1, 0, 2.6, 5, .11, b, E);
          break;
        }
      case 68:
        { // Astral Collapse
          for (int i = 0; i < 7; i++)
            arc(
                0,
                1.8,
                0,
                (1.8 - i * .08) * (1 - H),
                .025,
                i * .45 + t,
                t,
                TAU,
                40,
                i % 2 == 0 ? c : b,
                A);
          flash(0, 1.8 - 1.7 * E, H * .8);
          ripple(phase(.76, 1), b);
          break;
        }
    }
  }

  void group7(int id) {
    switch (id) {
      case 69:
        { // Cherry Blossom
          branch(-1.3, .1, .67, 1.08, 3, A);
          swarm(62, 43, 1.8, 3.4, -3.4, 3, .1, c, H);
          bloom(.86, 1.48, 0, .64 * P, 5, t);
          break;
        }
      case 70:
        { // Autumn Leaves
          for (int i = 0; i < 40; i++) {
            double u = phase(rand(i) * .42, .84 + rand(i) * .15), a = i * 2.4 + u * 5;
            gem((1.8 - u) * cos(a), 3.6 * (1 - u) + .09, sin(a), .09, .19, i % 3 == 0 ? c : b, 1);
          }
          helix(1.4, 0, R, 2, 4 * t, b);
          break;
        }
      case 71:
        { // Forest Awakening
          for (int i = -1; i <= 1; i++)
            branch(
                i * 1.13,
                0,
                i * .18,
                .92 - .23 * abs(i),
                3,
                phase(.12 * abs(i), .62 + .14 * abs(i)));
          swarm(60, 45, 2, 0, 3, 4, .11, b, H);
          ripple(E, c);
          break;
        }
      case 72:
        { // Spirit Animals
          for (int d = -1; d <= 1; d += 2) {
            glPushMatrix();
            glTranslated(d * (3.6 * t - 1.8), .64 + .55 * abs(sin(8 * t)), d * .4);
            light(0, 0, 0, .81, c, 1);
            gem(.48 * d, .43, 0, .22, .29, b, 1);
            branch(.48 * d, .57, 0, .26, 2, A);
            for (int j = -1; j <= 1; j += 2)
              line(.31 * j, 0, 0, .52 * j * cos(12 * t), -.61, 0, .04, b, 1);
            glPopMatrix();
          }
          swarm(61, 24, 1.6, 0, 2, 1, .13, c, H);
          break;
        }
      case 73:
        { // Flower Bloom
          line(0, 0, 0, 0, 1.5 * A, 0, .055, 0x65c471, 1);
          bloom(0, 1.5 * A, 0, 1.43 * H, 10, t);
          bloom(0, 1.5 * A, 0, .75 * H, 6, -t);
          swarm(60, 38, 1.5, 1.5, 2, 2, .11, b, E);
          break;
        }
      case 74:
        { // Nature's Wrath
          for (int d = -1; d <= 1; d += 2) {
            branch(1.65 * d, 0, -d * .95, 1, 3, A);
            helix(1.65 * R, 0, 2.6 * H, 1.4, d * 4 * t, c);
          }
          burst(E, 35, 1.9, .44, 61);
          break;
        }
      case 75:
        { // Butterfly Release
          gem(0, 1, 0, .38 * A * R, .78 * A * R, c, 1);
          for (int i = 0; i < 16; i++) {
            double u = phase(i * .025 + .16, .94);
            for (int d = -1; d <= 1; d += 2) {
              double w = .12 * (1 + .7 * sin(t * 38 + i));
              sprite(
                  62,
                  1.84 * u * cos(i * 2.4) + d * w,
                  1 + 2.5 * u * rand(i),
                  u * sin(i),
                  w,
                  .14,
                  -d * .91,
                  i % 2 == 0 ? c : b,
                  u);
            }
          }
          ripple(E, c);
          break;
        }
      case 76:
        { // Sakura Storm
          bloom(0, 1.4, 0, A * R, 7, t * 4);
          for (int i = 0; i < 68; i++) {
            double u = i / 68., a = t * 13 + u * 15, r = A * (.36 + u + E);
            sprite(62, r * cos(a), 3 * u, r * sin(a), .093, .14, a, c, 1);
          }
          burst(E, 32, 1.75, 1, 62);
          break;
        }
      case 77:
        { // Ancient Tree
          branch(0, 0, 0, 1.19, 5, phase(0, .69));
          for (int i = 0; i < 8; i++)
            line(0, .38, 0, A * 1.55 * cos(i), .02, A * 1.55 * sin(i), .046, b, 1);
          helix(.4, 0, 3 * E, 3, t * 8, c);
          swarm(61, 30, 1.55, 0, 3, 1, .09, c, E);
          break;
        }
      case 78:
        { // Emerald Awakening
          gem(0, .4 + 1.55 * A, 0, .72 * A, 1.1 * A, c, 1);
          for (int i = 0; i < 9; i++) {
            double a = i * TAU / 9 + t * 4;
            gem(1.25 * cos(a), .56 * H, 1.25 * sin(a), .19, .66 * H, b, 1);
          }
          arc(0, 1.9, 0, 1.35 * H, .039, .48, t, TAU, 6, b, 1);
          flash(0, 1.9, E * .5);
          break;
        }
    }
  }

  void group8(int id) {
    switch (id) {
      case 79:
        { // Digital Disintegration
          for (int i = 0; i < 108; i++) {
            int row = i / 9;
            double u = phase(.04 * row, .46 + .04 * row);
            pixel(
                (i % 9 - 4) * .15 + (rand(i) - .5) * u * 3,
                row * .17 + 2 * u,
                u * sin(i),
                .068,
                i % 4 == 0 ? b : c,
                1 - u * .6);
          }
          ring(2 * A, .96, .028, b, R);
          break;
        }
      case 80:
        { // Cyber Explosion
          for (int i = 0; i < 3; i++) {
            glPushMatrix();
            glRotated(i * 60, 0, 1, 0);
            arc(0, 1.4, 0, .78 * A, .068, 1.57, PI / 4, TAU, 4, c, R);
            for (int d = -1; d <= 1; d += 2)
              for (int j = 1; j <= 8; j++) pixel(.29 * j * d * H, 1.4, 0, .095, b, 1);
            glPopMatrix();
          }
          burst(E, 38, 2, .4, 63);
          break;
        }
      case 81:
        { // Holographic Collapse
          for (int i = 0; i < 24; i++) {
            double y = .1 + i * .119 * A * R, r = .87 + .13 * sin(i * .47 + t * 9);
            ring(y, r, .018, c, .76);
            line(-r, y, 0, r, y, 0, .016, b, .57);
          }
          column(.4, .5, E, b, 1);
          ripple(E, c);
          break;
        }
      case 82:
        { // Glitch Teleport
          for (int d = -1; d <= 1; d++)
            figure(2.5 * H - 1.25 + d * .21 * sin(frame), 1.2, 1, d == 0 ? WHITE : d < 0 ? c : b);
          for (int i = 0; i < 14; i++)
            sprite(63, rand(i + frame) * 3 - 1.5, i * .19, 0, .68, .027, 0, i % 2 == 0 ? c : b, P);
          flash(1.2, 1.2, E);
          break;
        }
      case 83:
        { // Pixel Corruption
          for (int i = 0; i < 121; i++) {
            double u = phase(.05 * (i % 11), .45 + .05 * (i % 11));
            pixel(
                (i % 11 - 5) * .24 + E * (rand(i + frame) - .5),
                i / 11 * .24 + .2,
                sin(i) * E,
                .11 * u,
                i % 2 == 0 && u > .6 ? b : c,
                u);
          }
          slash(.77, E, 1.94);
          break;
        }
      case 84:
        { // Data Extraction
          arc(0, 3.5, 0, .63 * A, .054, 0, 4 * t, TAU, 6, b, 1);
          for (int i = 0; i < 52; i++) {
            double u = (i * .618 + t * 1.7) % 1, r = (1 - u) * 1.4;
            pixel(r * cos(i), u * 3.5, r * sin(i), .064, c, A);
          }
          column(1.8, 1.8, .38, b, P);
          flash(0, 3.5, E * .57);
          break;
        }
      case 85:
        { // Neon Pulse
          for (int i = 0; i < 24; i++) {
            double x = i * .16 - 1.92;
            line(
                x,
                1.5 + P * sin(i * 2) * exp(-x * x),
                0,
                x + .16,
                1.5 + P * sin((i + 1) * 2) * exp(-(x + .16) * (x + .16)),
                0,
                .04,
                c,
                A);
          }
          for (int i = 0; i < 4; i++)
            arc(0, 1.5, 0, 2 * phase(i * .13, .56 + i * .13), .03, 1.57, PI / 4, TAU, 4, b, H);
          break;
        }
      case 86:
        { // Cybernetic Awakening
          for (int i = 0; i < 8; i++) {
            double a = i * TAU / 8 + 3 * t, r = 2.15 - 1.14 * A;
            arc(r * cos(a), 1.54 + r * sin(a), 0, .33, .053, 1.57, -6 * t, TAU, 6, c, 1);
            line(r * cos(a), 1.54 + r * sin(a), 0, .4 * cos(a), 1.54 + .4 * sin(a), 0, .028, b, H);
          }
          sprite(30 + frame, 0, 1.54, 0, H, H, t, b, 1);
          flash(0, 1.54, E * .5);
          break;
        }
      case 87:
        { // System Error
          arc(0, 1.4, 0, 1.52 * A, .073, 1.57, PI / 2, TAU, 3, c, R);
          line(0, 1.36, 0, 0, 2.25, 0, .09, b, A);
          pixel(0, 1, 0, .095, b, A);
          for (int i = 0; i < 22; i++)
            sprite(63, sin(i + frame) * E, i * .13, 0, rand(i) * 1.3, .045, 0, c, H);
          break;
        }
      case 88:
        { // Digital Overload
          for (int i = 0; i < 7; i++) {
            arc(0, .42 * i, 0, 1.15 * A, .04, 0, t * 4 + i, TAU, 4, c, R);
            if (H > 0) bolt(cos(i), i * .42, 0, 1.5, H, i);
          }
          burst(E, 63, 2, 1, 63);
          flash(0, 1.5, P);
          break;
        }
    }
  }

  void group9(int id) {
    switch (id) {
      case 89:
        { // Reaper's Arrival
          sprite(15 + frame, 0, 1.65, 0, 1.9 * A, 2 * A, t * 4, b, R);
          reaper(.8 * R, .2 + 1.2 * A, -3 * H);
          figure(-.74 * R, 1 + H, .72 * R, c);
          chain(.6, 2, 0, -.74 * R, 1 + H, 0, H);
          burst(E, 36, 2, .6, 60);
          break;
        }
      case 90:
        { // Time Freeze
          clock(1.54 * A, 11 * phase(0, .45));
          for (int i = 0; i < 23; i++) {
            double a = i * 2.4;
            gem(1.82 * cos(a), 1.77 + 1.52 * sin(a) - 3 * E * E, sin(a), .09, .19, b, A);
          }
          flash(0, 1.6, pulse(.36, .56));
          ripple(E, c);
          break;
        }
      case 91:
        { // Final Judgment
          wings(2.36, 2 * A, .1);
          seal(1.54 * A, .12, 9, t);
          for (int d = -1; d <= 1; d++) {
            double u = phase(.22 + abs(d) * .17, .55 + abs(d) * .17);
            blade(d * .81, 4 - 2.5 * u, PI, 1.5, b);
            light(d * .81, .2, 0, .75, b, u);
          }
          column(1.8, 1.8, E, c, 1);
          ripple(E, b);
          break;
        }
      case 92:
        { // Dragon Awakening
          gem(0, 1, 0, .83 * A * R, 1.26 * A * R, b, 1);
          burst(H, 30, 1.8, 1.5, 61);
          dragon(H, 1.17, 2.44);
          wings(2.34, 2.14 * E, .22 * sin(21 * t));
          column(1.32, 1.4, .72 * E, c, 1);
          break;
        }
      case 93:
        { // Eternal Phoenix
          sprite(frame, 0, .22, 0, 1.64, .48, t, DARK, R);
          double y = .42 + 2.48 * H;
          wings(y, 1.92 * A, .4 * sin(t * 16));
          gem(0, y, 0, .32, .59, b, 1);
          for (int i = -2; i <= 2; i++)
            sprite(45 + frame, i * .23, y - .89, 0, .34, 1.32 * H, i * .16, c, 1);
          swarm(61, 48, 2, 0, 3, 4, .14, b, E);
          break;
        }
      case 94:
        { // Reality Break
          for (int i = 0; i < 13; i++) {
            double a = i * TAU / 13, r = .96 + 1.4 * E;
            line(0, 1.6, 0, 1.85 * A * cos(a), 1.6 + 1.85 * A * sin(a), 0, .016, b, R);
            arc(
                r * cos(a),
                1.6 + r * sin(a),
                sin(i) * E,
                .55 * H,
                .073,
                1.57 + i * E,
                a + E * 5,
                TAU,
                3,
                i % 2 == 0 ? c : b,
                1);
          }
          flash(0, 1.6, P);
          break;
        }
      case 95:
        { // Chrono Collapse
          clock(1.3 * A * R, 9 * A - 16 * H);
          for (int i = 0; i < 6; i++) {
            double a = i * TAU / 6 - t * 3, r = .96 + H;
            arc(r * cos(a), 1.6 + r * sin(a), 0, .34, .061, 1.57, t * 8, TAU, 9, b, H);
          }
          sprite(15 + frame, 0, 1.6, 0, E, E, -t * 5, c, 1);
          break;
        }
      case 96:
        { // King of the Void
          seal(1.67 * A, .06, 10, -t * 3);
          figure(0, 1.33, 1.44 * A, DARK);
          double y = 3.6 - .84 * H;
          ring(y, .58, .077, b, A);
          for (int i = 0; i < 7; i++) {
            double a = i * TAU / 7 + t * 4;
            gem(.58 * cos(a), y + .19, .58 * sin(a), .116, .31, b, A);
          }
          for (int d = -1; d <= 1; d += 2) chain(2 * d, 0, 0, d * .5, 1.68, 0, H);
          ripple(E, c);
          break;
        }
      case 97:
        { // Infinite Dimensions
          for (int d = -1; d <= 1; d += 2) {
            sprite(15 + frame, d * 1.4, 1.65, 0, .72 * A, 1.61 * A, 0, d == 1 ? c : b, 1);
            for (int i = 0; i < 15; i++) {
              double u = (t * 2 + i / 15.) % 1;
              light(
                  d * (2.8 * u - 1.4),
                  1.65 + d * .68 * sin(u * PI),
                  sin(i),
                  .134,
                  d == 1 ? c : b,
                  H);
            }
          }
          flash(0, 1.65, E);
          break;
        }
      case 98:
        { // World Shatter
          for (int i = -5; i <= 5; i++)
            ring(1.6 + .24 * i, A * R * sqrt(1.5 - .057 * i * i), .12, i % 3 == 0 ? c : b, 1);
          for (int i = 0; i < 37; i++) {
            double a = i * 2.4 + t;
            gem(
                2 * H * cos(a),
                1.6 + H * (rand(i) - .5) * 3,
                2 * H * sin(a),
                .19,
                .35,
                i % 3 == 0 ? c : b,
                H);
          }
          ripple(E, c);
          flash(0, 1.6, P);
          break;
        }
      case 99:
        { // Godlike Execution
          seal(1.85 * A, .07, 12, 6 * t);
          for (int i = 0; i < 5 && t < .79; i++) bolt(cos(i * 2.4) * 1.6, 3.8, 0, .2, A, i);
          blade(0, 4.4 - 2 * H, PI, 2.4, b);
          if (H > 0) slash(-.91, H, 2.2);
          wings(1.47, 2 * E, .2);
          ripple(E, c);
          flash(0, 1.4, E);
          break;
        }
      case 100:
        { // Absolute Zero
          for (int i = 0; i < 6; i++) {
            double a = i * TAU / 6 + t;
            branch(0, 1.64, a, .82, 2, A);
          }
          for (int i = 0; i < 7; i++) arc(0, 1.64, 0, 1.59 * H, .035, i * .45, t, TAU, 6, b, R);
          gem(0, 1.64, 0, .94 * H * R, 1.65 * H * R, c, .75);
          burst(E, 72, 2.48, 1, 61);
          ripple(E, b);
          break;
        }
    }
  }
}
