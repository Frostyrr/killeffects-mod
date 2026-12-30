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
    String[] positive = {
      "Enemy was slain by Marc",
      "Enemy was shot by Marc using Bow",
      "Enemy was knocked into the void by Marc. FINAL KILL!",
      "You killed Enemy!",
      "\u00a7cEnemy was killed by \u00a7aMarc."
    };
    for (String p : positive) check("Enemy".equals(Attribution.victim(p, "Marc")));
    String[] negative = {
      "Enemy died",
      "Enemy was slain by Marcus",
      "<Other> You killed Enemy!",
      "Marc was shot by Enemy",
      "Enemy was killed by Other",
      "Enemy fell out of the world",
      "Marc killed Marc"
    };
    for (String p : negative) check(Attribution.victim(p, "Marc") == null);
    Attribution a = new Attribution();
    a.observe("Enemy", 2, 3, 4, 1000);
    Attribution.Track target = a.claim("Enemy", 1500);
    check(target.x == 2 && target.y == 3 && target.z == 4);
    check(
        a.claim("Enemy", 1501) == null
            && a.claim("Enemy", 4100) == null
            && a.claim("Other", 1000) == null);
    a.prune(4101);
    check(a.recent.isEmpty());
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
