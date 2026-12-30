package com.killeffects;

import java.io.*;
import java.util.*;

class Logic {
  static void check(boolean state) {
    if (!state) throw new AssertionError();
  }

  public static void main(String[] args) throws Exception {
    Library lib = new Library();
    Set<Integer> seen = new HashSet<Integer>();
    int[] counts = {100, 8, 12, 12, 12, 12, 12, 10, 10, 12};
    for (int i = 0; i < counts.length; i++) {
      lib.filter(i, "");
      check(lib.count == counts[i]);
      for (int j = 0; j < lib.count && i > 0; j++) check(seen.add(lib.result[j]));
      lib.move(100, 4);
      check(lib.page == lib.pages(4) - 1);
      lib.move(-100, 4);
      check(lib.page == 0);
    }
    check(seen.size() == 100);
    lib.filter(0, "phoENix");
    check(lib.count == 1 && lib.result[0] == 93);
    lib.filter(2, "phoenix");
    check(lib.count == 0);
    File f = File.createTempFile("settings", ".properties");
    f.deleteOnExit();
    Settings s = new Settings(f);
    s.v[9] = 77;
    s.change(1, 1);
    s.change(3, -1);
    s.change(7, 1);
    Settings read = new Settings(f);
    check(Arrays.equals(read.v, s.v) && read.limit() == 2 && read.quality() == 1);
    read.change(9, 1);
    check(read.limit() == 4 && read.v[9] == 77);
    Attribution a = new Attribution();
    Object victim = new Object(), other = new Object();
    int none = Attribution.NO_SCORE;
    check(a.sample(victim, 100, true, true, false, none) == null);
    a.attack(victim, 1000, none, false);
    a.location.position(2, 3, 4);
    check(a.sample(other, 1050, true, true, false, none) == null);
    check(a.sample(victim, 1090, true, false, false, none) == null);
    Attribution.Track target = a.sample(victim, 1180, false, true, false, none);
    check(target != null && target.x == 2 && target.y == 3 && target.z == 4);
    check(a.sample(victim, 1200, true, true, false, none) == null);
    a.attack(victim, 1300, none, false);
    check(a.pending(1301) == null);
    a.attack(victim, 4000, none, false);
    check(a.sample(victim, 4551, true, true, false, none) == null);
    a.attack(victim, 5000, none, true);
    check(a.sample(victim, 5100, true, true, false, none) == null);
    a.attack(victim, 6000, none, false);
    check(a.sample(victim, 6100, false, true, true, none) == null);
    a.attack(victim, 7000, none, false);
    a.attack(other, 7010, none, false);
    check(a.sample(victim, 7100, true, true, false, none) == null);
    a.clear();
    check(a.sample(other, 7200, true, true, false, none) == null);
    a.attack(victim, 8000, 4, true);
    check(a.sample(victim, 8150, true, true, true, 4) == null);
    check(a.sample(victim, 8200, false, false, false, none) == null);
    check(a.sample(victim, 8600, false, false, false, 5) != null);
    a.attack(other, 9000, 8, false);
    check(a.sample(other, 9100, false, false, false, 9) == null);
    check(a.sample(other, 9150, true, false, false, 9) != null);
    a.attack(victim, 12000, 3, false);
    check(a.sample(victim, 12100, true, true, false, 0) == null);
    check(a.pending(12200) == null);
    a.attack(victim, 15000, 0, false);
    check(a.sample(victim, 17501, true, true, false, 1) == null);
    Pool pool = new Pool();
    for (int i = 0; i < 100; i++) pool.add(read, target, i);
    check(pool.size == 4);
    for (int i = 0; i < 4; i++) check(pool.slots[i].start >= 96);
    pool.trim(4, 20000);
    check(pool.size == 0);
    System.out.println(
        "PASS: catalog, paging, search, settings, attribution, expiry, limits and reuse");
  }
}
