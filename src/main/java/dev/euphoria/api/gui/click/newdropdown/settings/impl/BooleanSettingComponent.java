package dev.euphoria.api.gui.click.newdropdown.settings.impl;

import dev.euphoria.api.font.CustomFontRenderer;
import dev.euphoria.api.gui.GuiTheme;
import dev.euphoria.api.gui.click.newdropdown.ModuleComponent;
import dev.euphoria.api.gui.click.newdropdown.settings.SettingComponent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.BooleanProperty;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;

import java.awt.*;

import static dev.euphoria.api.gui.click.newdropdown.DropdownGui.PADDING;

public class BooleanSettingComponent extends SettingComponent {

    private static final float HOVER_SHIFT   = 3f;
    private static final float HOVER_SPEED   = 12f / 1000f;
    private static final float ENABLE_SPEED  = 10f / 1000f;

    private float   hoverAnim   = 0f;
    private float   enabledAnim = 0f;

    public BooleanSettingComponent(Property<Boolean> property) {
        super(property);
    }

    @Override
    public void draw(int mouseX, int mouseY, float animProgress, ModuleComponent module) {
        Property<Boolean> bool = (Property<Boolean>) this.getProperty();
        this.height = 12;
        boolean hovered = isHovered(mouseX, mouseY, x, y, width, height);
        boolean enabled = bool.getValue();

        int delta = RenderUtils.delta;
        hoverAnim   += ((hovered  ? 1f : 0f) - hoverAnim)   * (1f - (float) Math.exp(-HOVER_SPEED  * delta));
        enabledAnim += ((enabled  ? 1f : 0f) - enabledAnim) * (1f - (float) Math.exp(-ENABLE_SPEED * delta));

        CustomFontRenderer font = FontUtils.getFont("sf", 18);
        float textY = y + 2f;

        int textColor = RenderUtils.interpolateColor(new Color(0xAAAAAA), new Color(0xDDDDDD), hoverAnim);
        int toggleColor = RenderUtils.interpolateColor(new Color(0, 0, 0, 0), GuiTheme.getAccent(), enabledAnim);
        float drawX = x + PADDING + hoverAnim * HOVER_SHIFT;
        float toggleSize = 6;
        float outline = 1f;

        // bg
        Gui.drawRect(x + 1.5f, y, x + width - 1.5f, y + height, GuiTheme.PANEL.getRGB());

        // outline
        Gui.drawRect(x + width - PADDING - toggleSize - outline, y + (double) height/2 + (toggleSize+outline*2)/2, x + width - PADDING + outline,y + (double) height/2 - (toggleSize+outline*2)/2, new Color(0x363636).getRGB());
        // toggle rect
        Gui.drawRect(x + width - PADDING - toggleSize, y + (double) height/2 + toggleSize/2, x + width - PADDING,y + (double) height/2 - toggleSize/2, toggleColor);

        font.drawStringWithShadow(bool.getLabel(), drawX, textY, textColor);
    }

    @Override
    public float getHeight() {
        return this.height;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton, ModuleComponent module) {
        if (!isHovered(mouseX, mouseY)) return;

        if (mouseButton == 0) {
            Property<Boolean> bool = (Property<Boolean>) this.getProperty();
            bool.setValue(!bool.getValue());
        }
    }
}
