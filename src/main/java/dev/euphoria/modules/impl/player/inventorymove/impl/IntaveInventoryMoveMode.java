package dev.euphoria.modules.impl.player.inventorymove.impl;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.client.PacketSendEvent;
import dev.euphoria.modules.impl.player.InventoryMoveModule;
import dev.euphoria.modules.impl.player.inventorymove.InventoryMoveMode;
import lombok.AllArgsConstructor;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import org.lwjgl.input.Keyboard;

@AllArgsConstructor
public class IntaveInventoryMoveMode implements InventoryMoveMode {
    private final InventoryMoveModule module;

    @Override
    public void onTick(ClientTickEvent event) {
        if (!mc.thePlayer.isEntityAlive() || mc.thePlayer == null) return;

        GuiScreen s = mc.currentScreen;
        boolean inContainer = s instanceof GuiContainer;

        if (inContainer) {
            mc.gameSettings.keyBindForward.pressed = Keyboard.isKeyDown(mc.gameSettings.keyBindForward.getKeyCode());
            mc.gameSettings.keyBindBack.pressed = Keyboard.isKeyDown(mc.gameSettings.keyBindBack.getKeyCode());
            mc.gameSettings.keyBindLeft.pressed = Keyboard.isKeyDown(mc.gameSettings.keyBindLeft.getKeyCode());
            mc.gameSettings.keyBindRight.pressed = Keyboard.isKeyDown(mc.gameSettings.keyBindRight.getKeyCode());

            mc.gameSettings.keyBindSneak.pressed = module.sneak.getValue() && Keyboard.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode());
            mc.gameSettings.keyBindSprint.pressed = module.sprint.getValue() && Keyboard.isKeyDown(mc.gameSettings.keyBindSprint.getKeyCode());

            mc.gameSettings.keyBindJump.pressed = Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode());
        }
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        Packet<?> packet = event.getPacket();

        if (packet instanceof C0DPacketCloseWindow && mc.currentScreen instanceof GuiContainer) {
            event.setCancelled(true);
        }

        if (packet instanceof C0BPacketEntityAction) {
            C0BPacketEntityAction p = (C0BPacketEntityAction) packet;
            if (p.getAction() == C0BPacketEntityAction.Action.START_SPRINTING
                    || p.getAction() == C0BPacketEntityAction.Action.STOP_SPRINTING) {
                if (mc.currentScreen instanceof GuiContainer) {
                    event.setCancelled(true);
                }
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
