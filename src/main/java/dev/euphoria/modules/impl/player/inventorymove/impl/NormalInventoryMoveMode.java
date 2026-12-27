package dev.euphoria.modules.impl.player.inventorymove.impl;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.modules.impl.player.inventorymove.InventoryMoveMode;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public class NormalInventoryMoveMode implements InventoryMoveMode {
    @Override
    public void onTick(ClientTickEvent event) {
        if (!mc.thePlayer.isEntityAlive() || mc.thePlayer == null) return;

        GuiScreen s = mc.currentScreen;
        
        KeyBinding[] keys = {
                mc.gameSettings.keyBindForward,
                mc.gameSettings.keyBindBack,
                mc.gameSettings.keyBindLeft,
                mc.gameSettings.keyBindRight,
                mc.gameSettings.keyBindJump,
                mc.gameSettings.keyBindSprint
        };

        for (KeyBinding key : keys) {
            key.pressed = Keyboard.isKeyDown(key.getKeyCode());
        }
    }

    @Override
    public void onDisable() {
        KeyBinding[] keys = {
                mc.gameSettings.keyBindForward,
                mc.gameSettings.keyBindBack,
                mc.gameSettings.keyBindLeft,
                mc.gameSettings.keyBindRight,
                mc.gameSettings.keyBindJump,
                mc.gameSettings.keyBindSneak,
                mc.gameSettings.keyBindSprint
        };

        for (KeyBinding key : keys) {
            key.pressed = false;
        }
    }
}
