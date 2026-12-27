package com.godbridge;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class GodBridgeEvents {
    private final GodBridgeController controller;
    private final GodBridgeKeybinds keys;

    GodBridgeEvents(GodBridgeController controller, GodBridgeKeybinds keys) {
        this.controller = controller;
        this.keys = keys;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.START) return;
        keys.handle(controller);
        controller.tick();
    }

    /** While active, block manual right clicks so no stray block bends the bridge. */
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent e) {
        if (controller.enabled && e.world.isRemote && !controller.placement.ownClick
                && e.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
            e.setCanceled(true);
        }
    }
}
