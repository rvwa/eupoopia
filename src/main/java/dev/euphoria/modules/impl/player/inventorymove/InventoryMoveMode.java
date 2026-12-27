package dev.euphoria.modules.impl.player.inventorymove;


import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.events.impl.client.PacketSendEvent;
import dev.euphoria.utils.misc.IMinecraft;

public interface InventoryMoveMode extends IMinecraft {
    default void onTick(ClientTickEvent event) {}
    default void onPacketReceive(PacketReceivedEvent event) {}
    default void onPacketSend(PacketSendEvent event) {}
    default void onDisable() {}
}
