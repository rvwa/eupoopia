package dev.euphoria.modules.impl.render;

import dev.euphoria.Euphoria;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.misc.IMinecraft;
import org.lwjgl.input.Keyboard;

import java.awt.*;

public class ClickGuiModule extends Module implements IMinecraft {

    public ClickGuiModule() {
        super("ClickGUI", "Opens the click GUI", ModuleCategory.RENDER);
        this.setKey(Keyboard.KEY_RSHIFT);
    }

    public static final Property<Boolean> customColors = new Property<>("Custom Colors", false);
    public static final Property<Integer> primaryColor = new Property<>("Primary Color", new java.awt.Color(249, 224, 249).getRGB(), customColors::getValue);
    public static final Property<Integer> secondaryColor = new Property<>("Secondary Color", new java.awt.Color(189, 164, 189).getRGB(), customColors::getValue);
    public static final ModeProperty<Color> color = new ModeProperty<>("Color", Color.EUPHORIA, () -> !customColors.getValue());
    public static final NumberProperty colorSpeed = new NumberProperty("Color Speed", 20.0, 4.0, 100.0, 1.0);
    private final Property<Boolean> closePrevious = new Property<>("Close Previous", true);

    public enum Color {
        EUPHORIA ("Euphoria"),
        RAINBOW ("Rainbow"),
        ASTOLFO ("Astolfo"),
        POISON ("Poison"),
        TENACITY ("Tenacity"),
        SUNSET ("Sunset"),
        WHITE ("White"),
        RUBY ("Ruby"),
        RED ("Red"),
        PURPLE ("Purple"),
        DARK_PURPLE ("Dark Purple"),
        LAVENDER ("Lavender"),
        HOT_PINK ("Hot Pink"),
        PINK ("Pink"),
        OCEAN ("Ocean"),
        CYAN ("Cyan"),
        TEAL ("Teal"),
        MINT ("Mint"),
        GOLD ("Gold"),
        ORANGE ("Orange"),
        AMBER ("Amber"),
        CORAL ("Coral"),
        CRIMSON ("Crimson"),
        MAROON ("Maroon"),
        ROSE ("Rose"),
        MAGENTA ("Magenta"),
        VIOLET ("Violet"),
        INDIGO ("Indigo"),
        ICE ("Ice"),
        SKY ("Sky"),
        NAVY ("Navy"),
        EMERALD ("Emerald"),
        FOREST ("Forest"),
        LIME ("Lime"),
        OLIVE ("Olive"),
        SLATE ("Slate"),
        SILVER ("Silver"),
        STEEL ("Steel"),
        BRONZE ("Bronze"),
        COPPER ("Copper"),
        SAND ("Sand"),
        PEACH ("Peach"),
        SALMON ("Salmon"),
        PLUM ("Plum"),
        ORCHID ("Orchid"),
        FUCHSIA ("Fuchsia"),
        CHERRY ("Cherry"),
        WINE ("Wine"),
        MIDNIGHT ("Midnight"),
        TOXIC ("Toxic"),
        BLOOD ("Blood"),
        GALAXY ("Galaxy");

        public final String name;

        Color(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    public Property<Boolean> getClosePrevious() {
        return closePrevious;
    }

    @Override
    public void onEnable() {
        mc.displayGuiScreen(Euphoria.INSTANCE.getClickGui());
    }

    @Override
    public void onDisable() {
        /*if (mc.currentScreen == Euphoria.INSTANCE.getClickGui() && !Euphoria.INSTANCE.getClickGui().isClosing()) {
            Euphoria.INSTANCE.getClickGui().beginClose();
        }*/
    }
}