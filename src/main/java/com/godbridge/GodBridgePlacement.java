package com.godbridge;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

final class GodBridgePlacement {
    boolean ownClick;

    static boolean replaceable(World world, BlockPos pos) {
        return world.getBlockState(pos).getBlock().isReplaceable(world, pos);
    }

    private static boolean usable(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0 || !(stack.getItem() instanceof ItemBlock)) return false;
        Block block = ((ItemBlock) stack.getItem()).getBlock();
        return block.isFullCube() && !(block instanceof BlockFalling);
    }

    static boolean selectBlock(EntityPlayerSP player, boolean auto) {
        if (usable(player.inventory.getCurrentItem())) return true;
        for (int i = 0; auto && i < 9; i++) {
            if (usable(player.inventory.mainInventory[i])) {
                player.inventory.currentItem = i;
                return true;
            }
        }
        return false;
    }

    /** Returns the hit only if the crosshair is on the front face of the last bridge block. */
    MovingObjectPosition trace(Minecraft mc, float yaw, float pitch, BlockPos head, EnumFacing dir) {
        EntityPlayerSP p = mc.thePlayer;
        double y = Math.toRadians(yaw), t = Math.toRadians(pitch);
        double reach = mc.playerController.getBlockReachDistance();
        Vec3 eye = new Vec3(p.posX, p.posY + p.getEyeHeight(), p.posZ);
        Vec3 end = eye.addVector(-Math.sin(y) * Math.cos(t) * reach, -Math.sin(t) * reach,
                Math.cos(y) * Math.cos(t) * reach);
        MovingObjectPosition hit = mc.theWorld.rayTraceBlocks(eye, end, false, false, false);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return null;
        return hit.getBlockPos().equals(head) && hit.sideHit == dir ? hit : null;
    }

    /** Normal right-click interaction, the same call vanilla uses. */
    boolean click(Minecraft mc, MovingObjectPosition hit) {
        EntityPlayerSP p = mc.thePlayer;
        ItemStack stack = p.inventory.getCurrentItem();
        ownClick = true;
        try {
            if (!mc.playerController.onPlayerRightClick(p, mc.theWorld, stack, hit.getBlockPos(), hit.sideHit, hit.hitVec)) {
                return false;
            }
        } finally {
            ownClick = false;
        }
        p.swingItem();
        if (stack.stackSize == 0) p.inventory.mainInventory[p.inventory.currentItem] = null;
        return true;
    }
}
