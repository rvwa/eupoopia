package dev.euphoria.api.gui.loading;

import dev.euphoria.Euphoria;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;

import java.awt.Color;

public class EuphoriaLoadingScreen {

    public static void drawSplashScreen() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null) return;
        // zero clue what this stuff means but it makes it work ;-;
        ScaledResolution sr = new ScaledResolution(mc);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0D, sr.getScaledWidth(), sr.getScaledHeight(), 0.0D, 1000.0D, 3000.0D);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        GlStateManager.translate(0.0F, 0.0F, -2000.0F);
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);

        // Loading Screen Variables
        int startX = sr.getScaledWidth() / 2;
        int startY = sr.getScaledHeight() / 2;
        int loadingHeight = sr.getScaledHeight() / 30;
        int loadingWidth = sr.getScaledWidth() / 2;
        int activeLoadingWidth = (int) ((float) loadingWidth * ((float) Minecraft.loadingProgress / 100.0F));
        int logoSize = 64;
        int margin = (int) ((float) loadingWidth * 0.01F);

        // Loading Screen Rendering

        int mouseX = Mouse.getX() * sr.getScaledWidth() / mc.displayWidth;
        int mouseY = sr.getScaledHeight() - Mouse.getY() * sr.getScaledHeight() / mc.displayHeight - 1;

        Euphoria.INSTANCE.getEuphoriaBackground().render(mc, mouseX, mouseY, false);

        RenderUtils.drawBorderedRect((float) (startX - (loadingWidth / 2) - margin), (float) (startY - margin), (float) (loadingWidth + (margin * 2)), (float) (loadingHeight + margin * 2), 1, new Color(68, 68, 68, Minecraft.loadingAlpha).getRGB(), 1, false, false, false, false);
        RenderUtils.drawBorderedRect((float) (startX - (loadingWidth / 2)), (float) startY, (float) activeLoadingWidth, (float) loadingHeight, 1, new Color(189, 164, 189, Minecraft.loadingAlpha).getRGB(), 1, false, false, false, false);
        RenderUtils.drawImage(new ResourceLocation("euphoria/gui/logo.png"), startX - (logoSize / 2), startY - 90 + (26 * ((float) Minecraft.loadingAlpha / 255)), logoSize, logoSize);

        GlStateManager.disableBlend();
        mc.updateDisplay();
    }
}