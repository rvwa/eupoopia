package dev.euphoria.modules.impl.misc;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.network.play.server.S2EPacketCloseWindow;

public final class NoGuiClosingModule extends Module {
    private final Property<Boolean> chatOnly = new Property<>("Chat Only", false);

    @EventHook
    public void onPacket(PacketReceivedEvent event) {
        if (event.getPacket() instanceof S2EPacketCloseWindow
                && (mc.currentScreen instanceof GuiChat || !chatOnly.getValue())) {
            event.setCancelled(true);
        }
    }

    public NoGuiClosingModule() {
        super("NoGuiClosing", "Stops the server from closing the gui.", ModuleCategory.MISC);
    }
}
