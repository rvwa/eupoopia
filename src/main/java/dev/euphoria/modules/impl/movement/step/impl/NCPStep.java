package dev.euphoria.modules.impl.movement.step.impl;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.StepEvent;
import dev.euphoria.modules.impl.movement.StepModule;
import dev.euphoria.modules.impl.movement.step.StepMode;
import dev.euphoria.utils.player.BlockUtils;
import dev.euphoria.utils.player.PlayerUtils;
import dev.euphoria.utils.player.packet.PacketUtils;
import lombok.AllArgsConstructor;
import net.minecraft.block.BlockAir;
import net.minecraft.network.play.client.C03PacketPlayer;

@AllArgsConstructor
public class NCPStep implements StepMode {
    private final StepModule parent;

    @Override
    public void onMotion(MotionEvent event) {
        if(!event.isPre()) return;

        if (mc.thePlayer.onGround && !BlockUtils.inLiquid()) {
            mc.thePlayer.stepHeight = parent.ncpStepHeight.getValue().floatValue();
        } else {
            mc.thePlayer.stepHeight = 0.6f;
        }

        if(!parent.ncpReverse.getValue() ||
                BlockUtils.blockRelativeToPlayer(0, -(parent.ncpStepHeight.getValue().intValue() + 1), 0)
                instanceof BlockAir || BlockUtils.inLiquid()) {
            return;
        }

        for (int i = 1; i < parent.ncpStepHeight.getValue().intValue() + 1; i++) {
            mc.thePlayer.motionY -= 1;
        }
    }

    @Override
    public void onStep(StepEvent event) {
        if(!mc.thePlayer.onGround || BlockUtils.inLiquid()) {
            return;
        }

        final double height = event.getHeight();
        if(height < 0.6) return;

        final double[] values;

        if (height > 2.019) {
            values = new double[]{0.425, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652, 1.869, 2.019, 1.919};
        } else if (height > 1.869) {
            values = new double[]{0.425, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652, 1.869};
        } else if (height > 1.5) {
            values = new double[]{0.425, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652};
        } else if (height > 1.015) {
            values = new double[]{0.42, 0.7532, 1.01, 1.093, 1.015};
        } else if (height > 0.875) {
            values = new double[]{0.42, 0.7532};
        } else {
            values = new double[]{0.39, 0.6938};
        }

        if(!mc.thePlayer.onGround) {
            mc.timer.timerSpeed = parent.ncpTimer.getValue().floatValue();
        } else {
            mc.timer.timerSpeed = 1.0f;
        }

        for (final double d : values) {
            PacketUtils.sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(
                    mc.thePlayer.posX, mc.thePlayer.posY +
                    (d + (Math.random() / 2000)), mc.thePlayer.posZ,
                    false
            ));
        }
    }

    @Override
    public void onDisable() {
        mc.timer.resetTimerSpeed();
        mc.thePlayer.stepHeight = 1.0f;
    }
}
