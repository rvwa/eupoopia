package dev.euphoria.api.anticheat.checks.combat;

import dev.euphoria.api.anticheat.Check;
import dev.euphoria.modules.impl.misc.AnticheatModule;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S0BPacketAnimation;

public class AutoBlock extends Check {
    public AutoBlock(AnticheatModule anticheat) {
        super("Autoblock", anticheat);
    }

    @Override
    public void onPacket(Packet packet) {
        if (!anticheat.isEnabled() || !anticheat.autoblockCheck.getValue()) {
            return;
        }

        if (packet instanceof S0BPacketAnimation) {
            S0BPacketAnimation packetAnimation = (S0BPacketAnimation) packet;
            Entity entity = mc.theWorld.getEntityByID(packetAnimation.getEntityID());

            if (entity instanceof EntityPlayer) {
                EntityPlayer entityPlayer = (EntityPlayer) entity;

                if (entityPlayer.blockTicks > 5) {
                    flag(entityPlayer, 1);
                }
            }
        }
    }
}
