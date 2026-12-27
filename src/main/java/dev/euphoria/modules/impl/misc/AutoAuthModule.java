package dev.euphoria.modules.impl.misc;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.network.play.server.S02PacketChat;

public final class AutoAuthModule extends Module {

    public AutoAuthModule() {
        super("Auto Auth", "Automatically authenticate on cracked servers", ModuleCategory.MISC);
    }

    private static final String[] REGISTER_KEYWORDS = {
            "/register",    // English
            "/registrar",   // Spanish/Portuguese
            "/reg",         // Short form
            "/зарег",       // Russian (zareg)
            "/rejestracja", // Polish
            "/cadastrar",   // Portuguese
            "/kayit",       // Turkish
            "/enregistrer"  // French
    };

    private final Property<String> password = new Property<>("Password", "amog123");
    private final Property<Boolean> doublePassword = new Property<>("Double Password", true);

    @EventHook
    public void onPacket(PacketReceivedEvent event) {
        if (mc.thePlayer == null || !(event.getPacket() instanceof S02PacketChat))
            return;

        S02PacketChat packetChat = (S02PacketChat) event.getPacket();
        String chatComponent = packetChat.getChatComponent().getUnformattedText().toLowerCase();

        String passwordMessage;

        if (doublePassword.getValue()) {
            passwordMessage = password.getValue() + " " + password.getValue();
        } else {
            passwordMessage = password.getValue();
        }

        for (String keyword : REGISTER_KEYWORDS) {
            if (chatComponent.contains(keyword.toLowerCase())) {
                mc.thePlayer.sendChatMessage(keyword + " " + passwordMessage);
                break;
            }
        }
    }
}
