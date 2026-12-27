package dev.euphoria.modules.impl.combat.fastbow;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.utils.misc.IMinecraft;

public interface FastBowMode extends IMinecraft {
    default void onMotion(MotionEvent event) {}
}
