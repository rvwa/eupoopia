package dev.euphoria.modules.impl.render;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.render.Render2DEvent;
import dev.euphoria.api.events.impl.render.Render3DEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.misc.IMinecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

import java.awt.Color;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;

public class EspModule extends Module implements IMinecraft {

    public EspModule() {
        super("ESP", "Renders players through walls and other visual indicators", ModuleCategory.RENDER);
    }

    public static final Property<Boolean> box2d = new Property<>("2D Box", false);
    public static final Property<Boolean> box3d = new Property<>("Box", false);
    public static final Property<Boolean> outline = new Property<>("Outline", false);
    public static final Property<Boolean> shaded = new Property<>("Shaded", false);
    public static final Property<Boolean> ring = new Property<>("Ring", false);
    public static final Property<Boolean> healthBar = new Property<>("Health Bar", true);
    public static final Property<Boolean> rainbow = new Property<>("Rainbow", false);
    public static final Property<Boolean> redOnDamage = new Property<>("Red On Damage", true);
    public static final Property<Boolean> renderSelf = new Property<>("Render Self", false);
    public static final Property<Boolean> showInvisible = new Property<>("Show Invisible", true);

    private final List<Tracked> tracked = new ArrayList<>();

    @Override
    public void onDisable() {
        tracked.clear();
    }

    @EventHook
    public void onRender3D(Render3DEvent event) {
        tracked.clear();

        for (EntityPlayer player : mc.theWorld.playerEntities) {
            boolean isSelf = player == mc.thePlayer;
            if (isSelf && !(renderSelf.getValue() && mc.gameSettings.thirdPersonView > 0)) {
                continue;
            }
            if (player.deathTime != 0) {
                continue;
            }
            if (!showInvisible.getValue() && player.isInvisible()) {
                continue;
            }

            int color = resolveColor(player);
            float partialTicks = mc.timer.renderPartialTicks;

            if (box3d.getValue()) {
                renderBox(player, partialTicks, color, true, false);
            }
            if (outline.getValue()) {
                renderBox(player, partialTicks, color, false, false);
            }
            if (shaded.getValue()) {
                renderBox(player, partialTicks, color, true, true);
            }
            if (ring.getValue()) {
                renderRing(player, partialTicks, color);
            }
            if (box2d.getValue() || healthBar.getValue()) {
                Tracked entry = computeScreenBounds(player, partialTicks, color);
                if (entry != null) {
                    tracked.add(entry);
                }
            }
        }
    }

    @EventHook
    public void onRender2D(Render2DEvent event) {
        for (Tracked entry : tracked) {
            if (box2d.getValue()) {
                drawBox2D(entry);
            }
            if (healthBar.getValue()) {
                drawHealthBar(entry.entity, entry.minX - 4.0, entry.minY, entry.maxY);
            }
        }
    }

    private int resolveColor(EntityPlayer player) {
        if (redOnDamage.getValue() && player.hurtTime > 0) {
            return 0xFFFF0000;
        }
        if (rainbow.getValue()) {
            return rainbowColor();
        }
        return ColorManager.getColor().getRGB();
    }

    private int rainbowColor() {
        float hue = (System.currentTimeMillis() % 3000L) / 3000.0F;
        return Color.HSBtoRGB(hue, 1.0F, 1.0F);
    }

    private double[] project(double x, double y, double z) {
        FloatBuffer screenCoords = BufferUtils.createFloatBuffer(3);
        IntBuffer viewport = BufferUtils.createIntBuffer(16);
        FloatBuffer modelView = BufferUtils.createFloatBuffer(16);
        FloatBuffer projection = BufferUtils.createFloatBuffer(16);

        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, modelView);
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projection);
        GL11.glGetInteger(GL11.GL_VIEWPORT, viewport);

        boolean result = GLU.gluProject((float) x, (float) y, (float) z, modelView, projection, viewport, screenCoords);
        if (!result) {
            return null;
        }

        return new double[]{
                screenCoords.get(0),
                Display.getHeight() - screenCoords.get(1),
                screenCoords.get(2)
        };
    }

    private void renderBox(EntityPlayer player, float partialTicks, int color, boolean depthTest, boolean filled) {
        RenderManager renderManager = mc.getRenderManager();
        double x = player.lastTickPosX + (player.posX - player.lastTickPosX) * partialTicks - renderManager.renderPosX;
        double y = player.lastTickPosY + (player.posY - player.lastTickPosY) * partialTicks - renderManager.renderPosY;
        double z = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * partialTicks - renderManager.renderPosZ;

        AxisAlignedBB box = player.getEntityBoundingBox();
        double halfWidth = (box.maxX - box.minX) / 2.0;
        double height = box.maxY - box.minY;

        double minX = x - halfWidth;
        double maxX = x + halfWidth;
        double minY = y;
        double maxY = y + height;
        double minZ = z - halfWidth;
        double maxZ = z + halfWidth;

        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        float a = filled ? 0.35F : 1.0F;

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(r, g, b, a);
        if (!depthTest) {
            GlStateManager.disableDepth();
        }
        GL11.glLineWidth(filled ? 1.0F : 2.0F);

        if (filled) {
            drawBoxFaces(minX, minY, minZ, maxX, maxY, maxZ);
        } else {
            drawBoxEdges(minX, minY, minZ, maxX, maxY, maxZ);
        }

        if (!depthTest) {
            GlStateManager.enableDepth();
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void drawBoxEdges(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex3d(minX, minY, minZ);
        GL11.glVertex3d(maxX, minY, minZ);
        GL11.glVertex3d(maxX, minY, minZ);
        GL11.glVertex3d(maxX, minY, maxZ);
        GL11.glVertex3d(maxX, minY, maxZ);
        GL11.glVertex3d(minX, minY, maxZ);
        GL11.glVertex3d(minX, minY, maxZ);
        GL11.glVertex3d(minX, minY, minZ);

        GL11.glVertex3d(minX, maxY, minZ);
        GL11.glVertex3d(maxX, maxY, minZ);
        GL11.glVertex3d(maxX, maxY, minZ);
        GL11.glVertex3d(maxX, maxY, maxZ);
        GL11.glVertex3d(maxX, maxY, maxZ);
        GL11.glVertex3d(minX, maxY, maxZ);
        GL11.glVertex3d(minX, maxY, maxZ);
        GL11.glVertex3d(minX, maxY, minZ);

        GL11.glVertex3d(minX, minY, minZ);
        GL11.glVertex3d(minX, maxY, minZ);
        GL11.glVertex3d(maxX, minY, minZ);
        GL11.glVertex3d(maxX, maxY, minZ);
        GL11.glVertex3d(maxX, minY, maxZ);
        GL11.glVertex3d(maxX, maxY, maxZ);
        GL11.glVertex3d(minX, minY, maxZ);
        GL11.glVertex3d(minX, maxY, maxZ);
        GL11.glEnd();
    }

    private void drawBoxFaces(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex3d(minX, minY, minZ);
        GL11.glVertex3d(maxX, minY, minZ);
        GL11.glVertex3d(maxX, maxY, minZ);
        GL11.glVertex3d(minX, maxY, minZ);

        GL11.glVertex3d(minX, minY, maxZ);
        GL11.glVertex3d(maxX, minY, maxZ);
        GL11.glVertex3d(maxX, maxY, maxZ);
        GL11.glVertex3d(minX, maxY, maxZ);

        GL11.glVertex3d(minX, minY, minZ);
        GL11.glVertex3d(minX, minY, maxZ);
        GL11.glVertex3d(minX, maxY, maxZ);
        GL11.glVertex3d(minX, maxY, minZ);

        GL11.glVertex3d(maxX, minY, minZ);
        GL11.glVertex3d(maxX, minY, maxZ);
        GL11.glVertex3d(maxX, maxY, maxZ);
        GL11.glVertex3d(maxX, maxY, minZ);

        GL11.glVertex3d(minX, minY, minZ);
        GL11.glVertex3d(maxX, minY, minZ);
        GL11.glVertex3d(maxX, minY, maxZ);
        GL11.glVertex3d(minX, minY, maxZ);

        GL11.glVertex3d(minX, maxY, minZ);
        GL11.glVertex3d(maxX, maxY, minZ);
        GL11.glVertex3d(maxX, maxY, maxZ);
        GL11.glVertex3d(minX, maxY, maxZ);
        GL11.glEnd();
    }

    private void renderRing(EntityPlayer player, float partialTicks, int color) {
        RenderManager renderManager = mc.getRenderManager();
        double x = player.lastTickPosX + (player.posX - player.lastTickPosX) * partialTicks - renderManager.renderPosX;
        double y = player.lastTickPosY + (player.posY - player.lastTickPosY) * partialTicks - renderManager.renderPosY;
        double z = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * partialTicks - renderManager.renderPosZ;

        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y + 0.05, z);
        GlStateManager.disableTexture2D();
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(r, g, b, 1.0F);
        GL11.glLineWidth(2.0F);

        double radius = 0.5;
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int i = 0; i < 32; i++) {
            double angle = i * (Math.PI * 2.0 / 32.0);
            GL11.glVertex3d(Math.cos(angle) * radius, 0.0, Math.sin(angle) * radius);
        }
        GL11.glEnd();

        GlStateManager.enableDepth();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private Tracked computeScreenBounds(EntityPlayer player, float partialTicks, int color) {
        RenderManager renderManager = mc.getRenderManager();
        double px = player.lastTickPosX + (player.posX - player.lastTickPosX) * partialTicks - renderManager.renderPosX;
        double py = player.lastTickPosY + (player.posY - player.lastTickPosY) * partialTicks - renderManager.renderPosY;
        double pz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * partialTicks - renderManager.renderPosZ;

        AxisAlignedBB box = player.getEntityBoundingBox();
        double halfWidth = (box.maxX - box.minX) / 2.0;
        double height = box.maxY - box.minY;

        double[][] corners = {
                {px - halfWidth, py, pz - halfWidth},
                {px - halfWidth, py, pz + halfWidth},
                {px + halfWidth, py, pz - halfWidth},
                {px + halfWidth, py, pz + halfWidth},
                {px - halfWidth, py + height, pz - halfWidth},
                {px - halfWidth, py + height, pz + halfWidth},
                {px + halfWidth, py + height, pz - halfWidth},
                {px + halfWidth, py + height, pz + halfWidth}
        };

        ScaledResolution scaledResolution = new ScaledResolution(mc);
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        boolean visible = false;

        for (double[] corner : corners) {
            double[] projected = project(corner[0], corner[1], corner[2]);
            if (projected == null || projected[2] < 0.0 || projected[2] >= 1.0) {
                continue;
            }
            visible = true;
            double sx = projected[0] / scaledResolution.getScaleFactor();
            double sy = projected[1] / scaledResolution.getScaleFactor();
            minX = Math.min(minX, sx);
            minY = Math.min(minY, sy);
            maxX = Math.max(maxX, sx);
            maxY = Math.max(maxY, sy);
        }

        if (!visible) {
            return null;
        }

        Tracked result = new Tracked();
        result.entity = player;
        result.minX = minX;
        result.minY = minY;
        result.maxX = maxX;
        result.maxY = maxY;
        result.color = color;
        return result;
    }

    private void drawBox2D(Tracked entry) {
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(((entry.color >> 16) & 0xFF) / 255.0F, ((entry.color >> 8) & 0xFF) / 255.0F, (entry.color & 0xFF) / 255.0F, 1.0F);
        GL11.glLineWidth(1.5F);

        GL11.glBegin(GL11.GL_LINE_LOOP);
        GL11.glVertex2d(entry.minX, entry.minY);
        GL11.glVertex2d(entry.maxX, entry.minY);
        GL11.glVertex2d(entry.maxX, entry.maxY);
        GL11.glVertex2d(entry.minX, entry.maxY);
        GL11.glEnd();

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void drawHealthBar(EntityPlayer player, double x, double top, double bottom) {
        float distance = mc.thePlayer.getDistanceToEntity(player);

        float scale = Math.max(0.5F, 1.0F - (distance * 0.05F));

        float maxHealth = player.getMaxHealth() + player.getAbsorptionAmount();
        float percent = maxHealth <= 0.0F ? 0.0F : Math.max(0.0F, Math.min(player.getHealth() + player.getAbsorptionAmount(), maxHealth) / maxHealth);
        int barColor = Color.HSBtoRGB(percent / 3.0F, 1.0F, 1.0F);

        double barWidth = 3.0 * scale;
        double height = bottom - top;

        Gui.drawRect((int) (x - barWidth), (int) top, (int) x, (int) bottom, 0x80000000);
        Gui.drawRect((int) (x - barWidth), (int) (bottom - height * percent), (int) x, (int) bottom, barColor);
    }

    private static class Tracked {
        private EntityPlayer entity;
        private double minX;
        private double minY;
        private double maxX;
        private double maxY;
        private int color;
    }
}