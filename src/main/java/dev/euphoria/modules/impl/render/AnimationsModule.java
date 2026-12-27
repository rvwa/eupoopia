package dev.euphoria.modules.impl.render;

import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;

public class AnimationsModule extends Module {

    public AnimationsModule() {
        super("Animations", "Changed the blocking and swing animations", ModuleCategory.RENDER);
    }

    public enum AnimationMode {
        SLIDE("Slide"),
        OLD("Old"),
        EXHIBITION("Exhibition"),
        NOVOLINE("Novoline"),
        SPIN("Spin"),
        NOOV("Noov"),
        SMOOTH("Smooth"),
        LEAKED("Leaked");

        public final String name;

        AnimationMode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }


    public static ModeProperty<AnimationMode> mode = new ModeProperty<>("Style", AnimationMode.OLD);

    public static Property<Boolean> fluxSwing = new Property<>("Flux Swing", false);
    public static Property<Boolean> dontResetBlock = new Property<>("Dont Reset Block", true);
}
