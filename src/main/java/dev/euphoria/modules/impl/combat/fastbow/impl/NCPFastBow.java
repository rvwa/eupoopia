package dev.euphoria.modules.impl.combat.fastbow.impl;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.modules.impl.combat.FastBowModule;
import dev.euphoria.modules.impl.combat.fastbow.FastBowMode;
import dev.euphoria.utils.player.packet.PacketUtils;
import net.minecraft.item.ItemBow;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.BlockPos;
import org.lwjgl.input.Mouse;

public class NCPFastBow implements FastBowMode {
    private final FastBowModule parent;

    private int ticks;

    public NCPFastBow(FastBowModule parent) {
        this.parent = parent;
    }

    @Override
    public void onMotion(MotionEvent event) {
        if(!event.isPre()) return;

        if(mc.thePlayer.getHeldItem() != null) {
            if (mc.thePlayer.getHeldItem().getItem() instanceof ItemBow) {
                if (Mouse.isButtonDown(1)) {
                    if (ticks >= parent.tickDelay.getValue() && mc.thePlayer.getItemInUseCount() >= 3) {
                        ticks = 0;
                        PacketUtils.sendPacket(new C07PacketPlayerDigging(
                                C07PacketPlayerDigging.Action.RELEASE_USE_ITEM,
                                BlockPos.ORIGIN,
                                mc.thePlayer.getHorizontalFacing()));
                        PacketUtils.sendPacket(new C08PacketPlayerBlockPlacement(
                                mc.thePlayer.getItemInUse()));
                        mc.thePlayer.stopUsingItem();
                    }
                    ticks++;
                }
            }
        }
    }
}
