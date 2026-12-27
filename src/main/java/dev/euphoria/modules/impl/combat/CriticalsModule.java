package dev.euphoria.modules.impl.combat;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.PlayerAttackEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.combat.criticals.CriticalsMode;
import dev.euphoria.modules.impl.combat.criticals.impl.LegitCriticals;
import dev.euphoria.modules.impl.combat.criticals.impl.NCPCriticals;
import dev.euphoria.modules.impl.combat.criticals.impl.PacketCriticals;
import dev.euphoria.modules.impl.combat.criticals.impl.YCPCriticals;
import dev.euphoria.modules.impl.combat.velocity.VelocityMode;
import dev.euphoria.modules.impl.combat.velocity.impl.CancelVelocity;

import java.util.EnumMap;
import java.util.Map;

public final class CriticalsModule extends Module {

    public CriticalsModule() {
        super("Criticals", "Allows you to always get critical hits", ModuleCategory.COMBAT);
    }

    private enum Mode {
        LEGIT("Legit"),
        PACKET("Packet"),
        YCP("YCP (Mospixel)"),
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

    private final Map<Mode, CriticalsMode> criticalsMode;

    {
        criticalsMode = new EnumMap<>(Mode.class);

        criticalsMode.put(Mode.LEGIT, new LegitCriticals());
        criticalsMode.put(Mode.PACKET, new PacketCriticals());
        criticalsMode.put(Mode.YCP, new YCPCriticals());
        criticalsMode.put(Mode.NCP, new NCPCriticals());
    }

    private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.PACKET);
    private final Property<Boolean> onGroundCheck = new Property<>("On Ground Check", true);

    @EventHook
    public void onAttack(PlayerAttackEvent event) {
        if (mc.thePlayer == null || mc.theWorld == null) {
            return;
        }

        if (onGroundCheck.getValue() && !mc.thePlayer.onGround) {
            return;
        }

        CriticalsMode currentMode = criticalsMode.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onAttack(event);
        }
    }

    @EventHook
    public void onMotion(MotionEvent event) {
        CriticalsMode currentMode = criticalsMode.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onMotion(event);
        }
    }

    @Override
    public void onDisable() {
        CriticalsMode currentMode = criticalsMode.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onDisable();
        }
    }

    @Override
    public void onEnable() {
        CriticalsMode currentMode = criticalsMode.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onEnable();
        }
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix(mode.getValue().toString());
    }
}
