package dev.euphoria.modules.impl.movement.step.impl;

import dev.euphoria.api.events.impl.player.MoveEvent;
import dev.euphoria.modules.impl.movement.StepModule;
import dev.euphoria.modules.impl.movement.step.StepMode;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class VanillaStep implements StepMode {
    private final StepModule parent;

    @Override
    public void onMove(MoveEvent event) {
        mc.thePlayer.stepHeight = parent.vanillaStepHeight.getValue().floatValue();
    }

    @Override
    public void onDisable() {
        mc.thePlayer.stepHeight = 0.5F;
    }
}
