package dev.euphoria.modules.impl.movement.wallclimb;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.utils.misc.IMinecraft;

public interface WallClimbMode extends IMinecraft {
    default void onMotion(MotionEvent event) {}
}
