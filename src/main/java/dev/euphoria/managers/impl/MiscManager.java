package dev.euphoria.managers.impl;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.PacketSendEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.render.Render2DEvent;
import dev.euphoria.api.events.impl.world.WorldJoinEvent;
import dev.euphoria.utils.client.ViaMCPUtils;
import dev.euphoria.utils.misc.Timer;
import dev.euphoria.utils.render.DragUtils;
import net.minecraft.network.play.client.C03PacketPlayer;

public class MiscManager {

    private final Timer timer = new Timer();
    private static float lastYaw, lastPitch;

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        if (timer.hasTimeElapsed(30000)) {
            // this works again!
            // the issue was it was erroring parsing a null value in descriptor property, so I just added a placeholder value in DescriptorProperty.
            Euphoria.INSTANCE.getConfigManager().saveConfig("default");
            Euphoria.INSTANCE.getBindsConfig().saveToFile();
            System.out.println("Autosaved modules and binds.");
            timer.reset();
        }
    }

    @EventHook
    public void onRender2D(Render2DEvent event) {
        DragUtils.update();
    }

    @EventHook
    public void onPacketSend(PacketSendEvent event) {
        ViaMCPUtils.handleFixedSendPackets(event);

        // AimModulo360 and AimDuplicateLook Fix
        if (event.getPacket() instanceof C03PacketPlayer) {

            C03PacketPlayer packet = (C03PacketPlayer) event.getPacket();

            float yaw = packet.getYaw();
            if (yaw < 360.0f && yaw > -360.0f) {
                packet.yaw = yaw + 720f;
            }

            if (lastYaw == packet.getYaw() && lastPitch == packet.getPitch()) {
                packet.yaw = packet.getYaw() + 0.001f;
            }
            lastYaw = packet.getYaw();
            lastPitch = packet.getPitch();
        }
    }

    @EventHook
    public void onWorldJoin(WorldJoinEvent event) {
        ViaMCPUtils.initialized = false;
    }
}
