package dev.euphoria.api.gui.click.newdropdown;

import dev.euphoria.api.font.CustomFontRenderer;
import dev.euphoria.api.gui.GuiTheme;
import dev.euphoria.api.gui.click.newdropdown.settings.SettingComponent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.modules.Module;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static dev.euphoria.api.gui.click.newdropdown.DropdownGui.PADDING;

@Getter @Setter
public class ModuleComponent {

    private final Module module;
    private final List<SettingComponent> settings = new ArrayList<>();
    private float x, y, width, height;

    private static final float HOVER_SPEED   = 12f / 1000f;
    private static final float ENABLE_SPEED  = 10f / 1000f;
    private static final float EXPAND_SPEED  = 14f / 1000f;
    private static final float HOVER_SHIFT   = 3f;
    public  static final float BASE_HEIGHT   = 12f;

    private float   hoverAnim   = 0f;
    private float   enabledAnim = 0f;
    private float   expandAnim  = 0f;
    private boolean expanded    = false;
    private boolean binding     = false;

    public ModuleComponent(Module module) {
        this.module = module;

        for (Property<?> prop : module.getElements()) {
            SettingComponent sc = SettingComponent.forProperty(prop);
            if (sc != null) settings.add(sc);
        }
    }

    /** Full animated height: base header + settings panel scaled by expandAnim. */
    public float getTotalHeight() {
        float settingsHeight = 0;
        for (SettingComponent sc : settings) settingsHeight += sc.getHeight();
        return BASE_HEIGHT + expandAnim * settingsHeight;
    }

    public void draw(int mouseX, int mouseY) {
        boolean hovered = isHovered(mouseX, mouseY);
        boolean enabled = module.isEnabled();

        int delta = RenderUtils.delta;
        hoverAnim   += ((hovered  ? 1f : 0f) - hoverAnim)   * (1f - (float) Math.exp(-HOVER_SPEED  * delta));
        enabledAnim += ((enabled  ? 1f : 0f) - enabledAnim) * (1f - (float) Math.exp(-ENABLE_SPEED * delta));
        expandAnim  += ((expanded ? 1f : 0f) - expandAnim)  * (1f - (float) Math.exp(-EXPAND_SPEED * delta));

        // Background
        int disabledColRect = RenderUtils.interpolateColor(GuiTheme.MODULE_BG.getRGB(), new Color(50, 50, 50).getRGB(), hoverAnim);
        int rectColor       = RenderUtils.interpolateColor(disabledColRect, GuiTheme.getAccent().darker().darker().getRGB(), enabledAnim);
        Gui.drawRect(x + 1.5f, y, (x + width - 1.5f), (y + height), rectColor);

        CustomFontRenderer font = FontUtils.getFont("sf", 18);
        CustomFontRenderer carrotFont = FontUtils.getFont("sf", 12);
        float textY = y + 2f;

        // Label
        int disabledCol = RenderUtils.interpolateColor(new Color(0xAAAAAA), new Color(0xDDDDDD), hoverAnim);
        int textColor   = RenderUtils.interpolateColor(disabledCol, new Color(0xE8E8E8).getRGB(), enabledAnim);
        float drawX = x + PADDING + hoverAnim * HOVER_SHIFT;
        font.drawStringWithShadow(module.getLabel(), drawX, textY, textColor);

        // Key bind display: "[...]" while listening, "[key]" if bound
        if (binding) {
            font.drawStringWithShadow("[...]", drawX + font.getStringWidth(module.getLabel() + " "), textY, GuiTheme.getAccent().getRGB());
        } else if (module.getKey() != 0) {
            font.drawStringWithShadow("[" + Keyboard.getKeyName(module.getKey()).toLowerCase() + "]", drawX + font.getStringWidth(module.getLabel() + " "), textY, new Color(0x949494).getRGB());
        }

        // Expansion indicator "<" on the right — only for modules that have settings
        int carrotDCol = RenderUtils.interpolateColor(new Color(0x666666), new Color(0xAAAAAA), hoverAnim);
        int carrotCol = RenderUtils.interpolateColor(carrotDCol, GuiTheme.getAccent().getRGB(), expandAnim);
        carrotCol = RenderUtils.interpolateColor(carrotCol, new Color(0xE8E8E8).getRGB(), enabledAnim);
        if (!settings.isEmpty()) {
            String arrow = "<";
            float tY = y + 4;
            float arrowW  = carrotFont.getStringWidth(arrow);
            float arrowH  = carrotFont.getHeight(); // approximate cap height
            float arrowX  = x + width - 1.5f - PADDING - arrowW;
            float arrowCX = arrowX + arrowW / 2f;
            float arrowCY = tY + 0.5f + arrowH / 2f;

            // Rotate -90° * expandAnim so "<" (tip left) rotates to "v" (tip down) when expanded
            GlStateManager.pushMatrix();
            GlStateManager.translate(arrowCX, arrowCY, 0);
            GlStateManager.rotate(-90f * expandAnim, 0, 0, 1);
            GlStateManager.translate(-arrowCX, -arrowCY, 0);
            carrotFont.drawString(arrow, arrowX, tY, carrotCol);
            GlStateManager.popMatrix();
        }

        // Settings panel
        if (expandAnim > 0.005f && !settings.isEmpty()) {
            float settingsY = this.y + BASE_HEIGHT;
            for (SettingComponent sc : settings) {
                sc.setX(x);
                sc.setY(settingsY);
                sc.setWidth(width);
                sc.draw(mouseX, mouseY, expandAnim, this);
                settingsY += sc.getHeight();
            }
        }
    }

    /**
     * Called by DropdownGui.keyTyped() when this module is in binding mode.
     * Escape cancels without changing the key; any other key binds it.
     * Returns true if the key was consumed.
     */
    public boolean onKeyTyped(char typedChar, int keyCode) {
        if (!binding) return false;
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_BACK) {
            module.setKey(0);
            binding = false;
        } else {
            module.setKey(keyCode);
            binding = false;
        }

        if (expandAnim > 0.005f) {
            for (SettingComponent sc : settings) {
                sc.keyTyped(typedChar, keyCode);
            }
        }
        return true;
    }

    public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws java.io.IOException {
        // Forward to settings first — they live below the header in the expanded area
        if (expandAnim > 0.005f) {
            float settingsY = this.y + BASE_HEIGHT;
            for (SettingComponent sc : settings) {
                float scH = sc.getHeight();
                if (sc.isHovered(mouseX, mouseY, x, settingsY, width, scH)) {
                    sc.mouseClicked(mouseX, mouseY, mouseButton, this);
                    return;
                }
                settingsY += scH;
            }
        }

        if (!isHovered(mouseX, mouseY)) return;

        if (mouseButton == 0) {
            module.toggle();
        } else if (mouseButton == 1) {
            expanded = !expanded;
        } else if (mouseButton == 2) {
            binding = true;
            Minecraft.getMinecraft().getSoundHandler().playSound(
                    PositionedSoundRecord.create(new ResourceLocation("random.orb"), 1.5f)
            );
        }
    }

    public void mouseReleased(int mouseX, int mouseY, int state) {
        if (expandAnim > 0.005f) {
            for (SettingComponent sc : settings) {
                sc.mouseReleased(mouseX, mouseY, state);
            }
        }
    }

    public void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (expandAnim > 0.005f) {
            for (SettingComponent sc : settings) {
                sc.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
            }
        }
    }

    public boolean isHovered(int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width - 1
                && mouseY >= y && mouseY <= y + BASE_HEIGHT - 1;
    }
}
