package com.godbridge;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GodBridgeHUD {
    private final GodBridgeController c;
    private final GodBridgeConfig cfg;

    GodBridgeHUD(GodBridgeController c, GodBridgeConfig cfg) {
        this.c = c;
        this.cfg = cfg;
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.type != RenderGameOverlayEvent.ElementType.TEXT || !cfg.hud || mc.gameSettings.showDebugInfo) return;
        String cps = cfg.mode == GodBridgeConfig.Mode.DRAG ? String.valueOf(cfg.dragCps)
                : cfg.mode == GodBridgeConfig.Mode.TIMED ? String.valueOf(cfg.timedCps) : "0 (hold)";
        String[] lines = {
            "GODBRIDGE: " + (c.enabled ? "ON" : "OFF"),
            "MODE: " + cfg.mode,
            "DIRECTION: " + (c.enabled ? c.dir.getName().toUpperCase() : cfg.direction) + ", S + " + (cfg.useD ? "D" : "A"),
            "PITCH: " + Math.round(c.enabled ? c.pitch : cfg.pitch) + "\u00B0",
            "PLACED BLOCKS: " + c.placed,
            "JUMP CYCLE: " + c.jumps.count + " / " + cfg.jumpInterval,
            "NEXT JUMP: " + (cfg.jumpInterval - c.jumps.count) + " BLOCKS",
            "CPS LIMIT: " + cps };
        for (int i = 0; i < lines.length; i++) {
            mc.fontRendererObj.drawStringWithShadow(lines[i], cfg.hudX, cfg.hudY + i * 10, 0xFFFFFF);
        }
    }
}
