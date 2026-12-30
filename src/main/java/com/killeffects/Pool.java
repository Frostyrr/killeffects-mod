package com.killeffects;

final class Pool {
  static class Slot {
    int id, duration;
    long start;
    double x, y, z;
  }

  final Slot[] slots = new Slot[8];
  int size;

  Pool() {
    for (int i = 0; i < slots.length; i++) slots[i] = new Slot();
  }

  void remove(int i) {
    Slot old = slots[i];
    slots[i] = slots[--size];
    slots[size] = old;
  }

  void trim(int max, long now) {
    for (int i = size - 1; i >= 0; i--) if (now - slots[i].start >= slots[i].duration) remove(i);
    while (size > max) {
      int first = 0;
      for (int i = 1; i < size; i++) if (slots[i].start < slots[first].start) first = i;
      remove(first);
    }
  }

  void add(Settings s, Attribution.Track p, long now) {
    trim(s.limit() - 1, now);
    Slot a = slots[size++];
    a.id = s.v[9];
    a.duration = s.duration(a.id);
    a.start = now;
    a.x = p.x;
    a.y = p.y;
    a.z = p.z;
  }
}
