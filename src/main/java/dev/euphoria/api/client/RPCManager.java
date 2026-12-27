package dev.euphoria.api.client;

import de.florianmichael.viamcp.ViaMCP;
import dev.euphoria.Euphoria;
import dev.euphoria.utils.client.ServerUtils;
import lombok.Getter;
import net.arikia.dev.drpc.DiscordEventHandlers;
import net.arikia.dev.drpc.DiscordRPC;
import net.arikia.dev.drpc.DiscordRichPresence;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RPCManager {
    private DiscordRichPresence presence;

    @Getter
    private boolean running;

    private ExecutorService executor;

    private final String APPLICATION_ID = "1518124089783484457";

    private String currentState = "";
    private String currentDetails = "";

    private String largeImageKey = "";
    private String largeImageText = "";

    private String smallImageKey = "";
    private String smallImageText = "";

    private boolean showTimestamp = true;
    private long startTimestamp;

    public RPCManager() {
        this.executor = Executors.newSingleThreadExecutor();
        this.presence = new DiscordRichPresence();
        this.startTimestamp = Instant.now().getEpochSecond();
    }

    public void start() {
        if (running) return;

        running = true;

        DiscordEventHandlers handlers = new DiscordEventHandlers.Builder().setReadyEventHandler(user ->
            System.out.println("discord rpc work")
        ).build();

        DiscordRPC.discordInitialize(APPLICATION_ID, handlers, true, null);

        updatePresence("Launching Euphoria...", "", "large", Euphoria.VERSION, "", "");

        executor.execute(() -> {
            while (running) {
                DiscordRPC.discordRunCallbacks();

                try {
                    ServerData serverData = Minecraft.getMinecraft().getCurrentServerData();

                    if (serverData != null) {
                        if (ServerUtils.checkHypixel()) {
                            updateStatus(
                                    "In-Game (" + ViaMCP.INSTANCE.getAsyncVersionSlider().displayString + ")",
                                    "Playing on Hypixel in " + ServerUtils.getGameMode().name().toLowerCase(),
                                    "hypixel",
                                    ServerUtils.getGameMode().name()
                            );


                        } else {

                            updateStatus(
                                    "In-Game (" + ViaMCP.INSTANCE.getAsyncVersionSlider().displayString + ")",
                                    serverData.serverIP,
                                    "mc",
                                    ""
                            );
                        }


                    } else if (Minecraft.getMinecraft().isSingleplayer()) {


                        updateStatus(
                                "In-Game (" + ViaMCP.INSTANCE.getAsyncVersionSlider().displayString + ")",
                                "Singleplayer"
                        );

                        updateSmallImage("mc", "");
                    }


                    Thread.sleep(1000);


                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void shutdown() {
        running = false;
        executor.shutdown();
        DiscordRPC.discordShutdown();
    }

    /**
     * Updates the rich presence with all customizable fields
     */
    public void updatePresence(String state, String details, String largeImageKey,
                               String largeImageText, String smallImageKey, String smallImageText) {
        if (!running) return;

        this.currentState = state;
        this.currentDetails = details;
        this.largeImageKey = largeImageKey;
        this.largeImageText = largeImageText;
        this.smallImageKey = smallImageKey;
        this.smallImageText = smallImageText;

        presence.state = state;
        presence.details = details;
        presence.largeImageKey = largeImageKey;
        presence.largeImageText = largeImageText;
        presence.smallImageKey = smallImageKey;
        presence.smallImageText = smallImageText;

        if (showTimestamp) {
            presence.startTimestamp = startTimestamp;
        } else {
            presence.startTimestamp = 0;
        }

        DiscordRPC.discordUpdatePresence(presence);
    }

    /**
     * Quick update for state and details only
     */
    public void updateStatus(String state, String details) {
        updatePresence(state, details, largeImageKey, largeImageText, smallImageKey, smallImageText);
    }

    // Update state and small image
    public void updateStatus(String state, String details, String smallImageKey, String smallImageText) {
        updatePresence(state, details, largeImageKey, largeImageText, smallImageKey, smallImageText);
    }

    /**
     * Updates just the large image
     */
    public void updateLargeImage(String imageKey, String imageText) {
        updatePresence(currentState, currentDetails, imageKey, imageText, smallImageKey, smallImageText);
    }

    /**
     * Updates just the small image
     */
    public void updateSmallImage(String imageKey, String imageText) {
        updatePresence(currentState, currentDetails, largeImageKey, largeImageText, imageKey, imageText);
    }

    /**
     * Toggle timestamp visibility
     */
    public void setShowTimestamp(boolean show) {
        this.showTimestamp = show;
        updatePresence(currentState, currentDetails, largeImageKey, largeImageText, smallImageKey, smallImageText);
    }

    /**
     * Reset the elapsed time counter
     */
    public void resetTimestamp() {
        this.startTimestamp = Instant.now().getEpochSecond();
        if (showTimestamp) {
            updatePresence(currentState, currentDetails, largeImageKey, largeImageText, smallImageKey, smallImageText);
        }
    }
}
