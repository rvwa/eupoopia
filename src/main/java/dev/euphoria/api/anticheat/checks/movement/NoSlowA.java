package dev.euphoria.api.anticheat.checks.movement;

import dev.euphoria.api.anticheat.Check;
import dev.euphoria.modules.impl.misc.AnticheatModule;

public class NoSlowA extends Check {
    public NoSlowA(AnticheatModule anticheat) {
        super("NoSlow (A)", anticheat);
    }

    @Override
    public void onPreUpdate() {
        if(!anticheat.isEnabled() || !anticheat.noSlowCheck.getValue()) {
            return;
        }

        mc.theWorld.playerEntities.forEach(player -> {
            if (player.isBlocking() && player.hurtTime == 0 && player.onGroundTicks > 3) {
                if (player.blockTicks > 3) {
                    float bpt = (float) (Math.pow(player.posX - player.lastTickPosX, 2) + Math.pow(player.posZ - player.lastTickPosZ, 2));
                    float bps = (float) (Math.sqrt(bpt) * 20) * mc.timer.timerSpeed;

                    if (bps > 3.7) {
                        flag(player, 1);
                    }
                }
            }
        });
    }
}
