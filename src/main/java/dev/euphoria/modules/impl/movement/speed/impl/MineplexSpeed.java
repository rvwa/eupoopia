package dev.euphoria.modules.impl.movement.speed.impl;

import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.modules.impl.movement.speed.SpeedMode;
import dev.euphoria.utils.player.MoveUtils;

public class MineplexSpeed implements SpeedMode {
    @Override
    public void onPreUpdate(PreUpdateEvent event) {
        mc.gameSettings.keyBindJump.pressed =
                MoveUtils.isMoving()
                        && MoveUtils.isOnGround();

        // deprecated 5/18/2026
        if (mc.thePlayer.offGroundTicks > 0) {
           // mc.timer.timerSpeed = 1.8f;
        } else {
           // mc.timer.timerSpeed = 1.0f;
        }
    }
}
