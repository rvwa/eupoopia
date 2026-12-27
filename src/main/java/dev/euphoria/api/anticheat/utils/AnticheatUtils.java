package dev.euphoria.api.anticheat.utils;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public class AnticheatUtils {
    public static boolean checkDir(EntityPlayer player) {
        double deltaX = player.posX - player.lastTickPosX;
        double deltaZ = player.posZ - player.lastTickPosZ;
        float yaw = (float) Math.toDegrees(-Math.atan(deltaX / deltaZ));
        double v = Math.toDegrees(Math.atan(deltaZ / deltaX));
        if (deltaX < 0 && deltaZ < 0) {
            yaw = (float) (90 + v);
        } else if (deltaX > 0 && deltaZ < 0) {
            yaw = (float) (-90 + v);
        }
        float diff = Math.abs(MathHelper.wrapAngleTo180_float(yaw) - MathHelper.wrapAngleTo180_float(player.rotationYaw));

        return diff > 20;
    }
}
