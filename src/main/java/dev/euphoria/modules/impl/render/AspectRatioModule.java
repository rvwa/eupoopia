package dev.euphoria.modules.impl.render;

import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;

public final class AspectRatioModule extends Module {

    public AspectRatioModule() {
        super("Aspect Ratio", "Changes the aspect ratio", ModuleCategory.RENDER);
    }

    public static NumberProperty aspect = new NumberProperty("Aspect", 1.0f, 0.1f, 5.0f, 0.1f);
}
