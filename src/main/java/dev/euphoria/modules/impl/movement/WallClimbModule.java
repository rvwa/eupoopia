package dev.euphoria.modules.impl.movement;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.movement.wallclimb.WallClimbMode;
import dev.euphoria.modules.impl.movement.wallclimb.impl.MineMenClubWallClimb;
import dev.euphoria.modules.impl.movement.wallclimb.impl.VanillaWallClimb;

import java.util.EnumMap;
import java.util.Map;

public final class WallClimbModule extends Module {

    private enum Mode {
        VANILLA("Vanilla"),
        MineMenClub("MineMenClub")

        ;

        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }

    }

    private final Map<Mode, WallClimbMode> wallClimbes;

    {
        wallClimbes = new EnumMap<>(Mode.class);

        wallClimbes.put(Mode.VANILLA, new VanillaWallClimb());
        wallClimbes.put(Mode.MineMenClub, new MineMenClubWallClimb());
    }

    private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.VANILLA);

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix(mode.getValue().toString());
    }

    @EventHook
    public void onMotion(MotionEvent event) {
        WallClimbMode currentMode = wallClimbes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onMotion(event);
        }
    }

    public WallClimbModule() {
        super("WallClimb", "Lets you climb upside walls.", ModuleCategory.MOVEMENT);
    }
}
