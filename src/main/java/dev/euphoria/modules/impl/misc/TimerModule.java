package dev.euphoria.modules.impl.misc;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;

public final class TimerModule extends Module {

    public TimerModule() {
        super("Timer", "Changes the game speed", ModuleCategory.MISC);
    }

    private final NumberProperty amount = new NumberProperty("Amount", 1f, 0f, 5f, 0.1f);

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        mc.timer.timerSpeed = amount.getValue().floatValue();
    }

    @Override
    public void onDisable() {
        mc.timer.resetTimerSpeed();
    }
}
