package com.killeffects;

/** One pending melee target. A repeated click cannot reuse a previous death or score. */
final class Attribution {
  static final int NO_SCORE = Integer.MIN_VALUE;
  static final long DIRECT_MS = 550, CREDIT_MS = 2500;

  static final class Track {
    double x, y, z;

    void position(double x, double y, double z) {
      this.x = x;
      this.y = y;
      this.z = z;
    }
  }

  final Track location = new Track();
  private long attack, lastPlay;
  private Object target, played;
  private int initialScore;
  private boolean contested, hurt, death, credited;

  void clear() {
    target = null;
    played = null;
  }

  boolean suppressed(Object player, long now) {
    return player == played && now - lastPlay < 1800;
  }

  void attack(Object player, long now, int score, boolean rival) {
    if (player == null || suppressed(player, now)) return;
    if (player != target || now - attack > window()) {
      initialScore = score;
      contested = hurt = death = credited = false;
    } else if (death) {
      return;
    }
    attack = now;
    target = player;
    contested |= rival;
  }

  private long window() {
    return initialScore == NO_SCORE ? DIRECT_MS : CREDIT_MS;
  }

  Object pending(long now) {
    if (played != null && now - lastPlay >= 1800) played = null;
    if (target != null && now - attack > window()) target = null;
    return target;
  }

  Track sample(Object player, long now, boolean damaged, boolean dead, boolean rival, int score) {
    if (player == null || player != pending(now)) return null;
    contested |= rival;
    hurt |= damaged;
    death |= dead;
    if (initialScore != NO_SCORE) {
      // Never treat a missing scoreboard, a reset, or an unchanged total as a kill.
      if (score != NO_SCORE && score < initialScore) {
        target = null;
        return null;
      }
      if (score > initialScore) credited = true;
      if (!credited || (!death && !hurt)) return null;
    } else if (!death || contested) return null;
    played = target;
    lastPlay = now;
    target = null;
    return location;
  }
}
