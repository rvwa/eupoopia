package dev.euphoria.modules.impl.combat;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.events.impl.player.HitSlowDownEvent;
import dev.euphoria.api.events.impl.player.PlayerAttackEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.combat.velocity.VelocityMode;
import dev.euphoria.modules.impl.combat.velocity.impl.*;

import java.util.EnumMap;
import java.util.Map;

public final class VelocityModule extends Module {

    public VelocityModule() {
        super("Velocity", "Stops knockback or reduces it", ModuleCategory.COMBAT);
    }

    public final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.CANCEL);
    public final Property<Boolean> polar = new Property<>("Polar", false, ()-> mode.getValue() == Mode.LEGIT);
    public final Property<Boolean> ignoreOnFire = new Property<>("Ignore On Fire", true);

    public final NumberProperty reduceX = new NumberProperty("Reduce X", 100, 0, 100, 1, () -> mode.getValue() == Mode.REDUCE);
    public final NumberProperty reduceZ = new NumberProperty("Reduce Z", 100, 0, 100, 1, () -> mode.getValue() == Mode.REDUCE);

    private enum Mode {
        CANCEL("Cancel"),
        LEGIT("Legit"),
        REDUCE("Reduce"),
        INTAVE("Intave")

        ;

        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    private final Map<Mode, VelocityMode> velocityMode;

    {
        velocityMode = new EnumMap<>(VelocityModule.Mode.class);

        velocityMode.put(Mode.CANCEL, new CancelVelocity(this));
        velocityMode.put(Mode.LEGIT, new LegitVelocity(this));
        velocityMode.put(Mode.REDUCE, new ReduceVelocity(this));
        velocityMode.put(Mode.INTAVE, new IntaveVelocity());
    }

    @EventHook
    public void onTick(ClientTickEvent event) {

        VelocityMode currentMode = velocityMode.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onTick(event);
        }
    }

    @EventHook
    public void onPacket(PacketReceivedEvent event) {

        VelocityMode currentMode = velocityMode.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onPacket(event);
        }
    }

    @EventHook
    public void onAttack(PlayerAttackEvent event) {
        VelocityMode currentMode = velocityMode.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onAttack(event);
        }
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix(mode.getValue().toString());

        VelocityMode currentMode = velocityMode.get(mode.getValue());

        if (currentMode != null) {
            currentMode.onPreUpdate(event);
        }
    }

    @EventHook
    public void onHitSlowdown(HitSlowDownEvent event) {
        VelocityMode currentMode = velocityMode.get(mode.getValue());

        if (currentMode != null) {
            currentMode.onHitSlowdown(event);
        }
    }
}
