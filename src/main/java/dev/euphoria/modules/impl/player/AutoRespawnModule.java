package dev.euphoria.modules.impl.player;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;

public final class AutoRespawnModule extends Module {

    public AutoRespawnModule() {
        super("Auto Respawn", "Automatically respawns you", ModuleCategory.PLAYER);
    }

    @EventHook
    public void onTick(ClientTickEvent event) {
        if (mc.thePlayer.isDead) {
            mc.thePlayer.respawnPlayer();
        }
    }
}
