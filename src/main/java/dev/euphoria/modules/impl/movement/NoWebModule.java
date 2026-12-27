package dev.euphoria.modules.impl.movement;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.movement.noweb.NoWebMode;
import dev.euphoria.modules.impl.movement.noweb.impl.*;

import java.util.EnumMap;
import java.util.Map;

public final class NoWebModule extends Module {

    public NoWebModule() {
        super("No Web", "Become a spider", ModuleCategory.MOVEMENT);
    }

    public final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.VANILLA);

    private enum Mode {
        VANILLA("Vanilla"),
        INTAVE("Intave"),
        GRIMVIA("Grim 1.21+"),
        GRIM("Grim 1.8"),
        MATRIX("Matrix"),
        NCP("NCP")
        ;

        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    private final Map<Mode, NoWebMode> noWebModes;

    {
        noWebModes = new EnumMap<>(Mode.class);

        noWebModes.put(Mode.VANILLA, new VanillaNoWeb());
        noWebModes.put(Mode.GRIMVIA, new GrimViaNoWeb());
        noWebModes.put(Mode.INTAVE, new IntaveNoWeb());
        noWebModes.put(Mode.MATRIX, new MatrixNoWeb());
        noWebModes.put(Mode.NCP, new NCPNoWeb());
        noWebModes.put(Mode.GRIM, new GrimNoWeb());

    }

    @EventHook
    public void onTick(ClientTickEvent event) {
        setSuffix(mode.getValue().toString());

        NoWebMode currentMode = noWebModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onTick(event);
        }
    }
}
