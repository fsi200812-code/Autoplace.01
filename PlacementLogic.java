package com.example.autoplace;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;

/**
 * Решает, можно ли поставить блок прямо сейчас. Блок ставится только туда,
 * куда игрок сам смотрит. Поворот камеры и клавиши здесь не меняются.
 */
public class PlacementLogic {
    /** Допуск по горизонтали вокруг хитбокса, в блоках. */
    private static final double SIDE_MARGIN = 1.0;

    public boolean tryPlace(Minecraft mc, Settings s) {
        EntityPlayerSP player = mc.thePlayer;

        // дешёвые проверки идут первыми, луч пускаем только если они прошли
        if (s.onlyInAir && player.onGround) return false;
        if (s.onlyFalling && player.motionY >= 0) return false;

        ItemStack stack = player.getHeldItem();
        if (stack == null || stack.stackSize <= 0 || !(stack.getItem() instanceof ItemBlock)) return false;

        MovingObjectPosition hit = player.rayTrace(mc.playerController.getBlockReachDistance(), 1.0F);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return false;

        EnumFacing face = hit.sideHit;
        if (face == EnumFacing.DOWN) return false;

        BlockPos clicked = hit.getBlockPos();
        BlockPos target = clicked.offset(face);
        if (!mc.theWorld.getBlockState(target).getBlock().isReplaceable(mc.theWorld, target)) return false;

        AxisAlignedBB box = player.getEntityBoundingBox();
        if (!isUnderFeet(box, player.motionY, target, s)) return false;
        if (!isNear(box, player.posX - player.prevPosX, player.posZ - player.prevPosZ, target)) return false;

        ItemBlock item = (ItemBlock) stack.getItem();
        if (!item.canPlaceBlockOnSide(mc.theWorld, clicked, face, player, stack)) return false;

        if (!mc.playerController.onPlayerRightClick(player, mc.theWorld, stack, clicked, face, hit.hitVec)) {
            return false;
        }
        player.swingItem();
        // как в ванильной игре: пустой стак убирается из слота
        if (stack.stackSize <= 0) {
            player.inventory.mainInventory[player.inventory.currentItem] = null;
        }
        return true;
    }

    private boolean isUnderFeet(AxisAlignedBB box, double motionY, BlockPos target, Settings s) {
        int feet = MathHelper.floor_double(box.minY);
        if (target.getY() > feet - 1 || target.getY() < feet - s.depth) return false;
        // высота ног на следующем тике над верхней гранью будущего блока
        double gap = box.minY + Math.min(motionY, 0.0) - (target.getY() + 1);
        return gap <= s.heightWindow / 10.0;
    }

    private boolean isNear(AxisAlignedBB box, double dx, double dz, BlockPos target) {
        // хитбокс с учётом движения за тик (резкий телепорт не учитываем)
        if (Math.abs(dx) > 1.5 || Math.abs(dz) > 1.5) {
            dx = 0;
            dz = 0;
        }
        double minX = box.minX + Math.min(dx, 0) - SIDE_MARGIN;
        double maxX = box.maxX + Math.max(dx, 0) + SIDE_MARGIN;
        double minZ = box.minZ + Math.min(dz, 0) - SIDE_MARGIN;
        double maxZ = box.maxZ + Math.max(dz, 0) + SIDE_MARGIN;
        return target.getX() + 1 > minX && target.getX() < maxX
                && target.getZ() + 1 > minZ && target.getZ() < maxZ;
    }
}
