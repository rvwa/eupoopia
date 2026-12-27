package dev.euphoria.modules.impl.movement.noweb.impl;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.modules.impl.movement.noweb.NoWebMode;
import dev.euphoria.utils.player.MoveUtils;

public class NCPNoWeb implements NoWebMode {
    @Override
    public void onTick(ClientTickEvent event) {

        if (mc.thePlayer.isInWeb) {
            MoveUtils.setSpeed(MoveUtils.getBaseMoveSpeed());
        }
    }
}
