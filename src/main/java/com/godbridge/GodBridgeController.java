package com.godbridge;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

final class GodBridgeController {
    /** Offset from the lane centre, away from the side the player looks to. */
    private static final double LANE = 0.2;
    private static final List<String> DIRECTIONS = Arrays.asList("AUTO", "NORTH", "EAST", "SOUTH", "WEST");

    private final GodBridgeConfig cfg;
    final GodBridgePlacement placement = new GodBridgePlacement();
    final GodBridgeJumpController jumps = new GodBridgeJumpController();
    private final GodBridgeClickScheduler clicks = new GodBridgeClickScheduler();
    private final Map<BlockPos, Integer> pending = new HashMap<BlockPos, Integer>();

    boolean enabled;
    int placed;
    float pitch;
    EnumFacing dir;
    private World world;
    private BlockPos head;
    private boolean aligning;
    private int alignTicks, brakeTicks;
    private double startOffset;

    GodBridgeController(GodBridgeConfig cfg) {
        this.cfg = cfg;
        pitch = cfg.pitch;
    }

    static void say(String text) {
        EntityPlayerSP p = Minecraft.getMinecraft().thePlayer;
        if (p != null) p.addChatMessage(new ChatComponentText("[GodBridge] " + text));
    }

    void toggle() {
        if (enabled) stop("DISABLED", false);
        else start();
    }

    private void start() {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.thePlayer;
        if (p == null || p.capabilities.isFlying || p.isSpectator()) return;
        if (!GodBridgePlacement.selectBlock(p, cfg.autoHotbar)) {
            say("Hold a full solid block");
            return;
        }
        BlockPos under = new BlockPos(p.posX, p.posY - 0.5, p.posZ);
        if (!p.onGround || GodBridgePlacement.replaceable(mc.theWorld, under)) {
            say("Stand on a block, not past its edge");
            return;
        }
        dir = chooseDirection(p);
        world = mc.theWorld;
        head = under;
        advanceHead();
        pending.clear();
        clicks.reset();
        jumps.reset();
        placed = 0;
        alignTicks = 0;
        brakeTicks = 0;
        aligning = true;
        enabled = true;
        say("ENABLED, building " + dir.getName().toUpperCase());
    }

    private EnumFacing chooseDirection(EntityPlayerSP p) {
        for (EnumFacing f : EnumFacing.Plane.HORIZONTAL) {
            if (f.getName().equalsIgnoreCase(cfg.direction)) return f;
        }
        // Still in the stance of the previous bridge: keep its direction.
        if (dir != null && Math.abs(GodBridgeRotation.wrap(
                p.rotationYaw - GodBridgeRotation.stanceYaw(dir.getHorizontalIndex() * 90F, cfg.useD))) < 15F) {
            return dir;
        }
        return p.getHorizontalFacing();
    }

    void stop(String message, boolean brake) {
        if (!enabled) return;
        enabled = false;
        pending.clear();
        GodBridgeMovement.release();
        if (brake) brakeTicks = 10;
        say(message);
    }

    private void advanceHead() {
        for (int i = 0; i < 64 && !GodBridgePlacement.replaceable(world, head.offset(dir)); i++) {
            head = head.offset(dir);
        }
    }

    void tick() {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.thePlayer;
        if (brakeTicks > 0) {
            // Emergency stop only: hold sneak briefly so momentum does not carry the player off.
            GodBridgeMovement.set(mc.gameSettings.keyBindSneak, --brakeTicks > 0);
        }
        if (!enabled) return;
        if (p == null || mc.theWorld != world) {
            stop("DISABLED: world unloaded or disconnected", false);
        } else if (p.isDead || p.getHealth() <= 0) {
            stop("DISABLED: you died", false);
        } else if (mc.currentScreen != null || !mc.inGameHasFocus || p.isSpectator() || p.isRiding()
                || p.isInWater() || p.isInLava() || p.isOnLadder() || p.capabilities.isFlying) {
            stop("DISABLED: incompatible state (menu, liquid, ladder, flight)", true);
        } else if (p.posY < head.getY() + 0.5) {
            stop("DISABLED: you fell below the bridge", false);
        } else if (!GodBridgePlacement.selectBlock(p, cfg.autoHotbar)) {
            stop("DISABLED: out of blocks", true);
        } else if (rejected()) {
            placed--;
            stop("DISABLED: the server rejected a block", true);
        } else {
            drive(mc, p);
        }
    }

    /** 1.8.9 has no placement acknowledgement: a rejected block simply turns back into air. */
    private boolean rejected() {
        Iterator<Map.Entry<BlockPos, Integer>> it = pending.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<BlockPos, Integer> e = it.next();
            if (GodBridgePlacement.replaceable(world, e.getKey())) return true;
            e.setValue(e.getValue() - 1);
            if (e.getValue() <= 0) it.remove();
        }
        return false;
    }

    private void drive(Minecraft mc, EntityPlayerSP p) {
        advanceHead();
        EnumFacing side = cfg.useD ? dir.rotateY() : dir.rotateYCCW();
        double rx = p.posX - (head.getX() + 0.5), rz = p.posZ - (head.getZ() + 0.5);
        double offset = rx * side.getFrontOffsetX() + rz * side.getFrontOffsetZ();
        double overhang = rx * dir.getFrontOffsetX() + rz * dir.getFrontOffsetZ() - 0.5;

        float yaw = p.rotationYaw;
        pitch = p.rotationPitch;
        if (cfg.autoCamera) {
            yaw = GodBridgeRotation.stanceYaw(dir.getHorizontalIndex() * 90F, cfg.useD);
            p.rotationYaw += GodBridgeRotation.wrap(yaw - p.rotationYaw);
            pitch = cfg.pitch;
        }
        MovingObjectPosition hit = placement.trace(mc, yaw, pitch, head, dir);
        if (hit == null && cfg.autoCamera && cfg.autoPitch && overhang > 0.02) {
            float fixed = GodBridgeRotation.aimPitch(p.posY + p.getEyeHeight() - (head.getY() + 1),
                    overhang, cfg.minPitch, cfg.maxPitch);
            hit = placement.trace(mc, yaw, fixed, head, dir);
            if (hit != null) pitch = fixed;
        }
        if (cfg.autoCamera) p.rotationPitch = pitch;

        if (aligning) {
            align(p, offset);
            return;
        }
        if (cfg.drift && Math.abs(offset - startOffset) > cfg.driftTolerance) {
            stop("DISABLED: sideways drift", true);
            return;
        }

        boolean ready;
        if (cfg.mode == GodBridgeConfig.Mode.DRAG) ready = clicks.tick(cfg.dragCps, 40);
        else if (cfg.mode == GodBridgeConfig.Mode.TIMED) ready = clicks.tick(cfg.timedCps, 30);
        else ready = clicks.tick(5, 20); // HOLD: vanilla 4-tick right-click cooldown

        if (ready && hit != null && placement.click(mc, hit)) {
            BlockPos target = head.offset(dir);
            if (!GodBridgePlacement.replaceable(world, target)) {
                clicks.consume();
                placed++;
                pending.put(target, cfg.verifyTicks);
                jumps.onPlaced(cfg.jumpInterval);
            }
        }
        GodBridgeMovement.apply(true, false, !cfg.useD, cfg.useD, false, jumps.shouldJump(p.onGround));
    }

    /** Sneak sideways to the correct lane before bridging, using key combos only. */
    private void align(EntityPlayerSP p, double offset) {
        double error = LANE - offset;
        if (!cfg.autoCamera || Math.abs(error) < 0.08) {
            GodBridgeMovement.apply(false, false, false, false, true, false);
            if (p.motionX * p.motionX + p.motionZ * p.motionZ < 0.0004) {
                aligning = false;
                startOffset = offset;
            }
        } else if (++alignTicks > 100) {
            stop("DISABLED: could not align on the block", true);
        } else {
            boolean more = error > 0;
            boolean right = more != cfg.useD;
            GodBridgeMovement.apply(more, !more, !right, right, true, false);
        }
    }

    void nextMode() {
        GodBridgeConfig.Mode[] all = GodBridgeConfig.Mode.values();
        cfg.set("mode", all[(cfg.mode.ordinal() + 1) % all.length].name());
        clicks.reset();
        say("Mode: " + cfg.mode);
    }

    void nextDirection() {
        stop("DISABLED: direction changed", true);
        cfg.set("direction", DIRECTIONS.get((DIRECTIONS.indexOf(cfg.direction) + 1) % DIRECTIONS.size()));
        dir = null;
        say("Direction: " + cfg.direction);
    }

    void toggleCamera() {
        cfg.set("autoCamera", String.valueOf(!cfg.autoCamera));
        say("Auto camera: " + (cfg.autoCamera ? "ON" : "OFF"));
    }

    void toggleHud() {
        cfg.set("hud", String.valueOf(!cfg.hud));
    }
}
