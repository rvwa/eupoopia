package dev.euphoria.api.anticheat.checks.movement;

import dev.euphoria.api.anticheat.Check;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.modules.impl.misc.AnticheatModule;

public class NoSlowB extends Check {
    public NoSlowB(AnticheatModule anticheat) {
        super("NoSlow (B)", anticheat);
    }

    @Override
    public void onPreUpdate() {
        if (!anticheat.isEnabled() || !anticheat.noSlowCheck.getValue()) {
            return;
        }

        mc.theWorld.playerEntities.forEach(player -> {
            if (player.blockTicks > 3) {
                if (player.sprintTicks > 3) {
                    flag(player, 1);
                }
            }
        });
    }
}
