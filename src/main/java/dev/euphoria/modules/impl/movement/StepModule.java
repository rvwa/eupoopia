package dev.euphoria.modules.impl.movement;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.MoveEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.player.StepEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.movement.speed.SpeedMode;
import dev.euphoria.modules.impl.movement.step.StepMode;
import dev.euphoria.modules.impl.movement.step.impl.*;

import java.util.EnumMap;
import java.util.Map;

public final class StepModule extends Module {

    public StepModule() {
        super("Step", "Allows you to step up blocks", ModuleCategory.MOVEMENT);
    }
    public final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.VANILLA);

    public final NumberProperty vanillaStepHeight = new NumberProperty("Vanilla Height", 1f, 1f, 10f, 0.5f, ()->mode.getValue() == Mode.VANILLA);

    // NCP
    public final NumberProperty ncpStepHeight = new NumberProperty("NCP Height", 1, 1, 2.5, 0.1, ()->mode.getValue() == Mode.NCP);
    public final NumberProperty ncpTimer = new NumberProperty("NCP Timer", 0.5, 0.1, 1, 0.1, ()->mode.getValue() == Mode.NCP);
    public final Property<Boolean> ncpReverse = new Property<>("NCP Reverse", false, ()->mode.getValue() == Mode.NCP);

//    // Matrix
//    public final Property<Boolean> matrixTwoBlock = new Property<>("Matrix Two Block", true, ()->mode.getValue() == Mode.MATRIX);
//    public final Property<Boolean> matrixInstant = new Property<>("Matrix Instant", true, ()->mode.getValue() == Mode.MATRIX && matrixTwoBlock.getValue());

    private final Map<Mode, StepMode> stepModes;

    {
        stepModes = new EnumMap<>(Mode.class);

        stepModes.put(Mode.VANILLA, new VanillaStep(this));
        stepModes.put(Mode.MATRIX, new MatrixStep(this));
        stepModes.put(Mode.NCP, new NCPStep(this));
        stepModes.put(Mode.JUMP, new JumpStep());

    }


    private enum Mode {
        VANILLA("Vanilla"),
        JUMP("Jump"),
        NCP("NCP"),
        MATRIX("Matrix")
        ;

        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    @EventHook
    public void onMove(MoveEvent event) {
        StepMode currentMode = stepModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onMove(event);
        }
    }

    @EventHook
    public void onMotion(MotionEvent event) {
        StepMode currentMode = stepModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onMotion(event);
        }
    }

    @EventHook
    public void onStep(StepEvent event) {
        StepMode currentMode = stepModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onStep(event);
        }
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix(mode.getValue().toString());
    }


    @Override
    public void onDisable() {
        StepMode currentMode = stepModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onDisable();
        }
    }
}
