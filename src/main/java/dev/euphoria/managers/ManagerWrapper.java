package dev.euphoria.managers;

import dev.euphoria.api.events.EventBus;
import dev.euphoria.api.events.impl.client.GameStartupEvent;
import dev.euphoria.api.scripting.ScriptManager;
import dev.euphoria.managers.impl.*;
import lombok.Getter;

public class ManagerWrapper {
    @Getter
    private static RotationManager rotationManager;
    @Getter
    private static ColorManager colorManager;
    @Getter
    private static CommandManager commandManager;
    @Getter
    private static TargetManager targetManager;
    @Getter
    private static BlinkManager blinkManager;
    @Getter
    private static BadPacketsManager badPacketsManager;
    @Getter
    private static LagManager lagManager;
    @Getter
    private static MiscManager miscManager;
    @Getter
    private static ScriptManager scriptManager;

    public static void init() {
        rotationManager = new RotationManager();
        colorManager = new ColorManager();
        commandManager = new CommandManager();
        targetManager = new TargetManager();
        blinkManager = new BlinkManager();
        badPacketsManager = new BadPacketsManager();
        lagManager = new LagManager();
        miscManager = new MiscManager();
        scriptManager = new ScriptManager();
    }

    public static void subscribe(EventBus eventBus) {
        eventBus.subscribe(rotationManager);
        eventBus.subscribe(colorManager);
        eventBus.subscribe(commandManager);
        eventBus.subscribe(targetManager);
        eventBus.subscribe(blinkManager);
        eventBus.subscribe(badPacketsManager);
        eventBus.subscribe(lagManager);
        eventBus.subscribe(miscManager);
        eventBus.subscribe(scriptManager);
    }
}
