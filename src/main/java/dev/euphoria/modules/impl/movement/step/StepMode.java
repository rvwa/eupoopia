package dev.euphoria.modules.impl.movement.step;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.MoveEvent;
import dev.euphoria.api.events.impl.player.StepEvent;
import dev.euphoria.utils.misc.IMinecraft;

public interface StepMode extends IMinecraft {
    default void onMotion(MotionEvent event) {}
    default void onStep(StepEvent event) {}
    default void onMove(MoveEvent event) {}
    default void onDisable() {}
}
