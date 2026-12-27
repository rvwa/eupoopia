package dev.euphoria.modules.impl.render;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.network.play.server.S03PacketTimeUpdate;

import java.time.LocalTime;

public class AmbienceModule extends Module {

    public AmbienceModule() {
        super("Ambience", "Changed the world appearance properties", ModuleCategory.RENDER);
    }

    public final Property<Boolean> realTime = new Property<Boolean>("Real World Time", false);
    public final NumberProperty time = new NumberProperty("Time", 6000.0f, 0.0f, 24000.0f, 100.0f, () -> !realTime.getValue());

    @EventHook
    public void onTick(ClientTickEvent event) {
        if (mc.theWorld == null) return;

        if (!realTime.getValue()) {
            mc.theWorld.setWorldTime(time.getValue().longValue());
        } else {
            long mTime;

            final LocalTime localTime = LocalTime.now();
            final int hour = localTime.getHour();
            final int minute = localTime.getMinute();

            final long totalMinutes = hour * 60L + minute;
            long minecraftTime = (totalMinutes * 1000L / 1440L) * 24L;
            mTime = (minecraftTime + 18000L) % 24000L;

            mc.theWorld.setWorldTime(mTime);
        }
    }

    @EventHook
    public void onPacketReceive(PacketReceivedEvent event) {
        if (mc.theWorld == null) return;

        if (event.getPacket() instanceof S03PacketTimeUpdate) {
            event.setCancelled(true);
        }
    }
}
