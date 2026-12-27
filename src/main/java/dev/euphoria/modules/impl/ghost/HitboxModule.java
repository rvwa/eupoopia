package dev.euphoria.modules.impl.ghost;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MouseOverEvent;
import dev.euphoria.api.events.impl.player.RightClickEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.RotationManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.player.RaytraceUtils;

public final class HitboxModule extends Module {

    public HitboxModule() {
        super("Hitbox", "Expands player hitboxes", ModuleCategory.GHOST);
    }

    private final NumberProperty amount = new NumberProperty("Amount", 0f, 0f, 6f, 0.1f);
    private final Property<Boolean> effectRange = new Property<>("Effect Range", true);

    @EventHook
    public void onMouseOver(MouseOverEvent event) {
        event.setExpand(amount.getValue().floatValue());

        if (effectRange.getValue()) {
            event.setRange(event.getRange() - amount.getValue());
        }
    }

    @EventHook
    public void onRightClick(RightClickEvent event) {
        mc.objectMouseOver = RaytraceUtils.raytrace(RotationManager.rotations, 4.5);
    }
}
