package dev.euphoria.modules.impl.misc;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.PacketSendEvent;
import dev.euphoria.api.events.impl.world.TeleportEvent;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;

public final class NoRotateModule extends Module {
    private float yaw, pitch;
    private boolean teleport;

    @EventHook
    public void onTeleportEvent(TeleportEvent event) {
        this.yaw = event.getYaw();
        this.pitch = event.getPitch();

        event.setYaw(mc.thePlayer.rotationYaw);
        event.setPitch(mc.thePlayer.rotationPitch);

        teleport = true;
    }

    @EventHook
    public void onPacket(PacketSendEvent event) {
        Packet<?> packet = event.getPacket();

        if(teleport && packet instanceof C03PacketPlayer.C06PacketPlayerPosLook) {
            final C03PacketPlayer.C06PacketPlayerPosLook c06PacketPlayerPosLook = ((C03PacketPlayer.C06PacketPlayerPosLook) packet);

            c06PacketPlayerPosLook.yaw = this.yaw;
            c06PacketPlayerPosLook.pitch = this.pitch;

            event.setPacket(c06PacketPlayerPosLook);

            this.teleport = false;
        }
    }

    public NoRotateModule() {
        super("No Rotate", "Prevents the server from rotating you.", ModuleCategory.MISC);
    }
}
