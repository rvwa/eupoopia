package dev.euphoria.modules.impl.render;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.render.Render2DEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.render.FontUtils;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public final class ClientInfoModule extends Module {

    public ClientInfoModule() {
        super("Client Info", "Display client information on your HUD", ModuleCategory.RENDER);
    }

    private final Property<Boolean> fps = new Property<>("FPS", true);
    private final Property<Boolean> speed = new Property<>("Speed", true);
    private final Property<Boolean> coords = new Property<>("Coords", true);

    private ScaledResolution sr = new ScaledResolution(mc);

    private int x = 2;
    private double y = sr.getScaledHeight() - 2;

    private double bpsValue = 0.0;
    private int xCoord = 0;
    private int yCoord = 0;
    private int zCoord = 0;

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        if (mc.thePlayer != null) {
            double deltaX = mc.thePlayer.posX - mc.thePlayer.prevPosX;
            double deltaZ = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
            bpsValue = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ) * 20.0;
            xCoord = mc.thePlayer.getPosition().getX();
            yCoord = mc.thePlayer.getPosition().getY();
            zCoord = mc.thePlayer.getPosition().getZ();
        }
    }

    @EventHook
    public void onRender2D(Render2DEvent event) {
        sr = new ScaledResolution(mc);

        double targetY = (mc.currentScreen instanceof GuiChat) ? (sr.getScaledHeight() - 15) - (((GuiChat) mc.currentScreen).getSuggestionDropdownHeight()) : (sr.getScaledHeight() - 2);

        double speedFactor = 0.125;
        y = y + (targetY - y) * speedFactor;

        int lineHeight = FontUtils.getFont("sf", 18).getHeight() + 2;
        List<String> lines = new ArrayList<>();

        if (fps.getValue()) {
            lines.add("FPS: " + "\u00a7f" + mc.getDebugFPS());
        }

        if (speed.getValue()) {
            lines.add(String.format("Speed: \u00a7f %.2f b/s", bpsValue));
        }

        if (coords.getValue()) {
            lines.add("X: " + "\u00a7f" + xCoord + "\u00a7r" + " Y: " + "\u00a7f" + yCoord + "\u00a7r" + " Z: " + "\u00a7f" + zCoord);
        }

        for (int i = lines.size() - 1; i >= 0; i--) {
            FontUtils.getFont("sf", 18).drawStringWithShadow(
                    lines.get(i),
                    x,
                    (float) (y - (lines.size() - i) * lineHeight),
                    ColorManager.getColor().getRGB()
            );
        }
    }

    /**
     * How many of the three info toggles are currently active.
     */
    public int getEnabledInfoCount() {
        int count = 0;
        if (fps.getValue()) count++;
        if (speed.getValue()) count++;
        if (coords.getValue()) count++;
        return count;
    }

    /**
     * True only once this HUD is tall enough to actually reach up into chat's
     * space - i.e. the module is on AND at least half (2 of 3) of its toggles
     * are active. With 0-1 lines showing it never grows tall enough to matter.
     */
    public boolean needsChatRenderOffset() {
        return isEnabled() && getEnabledInfoCount() >= 2;
    }

    /**
     * Actual pixel height of the currently-rendered HUD block, based on
     * however many toggles are on right now.
     */
    public int getRenderedHeight() {
        int lineHeight = FontUtils.getFont("sf", 18).getHeight() + 2;
        return getEnabledInfoCount() * lineHeight;
    }
}