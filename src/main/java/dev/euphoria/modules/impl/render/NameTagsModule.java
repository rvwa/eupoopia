package dev.euphoria.modules.impl.render;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.render.Render2DEvent;
import dev.euphoria.api.events.impl.render.Render3DEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.misc.IMinecraft;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

import java.awt.Color;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static net.minecraft.util.EnumChatFormatting.GRAY;

public class NameTagsModule extends Module implements IMinecraft {

    public NameTagsModule() {
        super("Name Tags", "Renders custom name tags above players", ModuleCategory.RENDER);
    }

    public enum FontStyle {
        CLIENT("Client"),
        VANILLA("Vanilla");

        public final String label;

        FontStyle(String label) {
            this.label = label;
        }

        public String toString() {
            return label;
        }
    }

    public enum HealthDisplay {
        BAR("Bar"),
        VALUE("Value");

        public final String label;

        HealthDisplay(String label) {
            this.label = label;
        }

        public String toString() {
            return label;
        }
    }

    public static final ModeProperty<FontStyle> font = new ModeProperty<>("Font", FontStyle.CLIENT);
    public static final NumberProperty renderDistance = new NumberProperty("Render Distance", 192, 4, 256, 1);
    public static final Property<Boolean> showDistance = new Property<>("Distance", true);
    public static final Property<Boolean> showHealth = new Property<>("Health", false);
    public static final ModeProperty<HealthDisplay> healthDisplay = new ModeProperty<>("Health Type", HealthDisplay.BAR, showHealth::getValue);
    public static final Property<Boolean> showArmor = new Property<>("Armor", false);
    public static final Property<Boolean> background = new Property<>("Background", true);
    public static final NumberProperty backgroundAlpha = new NumberProperty("Background Alpha", 100, 0, 255, 1, background::getValue);
    public static final Property<Boolean> line = new Property<>("Line", true, background::getValue);
    public static final Property<Boolean> renderSelf = new Property<>("Render Self", false);

    private final List<TrackedPlayer> trackedPlayers = new CopyOnWriteArrayList<>();

    @Override
    public void onDisable() {
        trackedPlayers.clear();
    }

    private TrackedPlayer find(EntityPlayer entity) {
        for (TrackedPlayer tracked : trackedPlayers) {
            if (tracked.entity == entity) {
                return tracked;
            }
        }
        return null;
    }

    @EventHook
    public void onRender3D(Render3DEvent event) {
        for (Object obj : mc.theWorld.loadedEntityList) {
            if (!(obj instanceof EntityPlayer)) {
                continue;
            }

            EntityPlayer entity = (EntityPlayer) obj;

            if (entity.isInvisible() || !entity.isEntityAlive()) {
                continue;
            }

            if (entity == mc.thePlayer && mc.gameSettings.thirdPersonView != 0 && (!renderSelf.getValue() || mc.gameSettings.thirdPersonView == 0)) {
                continue;
            }

            if (mc.thePlayer.getDistanceToEntity(entity) > renderDistance.getValue()) {
                continue;
            }

            TrackedPlayer tracked = find(entity);
            if (tracked == null) {
                tracked = new TrackedPlayer(entity);
                trackedPlayers.add(tracked);
            }
            tracked.updatePosition(mc.timer.renderPartialTicks);
        }

        trackedPlayers.removeIf(tracked -> !tracked.entity.isEntityAlive()
                || !mc.theWorld.loadedEntityList.contains(tracked.entity)
                || mc.thePlayer.getDistanceToEntity(tracked.entity) > renderDistance.getValue());
    }

    @EventHook
    public void onRender2D(Render2DEvent event) {
        for (TrackedPlayer tracked : trackedPlayers) {
            tracked.render();
        }
    }

    private class TrackedPlayer {

        private final EntityPlayer entity;
        private double[] screenPosition = {0.0, 0.0, -1.0};

        private TrackedPlayer(EntityPlayer entity) {
            this.entity = entity;
        }

        private void updatePosition(float partialTicks) {
            RenderManager renderManager = mc.getRenderManager();
            double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks - renderManager.renderPosX;
            double y = entity.lastTickPosY + 2.3 + (entity.posY - entity.lastTickPosY) * partialTicks - renderManager.renderPosY;
            double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks - renderManager.renderPosZ;
            double[] projected = project(x, y, z);
            if (projected != null) {
                screenPosition = projected;
            }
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

        private void render() {
            if (screenPosition[2] < 0.0 || screenPosition[2] >= 1.0) {
                return;
            }

            ScaledResolution scaledResolution = new ScaledResolution(mc);
            float x = (float) (screenPosition[0] / scaledResolution.getScaleFactor());
            float y = (float) (screenPosition[1] / scaledResolution.getScaleFactor());

            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, 0.0F);
            GlStateManager.disableDepth();

            String distanceSuffix = showDistance.getValue()
                    ? GRAY + " " + (int) mc.thePlayer.getDistanceToEntity(entity) + "m"
                    : "";
            String name = entity.getDisplayName().getFormattedText() + distanceSuffix;
            String healthSuffix = showHealth.getValue() && healthDisplay.getValue() == HealthDisplay.VALUE
                    ? " " + (int) (entity.getHealth() + entity.getAbsorptionAmount())
                    : "";

            float nameWidth = stringWidth(name);
            float healthWidth = stringWidth(healthSuffix);
            float halfName = nameWidth / 2.0F;

            if (background.getValue()) {
                float left = -halfName - 3.0F;
                float right = halfName + healthWidth + 3.0F;
                int color = new Color(0, 0, 0, backgroundAlpha.getValue().intValue()).getRGB();
                RenderUtils.drawBorderedRect(left, -11.0F, right - left, 13.0F, 2, color, ColorManager.getColor().getRGB(), line.getValue(), false, false, false);
            }

            drawString(name, -halfName, -9.0F, 0xFFFFFFFF);

            if (showHealth.getValue()) {
                if (healthDisplay.getValue() == HealthDisplay.VALUE) {
                    drawString(healthSuffix, halfName, -9.0F, healthColor());
                } else {
                    int barLeft = (int) -halfName;
                    int barRight = (int) halfName;
                    float maxHealth = entity.getMaxHealth() + entity.getAbsorptionAmount();
                    float percent = maxHealth <= 0.0F ? 0.0F : (entity.getHealth() + entity.getAbsorptionAmount()) / maxHealth;
                    Gui.drawRect(barLeft, -2, barLeft + (int) ((barRight - barLeft) * percent), -1, healthColor());
                }
            }

            if (showArmor.getValue()) {
                renderArmor(-halfName);
            }

            GlStateManager.enableDepth();
            GlStateManager.popMatrix();
        }

        private void drawString(String text, float x, float y, int color) {
            if (font.getValue() == FontStyle.VANILLA) {
                mc.fontRendererObj.drawStringWithShadow(text, x, y, color);
            } else {
                FontUtils.getFont("sf", 18).drawStringWithShadow(text, x, y, color);
            }
        }

        private float stringWidth(String text) {
            return font.getValue() == FontStyle.VANILLA
                    ? mc.fontRendererObj.getStringWidth(text)
                    : FontUtils.getFont("sf", 18).getStringWidth(text);
        }

        private int healthColor() {
            float health = entity.getHealth();
            float maxHealth = entity.getMaxHealth();
            float percent = maxHealth <= 0.0F ? 0.0F : Math.max(0.0F, Math.min(health, maxHealth) / maxHealth);
            return Color.HSBtoRGB(percent / 3.0F, 1.0F, 1.0F);
        }

        private void renderArmor(float centerX) {
            ItemStack[] stacks = new ItemStack[5];
            int count = 0;
            for (int slot = 0; slot <= 4; slot++) {
                ItemStack stack = entity.getEquipmentInSlot(slot);
                if (stack != null) {
                    stacks[count++] = stack;
                }
            }

            if (count == 0) {
                return;
            }

            RenderHelper.enableStandardItemLighting();
            GlStateManager.disableLighting();

            float totalWidth = count * 16.0F;
            float startX = centerX - totalWidth / 2.0F;

            for (int i = 0; i < count; i++) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(startX + i * 16.0F, 4.0F, 0.0F);
                GlStateManager.scale(0.6F, 0.6F, 0.6F);
                mc.getRenderItem().renderItemAndEffectIntoGUI(stacks[i], 0, 0);
                GlStateManager.popMatrix();
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableLighting();
            RenderHelper.disableStandardItemLighting();
        }
    }
}