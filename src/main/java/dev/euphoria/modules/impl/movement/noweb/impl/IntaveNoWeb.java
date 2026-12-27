package dev.euphoria.modules.impl.movement.noweb.impl;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.modules.impl.movement.noweb.NoWebMode;
import dev.euphoria.utils.player.MoveUtils;

public class IntaveNoWeb implements NoWebMode {
    @Override
    public void onTick(ClientTickEvent event) {
        if (!mc.thePlayer.isInWeb) return;
        if (!MoveUtils.isMoving()) return;

        if (mc.thePlayer.onGround) {
            if (mc.thePlayer.ticksExisted % 3 == 0) {
                MoveUtils.setSpeed(0.734f);
            } else {
                mc.thePlayer.jump();
                MoveUtils.setSpeed(0.346f);
            }
        }
    }
}
