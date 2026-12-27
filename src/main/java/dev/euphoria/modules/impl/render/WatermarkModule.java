package dev.euphoria.modules.impl.render;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.render.Render2DEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.client.ClientInfoUtils;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class WatermarkModule extends Module {

    public WatermarkModule() {
        super("Watermark", "Renders the client watermark on your screen", ModuleCategory.RENDER);
    }

    public static final ModeProperty<Type> type = new ModeProperty<>("Type", Type.EUPHORISENSE);
    public static final Property<String> name = new Property<>("Client Name", "Euphoria");
    public static final Property<Boolean> customFont = new Property<>("Custom Font", true);
    public static final Property<Boolean> onlyLogo = new Property<>("Only Logo", false, () -> type.getValue() == Type.EUPHORISENSE);
    public static final Property<Boolean> protocol = new Property<>("Protocol", true, () -> type.getValue() == Type.CLASSIC);
    public static final Property<Boolean> time = new Property<>("Time", true, () -> type.getValue() == Type.CLASSIC);
    public static final Property<Boolean> fps = new Property<>("FPS", true, () -> type.getValue() == Type.CLASSIC);
    public static final Property<Boolean> ping = new Property<>("Ping", true, () -> type.getValue() == Type.CLASSIC);
    public static final Property<Boolean> tps = new Property<>("TPS", true, () -> type.getValue() == Type.CLASSIC);

    public enum Type {
        EUPHORISENSE("Euphorisense"),
        SIMPLE("Simple"),
        CLASSIC("Classic");

        public final String name;

        Type(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    @EventHook
    public void onRender2D(Render2DEvent event) {
        ScaledResolution sr = new ScaledResolution(mc);
        int main = ColorManager.getColor().getRGB();
        int white = 0xFFFFFFFF;
        switch (type.getValue()) {
            case CLASSIC:
                StringBuilder infoBuilder = new StringBuilder();

                if (protocol.getValue()) {
                    infoBuilder.append(" \u00a77[\u00a7r").append(ClientInfoUtils.getServerProtocol()).append("\u00a77]\u00a7f");
                }
                if (time.getValue()) {
                    infoBuilder.append(" \u00a77[\u00a7r").append(getTime()).append("\u00a77]\u00a7f");
                }
                if (fps.getValue()) {
                    infoBuilder.append(" \u00a77[\u00a7r").append(Minecraft.getDebugFPS()).append(" FPS\u00a77]\u00a7f");
                }
                if (ping.getValue()) {
                    infoBuilder.append(" \u00a77[\u00a7r").append(ClientInfoUtils.getPing()).append("ms\u00a77]\u00a7f");
                }
                if (tps.getValue()) {
                    infoBuilder.append(" \u00a77[\u00a7r").append("20").append("\u00a77]\u00a7f");
                }

                String prefix = "\u00a7l" + name.getValue().charAt(0);
                String rest = new ChatComponentText(name.getValue().substring(1) + infoBuilder.toString()
                ).getFormattedText();

                if (!customFont.getValue()) {
                    mc.fontRendererObj.drawStringWithShadow(prefix, 2, 2, main);
                    float prefixWidth = mc.fontRendererObj.getStringWidth(prefix + "\u00a7r" + name.getValue().charAt(1))
                            - mc.fontRendererObj.getStringWidth(prefix)
                            - mc.fontRendererObj.getStringWidth(name.getValue().substring(1, 2));
                    mc.fontRendererObj.drawStringWithShadow(
                            rest,
                            2 + mc.fontRendererObj.getStringWidth(prefix) + prefixWidth,
                            2,
                            white
                    );
                } else {
                    FontUtils.getFont("sf", 18).drawStringWithShadow(prefix, 2, 2, main);
                    float prefixWidth = FontUtils.getFont("sf", 18).getStringWidth(prefix + "\u00a7r" + name.getValue().charAt(1))
                            - FontUtils.getFont("sf", 18).getStringWidth(prefix)
                            - FontUtils.getFont("sf", 18).getStringWidth(name.getValue().substring(1, 2));
                    FontUtils.getFont("sf", 18).drawStringWithShadow(
                            rest,
                            2 + FontUtils.getFont("sf", 18).getStringWidth(prefix) + prefixWidth,
                            2,
                            white
                    );
                }
                break;
            case SIMPLE:
                String a = "\u00a7l" + name.getValue().charAt(0);
                String b = new ChatComponentText(name.getValue().substring(1)).getFormattedText();
                FontUtils.getFont("sf", 18).drawStringWithShadow(a, 2, 2, main);
                float prefixWidth = FontUtils.getFont("sf", 18).getStringWidth(a + "\u00a7r" + name.getValue().charAt(1))
                        - FontUtils.getFont("sf", 18).getStringWidth(a)
                        - FontUtils.getFont("sf", 18).getStringWidth(name.getValue().substring(1, 2));
                FontUtils.getFont("sf", 18).drawStringWithShadow(
                        b,
                        2 + FontUtils.getFont("sf", 18).getStringWidth(a) + prefixWidth,
                        2,
                        white);
                FontUtils.getFont("sf", 14).drawStringWithShadow("Dev", FontUtils.getFont("sf", 14).getStringWidth("Dev") + FontUtils.getFont("sf", 18).getStringWidth(a) + prefixWidth + 22, 1, white);
                break;
            case EUPHORISENSE:
                ServerData serverData = mc.getCurrentServerData();
                String serverInfo = (serverData != null) ? serverData.serverIP : "Singleplayer";
                String displayNameInfo = String.format("%s \u00a77%s\u00a7r \u00a77(%s)\u00a7r %s",
                        name.getValue(), Euphoria.VERSION, Euphoria.BUILD, serverInfo);

                if (onlyLogo.getValue()) {
                    displayNameInfo = String.format("\u00a77%s\u00a7r \u00a77(%s)\u00a7r %s",
                            Euphoria.VERSION, Euphoria.BUILD, serverInfo);
                }

                int logoWidth = 16;
                int logoHeight = 14;
                int logoPadding = 2;
                int textOffset = 2;

                int infoStringWidth;
                int textX;
                int logoX = logoPadding;
                int logoY = 2;
                int bgHeight = 14;
                int bgY = logoPadding;

                if (customFont.getValue()) {
                    infoStringWidth = FontUtils.getFont("sf", 18).getStringWidth(displayNameInfo) + logoWidth + logoPadding + textOffset + 2;
                    textX = logoX + logoWidth + logoPadding;
                } else {
                    infoStringWidth = mc.fontRendererObj.getStringWidth(displayNameInfo) + logoWidth + logoPadding + textOffset + 2;
                    textX = logoX + logoWidth + logoPadding;
                }

                RenderUtils.drawBorderedRect(
                        logoPadding,
                        bgY,
                        infoStringWidth,
                        bgHeight,
                        2,
                        new Color(0, 0, 0, 100).getRGB(),
                        main,
                        true,
                        false,
                        false,
                        false
                );

                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                RenderUtils.drawImage(
                        new ResourceLocation("euphoria/gui/logo.png"),
                        logoX,
                        logoY,
                        logoWidth,
                        logoHeight
                );
                GlStateManager.disableBlend();

                int textY = (bgHeight + 2 - (customFont.getValue() ? FontUtils.getFont("sf", 18).getHeight() : mc.fontRendererObj.FONT_HEIGHT)) / 2 + bgY;

                if (customFont.getValue()) {
                    FontUtils.getFont("sf", 18).drawStringWithShadow(displayNameInfo, textX, textY - 1, white);
                } else {
                    mc.fontRendererObj.drawStringWithShadow(displayNameInfo, textX, textY, white);
                }
                break;
        }
    }

    private String getTime() {
        return new SimpleDateFormat("h:mm a").format(new Date());
    }
}
