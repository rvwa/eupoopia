package dev.euphoria.modules.impl.movement.noslow.impl;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.StrafeEvent;
import dev.euphoria.modules.impl.movement.NoSlowModule;
import dev.euphoria.modules.impl.movement.SpeedModule;
import dev.euphoria.modules.impl.movement.noslow.NoSlowMode;
import dev.euphoria.utils.player.MoveUtils;
import lombok.AllArgsConstructor;
import net.minecraft.item.*;

@AllArgsConstructor
public class MatrixNoSlow implements NoSlowMode {
    private final NoSlowModule parent;

    // TODO: could probably make this faster idk :p

    @Override
    public void onStrafe(StrafeEvent event) {
        if (!mc.thePlayer.isUsingItem()) return;

        Item item = mc.thePlayer.getHeldItem().getItem();
        SpeedModule speedModule = Euphoria.INSTANCE.getModuleManager().getModule(SpeedModule.class);

        boolean speedEnabled = speedModule.isEnabled();
        boolean hurtTime = mc.thePlayer.hurtTime > 1;

        double factor = 0.554;
        double safeFactor = 0.5591; // this is probably the max u can go

        if (parent.food.getValue() && item instanceof ItemFood) {
            if (mc.thePlayer.isSprinting()) {
                mc.thePlayer.setSprinting(false);
            }

            mc.thePlayer.motionX *= safeFactor + 0.1;
            mc.thePlayer.motionZ *= safeFactor + 0.1;
        }

        if (parent.sword.getValue() && item instanceof ItemSword) {
            if (mc.thePlayer.isSprinting()) {
                mc.thePlayer.setSprinting(false);
            }

            mc.thePlayer.motionX *= safeFactor;
            mc.thePlayer.motionZ *= safeFactor;
        }

        if (parent.bow.getValue() && item instanceof ItemBow) {
            if (mc.thePlayer.isSprinting()) {
                mc.thePlayer.setSprinting(false);
            }

            mc.thePlayer.motionX *= safeFactor - 0.3;
            mc.thePlayer.motionZ *= safeFactor - 0.3;
        }

        if (parent.potion.getValue() && item instanceof ItemPotion) {
            if (mc.thePlayer.isSprinting()) {
                mc.thePlayer.setSprinting(false);
            }

            mc.thePlayer.motionX *= safeFactor + 0.1;
            mc.thePlayer.motionZ *= safeFactor + 0.1;
        }
    }
}
