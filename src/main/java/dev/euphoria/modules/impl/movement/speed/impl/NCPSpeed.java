package dev.euphoria.modules.impl.movement.speed.impl;

import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.modules.impl.movement.speed.SpeedMode;
import dev.euphoria.utils.client.LoggingUtils;
import dev.euphoria.utils.player.MoveUtils;

public class NCPSpeed implements SpeedMode {

    @Override
    public void onPreUpdate(PreUpdateEvent event) {
        MoveUtils.setSpeed(0.260);
//        if (mc.thePlayer.onGround && mc.thePlayer.onGroundTicks > 2) {
//            double my = 0;
//
//            switch (mc.thePlayer.onGroundTicks) {
//                case 2: my = 0.04;
//                    break;
//                case 3: my = 0.02;
//                    break;
//                case 4: my = 0.03;
//                    break;
//            }
//
//            mc.thePlayer.motionY = my;
//        }

        mc.gameSettings.keyBindJump.pressed =
                MoveUtils.isMoving() && MoveUtils.isOnGround();

        if (mc.thePlayer.hurtTime > 1 && !mc.thePlayer.onGround) {
//            LoggingUtils.sendChatMessage("was hurt!");

            if (mc.thePlayer.ticksExisted % 4 == 0) {
                if (mc.thePlayer.offGroundTicks > 2) {
                    MoveUtils.setSpeed(MoveUtils.getSpeed() + MoveUtils.getBaseMoveSpeed()
                            + 0.111);
                }
            } else {
                MoveUtils.setSpeed(MoveUtils.getSpeed() + MoveUtils.getBaseMoveSpeed());

            }
        }
    }
}