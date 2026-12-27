package dev.euphoria.modules.impl.movement.flight.impl;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.StrafeEvent;
import dev.euphoria.modules.impl.movement.FlightModule;
import dev.euphoria.modules.impl.movement.flight.FlightMode;
import dev.euphoria.utils.player.MoveUtils;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class MotionFlight implements FlightMode {
    private final FlightModule parent;

    @Override
    public void onStrafe(StrafeEvent event) {
        event.setSpeed(parent.motionSpeed.getValue());
        mc.thePlayer.motionY = mc.gameSettings.keyBindJump.isKeyDown() ? 0.5
                : mc.gameSettings.keyBindSneak.isKeyDown() ? -0.5 : 0;
    }
}
