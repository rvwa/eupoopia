package dev.euphoria.modules.impl.player.nofall.impl;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.managers.impl.BlinkManager;
import dev.euphoria.modules.impl.player.nofall.NoFallMode;
import dev.euphoria.utils.player.BlockUtils;
import dev.euphoria.utils.player.packet.PacketUtils;
import net.minecraft.network.play.client.C03PacketPlayer;

public class VanillaNoFall implements NoFallMode {
    @Override
    public void onTick(ClientTickEvent event) {

        // WHY THE HELL WAS THIS BLINK?! -lumie

        if (mc.thePlayer.fallDistance >= 3) {
            PacketUtils.sendPacket(new C03PacketPlayer(true));
        }
    }
}
