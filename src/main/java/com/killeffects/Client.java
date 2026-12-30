package com.killeffects;

import static org.lwjgl.opengl.GL11.*;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustrum;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import org.lwjgl.input.Keyboard;

public final class Client extends KillEffects.Proxy {
  static final ResourceLocation ATLAS = new ResourceLocation("killeffects", "flux.png");
  final KeyBinding key = new KeyBinding("Kill Effects", Keyboard.KEY_K, "Cosmetics");
  final Attribution tracker = new Attribution();
  final Pool pool = new Pool();
  final Scenes scenes = new Scenes();
  final Minecraft mc = Minecraft.func_71410_x();
  Settings settings;
  Object world;
  static final String[] SOUNDS = {
    "", "spark", "storm", "ward", "abyss", "cut", "radiance", "rustle", "static", "impact"
  };
  private EntityPlayer local;
  private ScoreObjective objective;
  private float health;
  private int hurtTime;
  private boolean frozen;

  static long now() {
    return System.nanoTime() / 1000000L;
  }

  public void init(FMLPreInitializationEvent event) {
    settings = new Settings(event.getSuggestedConfigurationFile());
    ClientRegistry.registerKeyBinding(key);
    MinecraftForge.EVENT_BUS.register(this);
    FMLCommonHandler.instance().bus().register(this);
  }

  @SubscribeEvent
  public void tick(TickEvent.ClientTickEvent e) {
    if (e.phase != TickEvent.Phase.END) return;
    if (world != mc.field_71441_e || local != mc.field_71439_g) {
      world = mc.field_71441_e;
      local = mc.field_71439_g;
      reset();
    }
    if (world == null || local == null) return;
    if (key.func_151468_f() && mc.field_71462_r == null)
      mc.func_147108_a(new Browser(settings, scenes));
    if (!settings.enabled()) {
      reset();
      return;
    }
    long time = now();
    pool.trim(settings.limit(), time);
    EntityPlayer target = (EntityPlayer) tracker.pending(time);
    if (target == null) {
      objective = null;
      return;
    }
    float current = target.func_110143_aJ();
    boolean dead = current <= 0 || target.field_70725_aQ > 0;
    boolean damaged = current < health || target.field_70737_aN > hurtTime;
    health = current;
    hurtTime = target.field_70737_aN;
    // Preserve the last combat location if a practice server teleports the loser away.
    if (!frozen && !target.field_70128_L) {
      Attribution.Track pos = tracker.location;
      double dx = pos.x - target.field_70165_t,
          dy = pos.y - target.field_70121_D.field_72338_b,
          dz = pos.z - target.field_70161_v;
      if (dx * dx + dy * dy + dz * dz > 36) frozen = true;
      else locate(target);
    }
    frozen |= dead;
    Attribution.Track p =
        tracker.sample(target, time, damaged, dead, rivalSwing(target), killScore(false));
    if (p != null) play(p, time);
  }

  private void reset() {
    tracker.clear();
    objective = null;
    pool.size = 0;
  }

  private void locate(EntityPlayer target) {
    tracker.location.position(
        target.field_70165_t, target.field_70121_D.field_72338_b, target.field_70161_v);
  }

  private boolean rivalSwing(EntityPlayer target) {
    for (Object obj : mc.field_71441_e.field_73010_i) {
      if (obj == local || obj == target) continue;
      EntityPlayer other = (EntityPlayer) obj;
      if (other.field_82175_bq && other.func_70068_e(target) <= 25) return true;
    }
    return false;
  }

  // Read only existing scores. The normal get-or-create API would mutate the board.
  private int killScore(boolean select) {
    if (!select && objective == null) return Attribution.NO_SCORE;
    java.util.Map scores = mc.field_71441_e.func_96441_U().func_96510_d(local.func_70005_c_());
    if (select) {
      objective = null;
      for (Object key : scores.keySet()) {
        ScoreObjective candidate = (ScoreObjective) key;
        String name = candidate.func_96679_b();
        if ("playerKillCount".equalsIgnoreCase(name) || "playerKills".equalsIgnoreCase(name)) {
          objective = candidate;
          break;
        }
        if ("kills".equalsIgnoreCase(name)) objective = candidate;
      }
    }
    Score score = objective == null ? null : (Score) scores.get(objective);
    return score == null ? Attribution.NO_SCORE : score.func_96652_c();
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public void attack(AttackEntityEvent event) {
    if (local == null
        || event.entityPlayer != local
        || local != mc.field_71439_g
        || world != mc.field_71441_e
        || !settings.enabled()
        || !(event.target instanceof EntityPlayer)
        || event.target == local) return;
    EntityPlayer target = (EntityPlayer) event.target;
    if (target.field_70128_L || target.func_110143_aJ() <= 0 || target.field_70725_aQ > 0) return;
    long time = now();
    boolean fresh = tracker.pending(time) != target;
    if (fresh) {
      // A suppressed repeat must not overwrite another player's pending score or location.
      if (tracker.suppressed(target, time)) return;
      health = target.func_110143_aJ();
      hurtTime = target.field_70737_aN;
      frozen = false;
    }
    tracker.attack(target, time, killScore(fresh), rivalSwing(target));
    if (!frozen) locate(target);
  }

  private void play(Attribution.Track p, long time) {
    pool.add(settings, p, time);
    if (settings.v[5] == 1)
      mc.field_71439_g.func_85030_a(
          "killeffects:" + SOUNDS[settings.v[9] == 2 ? 2 : Catalog.ALL[settings.v[9]].category],
          .65f,
          1f);
  }

  @SubscribeEvent
  public void render(RenderWorldLastEvent event) {
    if (pool.size == 0 || !settings.enabled() || world != mc.field_71441_e) return;
    long time = now();
    Frustrum frustum = new Frustrum();
    RenderManager camera = RenderManager.field_78727_a;
    double scale = settings.scale(1), r = 4 * scale;
    glPushAttrib(GL_ALL_ATTRIB_BITS);
    try {
      mc.func_110434_K().func_110577_a(ATLAS);
      for (int i = 0; i < pool.size; i++) {
        Pool.Slot a = pool.slots[i];
        double x = a.x - RenderManager.field_78725_b,
            y = a.y - RenderManager.field_78726_c,
            z = a.z - RenderManager.field_78723_d;
        if (x * x + y * y + z * z > 6400
            || !frustum.func_78548_b(x - r, y - r, z - r, x + r, y + 2 * r, z + r)) continue;
        glPushMatrix();
        try {
          glTranslated(x, y + .05, z);
          glRotated(-camera.field_78735_i, 0, 1, 0);
          glScaled(scale, scale, scale);
          scenes.draw(
              a.id,
              (time - a.start) / (double) a.duration,
              Math.toRadians(camera.field_78732_j),
              settings.quality(),
              settings.intensity());
        } finally {
          glPopMatrix();
        }
      }
    } finally {
      glPopAttrib();
    }
  }
}
