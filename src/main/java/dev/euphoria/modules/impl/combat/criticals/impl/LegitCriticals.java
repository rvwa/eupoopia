package dev.euphoria.modules.impl.combat.criticals.impl;

import dev.euphoria.api.events.impl.player.PlayerAttackEvent;
import dev.euphoria.modules.impl.combat.KillAuraModule;
import dev.euphoria.modules.impl.combat.criticals.CriticalsMode;
import dev.euphoria.utils.player.MoveUtils;
import org.lwjgl.input.Keyboard;

public class LegitCriticals implements CriticalsMode {
    @Override
    public void onAttack(PlayerAttackEvent event) {
        if (KillAuraModule.target != null) {
            mc.gameSettings.keyBindJump.pressed = MoveUtils.isMoving()
                    && MoveUtils.isOnGround();
        } else {
            mc.gameSettings.keyBindJump.setPressed(Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode()));
        }
    }
}
