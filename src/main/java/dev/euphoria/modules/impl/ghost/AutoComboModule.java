package dev.euphoria.modules.impl.ghost;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.PlayerAttackEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;

public final class AutoComboModule extends Module {

    public AutoComboModule() {
        super("Auto Combo", "Automatically w-taps to combo giving the target more knockback", ModuleCategory.GHOST);
    }

    private final NumberProperty chance = new NumberProperty("Chance", 100, 0, 100, 1);

    private boolean unsprint, wtap;

    @EventHook
    public void onAttack(PlayerAttackEvent event) {
        if (event.target == null) return;

        wtap = Math.random() * 100 < chance.getValue()
                && event.target.hurtTime >= 6;

        if (!wtap || unsprint) return;

        if (mc.thePlayer.isSprinting()
                || mc.gameSettings.keyBindSprint.isKeyDown()) {
            mc.gameSettings.keyBindSprint.pressed = true;
            unsprint = true;
        }
    }

    @EventHook
    public void onMotion(MotionEvent event) {
        if (!event.isPre()) return;
        if (!wtap) return;

        if (unsprint && Math.random() * 100 < chance.getValue()) {
            mc.gameSettings.keyBindSprint.pressed = false;
            unsprint = false;
        }
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix("W-Tap");
    }
}
