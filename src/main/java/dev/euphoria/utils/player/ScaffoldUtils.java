package dev.euphoria.utils.player;

import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.managers.impl.RotationManager;
import dev.euphoria.modules.impl.player.ScaffoldModule;
import dev.euphoria.utils.misc.EnumFacingOffset;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;

public final class ScaffoldUtils {

    private static final Minecraft mc = Minecraft.getMinecraft();

    private ScaffoldUtils() {}

    public static void computeNormalRotations(BlockPos blockFace, EnumFacingOffset enumFacing,
                                              float[] target, float[] drift,
                                              ScaffoldModule.SearchAlgorithm algorithm,
                                              boolean strict) {
        switch (algorithm) {
            case NORMAL: {
                double difference = mc.thePlayer.posY + mc.thePlayer.getEyeHeight()
                        - blockFace.getY() - 0.5 - (Math.random() - 0.5) * 0.1;

                for (int offset = -180; offset <= 180; offset += 45) {
                    mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY - difference, mc.thePlayer.posZ);
                    MovingObjectPosition mop = RaytraceUtils.raytrace(
                            new Vector2f((float) (mc.thePlayer.rotationYaw + (offset * 3)), 0), 4.5);
                    mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY + difference, mc.thePlayer.posZ);

                    if (mop == null || mop.hitVec == null) return;

                    Vector2f rotations = RotationUtils.calculate(mop.hitVec);
                    if (RaytraceUtils.overBlock(rotations, blockFace, enumFacing.getEnumFacing())) {
                        target[0] = rotations.x;
                        target[1] = rotations.y;
                        return;
                    }
                }

                final Vector2f rotations = RotationUtils.calculate(
                        new Vector3d(blockFace.getX(), blockFace.getY(), blockFace.getZ()),
                        enumFacing.getEnumFacing());

                if (!RaytraceUtils.overBlock(new Vector2f(target[0], target[1]), blockFace, enumFacing.getEnumFacing())) {
                    target[0] = rotations.x;
                    target[1] = rotations.y;
                }
                break;
            }
            case SECONDARY: {
                double deltaX = blockFace.getX() - mc.thePlayer.posX + 0.5;
                double deltaY = blockFace.getY() - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight()) + 0.5;
                double deltaZ = blockFace.getZ() - mc.thePlayer.posZ + 0.5;
                double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);

                float baseYaw = (float) Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0f;
                float basePitch = (float) -Math.toDegrees(Math.atan2(deltaY, horizontalDistance));

                float bestYaw = baseYaw;
                float bestPitch = basePitch;
                double bestDistance = Double.MAX_VALUE;

                for (float yawOff = -15; yawOff <= 15; yawOff += 3) {
                    for (float pitchOff = -15; pitchOff <= 15; pitchOff += 3) {
                        float testYaw = baseYaw + yawOff;
                        float testPitch = MathHelper.clamp_float(basePitch + pitchOff, -90, 90);
                        Vector2f testRot = new Vector2f(testYaw, testPitch);

                        if (RaytraceUtils.overBlock(testRot, enumFacing.getEnumFacing(), blockFace, strict)) {
                            double yawDiff = Math.abs(MathHelper.wrapAngleTo180_float(testYaw - RotationManager.rotations.x));
                            double pitchDiff = Math.abs(testPitch - RotationManager.rotations.y);
                            double totalDist = Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);

                            if (totalDist < bestDistance) {
                                bestDistance = totalDist;
                                bestYaw = testYaw;
                                bestPitch = testPitch;
                            }
                        }
                    }
                }

                if (bestDistance != Double.MAX_VALUE) {
                    target[0] = bestYaw;
                    target[1] = bestPitch;
                } else {
                    final Vector2f rotations = RotationUtils.calculate(
                            new Vector3d(blockFace.getX(), blockFace.getY(), blockFace.getZ()),
                            enumFacing.getEnumFacing());
                    target[0] = rotations.x;
                    target[1] = rotations.y;
                }
                break;
            }
        }
    }

    public static Vec3 computeHitVec(BlockPos blockFace, EnumFacingOffset enumFacing) {
        Vec3 hitVec = new Vec3(
                blockFace.getX() + Math.random(),
                blockFace.getY() + Math.random(),
                blockFace.getZ() + Math.random());

        final MovingObjectPosition mop = RaytraceUtils.raytrace(
                RotationManager.rotations,
                mc.playerController.getBlockReachDistance());

        switch (enumFacing.getEnumFacing()) {
            case DOWN:  hitVec.yCoord = blockFace.getY();     break;
            case UP:    hitVec.yCoord = blockFace.getY() + 1; break;
            case NORTH: hitVec.zCoord = blockFace.getZ();     break;
            case EAST:  hitVec.xCoord = blockFace.getX() + 1; break;
            case SOUTH: hitVec.zCoord = blockFace.getZ() + 1; break;
            case WEST:  hitVec.xCoord = blockFace.getX();     break;
        }

        if (mop != null && mop.getBlockPos() != null && mop.hitVec != null
                && mop.getBlockPos().equals(blockFace)
                && mop.sideHit == enumFacing.getEnumFacing()) {
            hitVec = mop.hitVec;
        }

        return hitVec;
    }

    public static boolean doesNotContainBlock(Vec3i offset, int down) {
        return BlockUtils.blockRelativeToPlayer(offset.getX(), -down + offset.getY(), offset.getZ())
                .isReplaceable(mc.theWorld, new BlockPos(mc.thePlayer).down(down));
    }

    public static boolean lumieHasALongDih() {
        final double x = mc.thePlayer.posX;
        final double z = mc.thePlayer.posZ;
        final int y = (int) Math.floor(mc.thePlayer.posY) - 2;
        for (double expand = 7, dx = -expand; dx <= expand; dx += expand) {
            for (double dz = -expand; dz <= expand; dz += expand) {
                if (dx != 0.0 || dz != 0.0) {
                    final BlockPos pos = new BlockPos(x + dx, y, z + dz);
                    if (mc.theWorld.getBlockState(pos).getBlock().isFullBlock()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static int countBlocks() {
        int count = 0;
        for (ItemStack stack : mc.thePlayer.inventory.mainInventory) {
            if (stack != null && stack.getItem() instanceof ItemBlock
                    && !BlockUtils.blacklist.contains(((ItemBlock) stack.getItem()).getBlock())) {
                count += stack.stackSize;
            }
        }
        return count;
    }

    public static void renderBlockCounter(String counterMode, float alpha, int blockCount, int initialBlockCount) {
        ScaledResolution sr = new ScaledResolution(mc);
        int centerX = sr.getScaledWidth() / 2;
        int textWidth = FontUtils.getFont("sf", 18).getStringWidth("Blocks: " + blockCount);
        int textX = centerX - textWidth / 2;
        int textY = sr.getScaledHeight() / 2 + 13;

        Color accent = ColorManager.getColor();
        int accentAlpha = applyAlpha(accent.getRGB(), alpha);

        int firstAlpha = applyAlpha(ColorManager.getColors().getFirst().getRGB(), alpha);
        int secondAlpha = applyAlpha(ColorManager.getColors().getSecond().getRGB(), alpha);

        switch (counterMode) {
            case "Simple":
                FontUtils.getFont("sf", 18).drawStringWithShadow(
                        "Blocks: " + EnumChatFormatting.WHITE + blockCount, textX, textY, accentAlpha);
                break;
            case "Euphoria":
                RenderUtils.drawBorderedRect(
                        textX - 2, textY - 2,
                        textWidth + 5, FontUtils.getFont("sf", 18).getHeight() + 5,
                        1, applyAlpha(new Color(0, 0, 0, 100).getRGB(), alpha),
                        accentAlpha, true, false, false, false);
                FontUtils.getFont("sf", 18).drawStringWithShadow(
                        "Blocks: " + EnumChatFormatting.WHITE + blockCount, textX, textY, accentAlpha);
                break;
            case "Bar":
                float percentage = initialBlockCount > 0 ? Math.min(1.0f, (float) blockCount / initialBlockCount) : 0.0f;

                float thickness = 2.5f;

                final float width = 80.0F;
                final float half = width / 2;

                Gui.drawRect(centerX - half - 0.5, textY - 0.5, centerX + half + 0.5, textY + thickness + 0.5, applyAlpha(Color.BLACK.getRGB(), alpha));

                Gui.drawGradientRect(centerX - half, textY, centerX - half + width * percentage, textY + thickness,
                        firstAlpha, secondAlpha);
                break;
        }
    }

    public static int applyAlpha(int color, float alpha) {
        int a = (int) (((color >> 24) & 0xFF) * alpha);
        return (color & 0x00FFFFFF) | (a << 24);
    }
}
