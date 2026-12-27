package dev.euphoria.api.gui.click.newdropdown.settings;

import dev.euphoria.api.gui.click.newdropdown.ModuleComponent;
import dev.euphoria.api.gui.click.newdropdown.settings.impl.*;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.MultiModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.IOException;

@Getter @Setter
public abstract class SettingComponent {

    protected final Property<?> property;

    protected float x, y, width, height;

    public SettingComponent(Property<?> property) {
        this.property = property;
    }

    public abstract void draw(int mouseX, int mouseY, float animProgress, ModuleComponent module);

    public abstract float getHeight();

    public void mouseClicked(int mouseX, int mouseY, int mouseButton, ModuleComponent module) throws IOException {}

    public void mouseReleased(int mouseX, int mouseY, int state) {}

    public void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {}

    public void keyTyped(char typedChar, int keyCode) {}

    public boolean isTextFieldActive() { return false; }

    public Property<?> getProperty() { return property; }

    @SuppressWarnings("unchecked")
    public static SettingComponent forProperty(Property<?> property) {
        if (property.getValue() instanceof Boolean) return new BooleanSettingComponent((Property<Boolean>) property);
        if (property.getValue() instanceof Integer) return new ColorSettingComponent((Property<Integer>) property);
        if (property instanceof NumberProperty) return new NumberSettingComponent((NumberProperty)property);
        if (property instanceof ModeProperty) return new ModeSettingComponent((ModeProperty<?>)property);
        if (property instanceof MultiModeProperty) return new MultiSelectSettingComponent((MultiModeProperty<?>)property);
        // other types coming later
        return null;
    }

    public boolean isHovered(int mouseX, int mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width - 1
                && mouseY >= y && mouseY <= y + height - 1;
    }

    public boolean isHovered(int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width - 1
                && mouseY >= y && mouseY <= y + height - 1;
    }
}
