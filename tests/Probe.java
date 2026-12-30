package com.killeffects;

import static org.lwjgl.opengl.GL11.*;

import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.common.eventhandler.*;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;

@Mod(modid = "keprobe", version = "1")
public class Probe {
  @Mod.EventHandler
  public void start(FMLInitializationEvent e) {
    org.lwjgl.opengl.Display.setLocation(-1500, -900);
    FMLCommonHandler.instance().bus().register(this);
  }

  int frame;
  boolean started;
  long ready;
  Browser browser;

  @SubscribeEvent
  public void on(TickEvent.RenderTickEvent e) throws Exception {
    if (e.phase != TickEvent.Phase.END) return;
    Minecraft mc = Minecraft.func_71410_x();
    if (started) {
      if (mc.field_71439_g == null || mc.field_71441_e == null || mc.field_71462_r != null) return;
      Client mod = (Client) KillEffects.proxy;
      if (ready == 0) {
        ready = Client.now();
        mod.settings.v[9] = 93;
        net.minecraft.client.entity.EntityOtherPlayerMP dummy =
            new net.minecraft.client.entity.EntityOtherPlayerMP(
                mc.field_71441_e,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "TestTarget"));
        dummy.func_70107_b(
            mc.field_71439_g.field_70165_t,
            mc.field_71439_g.field_70121_D.field_72338_b,
            mc.field_71439_g.field_70161_v + 5);
        mc.field_71441_e.func_73027_a(-9023, dummy);
        mc.field_71439_g.field_70177_z = 0;
        mc.field_71439_g.field_70125_A = 0;
      }
      if (frame == 51 && Client.now() - ready > 1300) {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(
            new net.minecraftforge.client.event.ClientChatReceivedEvent(
                new net.minecraft.util.ChatComponentText("TestTarget was slain by PreviewTest")));

        frame = 52;
      }
      if (frame == 52 && Client.now() - ready > 3500) {
        System.out.println("WORLD_POOL=" + mod.pool.size);
        if (mod.pool.size != 1) throw new AssertionError();
        frame = 59;
      } else return;
    }
    if (browser == null) {
      if (!(mc.field_71462_r instanceof GuiMainMenu)) return;
      browser = new Browser(new Settings(new File("test.properties")), new Scenes());
      mc.func_147108_a(browser);
      return;
    }
    frame++;
    if (frame == 20 || frame == 35 || frame == 50 || frame == 60) {
      int w = mc.field_71443_c, h = mc.field_71440_d;
      ByteBuffer buf = org.lwjgl.BufferUtils.createByteBuffer(w * h * 4);
      glReadPixels(0, 0, w, h, GL_RGBA, GL_UNSIGNED_BYTE, buf);
      BufferedImage shot = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
      for (int i = 0; i < w * h; i++)
        shot.setRGB(i % w, h - 1 - i / w, Integer.reverseBytes(buf.getInt(4 * i)) >>> 8);
      ImageIO.write(shot, "png", new File("screen" + frame + ".png"));
    }
    if (frame == 20) {
      for (int i = 0; i <= 10; i++) {
        browser.func_73864_a(
            (int) (12 * browser.zoom), (int) ((browser.nav(i) + 5) * browser.zoom), 0);
        if (browser.lib.tab != i) throw new AssertionError();
      }
      browser.lib.filter(0, "");
      for (int i = 0; i < 100; i++) {
        browser.lib.page = i / browser.size;
        int local = i % browser.size;
        browser.func_73864_a(
            (int) ((browser.side + 17 + local % browser.cols * browser.cw) * browser.zoom),
            (int) ((84 + local / browser.cols * browser.ch) * browser.zoom),
            0);
        if (browser.selected != i + 1) throw new AssertionError();
      }
      browser.func_73864_a(
          (int) ((browser.w - 28) * browser.zoom), (int) ((browser.h - 25) * browser.zoom), 0);
      if (!browser.stopped) throw new AssertionError();
      browser.func_73864_a(
          (int) ((browser.right + 23) * browser.zoom), (int) ((browser.h - 25) * browser.zoom), 0);
      if (browser.stopped) throw new AssertionError();
      browser.lib.filter(9, "");
      browser.selected = 93;
      browser.restart();
      browser.replay -= 2100;
    }
    if (frame == 35) browser.lib.filter(10, "");
    if (frame == 15) browser.replay = Client.now() - 750;
    if (frame == 51) {
      System.out.println("BROWSER_PASS");
      started = true;
      mc.func_71371_a(
          "TestFlat",
          "TestFlat",
          new net.minecraft.world.WorldSettings(
              42L,
              net.minecraft.world.WorldSettings.func_77161_a(1),
              false,
              false,
              net.minecraft.world.WorldType.field_77138_c));
    }
    if (frame == 60) {
      System.out.println("WORLD_PASS");
      mc.func_71400_g();
    }
  }
}
