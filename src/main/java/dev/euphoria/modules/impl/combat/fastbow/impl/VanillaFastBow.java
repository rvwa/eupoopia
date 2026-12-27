package dev.euphoria.modules.impl.combat.fastbow.impl;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.modules.impl.combat.fastbow.FastBowMode;
import dev.euphoria.utils.player.packet.PacketUtils;
import net.minecraft.item.ItemBow;
import net.minecraft.network.play.client.C03PacketPlayer;
import org.lwjgl.input.Mouse;

public class VanillaFastBow implements FastBowMode {

    @Override
    public void onMotion(MotionEvent event) {
        if(!event.isPre()) return;

        if(mc.thePlayer.getHeldItem() != null) {
            if (mc.thePlayer.getHeldItem().getItem() instanceof ItemBow) {
                if (Mouse.isButtonDown(1)) {
                    for (int i = 0; i < 20; i++) {
                        mc.rightClickDelayTimer = 0;
                        PacketUtils.sendPacket(new
                                C03PacketPlayer.C04PacketPlayerPosition(
                                mc.thePlayer.posX, mc.thePlayer.posY,
                                mc.thePlayer.posZ, mc.thePlayer.onGround));
                    }
                    mc.playerController.onStoppedUsingItem(mc.thePlayer);
                }
            }
        }
    }
}
