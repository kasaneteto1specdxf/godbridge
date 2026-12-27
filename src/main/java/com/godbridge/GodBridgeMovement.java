package com.godbridge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

final class GodBridgeMovement {
    static void apply(boolean back, boolean forward, boolean left, boolean right, boolean sneak, boolean jump) {
        GameSettings s = Minecraft.getMinecraft().gameSettings;
        set(s.keyBindBack, back);
        set(s.keyBindForward, forward);
        set(s.keyBindLeft, left);
        set(s.keyBindRight, right);
        set(s.keyBindSneak, sneak);
        set(s.keyBindJump, jump);
        set(s.keyBindSprint, false);
    }

    static void release() {
        apply(false, false, false, false, false, false);
    }

    static void set(KeyBinding key, boolean down) {
        KeyBinding.setKeyBindState(key.getKeyCode(), down);
    }
}
