package dev.euphoria.modules.impl.movement.noslow.impl;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.managers.impl.LagManager;
import dev.euphoria.modules.impl.movement.NoSlowModule;
import dev.euphoria.modules.impl.movement.noslow.NoSlowMode;
import dev.euphoria.utils.player.packet.PacketUtils;
import lombok.AllArgsConstructor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class IntaveNoSlow implements NoSlowMode {

    private final NoSlowModule module;

    private boolean usingItem;

    public IntaveNoSlow(NoSlowModule module) {
        this.module = module;
    }

    @Override
    public void onMotion(MotionEvent event) {
        if (!event.isPre()) return;
        if (!module.isEnabled()) return;
        if (mc.thePlayer == null) return;
        if (mc.thePlayer.getHeldItem() == null) return;

        Item item = mc.thePlayer.getHeldItem().getItem();

        if (mc.thePlayer.isUsingItem()) {
            if (module.sword.getValue() && item instanceof ItemSword) {

                LagManager.enabled = true;

                if (mc.thePlayer.ticksExisted % 5 == 0) {

                    PacketUtils.sendPacket(
                            new C07PacketPlayerDigging(
                                    C07PacketPlayerDigging.Action.RELEASE_USE_ITEM,
                                    BlockPos.ORIGIN,
                                    EnumFacing.DOWN
                            )
                    );

                    LagManager.dispatch();

                    PacketUtils.sendPacket(
                            new C08PacketPlayerBlockPlacement(
                                    mc.thePlayer.getHeldItem()
                            )
                    );
                }

            } else if ((module.food.getValue() && item instanceof ItemFood) ||
                            (module.bow.getValue() && item instanceof ItemBow)
            ) {
                LagManager.disable();
            }

            usingItem = true;

        } else if (usingItem) {
            usingItem = false;
            LagManager.disable();
        }
    }
}