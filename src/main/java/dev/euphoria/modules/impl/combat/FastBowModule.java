package dev.euphoria.modules.impl.combat;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.combat.fastbow.FastBowMode;
import dev.euphoria.modules.impl.combat.fastbow.impl.NCPFastBow;
import dev.euphoria.modules.impl.combat.fastbow.impl.VanillaFastBow;

import java.util.EnumMap;
import java.util.Map;

public final class FastBowModule extends Module {

    public FastBowModule() {
        super("Fast Bow", "Uses an exploit to make the bow into an overpowered weapon", ModuleCategory.COMBAT);
    }

    private enum Mode {
        VANILLA("Vanilla"),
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

    private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.VANILLA);
    public final NumberProperty tickDelay = new NumberProperty("Tick Delay", 4, 0, 20, 1, ()->mode.getValue() == Mode.NCP);

    private final Map<Mode, FastBowMode> fastBowMode;

    {
        fastBowMode = new EnumMap<>(Mode.class);

        fastBowMode.put(Mode.VANILLA, new VanillaFastBow());
        fastBowMode.put(Mode.NCP, new NCPFastBow(this));
    }

    @EventHook
    public void onMotion(MotionEvent event) {
        FastBowMode currentMode = fastBowMode.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onMotion(event);
        }
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix(mode.getValue().toString());
    }
}
