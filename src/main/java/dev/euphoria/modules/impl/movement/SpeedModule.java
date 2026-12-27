package dev.euphoria.modules.impl.movement;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.player.StrafeEvent;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.movement.speed.SpeedMode;
import dev.euphoria.modules.impl.movement.speed.impl.*;
import org.lwjgl.input.Keyboard;

import java.util.EnumMap;
import java.util.Map;

public class SpeedModule extends Module {

    public SpeedModule() {
        super("Speed", "Makes you go FAST", ModuleCategory.MOVEMENT);
    }

    public final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.VANILLA);
    public final NumberProperty speed = new NumberProperty("Speed",
            0.9, 0.1, 5.0, 0.1,
            () -> mode.getValue() == Mode.VANILLA);

    private enum Mode {
        VANILLA("Vanilla"),
        LEGIT("Legit"),
        INTAVE("Intave"),
        MINEPLEX("Mineplex"),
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

    private final Map<Mode, SpeedMode> speedModes;

    {
        speedModes = new EnumMap<>(Mode.class);

        speedModes.put(Mode.VANILLA, new VanillaSpeed(this));
        speedModes.put(Mode.LEGIT, new LegitSpeed());
        speedModes.put(Mode.INTAVE, new IntaveSpeed());
        speedModes.put(Mode.MINEPLEX, new MineplexSpeed());
        speedModes.put(Mode.NCP, new NCPSpeed());

    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix(mode.getValue().toString());

        SpeedMode currentMode = speedModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onPreUpdate(event);
        }
    }

    @EventHook
    public void onMotion(MotionEvent event) {

        SpeedMode currentMode = speedModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onMotion(event);
        }
    }

    @EventHook
    public void onStrafe(StrafeEvent event) {
        SpeedMode currentMode = speedModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onStrafe(event);
        }
    }

    @Override
    public void onDisable() {
        if (mode.getValue() == Mode.INTAVE ||
                mode.getValue() == Mode.MINEPLEX) mc.timer.timerSpeed = 1.0f;

        mc.gameSettings.keyBindJump.setPressed(Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode()));

        SpeedMode currentMode = speedModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onDisable();
        }
    }

    @Override
    public void onEnable() {
        SpeedMode currentMode = speedModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onEnable();
        }
    }
}
