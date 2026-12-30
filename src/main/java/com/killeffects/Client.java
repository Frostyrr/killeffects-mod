package com.killeffects;

import static org.lwjgl.opengl.GL11.*;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustrum;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.*;
import net.minecraftforge.client.event.*;
import net.minecraftforge.common.MinecraftForge;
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
  final java.util.concurrent.ArrayBlockingQueue<IChatComponent> pending =
      new java.util.concurrent.ArrayBlockingQueue<IChatComponent>(64);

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
    if (world != mc.field_71441_e) {
      world = mc.field_71441_e;
      pool.size = 0;
      tracker.recent.clear();
      pending.clear();
    }
    if (world == null || mc.field_71439_g == null) return;
    if (key.func_151468_f() && mc.field_71462_r == null)
      mc.func_147108_a(new Browser(settings, scenes));
    long time = now();
    pool.trim(settings.enabled() ? settings.limit() : 0, time);
    tracker.prune(time);
    if (!settings.enabled()) {
      pending.clear();
      return;
    }
    IChatComponent next;
    while ((next = pending.poll()) != null) attribute(next);
    for (Object obj : mc.field_71441_e.field_73010_i) {
      EntityPlayer player = (EntityPlayer) obj;
      if (player == mc.field_71439_g) continue;
      tracker.observe(
          player.func_70005_c_(),
          player.field_70165_t,
          player.field_70121_D.field_72338_b,
          player.field_70161_v,
          time);
    }
  }

  private static String plain(Object arg) {
    return arg instanceof IChatComponent
        ? ((IChatComponent) arg).func_150260_c()
        : String.valueOf(arg);
  }

  @SubscribeEvent
  public void chat(ClientChatReceivedEvent event) {
    pending.offer(event.message);
  }

  private void attribute(IChatComponent message) {
    String local = mc.field_71439_g.func_70005_c_(), target = null;
    if (message instanceof ChatComponentTranslation) {
      ChatComponentTranslation line = (ChatComponentTranslation) message;
      String type = line.func_150268_i();
      if (type.startsWith("chat.type.")) return;
      Object[] args = line.func_150271_j();
      if (type.startsWith("death.") && args.length >= 2 && plain(args[1]).equals(local))
        target = plain(args[0]);
    }
    if (target == null) target = Attribution.victim(message.func_150260_c(), local);
    long time = now();
    Attribution.Track p = tracker.claim(target, time);
    if (p == null) return;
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
