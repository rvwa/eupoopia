package dev.euphoria.modules.impl.render;

import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;

public final class MotionBlurModule extends Module {

    public MotionBlurModule() {
        super("Motion Blur", "Applies a motion blur effect to the screen", ModuleCategory.RENDER);
    }

    public NumberProperty blurAmount = new NumberProperty("Blur Amount", 7.0, 0.0, 10.0, 0.1);
}
