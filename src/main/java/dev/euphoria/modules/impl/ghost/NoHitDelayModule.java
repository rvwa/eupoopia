package dev.euphoria.modules.impl.ghost;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;

public final class NoHitDelayModule extends Module {

    public NoHitDelayModule() {
        super("No Hit Delay", "Fixes a 1.8 bug giving you delay when hitting", ModuleCategory.GHOST);
    }

    @EventHook
    public void onMotion(MotionEvent event) {
        if(mc.inGameHasFocus) mc.leftClickCounter = 0;
    }
}
