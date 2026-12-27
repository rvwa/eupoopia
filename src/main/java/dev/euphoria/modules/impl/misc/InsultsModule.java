package dev.euphoria.modules.impl.misc;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.network.play.server.S02PacketChat;
import org.apache.commons.lang3.RandomUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

public final class InsultsModule extends Module {

    private final String[] deathMessages = {
            "killed by",
            "void by",
            "slain by",
            "void while escaping",
            "was killed with magic while fighting",
            "couldn't fly while escaping",
            "fell to their death while escaping",
            "Eliminating a player",
            "You killed "
    };

    private final List<String> defaultInsults = Arrays.asList(
            "Why waste another game without Euphoria?",
            "get serious get Euphoria.",
            "Sorry about that you can get Euphoria at " + Euphoria.WEBSITE + "!"
    );

    public InsultsModule() {
        super("Insults", "Insult people on kill.", ModuleCategory.MISC);
    }

    @EventHook
    public void onPacket(PacketReceivedEvent event) {
        if (mc.thePlayer == null || !(event.getPacket() instanceof S02PacketChat))
            return;

        S02PacketChat packetChat = (S02PacketChat) event.getPacket();
        String chatComponent = packetChat.getChatComponent().getUnformattedText();

        List<String> loadedInsults = getMessages();
        if (loadedInsults.isEmpty()) return;

        String username = mc.getSession().getUsername();

        boolean containsStaticDeath = Arrays.stream(deathMessages)
                .anyMatch(msg -> chatComponent.contains(msg + " " +
                        username) || chatComponent.contains(msg));

        boolean containsPersonalizedDeath = chatComponent.contains("was slain by " + username) ||
                        chatComponent.contains("was killed by " + username) ||
                        chatComponent.contains("has been killed by " + username);

        boolean isKillKeyword = chatComponent.contains("KILL!");

        if (containsStaticDeath || containsPersonalizedDeath || isKillKeyword) {
            String randomInsult = loadedInsults.get(RandomUtils.nextInt(0, loadedInsults.size()));
            mc.thePlayer.sendChatMessage(randomInsult);
        }
    }

    private List<String> getMessages() {
        File euphoriaDir = new File(mc.mcDataDir, "Euphoria");
        File insultsFile = new File(euphoriaDir, "Insults.txt");

        if (!insultsFile.exists()) {
            try {
                if (!euphoriaDir.exists()) {
                    euphoriaDir.mkdirs();
                }
                insultsFile.createNewFile();
                Files.write(insultsFile.toPath(), defaultInsults);
                return defaultInsults;
            } catch (IOException e) {
                e.printStackTrace();
                return defaultInsults;
            }
        }

        try {
            List<String> lines = Files.readAllLines(insultsFile.toPath());
            lines.removeIf(String::isEmpty);
            return lines.isEmpty() ? defaultInsults : lines;
        } catch (IOException e) {
            e.printStackTrace();
            return defaultInsults;
        }
    }
}