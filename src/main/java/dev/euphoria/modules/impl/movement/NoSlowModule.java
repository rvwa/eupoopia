package dev.euphoria.modules.impl.movement;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.ItemSlowdownEvent;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.player.StrafeEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.movement.noslow.NoSlowMode;
import dev.euphoria.modules.impl.movement.noslow.impl.*;
import net.minecraft.item.*;

import java.util.EnumMap;
import java.util.Map;

public final class NoSlowModule extends Module {

    public NoSlowModule() {
        super("No Slow", "Stops slow-down on items", ModuleCategory.MOVEMENT);
    }

    private enum Mode {
        VANILLA("Vanilla"),
        INTAVE("Intave"),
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

    public final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.VANILLA);
    public final Property<Boolean> food = new Property<>("Food Items", true);
    public final Property<Boolean> potion = new Property<>("Potion Items", true);
    public final Property<Boolean> sword = new Property<>("Sword Items", true);
    public final Property<Boolean> bow = new Property<>("Bow Items", true);

    public boolean usingItem;

    private final Map<Mode, NoSlowMode> noSlowModes;

    {
        noSlowModes = new EnumMap<>(Mode.class);
        noSlowModes.put(Mode.INTAVE, new IntaveNoSlow(this));
        noSlowModes.put(Mode.NCP, new NCPNoSlow());
        noSlowModes.put(Mode.MATRIX, new MatrixNoSlow(this));


    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        if (mc.thePlayer == null) return;

        setSuffix(mode.getValue().toString());

        NoSlowMode currentMode = noSlowModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onPreUpdate(event);
        }
    }

    @EventHook
    public void onStrafe(StrafeEvent event) {
        if (mc.thePlayer == null) return;

        NoSlowMode currentMode = noSlowModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onStrafe(event);
        }
    }

    @EventHook
    public void onPreMotion(MotionEvent event) {
        if (mc.thePlayer == null) return;
        if(!event.isPre()) return;

        NoSlowMode currentMode = noSlowModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onMotion(event);
        }
    }

//    @EventHook
//    public void onPacketSend(PacketSendEvent event) {
//        if (mc.thePlayer == null) return;
//
//        NoSlowMode currentMode = noSlowModes.get(mode.getValue());
//        if (currentMode != null) {
//            currentMode.onPacketSend(event);
//        }
//    }

    @EventHook
    public void onSlowdown(ItemSlowdownEvent event) {
        if (!this.isEnabled())
            return;
        if (mc.thePlayer == null)
            return;

        if (!mc.thePlayer.isUsingItem()) return;
        Item item = mc.thePlayer.getHeldItem().getItem();

        if (food.getValue() && item instanceof ItemFood) {
            event.setCancelled(true);
        }

        if (potion.getValue() && item instanceof ItemPotion) {
            event.setCancelled(true);
        }

        if (sword.getValue() && item instanceof ItemSword) {
            event.setCancelled(true);

        }

        if (bow.getValue() && item instanceof ItemBow) {
            event.setCancelled(true);
        }
    }
}
