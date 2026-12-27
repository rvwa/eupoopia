package dev.euphoria.modules.impl.movement.step.impl;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.modules.impl.movement.step.StepMode;

public class JumpStep implements StepMode {
    @Override
    public void onMotion(MotionEvent event) {
        if(event.isPre() && mc.thePlayer.onGround && mc.thePlayer.isCollidedHorizontally) {
            mc.thePlayer.jump();
        }
    }
}
