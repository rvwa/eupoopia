package dev.euphoria.api.gui.click.newdropdown.settings.impl;

import dev.euphoria.api.font.CustomFontRenderer;
import dev.euphoria.api.gui.GuiTheme;
import dev.euphoria.api.gui.click.newdropdown.ModuleComponent;
import dev.euphoria.api.gui.click.newdropdown.settings.SettingComponent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.Gui;

import java.awt.*;

import static dev.euphoria.api.gui.click.newdropdown.DropdownGui.PADDING;

public class ModeSettingComponent extends SettingComponent {

    private static final float HOVER_SHIFT = 3f;
    private static final float HOVER_SPEED = 12f / 1000f;
    private static final float EXPAND_SPEED = 12f / 1000f;

    @Setter @Getter
    private boolean expanded = false;

    private float hoverAnim = 0f;
    private float[] itemHoverAnim;
    private float[] itemToggleAnim;
    private float expandAnim = 0f;

    private int hoveredIndex = -1;

    public ModeSettingComponent(ModeProperty<?> property) {
        super(property);
    }

    @Override
    public void draw(int mouseX, int mouseY, float animProgress, ModuleComponent module) {

        ModeProperty<?> mode = (ModeProperty<?>) this.getProperty();

        int delta = RenderUtils.delta;

        boolean hovered = isHovered(mouseX, mouseY, x, y, width, 12);

        if (itemHoverAnim == null || itemHoverAnim.length != mode.getValues().length)
            itemHoverAnim = new float[mode.getValues().length];
        if (itemToggleAnim == null || itemToggleAnim.length != mode.getValues().length)
            itemToggleAnim = new float[mode.getValues().length];

        hoverAnim += ((hovered ? 1f : 0f) - hoverAnim) * (1f - (float)Math.exp(-HOVER_SPEED * delta));
        expandAnim += ((expanded ? 1f : 0f) - expandAnim) * (1f - (float)Math.exp(-EXPAND_SPEED * delta));

        CustomFontRenderer font = FontUtils.getFont("sf", 18);

        float drawX = x + PADDING + hoverAnim * HOVER_SHIFT;
        float textY = y + 2f;

        String value = mode.getValue().toString();

        // compute expanded height properly
        float baseHeight = 12f;
        float expandedHeight = baseHeight + (mode.getValues().length * 12f * expandAnim);
        this.height = expandedHeight;

        // background
        Gui.drawRect(x + 1.5f, y + baseHeight, x + width - 1.5f, y + baseHeight + expandedHeight, GuiTheme.PANEL.darker().getRGB());
        Gui.drawRect(x + 1.5f, y, x + width - 1.5f, y + baseHeight, GuiTheme.PANEL.getRGB());

        int textColor = RenderUtils.interpolateColor(new Color(0xAAAAAA), new Color(0xDDDDDD), hoverAnim);

        font.drawStringWithShadow(mode.getLabel(), drawX, textY, textColor);
        font.drawStringWithShadow(value, x + width - font.getStringWidth(value) - PADDING, textY, textColor);

        // reset hover index
        hoveredIndex = -1;

        // dropdown items
        if (expandAnim > 0.01f) {

            float itemY = y + 12f;
            Enum<?>[] values = mode.getValues();

            for (int i = 0; i < values.length; i++) {

                float targetY = itemY + (i * 12f);

                boolean itemHovered = mouseX >= x && mouseX <= x + width &&
                                mouseY >= targetY && mouseY <= targetY + 12;

                boolean selected = mode.getValue() == values[i];
                itemHoverAnim[i] += ((itemHovered ? 1f : 0f) - itemHoverAnim[i]) * (1f - (float)Math.exp(-HOVER_SPEED * RenderUtils.delta));
                itemToggleAnim[i] += ((selected ? 1f : 0f) - itemToggleAnim[i]) * (1f - (float)Math.exp(-12f * RenderUtils.delta / 1000f));

                float itemX = x + PADDING + itemHoverAnim[i] * HOVER_SHIFT;

                int dColor = RenderUtils.interpolateColor(new Color(0x666666), new Color(0xAAAAAA), itemHoverAnim[i]);
                int color = RenderUtils.interpolateColor(dColor, GuiTheme.getAccent().getRGB(), itemToggleAnim[i]);

                font.drawStringWithShadow(values[i].toString(), itemX, targetY + 2f, color);
            }
        }
    }

    @Override
    public float getHeight() {
        return this.height;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton, ModuleComponent module) {

        ModeProperty<?> mode = (ModeProperty<?>) getProperty();

        // toggle expand
        if (isHovered(mouseX, mouseY, x, y, width, 12)) {
            if (mouseButton == 0 || mouseButton == 1) {
                expanded = !expanded;
            }
            return;
        }

        // item select
        if (!expanded) return;

        float itemY = y + 12;
        Enum<?>[] values = mode.getValues();

        for (int i = 0; i < values.length; i++) {

            float y1 = itemY + (i * 12f * expandAnim);
            float y2 = y1 + 12f;

            if (mouseX >= x && mouseX <= x + width &&
                    mouseY >= y1 && mouseY <= y2) {

                mode.setValue(values[i].ordinal());
                break;
            }
        }
    }
}
