package dev.euphoria;

import com.viaversion.viaversion.api.Via;
import de.florianmichael.viamcp.ViaMCP;
import dev.euphoria.api.client.ClientSettings;
import dev.euphoria.api.auth.EuphoriaAccount;
import dev.euphoria.api.config.BindsConfig;
import dev.euphoria.api.config.ConfigManager;
import dev.euphoria.api.events.EventBus;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.GameStartupEvent;
import dev.euphoria.api.gui.click.newdropdown.DropdownGui;
import dev.euphoria.api.gui.main.background.EuphoriaBackground;
import dev.euphoria.managers.ManagerWrapper;
import dev.euphoria.managers.impl.NotificationManager;
import dev.euphoria.api.client.RPCManager;
import dev.euphoria.modules.ModuleManager;
import dev.euphoria.modules.impl.render.ClickGuiModule;
import dev.euphoria.utils.client.FriendUtils;
import dev.euphoria.utils.client.LoggingUtils;
import dev.euphoria.utils.client.ViaMCPUtils;
import lombok.Getter;
import lombok.Setter;

public class Euphoria {
    public static final Euphoria INSTANCE = new Euphoria();
    public static final String NAME = "Euphoria";
    public static final String BUILD = "Development";
    public static final String VERSION = "0.1", WEBSITE = "euphoria.rip";
    public static final String FULL = NAME + " " + VERSION + " " + BUILD;

    @Getter @Setter
    public String serverip;

    private EventBus eventBus;
    @Getter
    private RPCManager rpcManager;
    @Getter
    private ModuleManager moduleManager;
    @Getter
    private ConfigManager configManager;
    @Getter
    private final DropdownGui clickGui = new DropdownGui();
    @Getter
    private BindsConfig bindsConfig;
    @Getter
    private NotificationManager notificationManager;
    @Getter
    private EuphoriaAccount euphoriaAccount;

    private ClientSettings clientSettings;
    private EuphoriaBackground euphoriaBackground;

    private Euphoria() {
        getEventBus().subscribe(this);
    }

    @EventHook
    public void onGameStartup(GameStartupEvent event) {
        moduleManager = new ModuleManager();
        moduleManager.postInit();
        configManager = new ConfigManager();
        configManager.loadConfig("default");
        bindsConfig = new BindsConfig();
        bindsConfig.loadFromFile();

        euphoriaAccount = new EuphoriaAccount();
        rpcManager = new RPCManager();
        rpcManager.start();

        ManagerWrapper.init();
        ManagerWrapper.subscribe(getEventBus());
        if (getModuleManager().getModule(ClickGuiModule.class).isEnabled())
            getModuleManager().getModule(ClickGuiModule.class).setEnabled(false);

        notificationManager = new NotificationManager();
        eventBus.subscribe(notificationManager);

        FriendUtils.initialize();

        try {
            System.out.println("[ViaMCP] Via debug enabled");
            ViaMCP.create();
            ViaMCP.INSTANCE.initAsyncSlider();
            new Thread(() -> {
                try {
                    // Give ViaVersion's CompletableFutures a moment to finish registering mapping data
                    Thread.sleep(1000);
                    ViaMCPUtils.applyNibblesPatches();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }, "ViaPatches-Defer").start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public EuphoriaBackground getEuphoriaBackground() {
        if (euphoriaBackground == null) {
            euphoriaBackground = new EuphoriaBackground();
        }
        return euphoriaBackground;
    }

    public ClientSettings getClientSettings() {
        if (clientSettings == null) {
            clientSettings = new ClientSettings();
        }
        return clientSettings;
    }

    public EventBus getEventBus() {
        if (eventBus == null) {
            eventBus = new EventBus();
        }

        return eventBus;
    }

    public static void sendChatMessage(String message) {
        LoggingUtils.sendChatMessage(message);
    }
}
