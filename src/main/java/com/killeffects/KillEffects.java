package com.killeffects;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = "killeffects",
    name = "Kill Effects",
    version = "1.0.0",
    acceptedMinecraftVersions = "[1.7.10]",
    acceptableRemoteVersions = "*")
public final class KillEffects {
  @SidedProxy(
      clientSide = "com.killeffects.Client",
      serverSide = "com.killeffects.KillEffects$Proxy")
  public static Proxy proxy;

  @Mod.EventHandler
  public void preInit(FMLPreInitializationEvent e) {
    proxy.init(e);
  }

  public static class Proxy {
    public void init(FMLPreInitializationEvent e) {}
  }
}
