package dev.euphoria.modules.impl.movement;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.player.InventoryMoveModule;
import dev.euphoria.utils.misc.IMinecraft;
import net.minecraft.client.gui.inventory.GuiInventory;

public class SprintModule extends Module implements IMinecraft {

    public SprintModule() {
        super("Sprint", "Automatically sprints for you", ModuleCategory.MOVEMENT);
    }

    private final Property<Boolean> cancelInvis = new Property<>("Cancel Invis", false);

    @EventHook
    public void onTick(ClientTickEvent event) {
        if (cancelInvis.getValue() && mc.thePlayer.isInvisible()) {
            return;
        }

        InventoryMoveModule inventoryMoveModule = Euphoria.INSTANCE.getModuleManager()
                .getModule(InventoryMoveModule.class);
        if (inventoryMoveModule.isEnabled()
            && inventoryMoveModule.mode.getValue() == InventoryMoveModule.Mode.GRIM
                && mc.currentScreen instanceof GuiInventory
        ) {
            return;
        }


        mc.gameSettings.keyBindSprint.pressed = true;
    }

    @Override
    public void onDisable() {
        mc.gameSettings.keyBindSprint.pressed = false;
        super.onDisable();
    }
}
