package dev.euphoria.modules.impl.player.nofall;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.utils.misc.IMinecraft;

public interface NoFallMode extends IMinecraft {
    default void onTick(ClientTickEvent event) {}
    default void onPreUpdate(PreUpdateEvent event) {}
    default void onDisable() {}
}
