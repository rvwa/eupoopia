package dev.euphoria.modules.impl.movement;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.LadderEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;

public final class FastLadderModule extends Module {

    public FastLadderModule() {
        super("Fast Ladder", "Climb up ladders fast", ModuleCategory.MOVEMENT);
    }

    private final NumberProperty motionY = new NumberProperty("Motion Y", 0.5f, 0.1f, 1.0f, 0.1f);
    private final Property<Boolean> stopOnEnd = new Property<>("Stop On End", true);

    private boolean wasOnLadder;

    @EventHook
    public void onLadder(LadderEvent event) {
        event.setMotionY(motionY.getValue());
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        if (this.stopOnEnd.getValue() && !mc.thePlayer.isOnLadder()
                && this.wasOnLadder) {
            mc.thePlayer.motionY = 0.20000000298023224;
        }
        this.wasOnLadder = mc.thePlayer.isOnLadder();
    }
}
