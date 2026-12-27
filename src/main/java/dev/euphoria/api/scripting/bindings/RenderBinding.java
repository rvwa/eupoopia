package dev.euphoria.api.scripting.bindings;

import dev.euphoria.api.font.CustomFontRenderer;
import dev.euphoria.api.scripting.objects.ScriptFramebuffer;
import dev.euphoria.utils.misc.IMinecraft;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import dev.euphoria.utils.render.animations.impl.ContinualAnimation;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.awt.*;

public class RenderBinding implements IMinecraft {
    public CustomFontRenderer getFont() {
        return FontUtils.getFont("sf", 18);
    }

    public void drawBoundingBox(EntityLivingBase entityLivingBase, Color color) {
        GlStateManager.pushMatrix();

        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableDepth();

        GL11.glLineWidth(2.0F);

        GlStateManager.color(
                color.getRed() / 255.0F,
                color.getGreen() / 255.0F,
                color.getBlue() / 255.0F,
                color.getAlpha() / 255.0F
        );

        RenderUtils.drawBoundingBox(entityLivingBase.getEntityBoundingBox());

        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();

        GlStateManager.popMatrix();
    }

    public void drawBoundingBoxOutline(EntityLivingBase entityLivingBase, Color color) {
        GlStateManager.pushMatrix();

        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableDepth();

        GL11.glLineWidth(2.0F);

        GlStateManager.color(
                color.getRed() / 255.0F,
                color.getGreen() / 255.0F,
                color.getBlue() / 255.0F,
                color.getAlpha() / 255.0F
        );

        RenderUtils.drawOutlinedBoundingBox(entityLivingBase.getEntityBoundingBox());

        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();

        GlStateManager.popMatrix();
    }

    public void drawRect(float x, float y, float width, float height, Color color) {
        Gui.drawRect2(x, y, width, height, color.getRGB());
    }


    /*
        public void drawGradientRect(float x, float y, float width, float height, float alpha, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight) {
        GradientUtil.drawGradient(x, y, width, height, alpha, bottomLeft, topLeft, bottomRight, topRight);
    }

    public void drawGradientRectHorizontal(float x, float y, float width, float height, float alpha, Color left, Color right) {
        GradientUtil.drawGradientLR(x, y, width, height, alpha, left, right);
    }

    public void drawGradientRectVertical(float x, float y, float width, float height, float alpha, Color top, Color bottom) {
        GradientUtil.drawGradientTB(x, y, width, height, alpha, top, bottom);
    }

    public void applyGradient(float x, float y, float width, float height, float alpha, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight, JSObject callback) {
        GradientUtil.applyGradient(x, y, width, height, alpha, bottomLeft, topLeft, bottomRight, topRight, () -> callback.call(null));
    }

    public void drawGradientRoundedRect(float x, float y, float width, float height, float radius, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight) {
        RoundedUtil.drawGradientRound(x, y, width, height, radius, bottomLeft, topLeft, bottomRight, topRight);
    }

    public void drawGradientRoundHorizontal(float x, float y, float width, float height, float radius, Color left, Color right) {
        RoundedUtil.drawGradientHorizontal(x, y, width, height, radius, left, right);
    }

    public void drawGradientRoundVertical(float x, float y, float width, float height, float radius, Color top, Color bottom) {
        RoundedUtil.drawGradientVertical(x, y, width, height, radius, top, bottom);
    }

    public void drawRoundedRect(float x, float y, float width, float height, float radius, Color color) {
        RoundedUtil.drawRound(x, y, width, height, radius, color);
    }


     */

    public ContinualAnimation newContinualAnimation() {
        return new ContinualAnimation();
    }

    public Color applyOpacity(Color color, float alpha) {
        return RenderUtils.applyOpacity(color, alpha);
    }

    public Color interpolateColors(Color color1, Color color2, float percent) {
        return RenderUtils.interpolateColorC(color1, color2, percent);
    }

    public float getPartialTicks() {
        return mc.timer.renderPartialTicks;
    }

    public void scissorStart(double x, double y, double width, double height) {
        RenderUtils.scissorStart(x, y, width, height);
    }

    public void scissorEnd() {
        RenderUtils.scissorEnd();
    }

    public void drawEntity2D(float x, float y, float width, float height, EntityLivingBase player) {
        if (player instanceof AbstractClientPlayer) {
            mc.getTextureManager().bindTexture(((AbstractClientPlayer) player).getLocationSkin());
            GL11.glEnable(GL11.GL_BLEND);
            RenderUtils.resetColor();
            Gui.drawScaledCustomSizeModalRect(x, y, (float) 8.0,
                    (float) 8.0, 8, 8, width, height, (float) 64.0, (float) 64.0);
            GL11.glDisable(GL11.GL_BLEND);
        }
    }

    public float getScaledWidth() {
        return new ScaledResolution(mc).getScaledWidth();
    }

    public float getScaledHeight() {
        return new ScaledResolution(mc).getScaledHeight();
    }

//    public ScriptShaderUtil createShaderUtil(String fragSource) {
//        return new ScriptShaderUtil(fragSource);
//    }

    public void bindMinecraftFramebuffer(){
        mc.getFramebuffer().bindFramebuffer(false);
    }

    public void drawEntity3D(int posX, int posY, int scale, float mouseX, float mouseY, EntityLivingBase ent) {
        GuiInventory.drawEntityOnScreen(posX, posY, scale, mouseX, mouseY, ent);
    }

    public void renderItem(int itemSlot, int x, int y) {
        ItemStack stack = mc.thePlayer.inventoryContainer.getSlot(itemSlot).getStack();
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);
        RenderHelper.disableStandardItemLighting();
    }

    public ScriptFramebuffer createFramebuffer() {
        return new ScriptFramebuffer();
    }

}
