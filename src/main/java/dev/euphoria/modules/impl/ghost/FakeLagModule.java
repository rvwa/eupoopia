package dev.euphoria.modules.impl.ghost;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.render.Render3DEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.LagManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.render.RenderUtils;

public class FakeLagModule extends Module {

    public FakeLagModule() {
        super("Fake Lag", "Causes you to lag by delaying packets sent to the server", ModuleCategory.GHOST);
    }

    private final NumberProperty delay = new NumberProperty("Delay", 200, 50, 2000, 5);
    private final Property<Boolean> teleports = new Property<>("Delay Teleports", true);
    private final Property<Boolean> velocity = new Property<>("Delay Velocity", true);
    private final Property<Boolean> entities = new Property<>("Delay Entity Movements", true);
    private final Property<Boolean> renderLagPos = new Property<>("Render Lag Pos", true);

    @EventHook
    public void onMotion(MotionEvent event) {
        if (event.isPre()) return;
        LagManager.spoof(delay.getValue().intValue(), true, velocity.getValue(),
                teleports.getValue(), entities.getValue());
    }

    @EventHook
    public void onRender3D(Render3DEvent event) {
        if (!renderLagPos.getValue()) return;
        if (!LagManager.hasServerPosition) return;
        if (mc.gameSettings.thirdPersonView == 0) return;

        double x = LagManager.serverX - mc.getRenderManager().viewerPosX;
        double y = LagManager.serverY - mc.getRenderManager().viewerPosY;
        double z = LagManager.serverZ - mc.getRenderManager().viewerPosZ;

       RenderUtils.renderPlayerPosition(x, y, z);
    }
}
