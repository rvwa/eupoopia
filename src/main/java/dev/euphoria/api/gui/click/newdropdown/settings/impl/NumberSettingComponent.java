package dev.euphoria.api.gui.click.newdropdown.settings.impl;

import dev.euphoria.api.font.CustomFontRenderer;
import dev.euphoria.api.gui.GuiTheme;
import dev.euphoria.api.gui.click.newdropdown.ModuleComponent;
import dev.euphoria.api.gui.click.newdropdown.settings.SettingComponent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;

import java.awt.*;

import static dev.euphoria.api.gui.click.newdropdown.DropdownGui.PADDING;

public class NumberSettingComponent extends SettingComponent {

    private static final float HOVER_SHIFT   = 3f;
    private static final float HOVER_SPEED   = 12f / 1000f;

    private float hoverAnim = 0f;

    private boolean dragging = false;
    private float dragAnim = 0f;

    private double visualValue;

    public NumberSettingComponent(NumberProperty property) {
        super(property);
    }

    @Override
    public void draw(int mouseX, int mouseY, float animProgress, ModuleComponent module) {
        NumberProperty numb = (NumberProperty) this.getProperty();

        if (visualValue == 0) {
            visualValue = numb.getValue();
        }

        this.height = 12;
        boolean hovered = isHovered(mouseX, mouseY, x, y, width, height);
        double value = Math.round(numb.getValue() * 100.0) / 100.0;
        String textValue = formatNumber(numb, value);

        int delta = RenderUtils.delta;
        hoverAnim += ((hovered ? 1f : 0f) - hoverAnim) * (1f - (float)Math.exp(-HOVER_SPEED * delta));

        CustomFontRenderer font = FontUtils.getFont("sf", 18);
        float textY = y + 2f;
        int textColor = RenderUtils.interpolateColor(new Color(0xAAAAAA), new Color(0xDDDDDD), hoverAnim);
        float drawX = x + PADDING + hoverAnim * HOVER_SHIFT;
        float sliderHeight = 1.5f;
        double target = numb.getValue();
        double speed = 1f - (float)Math.exp(-10f * RenderUtils.delta / 1000f);
        visualValue += (target - visualValue) * speed;

        Gui.drawRect(x + 1.5f, y, x + width - 1.5f, y + height, GuiTheme.PANEL.getRGB());

        double min = numb.getMin();
        double max = numb.getMax();

        float percent = (float)((visualValue - min) / (max - min));
        percent = Math.max(0f, Math.min(1f, percent));

        // slider bg
        Gui.drawRect(x + 1.5f, y + height - sliderHeight, x + width - 1.5f, y + height, GuiTheme.MODULE_BG.darker().darker().getRGB());

        // animated slider position
        float sliderWidth = (width - 3f) * percent;

        RenderUtils.drawGradientRect(x + 1.5f, y + height - sliderHeight, x + 1.5f + sliderWidth, y + height, true, GuiTheme.getAccent().getRGB(), GuiTheme.getAccent().darker().getRGB());

        font.drawStringWithShadow(numb.getLabel() + ": " + textValue, drawX, textY, textColor);
    }

    @Override
    public float getHeight() {
        return this.height;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton, ModuleComponent module) {

        if (mouseButton != 0) return;

        if (isHovered(mouseX, mouseY)) {
            dragging = true;
            updateValue(mouseX);
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int state) {
        if (state == 0) {
            dragging = false;
        }
    }

    @Override
    public void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (dragging) {
            updateValue(mouseX);
        }
    }

    private void updateValue(int mouseX) {
        NumberProperty numb = (NumberProperty) getProperty();

        float minX = x + 1.5f;
        float maxX = x + width - 1.5f;

        double percent = (mouseX - minX) / (maxX - minX);
        percent = Math.max(0D, Math.min(1D, percent));

        double min = numb.getMin();
        double max = numb.getMax();
        double step = numb.getIncrement();

        double value = min + (max - min) * percent;

        value = Math.round(value / step) * step;

        numb.setValue(fixPrecision(value, step));
    }

    private double fixPrecision(double value, double step) {
        if (step >= 1) {
            return (int)Math.round(value);
        }

        int precision = (int) Math.ceil(-Math.log10(step));

        double scale = Math.pow(10, precision);
        return Math.round(value * scale) / scale;
    }

    private float getPercent(NumberProperty property) {
        double min = property.getMin();
        double max = property.getMax();
        double value = property.getValue();

        return (float)((value - min) / (max - min));
    }

    private static String formatNumber(NumberProperty numberProperty, double value) {
        switch (numberProperty.getRepresentation()) {
            case INT:
                return String.valueOf((int)value);
            case PERCENTAGE:
                return (int)(value * 100) + "%";
            case MILLISECONDS:
                return (int)value + "ms";
            case DISTANCE:
                return value + "m";
            default:
                return String.valueOf(value);
        }
    }
}
