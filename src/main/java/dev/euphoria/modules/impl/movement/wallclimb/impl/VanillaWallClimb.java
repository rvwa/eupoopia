package dev.euphoria.modules.impl.movement.wallclimb.impl;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.modules.impl.movement.wallclimb.WallClimbMode;

public class VanillaWallClimb implements WallClimbMode {
    @Override
    public void onMotion(MotionEvent event) {
        if(!event.isPre()) return;

        if (mc.thePlayer.isCollidedHorizontally) {
            mc.thePlayer.jump();
        }
    }
}
