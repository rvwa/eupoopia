package dev.euphoria.modules.impl.combat.criticals;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.PlayerAttackEvent;
import dev.euphoria.utils.misc.IMinecraft;

public interface CriticalsMode extends IMinecraft {
    default void onAttack(PlayerAttackEvent event) {}
    default void onEnable() {}
    default void onMotion(MotionEvent event) {}
    default void onDisable() {}
}
