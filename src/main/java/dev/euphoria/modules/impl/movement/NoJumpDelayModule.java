package dev.euphoria.modules.impl.movement;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;

public final class NoJumpDelayModule extends Module {

    public NoJumpDelayModule() {
        super("No Jump Delay", "Removes the jump delay when jumping", ModuleCategory.MOVEMENT);
    }

    @EventHook
    public void onTick(ClientTickEvent event) {
        mc.thePlayer.jumpTicks = 0;
    }
}
