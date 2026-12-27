package dev.euphoria.modules.impl.player;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.events.impl.client.PacketSendEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.player.inventorymove.InventoryMoveMode;
import dev.euphoria.modules.impl.player.inventorymove.impl.*;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.gui.inventory.GuiEditSign;

import java.util.EnumMap;
import java.util.Map;

public final class InventoryMoveModule extends Module {

    public InventoryMoveModule() {
        super("Inventory Move", "Move while in your inventory", ModuleCategory.PLAYER);
    }

    public final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.NORMAL);

    public final Property<Boolean> sprint = new Property<>("Sprint", false, ()-> !(mode.getValue() == Mode.GRIM));
    public final Property<Boolean> sneak = new Property<>("Sneaking", false);

    public enum Mode {
        NORMAL("Normal"),
        GRIM("Grim"),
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

    private final Map<Mode, InventoryMoveMode> inventoryMoveModes;

    {
        inventoryMoveModes = new EnumMap<>(Mode.class);

        inventoryMoveModes.put(Mode.NORMAL, new NormalInventoryMoveMode());
        inventoryMoveModes.put(Mode.GRIM, new GrimInventoryMoveMode(this));
        inventoryMoveModes.put(Mode.INTAVE, new IntaveInventoryMoveMode(this));
    }

    @EventHook
    public void onTick(ClientTickEvent event) {
        if (!isEnabled() || mc.thePlayer == null) return;

        if (mc.currentScreen instanceof GuiChat
                || mc.currentScreen instanceof GuiEditSign
                || mc.currentScreen instanceof GuiScreenBook) {
            return;
        }

        setSuffix(mode.getValue().toString());

        InventoryMoveMode currentMode = inventoryMoveModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onTick(event);
        }
    }

    @EventHook
    public void onPacketReceive(PacketReceivedEvent event) {
        if (!isEnabled() || mc.thePlayer == null) return;
        if (mc.currentScreen instanceof GuiChat
                || mc.currentScreen instanceof GuiEditSign
                || mc.currentScreen instanceof GuiScreenBook) {
            return;
        }
        InventoryMoveMode currentMode = inventoryMoveModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onPacketReceive(event);
        }
    }

    @EventHook
    public void onPacketSend(PacketSendEvent event) {
        if (!isEnabled() || mc.thePlayer == null) return;
        if (mc.currentScreen instanceof GuiChat
                || mc.currentScreen instanceof GuiEditSign
                || mc.currentScreen instanceof GuiScreenBook) {
            return;
        }
        InventoryMoveMode currentMode = inventoryMoveModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onPacketSend(event);
        }
    }

    @Override
    public void onDisable() {
        InventoryMoveMode currentMode = inventoryMoveModes.get(mode.getValue());
        if (currentMode != null) {
            currentMode.onDisable();
        }
    }
}
