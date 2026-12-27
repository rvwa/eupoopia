package dev.euphoria.modules.impl.combat.criticals.impl;

import dev.euphoria.api.events.impl.player.PlayerAttackEvent;
import dev.euphoria.modules.impl.combat.criticals.CriticalsMode;
import dev.euphoria.utils.player.packet.PacketUtils;
import net.minecraft.network.play.client.C03PacketPlayer;

public class PacketCriticals implements CriticalsMode {
    @Override
    public void onAttack(PlayerAttackEvent event) {
        PacketUtils.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(
                mc.thePlayer.posX,
                mc.thePlayer.posY + 0.0625D,
                mc.thePlayer.posZ,
                false));

        PacketUtils.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(
                mc.thePlayer.posX,
                mc.thePlayer.posY,
                mc.thePlayer.posZ,
                false));
    }
}
