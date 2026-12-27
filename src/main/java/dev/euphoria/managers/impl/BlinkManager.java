package dev.euphoria.managers.impl;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.events.impl.client.PacketSendEvent;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.world.WorldJoinEvent;
import dev.euphoria.utils.player.packet.PacketUtils;
import net.minecraft.network.Packet;

import java.util.ArrayList;
import java.util.List;

public class BlinkManager {

    public static boolean enabled;
    private static boolean disable = false;
    public static final List<Packet<?>> blinkedSendPackets = new ArrayList<>();
    public static final List<Packet<?>> blinkedReceivePackets = new ArrayList<>();

    @EventHook
    public void onPacketSend(PacketSendEvent event) {
        if (enabled) {
            blinkedSendPackets.add(event.getPacket());
            event.setCancelled(true);
        }
    }

    @EventHook
    public void onPacketReceived(PacketReceivedEvent event) {
        if (enabled) {
            blinkedReceivePackets.add(event.getPacket());
            event.setCancelled(true);
        }
    }

    @EventHook
    public void onWorldJoin(WorldJoinEvent event) {
        if (enabled) disable();
    }

    @EventHook
    public void onMotion(MotionEvent event) {
        if (event.isPre()) return;
        if (!disable) return;
        enabled = false;
        disable = false;

        List<Packet<?>> sendCopy = new ArrayList<>(blinkedSendPackets);
        List<Packet<?>> receiveCopy = new ArrayList<>(blinkedReceivePackets);
        blinkedSendPackets.clear();
        blinkedReceivePackets.clear();

        for (Packet<?> packet : sendCopy) PacketUtils.queue(packet);
        for (Packet<?> packet : receiveCopy) PacketUtils.queue(packet);
    }

    public static void enable() {
        blinkedSendPackets.clear();
        blinkedReceivePackets.clear();
        enabled = true;
    }

    public static void disable() {
        disable = true;
    }
}
