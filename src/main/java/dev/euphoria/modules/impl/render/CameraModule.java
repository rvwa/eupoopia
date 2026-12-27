package dev.euphoria.modules.impl.render;

import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;

public class CameraModule extends Module {

    public CameraModule() {
        super("Camera", "Changed the rendered hand appearance properties", ModuleCategory.RENDER);
    }

    public static NumberProperty x = new NumberProperty("X", 0.0F, -2.0F, 2.0F, 0.05f);
    public static NumberProperty y = new NumberProperty("Y", 0.0F, -2.0F, 2.0F, 0.05f);
    public static NumberProperty z = new NumberProperty("Z", 0.0F, -2.0F, 2.0F, 0.05f);
    public static NumberProperty scale = new NumberProperty("Scale", 1.0F, 0.1F, 2.0F, 0.1F);
    public static NumberProperty slowdown = new NumberProperty("Slowdown", 1.0F, 1.0F, 15.0F, 1.0F);
    public static Property<Boolean> swingEating = new Property<>("Swing While Eating", false);
    public static Property<Boolean> noHurtCamera = new Property<>("No Hurt Camera", true);
    public static Property<Boolean> noFireOverlay = new Property<>("No Fire Overlay", true);
    public static Property<Boolean> noBlindness = new Property<>("No Blindness", true);
    public final Property<Boolean> fullbright = new Property<>("Fullbright", false);

    private float originalGamma;

    @Override
    public void onEnable() {

        if (fullbright.getValue()) {
            originalGamma = mc.gameSettings.gammaSetting;
            mc.gameSettings.gammaSetting = 100;
        }
    }

    @Override
    public void onDisable() {

        if (fullbright.getValue()) {
            mc.gameSettings.gammaSetting = originalGamma > 10 ? 1 : originalGamma;

        }
    }
}
