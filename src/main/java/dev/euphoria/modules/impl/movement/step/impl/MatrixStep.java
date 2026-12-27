package dev.euphoria.modules.impl.movement.step.impl;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.StepEvent;
import dev.euphoria.modules.impl.movement.StepModule;
import dev.euphoria.modules.impl.movement.step.StepMode;
import dev.euphoria.utils.player.packet.PacketUtils;
import net.minecraft.network.play.client.C03PacketPlayer;

public class MatrixStep implements StepMode {
    private final StepModule parent;

    public MatrixStep(StepModule parent) {
        this.parent = parent;
    }

    private int ticks;
    private boolean doJump;

    @Override
    public void onDisable() {
        mc.thePlayer.stepHeight = 1.0f;
    }

    @Override
    public void onMotion(MotionEvent event) {
        if(!event.isPre()) return;
//        mc.thePlayer.stepHeight = parent.matrixTwoBlock.getValue() ? 2 : 1;
        mc.thePlayer.stepHeight = 1;

        if (doJump) {
            if ((ticks > 0 && mc.thePlayer.onGround) || ticks > 5) {
                ticks = 0;
                doJump = false;
                return;
            }
            if (ticks % 3 == 0) {
                event.setOnGround(true);
                mc.thePlayer.jump();
            }
            ticks++;
        }
    }

    @Override
    public void onStep(StepEvent event) {
        if (event.getHeight() > 1.0F) {
            doJump = true;
            ticks = 0;
            mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
            return;
        }

        if (event.getHeight() > 0.6F) {

            if(!mc.thePlayer.onGround) {
                mc.timer.timerSpeed = 0.33333f;
            } else {
                mc.timer.timerSpeed = 1.0f;
            }

            PacketUtils.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 0.42F, mc.thePlayer.posZ, false));
            PacketUtils.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 0.42F, mc.thePlayer.posZ, true));
        }
    }
}

