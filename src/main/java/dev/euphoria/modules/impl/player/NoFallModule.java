package dev.euphoria.modules.impl.player;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.player.nofall.NoFallMode;
import dev.euphoria.modules.impl.player.nofall.impl.*;

import java.util.EnumMap;
import java.util.Map;

public final class NoFallModule extends Module {

    public NoFallModule() {
        super("No Fall", "Makes fall damage impossible!", ModuleCategory.PLAYER);
    }

    public final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.VANILLA);

    private enum Mode {
        VANILLA("Vanilla"),
        MLG("MLG"),
        ;

        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    private final Map<Mode, NoFallMode> nofallModes;

    {
        nofallModes = new EnumMap<>(Mode.class);

        nofallModes.put(Mode.VANILLA, new VanillaNoFall());
        nofallModes.put(Mode.MLG, new MLGNoFall());
    }

    @EventHook
    public void onTick(ClientTickEvent event) {
        NoFallMode currentMode = nofallModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onTick(event);
        }
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix(mode.getValue().toString());

        NoFallMode currentMode = nofallModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onPreUpdate(event);
        }
    }

    @Override
    public void onDisable() {
        NoFallMode currentMode = nofallModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onDisable();
        }
    }
}
