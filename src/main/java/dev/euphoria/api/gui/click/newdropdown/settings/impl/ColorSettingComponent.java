package dev.euphoria.api.gui.click.newdropdown.settings.impl;

import dev.euphoria.api.font.CustomFontRenderer;
import dev.euphoria.api.gui.GuiTheme;
import dev.euphoria.api.gui.click.newdropdown.ModuleComponent;
import dev.euphoria.api.gui.click.newdropdown.settings.SettingComponent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.gui.Gui;

import java.awt.*;

import static dev.euphoria.api.gui.click.newdropdown.DropdownGui.PADDING;

public class ColorSettingComponent extends SettingComponent {

    private static final float HOVER_SHIFT = 3f, HOVER_SPEED = 12f / 1000f, EXPAND_SPEED = 12f / 1000f;

    private float hue, saturation, brightness, alpha, hoverAnim = 0f, expandAnim = 0f;
    private boolean dragging = false, expanded = false;
    private double visualValue;
    private int activeSlider = -1;

    private float[] sliderAnim = new float[4];

    public ColorSettingComponent(Property<Integer> property) {
        super(property);
    }

    @Override
    public void draw(int mouseX, int mouseY, float animProgress, ModuleComponent module) {
        Property<Integer> colr = (Property<Integer>) this.getProperty();

        if (visualValue == 0) {
            visualValue = colr.getValue();
        }

        float baseHeight = 12f;
        float expandedHeight = baseHeight + (36f * expandAnim);

        this.height = expandedHeight;

        boolean hovered = isHovered(mouseX, mouseY, x, y, width, 12);

        int delta = RenderUtils.delta;
        hoverAnim += ((hovered ? 1f : 0f) - hoverAnim) * (1f - (float)Math.exp(-HOVER_SPEED * delta));
        expandAnim += ((expanded ? 1f : 0f) - expandAnim) * (1f - (float)Math.exp(-EXPAND_SPEED * delta));

        CustomFontRenderer font = FontUtils.getFont("sf", 18);
        float textY = y + 2f;
        int textColor = RenderUtils.interpolateColor(new Color(0xAAAAAA), new Color(0xDDDDDD), hoverAnim);
        float drawX = x + PADDING + hoverAnim * HOVER_SHIFT;
        float colorSize = 8;

        Color color = new Color(((Property<Integer>)getProperty()).getValue(), true);

        float[] hsv = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);

        hue = hsv[0];
        saturation = hsv[1];
        brightness = hsv[2];
        alpha = color.getAlpha() / 255f;

        Gui.drawRect(x + 1.5f, y + baseHeight, x + width - 1.5f, y + baseHeight + expandedHeight, GuiTheme.PANEL.darker().darker().getRGB());
        Gui.drawRect(x + 1.5f, y, x + width - 1.5f, y + baseHeight, GuiTheme.PANEL.getRGB());

        float right = x + width - PADDING + 1;
        float yOffset = y + 2f;

        // color preview
        Gui.drawRect(right - colorSize, yOffset, right, yOffset + colorSize, color.getRGB());

        float sliderY = y + 12;

        drawColorSlider(sliderY, hue, Color.HSBtoRGB(hue, 1f, 1f), 0);
        drawColorSlider(sliderY + 12, saturation, Color.HSBtoRGB(hue, 1f, 1f), 1);
        drawColorSlider(sliderY + 24, alpha, new Color(255, 255, 255).getRGB(), 2);

        font.drawStringWithShadow(colr.getLabel(), drawX, textY, textColor);
    }

    private void drawColorSlider(float y, float value, int color, int index) {

        float target = value;
        float speed = 1f - (float)Math.exp(-12f * RenderUtils.delta / 1000f);

        sliderAnim[index] += (target - sliderAnim[index]) * speed;

        // background
        Gui.drawRect(x + 1.5f, y + 1, x + width - 1.5f, y + 11, GuiTheme.MODULE_BG.darker().darker().getRGB());

        // fill
        float fill = (width - 3f) * sliderAnim[index];

        RenderUtils.drawGradientRect(x + 1.5f, y + 1, x + 1.5f + fill, y + 11, true, color, new Color(color).darker().getRGB());
    }

    private void updateValue(int mouseX) {

        Property<Integer> col = (Property<Integer>) getProperty();
        float percent = (mouseX - (x + 1.5f)) / (width - 3f);
        percent = Math.max(0f, Math.min(1f, percent));

        switch (activeSlider) {
            case 0:
                hue = percent;
                break;
            case 1:
                saturation = percent;
                break;
            case 2:
                alpha = percent;
                break;
        }

        int rgb = Color.HSBtoRGB(hue, saturation, brightness);
        Color c = new Color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, (int)(alpha * 255));
        col.setValue(c.getRGB());
    }

    @Override
    public float getHeight() {
        return this.height;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton, ModuleComponent module) {

        if(mouseButton != 0)
            return;

        if(isHovered(mouseX, mouseY, x, y + 12, width, height)) {
            dragging = true;
            activeSlider = (int)((mouseY - (y + 14)) / 12);
            updateValue(mouseX);
        }

        if (isHovered(mouseX, mouseY, x, y, width, 12)) {
            if (mouseButton == 0 || mouseButton == 1) {
                expanded = !expanded;
            }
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
}
