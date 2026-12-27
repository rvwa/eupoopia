package dev.euphoria.api.gui.main.background;

import dev.euphoria.api.gui.GuiTheme;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.gui.Gui;

import java.awt.*;

import static dev.euphoria.utils.render.RenderUtils.delta;

/**
 * Self-contained menu button: owns its hitbox, hover animation, click dispatch,
 * and box rendering. Text drawing is left to the caller since font handling
 * (FontUtils scaled fonts) varies slightly per screen.
 */
public class MenuButton {

    private static final Color MUTED = new Color(196, 199, 199);
    private static final Color OUTLINE = new Color(0x444444);
    private static final Color FILL = new Color(0x1C1C1C);

    public final String label;
    public final Runnable action;

    public float x, y, width, height;
    public float hoverAnim;

    public MenuButton(String label, Runnable action) {
        this.label = label;
        this.action = action;
    }

    /** Positions/sizes the button so its text box sits at (textX, textY) with the given metrics. */
    public void layout(float textX, float textY, float textWidth, float textHeight) {
        this.x = textX - 8f;
        this.y = textY - 5f;
        this.width = textWidth + 16f;
        this.height = textHeight + 10f;
    }

    public void updateHover(float mouseX, float mouseY) {
        float target = this.isHovered(mouseX, mouseY) ? 1.00f : 0.00f;
        float speed = 12f/1000;
        hoverAnim += (target - hoverAnim) * (1f - (float)Math.exp(-speed * delta));
    }

    public int getTextColor() {
        return RenderUtils.interpolateColor(MUTED, GuiTheme.getAccent(), hoverAnim);
    }

    /** Draws the box + animated hover accent line. Call font.drawString(label, x, y, getTextColor()) after this. */
    public void renderBox() {

        float outline = 0.5f;

        Gui.drawRect2(x, y, width, height, OUTLINE.getRGB());

        if (hoverAnim > 0.01f) {

            float ease = 1f - (1f - hoverAnim) * (1f - hoverAnim);
            float half = (width / 2f) * ease;
            float mid = x + width / 2f;

            Gui.drawRect(mid - half, y, mid + half, y + outline, GuiTheme.getAccent().getRGB());
        }

        Gui.drawRect2(x + outline, y + outline, width - (outline * 2), height - (outline * 2), FILL.getRGB());
    }

    public void mouseClicked() {
        if (action != null) {
            action.run();
        }
    }

    public boolean isHovered(float mouseX, float mouseY) {
        return mouseX >= x &&
                mouseX <= x + width &&
                mouseY >= y &&
                mouseY <= y + height;
    }
}