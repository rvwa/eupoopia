package dev.euphoria.modules.impl.render;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.render.Render2DEvent;
import dev.euphoria.api.events.impl.world.WorldJoinEvent;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.Property;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.combat.KillAuraModule;
import dev.euphoria.modules.impl.render.targetinfo.TargetInfoMode;
import dev.euphoria.modules.impl.render.targetinfo.impl.EuphoriaMode;
import dev.euphoria.modules.impl.render.targetinfo.impl.AstolfoMode;
import dev.euphoria.modules.impl.render.targetinfo.impl.NovolineMode;
import dev.euphoria.utils.render.DragUtils;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class TargetInfoModule extends Module {

    public enum Mode {
        EUPHORIA("Euphoria"),
        ASTOLFO("Astolfo"),
        NOVOLINE("Novoline");

        public final String name;

        Mode(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.EUPHORIA);
    private final Property<Boolean> grid = new Property<>("Grid", true);
    private final Map<Mode, TargetInfoMode> modeMap = new HashMap<>();

    private static boolean positionInitialized = false;

    private static final int MAX_COLS = 3;
    private static final int MAX_ROWS = 4;
    private static final int INFO_SPACING_X = 145;
    private static final int INFO_SPACING_Y = 53;

    private long lastRenderTime = 0;
    private final Map<UUID, TargetState> targetStates = new LinkedHashMap<>();
    private final List<HealthParticle> particles = new ArrayList<>();

    public TargetInfoModule() {
        super("Target Info", "Renders a HUD to show your target's status", ModuleCategory.RENDER);
        modeMap.put(Mode.EUPHORIA, new EuphoriaMode(this));
        modeMap.put(Mode.ASTOLFO, new AstolfoMode(this));
        modeMap.put(Mode.NOVOLINE, new NovolineMode(this));
    }

    private TargetInfoMode getCurrentModeInstance() {
        return modeMap.get(mode.getValue());
    }

    @EventHook
    public void onWorldJoin(WorldJoinEvent event) {
        targetStates.clear();
        particles.clear();
    }

    @EventHook
    public void onRender2D(Render2DEvent event) {
        long now = System.currentTimeMillis();
        float delta = lastRenderTime == 0 ? 0f : (now - lastRenderTime) / 1000f;
        lastRenderTime = now;

        updateParticles(delta);

        Set<UUID> activeTargetsThisFrame = new HashSet<>();
        List<EntityLivingBase> listToRender = new ArrayList<>();

        EntityLivingBase mainTarget = KillAuraModule.target;

        if (mc.currentScreen instanceof GuiChat) {
            mainTarget = mc.thePlayer;
        }

        if (mainTarget != null) {
            listToRender.add(mainTarget);
            activeTargetsThisFrame.add(mainTarget.getUniqueID());
        }

        if (grid.getValue()) {
            addAdditionalTargets(listToRender, activeTargetsThisFrame, mainTarget);
        }

        updateTargetStates(listToRender, activeTargetsThisFrame, delta);

        List<TargetState> allRenderStates = new ArrayList<>(targetStates.values());
        if (allRenderStates.isEmpty()) return;

        TargetInfoMode modeInstance = getCurrentModeInstance();
        if (modeInstance == null) return;

        ScaledResolution sr = new ScaledResolution(mc);
        initializePosition(sr, modeInstance.getMinWidth());

        DragUtils.DraggableComponent draggable = DragUtils.components.get("TargetInfo");
        renderGrid(allRenderStates, draggable, modeInstance, now, delta);
    }

    private void addAdditionalTargets(List<EntityLivingBase> list, Set<UUID> active, EntityLivingBase mainTarget) {
        if (mc.currentScreen instanceof GuiChat) return;

        try {
            KillAuraModule killAura = Euphoria.INSTANCE.getModuleManager().getModule(KillAuraModule.class);
            if (killAura.isEnabled() && !KillAuraModule.targetList.isEmpty()) {
                for (Entity target : KillAuraModule.targetList) {
                    if (target instanceof EntityLivingBase) {
                        EntityLivingBase entity = (EntityLivingBase) target;
                        if (mainTarget == null || !entity.getUniqueID().equals(mainTarget.getUniqueID())) {
                            if (list.size() < MAX_COLS * MAX_ROWS) {
                                list.add(entity);
                                active.add(entity.getUniqueID());
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            if (mainTarget == null && mc.thePlayer != null && mc.theWorld != null) {
                for (Entity entity : mc.theWorld.loadedEntityList) {
                    if (entity instanceof EntityLivingBase && entity != mc.thePlayer) {
                        EntityLivingBase living = (EntityLivingBase) entity;
                        if (mc.thePlayer.getDistanceToEntity(entity) <= 6.0) {
                            if (list.size() < MAX_COLS * MAX_ROWS) {
                                list.add(living);
                                active.add(entity.getUniqueID());
                            }
                        }
                    }
                }
            }
        }
    }

    private void updateTargetStates(List<EntityLivingBase> listToRender, Set<UUID> active, float delta) {
        for (EntityLivingBase entity : listToRender) {
            UUID id = entity.getUniqueID();
            targetStates.putIfAbsent(id, new TargetState(entity));
            TargetState state = targetStates.get(id);
            state.active = true;
            state.alpha = Math.min(1f, state.alpha + delta * 4f);
        }

        Iterator<Map.Entry<UUID, TargetState>> it = targetStates.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, TargetState> entry = it.next();
            if (!active.contains(entry.getKey())) {
                TargetState state = entry.getValue();
                state.active = false;
                state.alpha -= delta * 4f;
                if (state.alpha <= 0f) {
                    it.remove();
                }
            }
        }
    }

    private void renderGrid(List<TargetState> states, DragUtils.DraggableComponent draggable, TargetInfoMode modeInstance, long now, float delta) {
        boolean useGrid = grid.getValue();
        int totalColumns = useGrid ? Math.min(states.size(), MAX_COLS) : 1;
        int totalRows = useGrid ? (int) Math.ceil((double) states.size() / MAX_COLS) : 1;

        if (totalColumns == 0) totalColumns = 1;
        if (totalRows == 0) totalRows = 1;

        int totalWidth = modeInstance.getMinWidth() + (totalColumns - 1) * INFO_SPACING_X;
        int totalHeight = (modeInstance.getHudHeight() + modeInstance.getLabelHeight()) + (totalRows - 1) * INFO_SPACING_Y;

        draggable.setWidth(totalWidth);
        draggable.setHeight(totalHeight);

        for (int i = 0; i < states.size(); i++) {
            if (!useGrid && i > 0) break;

            TargetState state = states.get(i);
            EntityLivingBase entity = state.entity;
            if (entity == null) continue;

            int col = i % MAX_COLS;
            int row = i / MAX_COLS;

            int baseX = col * INFO_SPACING_X;
            int baseY = row * INFO_SPACING_Y;

            modeInstance.draw(entity, state, draggable.getX() + baseX, draggable.getY() + baseY, now, delta);
        }
    }

    private void initializePosition(ScaledResolution sr, int width) {
        if (!positionInitialized && !DragUtils.components.containsKey("TargetInfo")) {
            DragUtils.components.put("TargetInfo", new DragUtils.DraggableComponent(
                    (sr.getScaledWidth() - width) / 2.0,
                    (double) sr.getScaledHeight() / 10));
            positionInitialized = true;
        }
    }

    public void renderTargetEquipment(EntityLivingBase targetEntity, int xOffset, int yOffset, float alpha) {
        GlStateManager.pushMatrix();
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().zLevel = 0.0F;

        List<ItemStack> itemsToRender = new ArrayList<>();
        if (targetEntity.getHeldItem() != null) {
            itemsToRender.add(targetEntity.getHeldItem());
        }

        for (int i = 3; i >= 0; i--) {
            ItemStack armor = targetEntity.getCurrentArmor(i);
            if (armor != null) {
                itemsToRender.add(armor);
            }
        }

        int itemX = xOffset;
        for (ItemStack item : itemsToRender) {
            if (item != null) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(itemX, yOffset, 0);
                GlStateManager.scale(0.75f, 0.75f, 0.75f);

                GlStateManager.enableRescaleNormal();
                GlStateManager.enableAlpha();
                GlStateManager.alphaFunc(516, 0.1F);
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);

                mc.getRenderItem().renderItemAndEffectIntoGUI(item, 0, 0);
                mc.getRenderItem().renderItemOverlayIntoGUI(mc.fontRendererObj, item, 0, 0, null);

                GlStateManager.disableAlpha();
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();

                itemX += 15;
            }
        }

        RenderHelper.disableStandardItemLighting();
        GlStateManager.popMatrix();
        GlStateManager.enableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
    }

    public void spawnHealthParticles(float damage, float barX, float barY, float barWidth, float barHeight) {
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

    public void renderParticles(double currentInfoX, double currentInfoY, float InfoAlpha) {
        TargetInfoMode modeInstance = getCurrentModeInstance();
        int maxAllowedHeight = modeInstance != null ? (modeInstance.getHudHeight() + modeInstance.getLabelHeight()) : 27;

        for (HealthParticle particle : particles) {
            float alpha = Math.max(0f, particle.life / particle.maxLife) * InfoAlpha;
            int rgba = (particle.color & 0x00FFFFFF) | ((int) (alpha * 255) << 24);

            double relativeX = particle.x - currentInfoX;
            double relativeY = particle.y - currentInfoY;

            if (relativeX >= 0 && relativeX <= (modeInstance != null ? modeInstance.getMinWidth() : 135) &&
                    relativeY >= 0 && relativeY <= maxAllowedHeight) {
                Gui.drawRect((int) relativeX, (int) relativeY, (int) relativeX + 2, (int) relativeY + 2, rgba);
            }
        }
    }

    public void renderPlayerSkin(AbstractClientPlayer player, float x, float y, float size, float scale, float tintAmount, float alpha) {
        GlStateManager.pushMatrix();
        float centerX = x + size / 2f;
        float centerY = y + size / 2f;
        GlStateManager.translate(centerX, centerY, 0);
        GlStateManager.scale(scale, scale, 1f);
        GlStateManager.translate(-centerX, -centerY, 0);

        GlStateManager.color(1f, 1f - tintAmount, 1f - tintAmount, alpha);

        mc.getTextureManager().bindTexture(player.getLocationSkin());
        Gui.drawScaledCustomSizeModalRect((int) x, (int) y, 8, 8, 8, 8, (int) size, (int) size, 64, 64);

        GlStateManager.resetColor();
        GlStateManager.popMatrix();
    }

    public void renderEntityFace(EntityLivingBase entity, int x, int y, int scale, float sizeScale, float tintAmount, float alpha) {
        GlStateManager.enableColorMaterial();
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, 50.0F);
        GlStateManager.scale((float) (-scale) * sizeScale, (float) scale * sizeScale, (float) scale);
        GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(135.0F, 0.0F, 1.0F, 0.0F);
        RenderHelper.enableStandardItemLighting();
        GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(0.0F, 1.0F, 0.0F, 0.0F);

        entity.renderYawOffset = 0.0F;
        entity.rotationYaw = 0.0F;
        entity.rotationPitch = 0.0F;
        entity.rotationYawHead = entity.rotationYaw;
        entity.prevRotationYawHead = entity.rotationYaw;

        RenderManager rendermanager = mc.getRenderManager();
        rendermanager.setPlayerViewY(180.0F);
        rendermanager.setRenderShadow(false);

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(1f, 1f - tintAmount, 1f - tintAmount, alpha);

        rendermanager.renderEntityWithPosYaw(entity, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F);
        rendermanager.setRenderShadow(true);
        GlStateManager.popMatrix();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.disableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

    public static final class TargetState {
        public EntityLivingBase entity;
        public float displayHealth = -1f;
        public float lastActualHealth = -1f;
        public long hurtAnimStart = 0;
        public float alpha = 0f;
        public boolean active = true;

        TargetState(EntityLivingBase entity) {
            this.entity = entity;
            this.displayHealth = entity.getHealth();
            this.lastActualHealth = entity.getHealth();
        }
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