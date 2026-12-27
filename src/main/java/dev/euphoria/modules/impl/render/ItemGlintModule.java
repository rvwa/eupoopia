package dev.euphoria.modules.impl.render;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.render.GlintEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.misc.tuples.Pair;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.src.Config;
import net.optifine.CustomItems;
import net.optifine.shaders.Shaders;
import net.optifine.shaders.ShadersRender;

import java.awt.*;

public final class ItemGlintModule extends Module {

    private final Property<Boolean> glintWeapons = new Property<>("Glint Weapons", true);
    private final ModeProperty<ColorMode> colorMode = new ModeProperty<>("Mode", ColorMode.DEFAULT);
    private final NumberProperty speed = new NumberProperty("Speed", 1.0, 0.1, 10.0, 0.1);
    private final NumberProperty minHue = new NumberProperty("Min Hue", 0, 0, 360, 1);
    private final NumberProperty maxHue = new NumberProperty("Max Hue", 360, 0, 360, 1);
    private final NumberProperty layers = new NumberProperty("Layers", 4, 1, 8, 1);

    public enum ColorMode {
        DEFAULT("Default"),
        THEME("Theme")

        ;

        public final String name;

        ColorMode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix(colorMode.getValue().toString());
    }

    @EventHook
    public void onGlintItems(GlintEvent event) {
        final ItemStack itemStack = event.getItemStack();
        final Item item = itemStack.getItem();

        if (glintWeapons.getValue()
                && (item instanceof ItemSword || item instanceof ItemAxe)) {
            event.setEnchanted(true);
        }

        event.setCancelled(true);

        if (event.isEnchanted() && event.isRender()) {
            renderEffect(event.getModel());
        }
    }

    public void renderEffect(final IBakedModel model) {
        if (!Config.isCustomItems() || CustomItems.isUseGlint()) {
            if (!Config.isShaders() || !Shaders.isShadowPass) {

                GlStateManager.depthMask(false);
                GlStateManager.depthFunc(514);
                GlStateManager.disableLighting();
                GlStateManager.blendFunc(768, 1);

                mc.getRenderItem().textureManager.bindTexture(RenderItem.RES_ITEM_GLINT);

                if (Config.isShaders() && !mc.getRenderItem().renderItemGui) {
                    ShadersRender.renderEnchantedGlintBegin();
                }

                GlStateManager.matrixMode(5890);
                GlStateManager.pushMatrix();

                GlStateManager.scale(8.0F, 8.0F, 8.0F);

                float offset = (float) (Minecraft.getSystemTime() % 3000L) / 3000.0F / 8.0F;

                GlStateManager.translate(offset, 0.0F, 0.0F);

                for (int layer = 1;
                     layer <= layers.getValue().intValue();
                     layer++) {

                    Color color;

                    switch (colorMode.getValue()) {
                        case THEME:
                            Pair<Color, Color> colors = ColorManager.getColors();

                            float progress = (layer - 1) / (layers.getValue().floatValue() - 1.0F);

                            progress = Math.max(0.0F, Math.min(1.0F, progress));

                            color = RenderUtils.interpolateColorC(
                                    colors.getFirst(),
                                    colors.getSecond(),
                                    progress
                            );
                            break;

                        case DEFAULT:
                        default:
                            float hueRange = Math.abs(maxHue.getValue().floatValue() - minHue.getValue().floatValue());
                            float hue = (minHue.getValue().floatValue() + hueRange * (layer / layers.getValue().floatValue())) / 360.0F;
                            hue += (Minecraft.getSystemTime() * speed.getValue().floatValue() / 10000.0F);

                            hue %= 1.0F;

                            color = new Color(Color.HSBtoRGB(hue, 1.0F, 1.0F));
                            break;
                    }

                    GlStateManager.rotate(-50.0F, 0.0F, 0.0F, 1.0F);
                    mc.getRenderItem().renderModel(model, color.getRGB());
                }

                GlStateManager.popMatrix();
                GlStateManager.matrixMode(5888);
                GlStateManager.blendFunc(770, 771);
                GlStateManager.enableLighting();
                GlStateManager.depthFunc(515);
                GlStateManager.depthMask(true);

                mc.getRenderItem().textureManager.bindTexture(TextureMap.locationBlocksTexture);

                if (Config.isShaders() && !mc.getRenderItem().renderItemGui) {
                    ShadersRender.renderEnchantedGlintEnd();
                }
            }
        }
    }

    public ItemGlintModule() {
        super("Item Glint", "Change the color of items with a glint effect", ModuleCategory.RENDER);
    }
}