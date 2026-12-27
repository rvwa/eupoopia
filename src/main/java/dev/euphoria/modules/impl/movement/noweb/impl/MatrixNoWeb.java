package dev.euphoria.modules.impl.movement.noweb.impl;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.modules.impl.movement.noweb.NoWebMode;
import dev.euphoria.utils.player.MoveUtils;

public class MatrixNoWeb implements NoWebMode {
    @Override
    public void onTick(ClientTickEvent event) {
        if (!mc.thePlayer.isInWeb) return;
        if (!MoveUtils.isMoving()) return;

        // 0.60d for 1.21+ noweb
        MoveUtils.setSpeed(0.30d);
    }
}
