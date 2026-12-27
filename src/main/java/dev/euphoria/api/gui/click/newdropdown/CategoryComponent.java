package dev.euphoria.api.gui.click.newdropdown;

import dev.euphoria.Euphoria;
import dev.euphoria.api.font.CustomFontRenderer;
import dev.euphoria.api.gui.GuiTheme;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.Gui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter
public class CategoryComponent extends DropdownGui {

    private final List<ModuleComponent> modules = new ArrayList<>();

    private static final float HOVER_SPEED  = 12f / 1000f;
    private static final float EXPAND_SPEED = 14f / 1000f;

    private final ModuleCategory category;
    private float x, y, width, height;
    private boolean expanded;

    // animation state — kept outside the draw signature so they persist across frames
    private float hoverAnim  = 0f;
    private float expandAnim = 0f;

    ModuleComponent modComponent;

    public CategoryComponent(ModuleCategory category) {
        this.category = category;

        if (modules.isEmpty()) {
            for (Module m : Euphoria.INSTANCE.getModuleManager().getModulesForCategory(category)) {
                modComponent = new ModuleComponent(m);
                modules.add(modComponent);
            }
        }
    }

    /**
     * @param yOffset the current GL translate Y applied by DropdownGui — needed so the
     *                scissor box (which works in screen coords) lines up with the
     *                translated module panel.
     */
    public void draw(int mouseX, int mouseY, float yOffset) {
        boolean hovered = isHovered(mouseX, mouseY);
        int delta = RenderUtils.delta;
        CustomFontRenderer icons = FontUtils.getFont("icons", 18);

        // Animate first so all values are fresh this frame
        hoverAnim  += ((hovered  ? 1f : 0f) - hoverAnim)  * (1f - (float) Math.exp(-HOVER_SPEED  * delta));
        expandAnim += ((expanded ? 1f : 0f) - expandAnim) * (1f - (float) Math.exp(-EXPAND_SPEED * delta));

        // Sum actual animated heights (accounts for expanded module settings panels)
        float totalModuleHeight = 0;
        for (ModuleComponent mod : modules) totalModuleHeight += mod.getTotalHeight();
        float expandedHeight = expandAnim * totalModuleHeight;

        // Panel border + module background, sized to current expansion
        Gui.drawRect(x, y, (x + width), (y + height + expandedHeight + 1), GuiTheme.getAccent().getRGB());
        Gui.drawRect(x + 0.5f, y + 0.5f, (x + width - 0.5f), (y + height + 0.5f + expandedHeight), GuiTheme.MODULE_BG.darker().darker().getRGB());

        if (expandAnim > 0.005f) {
            // Scissor to the expanding panel region in screen-space
            RenderUtils.scissorStart(x, y + height + yOffset, width, expandedHeight);

            float offsetY = height;
            for (ModuleComponent mod : modules) {
                float modH = mod.getTotalHeight();
                mod.setX(this.x);
                mod.setY(this.y + offsetY);
                mod.setWidth(140);
                mod.setHeight(modH);
                offsetY += modH;
                mod.draw(mouseX, mouseY);
            }

            RenderUtils.scissorEnd();
        }

        // Header background: base → hover → expanded, layered
        Color base    = new Color(18, 18, 18);
        Color hovered_= new Color(28, 28, 28);
        Color active_ = GuiTheme.PANEL;
        int bg = RenderUtils.interpolateColor(RenderUtils.interpolateColor(base, hovered_, hoverAnim), active_.getRGB(), expandAnim);
        Gui.drawRect(x+1.5f, y+1.5f, (x + width-1.5f), (y + height-1f), bg);

        // Indicator line: grows from center outward (MenuButton style), uses expandAnim
        if (expandAnim > 0.005f) {
            float ease = 1f - (1f - expandAnim) * (1f - expandAnim); // quadratic ease-out
            float half = (width / 2f - 1.5f) * ease;
            float mid  = x + width / 2f;
            Gui.drawRect((mid - half), (y + 1.5f), (mid + half), (y + 2f), GuiTheme.ACCENT.getRGB());
        }

        // Text color: gray → light gray (hover) → white (expanded)
        int textColor = RenderUtils.interpolateColor(RenderUtils.interpolateColor(new Color(0xAAAAAA), new Color(0xDDDDDD), hoverAnim), Color.WHITE.getRGB(), expandAnim);
        FontUtils.getFont("sf", 18).drawStringWithShadow(category.getName(), x + PADDING, y + (height - 7) / 2.0F, textColor);
        icons.drawStringWithShadow(category.getIcon(), x + width - icons.getStringWidth(category.getIcon()) - PADDING - 1, y + (height - 4) / 2.0F, GuiTheme.getAccent().getRGB());
    }

    public boolean isHovered(int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + height;
    }
}
