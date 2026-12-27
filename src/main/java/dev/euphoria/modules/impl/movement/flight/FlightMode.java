package dev.euphoria.modules.impl.movement.flight;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.StrafeEvent;
import dev.euphoria.utils.misc.IMinecraft;

public interface FlightMode extends IMinecraft {
    default void onMotion(MotionEvent event) {}
    default void onStrafe(StrafeEvent event) {}
}
