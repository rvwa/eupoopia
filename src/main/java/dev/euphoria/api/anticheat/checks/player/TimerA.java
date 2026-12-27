package dev.euphoria.api.anticheat.checks.player;

import dev.euphoria.api.anticheat.Check;
import dev.euphoria.modules.impl.misc.AnticheatModule;

import java.util.HashMap;
import java.util.Map;

public class TimerA extends Check {

    private final Map<Integer, Long> lastUpdate = new HashMap<>();

    public TimerA(AnticheatModule anticheat) {
        super("Timer (A)", anticheat);
    }

    @Override
    public void onPreUpdate() {
        if (!anticheat.isEnabled() || !anticheat.timerCheck.getValue()) {
            return;
        }

        mc.theWorld.playerEntities.forEach(player -> {
            if (player == mc.thePlayer)
                return;

            long now = System.currentTimeMillis();

            Long last = lastUpdate.get(player.getEntityId());

            if (last != null) {
                long delta = now - last;

                if (delta < 40L) {
                    flag(player, 1);
                }
            }

            lastUpdate.put(player.getEntityId(), now);
        });
    }
}