package dev.euphoria.modules.impl.movement;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.StrafeEvent;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.movement.flight.FlightMode;
import dev.euphoria.modules.impl.movement.flight.impl.MotionFlight;

import java.util.EnumMap;
import java.util.Map;

public final class FlightModule extends Module {

    public FlightModule() {
        super("Fly", "Allows you to fly", ModuleCategory.MOVEMENT);
    }

    public final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.MOTION);
    public final NumberProperty motionSpeed = new NumberProperty("Motion Speed",
            0.9, 0.1, 5.0, 0.1, () -> mode.getValue() == Mode.MOTION);

    private enum Mode {
        MOTION("Motion"),

        ;

        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    private final Map<Mode, FlightMode> flightModes;

    {
        flightModes = new EnumMap<>(Mode.class);

        flightModes.put(Mode.MOTION, new MotionFlight(this));
    }

    @EventHook
    public void onPreUpdate(MotionEvent event) {
        setSuffix(mode.getValue().toString());

        FlightMode currentMode = flightModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onMotion(event);
        }
    }

    @EventHook
    public void onStrafe(StrafeEvent event) {
        setSuffix(mode.getValue().toString());

        FlightMode currentMode = flightModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onStrafe(event);
        }
    }
}
