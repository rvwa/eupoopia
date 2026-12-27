package dev.euphoria.modules.impl.render;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.render.Render2DEvent;
import dev.euphoria.api.events.impl.world.WorldJoinEvent;
import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.render.DragUtils;
import dev.euphoria.utils.render.FontUtils;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class PlayerInfoModule extends Module {

    public PlayerInfoModule() {
        super("Player Info", "Renders a HUD to show your current play stats", ModuleCategory.RENDER);
    }

    private static boolean positionInitialized = false;

    private static final int LABEL_HEIGHT = 10;
    private static final int HUD_HEIGHT = 15;
    private static final int MIN_WIDTH = 135;
    private static final long HURT_ANIM_DURATION = 400;

    private long sessionStartTime = 0;

    private long lastRenderTime = 0;
    private float displayHealth = -1f;
    private float lastActualHealth = -1f;
    private long hurtAnimStart = 0;
    private final List<HealthParticle> particles = new ArrayList<>();

    @EventHook
    public void onWorldJoin(WorldJoinEvent event) {
        if (sessionStartTime == 0) {
            sessionStartTime = System.currentTimeMillis();
        }
        displayHealth = -1f;
    }

    @EventHook
    public void onRender2D(Render2DEvent event) {
        drawPlayerInfo();
    }

    private void initializePosition(ScaledResolution sr, int width) {
        if (!positionInitialized && !DragUtils.components.containsKey("PlayerInfo")) {
            DragUtils.components.put("PlayerInfo", new DragUtils.DraggableComponent((sr.getScaledWidth() - width) / 2.0,
                    (double) sr.getScaledHeight() / 10));
            positionInitialized = true;
        }
    }

    private void drawPlayerInfo() {
        ScaledResolution sr = new ScaledResolution(mc);

        long now = System.currentTimeMillis();
        float delta = lastRenderTime == 0 ? 0f : (now - lastRenderTime) / 1000f;
        lastRenderTime = now;

        float actualHealth = mc.thePlayer.getHealth();
        float maxHealth = mc.thePlayer.getMaxHealth();

        if (displayHealth < 0f) {
            displayHealth = actualHealth;
            lastActualHealth = actualHealth;
        }

        if (actualHealth < lastActualHealth - 0.01f) {
            hurtAnimStart = now;
            spawnHealthParticles(lastActualHealth - actualHealth, 38, 32, 75, 6);
            lastActualHealth = actualHealth;
        } else if (actualHealth > lastActualHealth + 0.01f) {
            lastActualHealth = actualHealth;
        }

        displayHealth += (actualHealth - displayHealth) * Math.min(1f, delta * 10f);
        updateParticles(delta);

        String playTimeText = getFormattedPlayTime();

        int playTimeWidth = FontUtils.getFont("sf", 18).getStringWidth(playTimeText);
        int hudWidth = Math.max(MIN_WIDTH, 38 + playTimeWidth + 5);

        initializePosition(sr, hudWidth);

        DragUtils.DraggableComponent draggableComponent = DragUtils.components.get("PlayerInfo");
        draggableComponent.setHeight(HUD_HEIGHT + LABEL_HEIGHT);
        draggableComponent.setWidth(hudWidth);

        GlStateManager.pushMatrix();
        GlStateManager.translate(draggableComponent.getX(), draggableComponent.getY(), 0);

        Color color = Color.WHITE;

        Gui.drawRect(0, 0, hudWidth, LABEL_HEIGHT, new Color(0, 0, 0, 150).getRGB());

        String labelText = "Player Info";
        int labelTextWidth = FontUtils.getFont("sf", 18).getStringWidth(labelText);
        FontUtils.getFont("sf", 18).drawString(labelText, (hudWidth - labelTextWidth) / 2, 1, color.getRGB());

        Gui.drawRect(0, LABEL_HEIGHT, hudWidth, LABEL_HEIGHT + 31, new Color(0, 0, 0, 120).getRGB());

        GlStateManager.resetColor();

        float hurtProgress = getHurtProgress(now);
        float pushAmount = hurtProgress < 1f ? (float) Math.sin(hurtProgress * Math.PI) * 0.18f : 0f;
        float tintAmount = hurtProgress < 1f ? (1f - hurtProgress) * 0.7f : 0f;

        renderPlayerSkin(mc.thePlayer, 2, LABEL_HEIGHT + 2, 27, 1f - pushAmount, tintAmount);

        FontUtils.getFont("sf", 18).drawString(mc.thePlayer.getName(), 32, LABEL_HEIGHT + 2, color.getRGB());

        FontUtils.getFont("sf", 16).drawString(playTimeText, 32, LABEL_HEIGHT + 13.5f, color.getRGB());

        float healthPercentage = Math.max(0f, Math.min(1f, displayHealth / maxHealth));

        Gui.drawRect(32, 33, 132, 39, new Color(0, 0, 0, 180).getRGB());

        int healthWidth = (int) (101 * healthPercentage);
        Gui.drawRect(32, 33, 32 + healthWidth, 39, ColorManager.getColor().getRGB());

        int barFlashAlpha = (int) (tintAmount * 90);
        if (barFlashAlpha > 0) {
            Gui.drawRect(32, 33, 32 + healthWidth, 39, new Color(255, 60, 60, barFlashAlpha).getRGB());
        }

        GlStateManager.resetColor();

        renderParticles();

        GlStateManager.popMatrix();
    }

    private float getHurtProgress(long now) {
        long elapsed = now - hurtAnimStart;
        if (elapsed >= HURT_ANIM_DURATION) {
            return 1f;
        }
        return Math.max(0f, elapsed / (float) HURT_ANIM_DURATION);
    }

    private void spawnHealthParticles(float damage, float barX, float barY, float barWidth, float barHeight) {
        int count = (int) Math.max(2, Math.min(14, damage * 2.5f));
        for (int i = 0; i < count; i++) {
            float px = barX + ThreadLocalRandom.current().nextFloat() * barWidth;
            float py = barY + ThreadLocalRandom.current().nextFloat() * barHeight;
            float vx = (ThreadLocalRandom.current().nextFloat() - 0.5f) * 40f;
            float vy = -20f - ThreadLocalRandom.current().nextFloat() * 30f;
            float life = 0.35f + ThreadLocalRandom.current().nextFloat() * 0.3f;
            particles.add(new HealthParticle(px, py, vx, vy, life, new Color(255, 60, 60).getRGB()));
        }
    }

    private void updateParticles(float delta) {
        Iterator<HealthParticle> iterator = particles.iterator();
        while (iterator.hasNext()) {
            HealthParticle particle = iterator.next();
            particle.x += particle.vx * delta;
            particle.y += particle.vy * delta;
            particle.vy += 120f * delta;
            particle.life -= delta;
            if (particle.life <= 0f) {
                iterator.remove();
            }
        }
    }

    private void renderParticles() {
        for (HealthParticle particle : particles) {
            float alpha = Math.max(0f, particle.life / particle.maxLife);
            int rgba = (particle.color & 0x00FFFFFF) | ((int) (alpha * 255) << 24);
            Gui.drawRect((int) particle.x, (int) particle.y, (int) particle.x + 2, (int) particle.y + 2, rgba);
        }
    }

    private String getFormattedPlayTime() {
        if (sessionStartTime == 0) {
            return "0hr 0m 0s";
        }

        long playTimeMillis = System.currentTimeMillis() - sessionStartTime;
        long seconds = playTimeMillis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;

        seconds %= 60;
        minutes %= 60;

        if (hours > 0) {
            return String.format("%dhr %dm %ds", hours, minutes, seconds);
        }
        return String.format("%dm %ds", minutes, seconds);
    }

    private void renderPlayerSkin(AbstractClientPlayer player, float x, float y, float size, float scale, float tintAmount) {
        GlStateManager.pushMatrix();

        float centerX = x + size / 2f;
        float centerY = y + size / 2f;
        GlStateManager.translate(centerX, centerY, 0);
        GlStateManager.scale(scale, scale, 1f);
        GlStateManager.translate(-centerX, -centerY, 0);

        GlStateManager.color(1f, 1f - tintAmount, 1f - tintAmount, 1f);

        mc.getTextureManager().bindTexture(player.getLocationSkin());
        Gui.drawScaledCustomSizeModalRect(
                (int) x, (int) y,
                8, 8,
                8, 8,
                (int) size, (int) size,
                64, 64
        );

        GlStateManager.resetColor();
        GlStateManager.popMatrix();
    }

    private static final class HealthParticle {
        float x, y, vx, vy, life, maxLife;
        int color;

        HealthParticle(float x, float y, float vx, float vy, float life, int color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.life = life;
            this.maxLife = life;
            this.color = color;
        }
    }
}