package dev.euphoria.api.anticheat.checks.movement;

import dev.euphoria.api.anticheat.Check;
import dev.euphoria.modules.impl.misc.AnticheatModule;

import java.util.HashMap;
import java.util.Map;

public class StepA extends Check {

    private final Map<Integer, Double> lastY = new HashMap<>();

    public StepA(AnticheatModule anticheat) {
        super("Step (A)", anticheat);
    }

    @Override
    public void onPreUpdate() {
        if (!anticheat.isEnabled() || !anticheat.stepCheck.getValue()) {
            return;
        }

        mc.theWorld.playerEntities.forEach(player -> {
            if (player == mc.thePlayer)
                return;

            Double previousY = lastY.get(player.getEntityId());

            if (previousY != null) {
                double deltaY = player.posY - previousY;

                if (player.onGround && deltaY > 0.7D && deltaY < 2.0D) {
                    flag(player, 1);
                }
            }

            lastY.put(player.getEntityId(), player.posY);
        });
    }
}