package dev.euphoria.modules.impl.movement.noslow.impl;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.modules.impl.movement.NoSlowModule;
import dev.euphoria.modules.impl.movement.noslow.NoSlowMode;
import dev.euphoria.utils.player.packet.PacketUtils;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class NCPNoSlow implements NoSlowMode {

    @Override
    public void onMotion(MotionEvent event) {
        EnumFacing packetDirection = EnumFacing.DOWN;

        if(event.isPre() && mc.thePlayer.isUsingItem()) {
            PacketUtils.sendPacket(new C07PacketPlayerDigging(
                            C07PacketPlayerDigging.Action.RELEASE_USE_ITEM,
                            BlockPos.ORIGIN, packetDirection));
        }
    }
}
