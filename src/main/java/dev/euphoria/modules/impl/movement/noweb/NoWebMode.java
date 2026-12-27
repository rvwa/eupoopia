package dev.euphoria.modules.impl.movement.noweb;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.utils.misc.IMinecraft;

public interface NoWebMode extends IMinecraft {
    default void onTick(ClientTickEvent event) {}
}
