package dev.euphoria.modules.impl.player.inventorymove.impl;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.modules.impl.player.InventoryMoveModule;
import dev.euphoria.modules.impl.player.inventorymove.InventoryMoveMode;
import lombok.AllArgsConstructor;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
import org.lwjgl.input.Keyboard;

import java.util.Arrays;

@AllArgsConstructor
public class GrimInventoryMoveMode implements InventoryMoveMode {
    private final InventoryMoveModule module;

    @Override
    public void onTick(ClientTickEvent event) {
        if (!mc.thePlayer.isEntityAlive() || mc.thePlayer == null) return;

        GuiScreen s = mc.currentScreen;
        boolean inContainer = s instanceof GuiContainer;

        KeyBinding[] keys = {
                mc.gameSettings.keyBindForward,
                mc.gameSettings.keyBindBack,
                mc.gameSettings.keyBindLeft,
                mc.gameSettings.keyBindRight,
                mc.gameSettings.keyBindJump,
                mc.gameSettings.keyBindSprint
        };

        if (module.sneak.getValue()) {
            keys = Arrays.copyOf(keys, keys.length + 1);
            keys[keys.length - 1] = mc.gameSettings.keyBindSneak;
        }

        for (KeyBinding key : keys) {
            key.pressed = Keyboard.isKeyDown(key.getKeyCode());
        }
    }

    @Override
    public void onPacketReceive(PacketReceivedEvent event) {
        if (event.getPacket() instanceof S2EPacketCloseWindow) {
            S2EPacketCloseWindow p = (S2EPacketCloseWindow) event.getPacket();
            if (p.windowId == mc.thePlayer.openContainer.windowId) {
                event.setCancelled(true);
            }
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
