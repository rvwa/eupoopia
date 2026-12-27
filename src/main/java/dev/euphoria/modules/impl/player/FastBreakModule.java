package dev.euphoria.modules.impl.player;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.util.MovingObjectPosition;

public final class FastBreakModule extends Module {

    public FastBreakModule() {
        super("Fast Break", "Breaks blocks faster", ModuleCategory.PLAYER);
    }

    private final NumberProperty speed = new NumberProperty("Speed", 15, 1, 100, 1);
    private final NumberProperty delay = new NumberProperty("Delay", 0, 0, 4, 1);

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix(speed.getValue().intValue() + "%");

        if (!mc.playerController.isInCreativeMode()) {
            if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit
                    == MovingObjectPosition.MovingObjectType.BLOCK) {
                mc.playerController.setBlockHitDelay(Math.min(mc.playerController
                        .getBlockHitDelay(), delay.getValue().intValue() + 1));
                if (mc.playerController.getIsHittingBlock()) {
                    float curBlockDamageMP = mc.playerController.getCurBlockDamageMP();
                    float damage = 0.3F * (speed.getValue().floatValue() / 100.0F);
                    if (curBlockDamageMP < damage) {
                        mc.playerController.setCurBlockDamageMP(damage);
                    }
                }
            }
        }
    }
}
