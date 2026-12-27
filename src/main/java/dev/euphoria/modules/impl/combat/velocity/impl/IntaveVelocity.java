package dev.euphoria.modules.impl.combat.velocity.impl;

import dev.euphoria.api.events.impl.player.PlayerAttackEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.player.HitSlowDownEvent;
import dev.euphoria.modules.impl.combat.velocity.VelocityMode;

public class IntaveVelocity implements VelocityMode {

    private boolean attacked;
    private boolean hitSlowdown;

    @Override
    public void onPreUpdate(PreUpdateEvent event) {

        if (mc.thePlayer.hurtTime > 0) {

            if (attacked && !hitSlowdown && mc.thePlayer.isSprinting()) {
                mc.thePlayer.motionX *= 0.6D;
                mc.thePlayer.motionZ *= 0.6D;
                mc.thePlayer.setSprinting(false);
            }

            attacked = false;
            hitSlowdown = false;
        }
    }

    @Override
    public void onHitSlowdown(HitSlowDownEvent event) {
        hitSlowdown = true;
    }

    @Override
    public void onAttack(PlayerAttackEvent event) {
        attacked = true;
    }
}