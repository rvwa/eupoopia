package dev.euphoria.modules.impl.render.targetinfo.impl;

import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.modules.impl.render.TargetInfoModule;
import dev.euphoria.modules.impl.render.targetinfo.TargetInfoMode;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.Locale;

public final class EuphoriaMode extends TargetInfoMode {

    private final TargetInfoModule parentModule;

    public EuphoriaMode(TargetInfoModule parentModule) {
        super("Euphoria");
        this.parentModule = parentModule;
    }

    @Override
    public int getMinWidth() { return 135; }

    @Override
    public int getHudHeight() { return 15; }

    @Override
    public int getLabelHeight() { return 12; }

    @Override
    public void draw(EntityLivingBase targetEntity, TargetInfoModule.TargetState state,
                     double x, double y, long now, float delta) {

        float actualHealth = targetEntity.isEntityAlive() ? targetEntity.getHealth() : 0f;
        float maxHealth = targetEntity.getMaxHealth();

        if (state.displayHealth < 0f) {
            state.displayHealth = actualHealth;
            state.lastActualHealth = actualHealth;
        }

        if (actualHealth < state.lastActualHealth - 0.01f) {
            state.hurtAnimStart = now;
            parentModule.spawnHealthParticles(state.lastActualHealth - actualHealth, (float) x + 38, (float) y + 32, 75, 6);
            state.lastActualHealth = actualHealth;
        } else if (actualHealth > state.lastActualHealth + 0.01f) {
            state.lastActualHealth = actualHealth;
        }

        state.displayHealth += (actualHealth - state.displayHealth) * Math.min(1f, delta * 10f);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);

        float currentAlpha = state.alpha;

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        int bgBodyAlpha = (int) (120 * currentAlpha);
        int textAlpha = (int) (255 * currentAlpha);
        int healthAlpha = (int) (160 * currentAlpha);

        Gui.drawRect(0, getLabelHeight(), getMinWidth(), getLabelHeight() + 31, new Color(0, 0, 0, bgBodyAlpha).getRGB());

        long elapsed = now - state.hurtAnimStart;
        float hurtProgress = elapsed >= 400 ? 1f : Math.max(0f, elapsed / 400f);
        float pushAmount = hurtProgress < 1f ? (float) Math.sin(hurtProgress * Math.PI) * 0.18f : 0f;
        float tintAmount = hurtProgress < 1f ? (1f - hurtProgress) * 0.7f : 0f;

        if (targetEntity instanceof AbstractClientPlayer) {
            parentModule.renderPlayerSkin((AbstractClientPlayer) targetEntity, 2, getLabelHeight() + 2, 27, 1f - pushAmount, tintAmount, currentAlpha);
        } else {
            parentModule.renderEntityFace(targetEntity, 18, getLabelHeight() + 29, 14, 1.0f - pushAmount, tintAmount, currentAlpha);
        }

        FontUtils.getFont("sf", 18).drawString(targetEntity.getName(), 32, getLabelHeight() + 2, new Color(255, 255, 255, textAlpha).getRGB());

        float healthDiff = targetEntity.getHealth() - mc.thePlayer.getHealth();
        String plusOrMinus = healthDiff > 0 ? "-" : "+";
        String healthText = String.format(Locale.US, plusOrMinus + "%.1f", actualHealth - mc.thePlayer.getHealth());
        int parsedTextColor = ((healthAlpha & 0xFF) << 24) | 0x00FFFFFF;

        FontUtils.getFont("sf", 14).drawString(healthText, 132 - FontUtils.getFont("sf", 14).getStringWidth(healthText), 27, parsedTextColor);

        parentModule.renderTargetEquipment(targetEntity, 32, getLabelHeight() + 10, currentAlpha);

        float healthPercentage = Math.max(0f, Math.min(1f, state.displayHealth / maxHealth));

        Gui.drawRect(32, 35, 132, 41, new Color(0, 0, 0, (int) (180 * currentAlpha)).getRGB());

        int healthWidth = (int) (101 * healthPercentage);
        RenderUtils.drawGradientRect(32, 35, 32 + healthWidth, 41, true, ColorManager.getColors().getFirst().getRGB(), ColorManager.getColors().getSecond().getRGB());

        int barFlashAlpha = (int) (tintAmount * 90 * currentAlpha);
        if (barFlashAlpha > 0) {
            Gui.drawRect(32, 35, 32 + healthWidth, 41, new Color(255, 60, 60, barFlashAlpha).getRGB());
        }

        GlStateManager.resetColor();
        parentModule.renderParticles(x, y, currentAlpha);
        GlStateManager.popMatrix();
    }
}