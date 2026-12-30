package com.killeffects;

import java.util.*;
import java.util.regex.*;

final class Attribution {
  static final String NAME = "([a-zA-Z0-9_]{1,16})";
  static final Pattern PASSIVE =
      Pattern.compile(
          "^"
              + NAME
              + " (?:was (?:slain|shot|killed|eliminated|blown up|fireballed|pummeled|knocked"
              + " (?:off a cliff|into the void)|thrown into the void) by|hit the ground too hard"
              + " whilst trying to escape|was doomed to fall by) "
              + NAME
              + "(?: using .+)?[.!]?(?: FINAL KILL!)?$",
          Pattern.CASE_INSENSITIVE);
  static final Pattern ACTIVE =
      Pattern.compile(
          "^" + NAME + " (?:killed|eliminated|slew) " + NAME + "[.!]?(?: FINAL KILL!)?$",
          Pattern.CASE_INSENSITIVE);

  static String victim(String text, String local) {
    String s = text.replaceAll("(?i)\u00a7[0-9a-fk-or]", "").trim();
    Matcher m = PASSIVE.matcher(s);
    if (m.matches() && m.group(2).equalsIgnoreCase(local) && !m.group(1).equalsIgnoreCase(local))
      return m.group(1);
    m = ACTIVE.matcher(s);
    if (m.matches()
        && (m.group(1).equalsIgnoreCase(local) || m.group(1).equalsIgnoreCase("You"))
        && !m.group(2).equalsIgnoreCase(local)) return m.group(2);
    return null;
  }

  static class Track {
    double x, y, z;
    long seen, last = -10000;
  }

  final Map<String, Track> recent = new HashMap<String, Track>();

  void observe(String name, double x, double y, double z, long now) {
    Track p = recent.get(name);
    if (p == null) {
      p = new Track();
      recent.put(name, p);
    }
    p.x = x;
    p.y = y;
    p.z = z;
    p.seen = now;
  }

  Track claim(String name, long now) {
    if (name == null) return null;
    Track p = recent.get(name);
    if (p == null || now - p.seen > 1800 || now - p.last < 1800) return null;
    p.last = now;
    return p;
  }

  void prune(long now) {
    Iterator<Track> it = recent.values().iterator();
    while (it.hasNext()) if (now - it.next().seen > 2500) it.remove();
  }
}
