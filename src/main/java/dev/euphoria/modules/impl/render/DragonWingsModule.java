package dev.euphoria.modules.impl.render;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.render.RendererLivingEntityEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.render.dragonwings.DragonWingsModel;

import java.awt.*;

public final class DragonWingsModule extends Module {

    public final NumberProperty scale = new NumberProperty("Scale", 1, 0.75, 1.25, 0.25);
    public final Property<Integer> color = new Property<>("Color", Color.white.getRGB());
    private final DragonWingsModel model = new DragonWingsModel();

    public DragonWingsModule() {
        super("Dragon Wings", "Shows custom model dragon wings!", ModuleCategory.RENDER);
    }

    @EventHook
    public void onRenderLivingEntity(RendererLivingEntityEvent event) {
        if (event.isPost() && event.getEntity() == mc.thePlayer && !mc.thePlayer.isInvisible()) {
            model.renderWings(mc.thePlayer, event.getPartialTicks(), scale.getValue(), color.getValue());
        }
    }
}
