package dev.euphoria.modules.impl.render;

import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;

public class CapeModule extends Module {

    public CapeModule() {
        super("Cape", "Replaces the vanilla cape with a custom one", ModuleCategory.RENDER);
    }

    public static ModeProperty<Cape> cape = new ModeProperty<>("Cape", Cape.CAPE1);

    // ty @milly.rock_ for the extra capes!

    public static enum Cape {
        CAPE1("Cape 1"), CAPE2("Cape 2"), CAPE3("Cape 3"), CAPE4("Cape 4"), CAPE5("Cape 5"), CAPE6("Cape 6"), CAPE7("Cape 7");

        public final String name;

        Cape(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }
}
