package dev.euphoria.managers.impl;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.events.impl.client.PacketSendEvent;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.server.S09PacketHeldItemChange;
import net.minecraft.network.play.server.S0CPacketSpawnPlayer;

public class BadPacketsManager {
    public boolean C08;
    public boolean C07;
    private boolean C02;
    public boolean C09;
    public static boolean delayAttack;
    public boolean delay;
    public static int playerSlot = -1;
    public int serverSlot = -1;

    @EventHook
    public void onPacketSend(PacketSendEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (event.getPacket() instanceof C02PacketUseEntity) { // sending a C07 on the same tick as C02 can ban, this usually happens when you unblock and attack on the same tick
            if (C07) {
                event.setCancelled(true);
                return;
            }
            C02 = true;
        } else if (event.getPacket() instanceof C08PacketPlayerBlockPlacement) {
            C08 = true;
        } else if (event.getPacket() instanceof C07PacketPlayerDigging) {
            C07 = true;
        } else if (event.getPacket() instanceof C09PacketHeldItemChange) {
            if (((C09PacketHeldItemChange) event.getPacket()).getSlotId() == playerSlot && ((C09PacketHeldItemChange) event.getPacket()).getSlotId() == serverSlot) {
                event.setCancelled(true);
                return;
            }
            C09 = true;
            serverSlot = playerSlot = ((C09PacketHeldItemChange) event.getPacket()).getSlotId();

        }
    }

    @EventHook
    public void onPacketReceived(PacketReceivedEvent event) {
        if (event.getPacket() instanceof S09PacketHeldItemChange) {
            S09PacketHeldItemChange packet = (S09PacketHeldItemChange) event.getPacket();
            if (packet.getHeldItemHotbarIndex() >= 0 && packet.getHeldItemHotbarIndex() < InventoryPlayer.getHotbarSize()) {
                serverSlot = packet.getHeldItemHotbarIndex();
            }
        }
        else if (event.getPacket() instanceof S0CPacketSpawnPlayer && Minecraft.getMinecraft().thePlayer != null) {
            if (((S0CPacketSpawnPlayer) event.getPacket()).getEntityID() != Minecraft.getMinecraft().thePlayer.getEntityId()) {
                return;
            }
            this.playerSlot = -1;
        }
    }


    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        if (delay) {
            delayAttack = false;
            delay = false;
        }
        if (C08 || C09) {
            delay = true;
            delayAttack = true;
        }
        C08 = C07 = C02 = C09 = false;
    }
}
