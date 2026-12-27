package dev.euphoria.modules.impl.player;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.managers.impl.RotationManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.player.RotationUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFireball;

public final class AntiFireballModule extends Module {

    public AntiFireballModule() {
        super("Anti Fireball", "Stops fireballs going your way", ModuleCategory.PLAYER);
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity instanceof EntityFireball && entity.getDistanceToEntity(mc.thePlayer) < 5) {
                RotationManager.setRotations(RotationUtils.calculate(entity), 10, RotationManager.MovementFix.NORMAL);
                mc.clickMouse();
                break;
            }
        }
    }
}
