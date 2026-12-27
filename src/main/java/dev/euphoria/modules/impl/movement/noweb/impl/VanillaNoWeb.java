package dev.euphoria.modules.impl.movement.noweb.impl;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.modules.impl.movement.noweb.NoWebMode;

public class VanillaNoWeb implements NoWebMode {
    @Override
    public void onTick(ClientTickEvent event) {
        if (mc.thePlayer.isInWeb) {
            mc.thePlayer.isInWeb = false;
        }
    }
}
