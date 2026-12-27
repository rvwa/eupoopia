package dev.euphoria.modules.impl.misc;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.MultiModeProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.network.play.server.S02PacketChat;

public class AnticheatModule extends Module {
    private boolean banMsg = false;

    public Property<Boolean> autoblockCheck = new Property<Boolean>("Auto Block Check", true);
    public Property<Boolean> noSlowCheck = new Property<Boolean>("No Slow Check", true);
    public Property<Boolean> scaffoldCheck = new Property<>("Scaffold Check", true);
    public Property<Boolean> stepCheck = new Property<Boolean>("Step Check", true);
    public Property<Boolean> timerCheck = new Property<Boolean>("Timer Check", true);

    public Property<Boolean> whitelistTeam = new Property<>("Whitelist Team", true);
    public Property<Boolean> autoWdr = new Property<>("Auto WDR", true);

    public Property<Boolean> banDetector = new Property<>("Ban Detector", false);
    public Property<Boolean> autoDisconnect = new Property<>("Auto Disconnect", false, ()->banDetector.getValue());

    @EventHook
    public void onPacket(PacketReceivedEvent event) {
        if (event.getPacket() instanceof S02PacketChat) {
            S02PacketChat thePacket = (S02PacketChat) event.getPacket();
            banMsg = thePacket.getChatComponent().getUnformattedText().toLowerCase()
                    .trim().contains("a player has been removed from your game.");
            if (banMsg && autoDisconnect.getValue()) {
                Euphoria.sendChatMessage("A player was removed from the game, so you were put to the lobby!");
                mc.thePlayer.sendChatMessage("/hub");
            }
        }
    }

    public AnticheatModule() {
        super("Anticheat", "Custom euphoria anticheat.", ModuleCategory.MISC);
    }
}
