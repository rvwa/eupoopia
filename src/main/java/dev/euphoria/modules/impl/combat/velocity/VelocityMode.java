package dev.euphoria.modules.impl.combat.velocity;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.events.impl.player.HitSlowDownEvent;
import dev.euphoria.api.events.impl.player.PlayerAttackEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.utils.misc.IMinecraft;

public interface VelocityMode extends IMinecraft {
    default void onPacket(PacketReceivedEvent event) {}
    default void onTick(ClientTickEvent event) {}
    default void onAttack(PlayerAttackEvent event) {}
    default void onPreUpdate(PreUpdateEvent event) {}
    default void onHitSlowdown(HitSlowDownEvent event) {}
}
