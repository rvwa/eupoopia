package dev.euphoria.modules.impl.player;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemSnowball;

public final class FastUseModule extends Module {

    public FastUseModule() {
        super("Fast Use", "Uses items faster", ModuleCategory.PLAYER);
    }

    private final NumberProperty delay = new NumberProperty("Delay", 1, 0, 3, 1);
    private final Property<Boolean> allowBlocks = new Property<>("Allow Blocks", true);
    private final Property<Boolean> allowProjectiles = new Property<>("Allow Projectiles", true);

    @EventHook
    public void onMotion(MotionEvent event) {
        if (mc.thePlayer == null || mc.thePlayer.inventory == null
                || mc.thePlayer.inventory.getCurrentItem() ==
                null || !event.isPre()) {
            return;
        }

        if (allowBlocks.getValue() &&
                mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemBlock) {
            mc.rightClickDelayTimer =
                    Math.min(mc.rightClickDelayTimer, this.delay.getValue().intValue());
        }

        if (allowProjectiles.getValue()
            && mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemSnowball ||
                mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemEgg) {
            mc.rightClickDelayTimer =
                    Math.min(mc.rightClickDelayTimer, this.delay.getValue().intValue());
        }
    }
}
