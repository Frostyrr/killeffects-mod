package com.killeffects;

import java.util.Locale;

final class Library {
  int tab, page, count;
  int[] result = new int[100];
  String query = "";

  Library() {
    filter(0, "");
  }

  void filter(int category, String text) {
    tab = category;
    query = text;
    page = 0;
    count = 0;
    for (int i = 1; i < Catalog.ALL.length; i++) {
      Catalog e = Catalog.ALL[i];
      if ((tab == 0 || tab == e.category)
          && e.name.toLowerCase(Locale.ROOT).contains(text.toLowerCase(Locale.ROOT)))
        result[count++] = i;
    }
  }

  int pages(int size) {
    return Math.max(1, (count + size - 1) / size);
  }

  void move(int by, int size) {
    page = Math.min(pages(size) - 1, Math.max(0, page + by));
  }
}
