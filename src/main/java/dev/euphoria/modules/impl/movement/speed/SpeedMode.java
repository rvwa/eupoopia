package dev.euphoria.modules.impl.movement.speed;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.MoveEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.player.StrafeEvent;
import dev.euphoria.utils.misc.IMinecraft;

public interface SpeedMode extends IMinecraft {
    default void onPreUpdate(PreUpdateEvent event) {}
    default void onMotion(MotionEvent event) {}
    default void onStrafe(StrafeEvent event) {}
    default void onDisable() {}
    default void onEnable() {}

}