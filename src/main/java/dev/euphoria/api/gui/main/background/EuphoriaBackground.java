package dev.euphoria.api.gui.main.background;

import dev.euphoria.Euphoria;
import dev.euphoria.api.client.ClientSettings;
import dev.euphoria.api.gui.shader.ShaderRenderer;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import lombok.var;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.ScaledResolution;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Global menu background (wireframe / snow) plus the bottom-right toggle button.
 * Owned by Euphoria.INSTANCE (via getMenuBackground()) and called from
 * GuiScreen#drawBackground + GuiScreen#mouseClicked, so it shows up on every
 * vanilla menu screen (options, server list, etc), not just the main menu.
 */
public class EuphoriaBackground {

    private static final Color DOT_COLOR  = new Color(150, 150, 150);
    private static final Color LINE_COLOR = new Color(189, 164, 189);
    private static final Color BG         = new Color(18, 20, 20);

    private static final int PARTICLE_COUNT = 90;
    private static final int SNOW_COUNT     = 150;

    private static final float MAX_DISTANCE = 70f, MOUSE_RADIUS = 90f;

    private final List<WireframeParticle> wireframe = new ArrayList<>();
    private final List<SnowParticle>      snow      = new ArrayList<>();

    private final MenuButton toggleButton;

    private int lastWidth;
    private int lastHeight;

    private ScaledResolution sr;

    public EuphoriaBackground() {

        toggleButton = new MenuButton("Background", () -> Euphoria.INSTANCE.getClientSettings().cycleBackgroundMode());

        sr = new ScaledResolution(Minecraft.getMinecraft());

        for (int i = 0; i < PARTICLE_COUNT; i++) wireframe.add(new WireframeParticle(sr));
        for (int i = 0; i < SNOW_COUNT;     i++) snow.add(new SnowParticle(sr));
    }

    private void resizeIfNeeded(ScaledResolution sr) {
        int w = sr.getScaledWidth();
        int h = sr.getScaledHeight();
        if (w == lastWidth && h == lastHeight) return;
        lastWidth  = w;
        lastHeight = h;
        for (WireframeParticle p : wireframe) p.reset(sr);
        for (SnowParticle      s : snow)      s.reset(sr, false);
    }

    /** Full render at full opacity — convenience overload used by all existing callers. */
    public void render(Minecraft mc, int mouseX, int mouseY, boolean opaque) {
        render(mc, mouseX, mouseY, opaque, 1.0f);
    }

    /**
     * Full background draw with an explicit opacity (0.0 – 1.0) applied to every
     * colour in the scene: flat fill, wireframe lines, dots, and snow particles.
     */
    public void render(Minecraft mc, int mouseX, int mouseY, boolean opaque, float opacity) {
        opacity = Math.max(0f, Math.min(1f, opacity));

        sr = new ScaledResolution(mc);
        resizeIfNeeded(sr);

        int bgAlpha = (int) ((opaque ? 200 : 255) * opacity);
        Gui.drawRect(0, 0, sr.getScaledWidth(), sr.getScaledHeight(),
                new Color(18, 20, 20, bgAlpha).getRGB());

        if (Euphoria.INSTANCE.getClientSettings().getBackgroundMode() == ClientSettings.BackgroundMode.SNOW) {
            drawSnow(sr, mouseX, mouseY, opacity);
        } else {
            drawWireframe(sr, mouseX, mouseY, opacity);
        }

        if (mc.currentScreen instanceof GuiOptions || mc.currentScreen instanceof GuiIngameMenu) {
            renderToggleButton(sr, mouseX, mouseY);
        }
    }

    private void renderToggleButton(ScaledResolution sr, int mouseX, int mouseY) {
        var font = FontUtils.getScaledFont("sf", 18, (float) sr.getScaleFactor() / 2);
        if (font == null) return;

        float textWidth  = font.getStringWidth(toggleButton.label);
        float textHeight = font.getStringHeight(toggleButton.label);

        float margin = 10f;
        float textX  = sr.getScaledWidth()  - textWidth  - margin - 8f;
        float textY  = sr.getScaledHeight() - textHeight - margin - 5f;

        toggleButton.layout(textX, textY, textWidth, textHeight);
        toggleButton.updateHover(mouseX, mouseY);
        toggleButton.renderBox();

        font.drawString(toggleButton.label, textX, textY, toggleButton.getTextColor());
    }

    /**
     * Called from GuiScreen#mouseClicked. Returns true if the toggle button
     * consumed the click, so the caller knows to stop processing it further.
     */
    public boolean mouseClicked(float mouseX, float mouseY) {
        if (toggleButton != null && toggleButton.isHovered(mouseX, mouseY)) {
            toggleButton.mouseClicked();
            return true;
        }
        return false;
    }

    private void drawWireframe(ScaledResolution sr, float mouseX, float mouseY, float opacity) {
        float delta = RenderUtils.delta;
        for (WireframeParticle p : wireframe) p.update(sr, delta);

        int size = wireframe.size();
        for (int i = 0; i < size; i++) {
            WireframeParticle p = wireframe.get(i);

            for (int j = i + 1; j < size; j++) {
                WireframeParticle p2 = wireframe.get(j);

                float dx   = p.x - p2.x;
                float dy   = p.y - p2.y;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);

                if (dist < MAX_DISTANCE) {
                    float alpha = (1f - dist / MAX_DISTANCE) * 0.5f * opacity;
                    ShaderRenderer.drawLine(p.x, p.y, p2.x, p2.y, 0.01f,
                            new Color(LINE_COLOR.getRed(), LINE_COLOR.getGreen(), LINE_COLOR.getBlue(),
                                    (int) (alpha * 255)));
                }
            }

            float mdx   = p.x - mouseX;
            float mdy   = p.y - mouseY;
            float mdist = (float) Math.sqrt(mdx * mdx + mdy * mdy);

            if (mdist < MOUSE_RADIUS) {
                float alpha = (1f - mdist / MOUSE_RADIUS) * 0.8f * opacity;
                ShaderRenderer.drawLine(p.x, p.y, mouseX, mouseY, 0.01f,
                        new Color(LINE_COLOR.getRed(), LINE_COLOR.getGreen(), LINE_COLOR.getBlue(),
                                (int) (alpha * 255)));
            }
        }

        int dotAlpha = (int) (255 * opacity);
        for (WireframeParticle p : wireframe) {
            ShaderRenderer.drawCircle(p.x, p.y, p.size,
                    new Color(DOT_COLOR.getRed(), DOT_COLOR.getGreen(), DOT_COLOR.getBlue(), dotAlpha));
        }
    }

    private void drawSnow(ScaledResolution sr, float mouseX, float mouseY, float opacity) {
        float delta    = Math.max(1, RenderUtils.delta);
        int snowAlpha  = (int) (255 * opacity);
        for (SnowParticle p : snow) {
            p.update(sr, mouseX, mouseY, delta);
            ShaderRenderer.drawCircle(p.x, p.y, p.size,
                    new Color(189, 163, 189, snowAlpha));
        }
    }
}
