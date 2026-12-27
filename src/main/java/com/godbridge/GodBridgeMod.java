package com.godbridge;

import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = "godbridge", name = "GodBridge", version = "1.0.0", clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class GodBridgeMod {
    private GodBridgeConfig config;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        config = new GodBridgeConfig(e.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        GodBridgeController controller = new GodBridgeController(config);
        MinecraftForge.EVENT_BUS.register(new GodBridgeEvents(controller, new GodBridgeKeybinds()));
        MinecraftForge.EVENT_BUS.register(new GodBridgeHUD(controller, config));
        ClientCommandHandler.instance.registerCommand(new GodBridgeCommand(config));
    }
}
