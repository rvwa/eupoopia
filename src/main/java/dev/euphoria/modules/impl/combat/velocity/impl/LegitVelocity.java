package dev.euphoria.modules.impl.combat.velocity.impl;

import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.modules.impl.combat.VelocityModule;
import dev.euphoria.modules.impl.combat.velocity.VelocityMode;
import dev.euphoria.utils.player.MoveUtils;
import org.lwjgl.input.Keyboard;

import java.util.concurrent.ThreadLocalRandom;

public class LegitVelocity implements VelocityMode {
    private final VelocityModule parent;

    private boolean hitProcessed;
    private int jumpTicks;

    public LegitVelocity(VelocityModule parent) {
        this.parent = parent;
    }

    @Override
    public void onTick(ClientTickEvent event) {
        if (mc.thePlayer == null) {
            return;
        }

        if (parent.ignoreOnFire.getValue() && mc.thePlayer.isBurning()) {
            mc.gameSettings.keyBindJump.setPressed(Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode()));
            return;
        }

        boolean damaged = mc.thePlayer.hurtTime > 0;

        if (damaged) {
            if (!hitProcessed) {
                hitProcessed = true;

                if (parent.polar.getValue()) {
                    jumpTicks = ThreadLocalRandom.current().nextDouble() <= 0.75D
                            ? ThreadLocalRandom.current().nextInt(5)
                            : -1;
                } else {
                    jumpTicks = 0;
                }
            }
        } else {
            mc.gameSettings.keyBindJump.setPressed(Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode()));
            hitProcessed = false;
        }

        if (jumpTicks < 0) {
            return;
        }

        if (jumpTicks > 0) {
            jumpTicks--;
            return;
        }

        mc.gameSettings.keyBindJump.pressed =
                MoveUtils.isMoving() && MoveUtils.isOnGround();

        jumpTicks = -1;
    }
}
