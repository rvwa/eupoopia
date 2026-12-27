package dev.euphoria.modules.impl.ghost;


import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.render.Render3DEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.BlinkManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.client.TimerUtils;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.util.AxisAlignedBB;

public class BlinkModule extends Module {

    public BlinkModule() {
        super("Blink", "Chokes your packets until disabled", ModuleCategory.GHOST);
    }

    public ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.CONSTANT);
    public NumberProperty delay = new NumberProperty("Delay", 20, 0, 100, 1, () -> mode.getValue() == Mode.PULSE);
    public static final Property<Boolean> renderBlinkPos = new Property<>("Render Blink Pos", true);

    public enum Mode {
        CONSTANT("Constant"),
        PULSE("Pulse");

        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    private double blinkedX, blinkedY, blinkedZ;
    private boolean hasStoredPosition = false;
    private final TimerUtils timer = new TimerUtils();

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix(mode.getValue().toString());

        if (mode.getValue() == Mode.CONSTANT) {
            BlinkManager.enable();
        } else {
            if (timer.hasTimeElapsed(delay.getValue().longValue() * 10)) {
                BlinkManager.disable();
                timer.reset();
            } else {
                BlinkManager.enable();
            }
        }
    }

    @EventHook
    public void onMotion(MotionEvent event) {
        if (event.isPre() && !hasStoredPosition) {
            blinkedX = mc.thePlayer.posX;
            blinkedY = mc.thePlayer.posY;
            blinkedZ = mc.thePlayer.posZ;
            hasStoredPosition = true;
        }
    }

    @EventHook
    public void onRender3D(Render3DEvent event) {
        if (!hasStoredPosition || !renderBlinkPos.getValue() || mc.gameSettings.thirdPersonView == 0) return;

        double x = blinkedX - mc.getRenderManager().viewerPosX;
        double y = blinkedY - mc.getRenderManager().viewerPosY;
        double z = blinkedZ - mc.getRenderManager().viewerPosZ;
        AxisAlignedBB bb = new AxisAlignedBB(
                x - 0.3, y, z - 0.3,
                x + 0.3, y + 1.8, z + 0.3
        );

       RenderUtils.renderPlayerPosition(x, y, z);
    }

    @Override
    public void onDisable() {
        BlinkManager.disable();

        hasStoredPosition = false;
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        hasStoredPosition = false;
    }
}
