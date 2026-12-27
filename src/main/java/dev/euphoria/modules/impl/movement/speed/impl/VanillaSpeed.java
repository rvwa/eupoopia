package dev.euphoria.modules.impl.movement.speed.impl;

import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.player.StrafeEvent;
import dev.euphoria.modules.impl.movement.SpeedModule;
import dev.euphoria.modules.impl.movement.speed.SpeedMode;
import dev.euphoria.utils.player.MoveUtils;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class VanillaSpeed implements SpeedMode {
    private final SpeedModule parent;

    @Override
    public void onStrafe(StrafeEvent event) {
        if (MoveUtils.isMoving() && mc.thePlayer.onGround) {
            mc.thePlayer.jump();
        }

        event.setSpeed(parent.speed.getValue().floatValue());
    }
}
