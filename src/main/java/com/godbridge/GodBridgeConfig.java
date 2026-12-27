package com.godbridge;

import java.io.File;
import java.util.Locale;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;

final class GodBridgeConfig {
    enum Mode { DRAG, TIMED, HOLD }
    private static final String G = "general";

    final Configuration file;
    Mode mode;
    String direction;
    boolean useD, autoCamera, autoPitch, hud, drift, autoHotbar;
    float pitch, minPitch, maxPitch, driftTolerance;
    int dragCps, timedCps, jumpInterval, verifyTicks, hudX, hudY;

    GodBridgeConfig(File path) {
        file = new Configuration(path);
        file.load();
        read();
    }

    void read() {
        String m = file.getString("mode", G, "TIMED", "DRAG, TIMED or HOLD").trim().toUpperCase(Locale.ROOT);
        mode = m.equals("DRAG") ? Mode.DRAG : m.equals("HOLD") ? Mode.HOLD : Mode.TIMED;
        useD = !file.getString("movement", G, "SD", "SD (S + D) or SA (S + A)").trim().equalsIgnoreCase("SA");
        direction = file.getString("direction", G, "AUTO", "AUTO, NORTH, EAST, SOUTH, WEST").trim().toUpperCase(Locale.ROOT);
        pitch = file.getFloat("pitch", G, 75F, 60F, 85F, "Base camera pitch");
        autoPitch = file.getBoolean("autoPitch", G, true, "Adjust pitch only when the base pitch misses the face");
        minPitch = file.getFloat("minPitch", G, 65F, 60F, 75F, "Lowest corrected pitch");
        maxPitch = file.getFloat("maxPitch", G, 82F, 75F, 85F, "Highest corrected pitch");
        autoCamera = file.getBoolean("autoCamera", G, true, "Set yaw and pitch automatically");
        timedCps = file.getInt("timedCps", G, 6, 4, 10, "TIMED click limit (below 5 is too slow)");
        dragCps = file.getInt("dragCps", G, 15, 8, 25, "DRAG click limit");
        jumpInterval = file.getInt("jumpInterval", G, 8, 7, 8, "Jump after this many placed blocks");
        drift = file.getBoolean("driftDetection", G, true, "Stop on sideways drift");
        driftTolerance = file.getFloat("driftTolerance", G, 0.15F, 0.03F, 0.3F, "Allowed drift in blocks");
        autoHotbar = file.getBoolean("autoHotbar", G, false, "Switch to another block stack");
        verifyTicks = file.getInt("verifyTicks", G, 20, 5, 100, "Ticks to watch for server rejection");
        hud = file.getBoolean("hud", G, true, "Show HUD");
        hudX = file.getInt("hudX", G, 4, 0, 4000, "HUD X");
        hudY = file.getInt("hudY", G, 4, 0, 4000, "HUD Y");
        if (file.hasChanged()) file.save();
    }

    boolean set(String key, String value) {
        ConfigCategory category = file.getCategory(G);
        if (!category.containsKey(key)) return false;
        category.get(key).set(value);
        read();
        file.save();
        return true;
    }
}
