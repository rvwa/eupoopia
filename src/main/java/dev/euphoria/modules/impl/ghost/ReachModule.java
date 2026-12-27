package dev.euphoria.modules.impl.ghost;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MouseOverEvent;
import dev.euphoria.api.events.impl.player.PlayerAttackEvent;
import dev.euphoria.api.events.impl.player.RightClickEvent;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.RotationManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.client.MathUtils;
import dev.euphoria.utils.player.RaytraceUtils;
import net.minecraft.entity.Entity;

public final class ReachModule extends Module {

    public ReachModule() {
        super("Reach", "Gives you longer arms", ModuleCategory.GHOST);
    }

    private final NumberProperty minRange = new NumberProperty("Min Range", 3f, 4f, 8f, 0.01f);
    private final NumberProperty maxRange = new NumberProperty("Max Range", 3f, 4f, 8f, 0.01f);

    @EventHook
    public void onMouseOver(MouseOverEvent event) {
        event.setRange(MathUtils.getRandom(
                minRange.getValue(),
                maxRange.getValue()
        ));
    }

    @EventHook
    public void onRightClick(RightClickEvent event) {
        mc.objectMouseOver = RaytraceUtils.raytrace(RotationManager.rotations, 4.5);
    }

    @EventHook
    public void onAttack(PlayerAttackEvent event) {
        Entity entity = event.target;

        if (entity == null) {
            event.setCancelled(true);
        }
    }
}
