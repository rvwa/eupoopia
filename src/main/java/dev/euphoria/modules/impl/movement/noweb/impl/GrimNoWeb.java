package dev.euphoria.modules.impl.movement.noweb.impl;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.modules.impl.movement.noweb.NoWebMode;
import dev.euphoria.utils.player.MoveUtils;

public class GrimNoWeb implements NoWebMode {

    @Override
    public void onTick(ClientTickEvent event) {
        if (!mc.thePlayer.isInWeb) return;
        if (!MoveUtils.isMoving()) return;

        if(!mc.thePlayer.onGround) return;

        mc.thePlayer.jump();
        MoveUtils.setSpeed(MoveUtils.getSpeed() + 0.27);
    }
}
