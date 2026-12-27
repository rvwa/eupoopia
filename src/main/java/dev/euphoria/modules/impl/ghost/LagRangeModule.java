package dev.euphoria.modules.impl.ghost;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.render.Render3DEvent;
import dev.euphoria.api.events.impl.world.WorldJoinEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.BlinkManager;
import dev.euphoria.managers.impl.LagManager;
import dev.euphoria.managers.impl.TargetManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.combat.KillAuraModule;
import dev.euphoria.utils.client.MathUtils;
import dev.euphoria.utils.player.MoveUtils;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.entity.Entity;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class LagRangeModule extends Module {

    public LagRangeModule() {
        super("Lag Range", "Causes you to lag when attacking entities when inside of a certain range", ModuleCategory.GHOST);
    }

    public static ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.LAG);
    public static NumberProperty minRange = new NumberProperty("Min Range", 3.5, 1.0, 6, 0.1);
    public static NumberProperty maxRange = new NumberProperty("Max Range", 4.2, 1.0, 6, 0.1);
    public static NumberProperty minDelay = new NumberProperty("Min Delay", 50.0, 0.0, 5000.0, 10.0, () -> mode.getValue() == Mode.LAG);
    public static NumberProperty maxDelay = new NumberProperty("Max Delay", 200.0, 0.0, 5000.0, 10.0, () -> mode.getValue() == Mode.LAG);
    private final Property<Boolean> teleports = new Property<>("Delay Teleports", true, () -> mode.getValue() == Mode.LAG);
    private final Property<Boolean> velocity = new Property<>("Delay Velocity", true, () -> mode.getValue() == Mode.LAG);
    private final Property<Boolean> entities = new Property<>("Delay Entity Movements", true, () -> mode.getValue() == Mode.LAG);
    public static final Property<Boolean> onlyWithKillAura = new Property<>("Only With Kill Aura", true);
    public static final Property<Boolean> renderLagPos = new Property<>("Render Lag Pos", true);

    public enum Mode {
        LAG("Lag"),
        BLINK("Blink");

        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    private boolean lagging = false;
    private double blinkedX, blinkedY, blinkedZ;
    private long lagStartTime = 0;
    private int currentLagDuration = 0;
    public static List<Entity> targetList = new CopyOnWriteArrayList<>();

    @EventHook
    public void onWorldLoad(WorldJoinEvent event) {
        if (lagging) {
            disableLag();
        }
    }

    @EventHook
    public void onMotion(MotionEvent event) {
        if (!event.isPre()) return;

        if (!MoveUtils.isMoving()) {
            if (lagging) disableLag();
            return;
        }

        Entity target = null;

        if (onlyWithKillAura.getValue()) {
            if (Euphoria.INSTANCE.getModuleManager().getModule(KillAuraModule.class).isEnabled()) {
                target = KillAuraModule.target;
            }
        } else {
            if (!TargetManager.isSearching()) {
                TargetManager.setSearching(true);
            }
            targetList = TargetManager.getTargetList();
            if (targetList != null && !targetList.isEmpty()) {
                targetList.sort(Comparator.comparingDouble(e -> mc.thePlayer.getDistanceToEntity(e)));
                target = targetList.get(0);
            }
        }

        if (target == null) {
            if (lagging) disableLag();
            return;
        }

        double distance = mc.thePlayer.getDistanceToEntity(target);

        if (lagging) {
            if (mode.getValue() == Mode.LAG) {
                if (System.currentTimeMillis() - lagStartTime >= currentLagDuration) {
                    disableLag();
                }
            } else {
                if (distance > maxRange.getValue() || distance <= minRange.getValue()) {
                    disableLag();
                }
            }
            return;
        }

        if (distance <= maxRange.getValue() && distance > minRange.getValue()) {
            lagging = true;
            lagStartTime = System.currentTimeMillis();
            currentLagDuration = (int) MathUtils.getRandom(minDelay.getValue().intValue(), maxDelay.getValue().intValue());

            if (mode.getValue() == Mode.LAG) {
                LagManager.spoof(currentLagDuration, true, velocity.getValue(),
                        teleports.getValue(), entities.getValue());
                setSuffix(currentLagDuration + "ms");
            } else {
                blinkedX = mc.thePlayer.posX;
                blinkedY = mc.thePlayer.posY;
                blinkedZ = mc.thePlayer.posZ;
                BlinkManager.enable();
                setSuffix(maxRange.getValue().toString());
            }
        }
    }

    @EventHook
    public void onRender3D(Render3DEvent event) {
        if (!renderLagPos.getValue() || !lagging) return;
        if (mc.gameSettings.thirdPersonView == 0) return;

        if (mode.getValue() == Mode.LAG) {
            if (!LagManager.hasServerPosition) return;
            double x = LagManager.serverX - mc.getRenderManager().viewerPosX;
            double y = LagManager.serverY - mc.getRenderManager().viewerPosY;
            double z = LagManager.serverZ - mc.getRenderManager().viewerPosZ;
            RenderUtils.renderPlayerPosition(x, y, z);
        } else {
            double x = blinkedX - mc.getRenderManager().viewerPosX;
            double y = blinkedY - mc.getRenderManager().viewerPosY;
            double z = blinkedZ - mc.getRenderManager().viewerPosZ;
            RenderUtils.renderPlayerPosition(x, y, z);
        }
    }

    private void disableLag() {
        if (mode.getValue() == Mode.LAG) {
            LagManager.dispatch();
            LagManager.disable();
        } else {
            BlinkManager.disable();
        }
        lagging = false;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (lagging) {
            disableLag();
        }
        if (!onlyWithKillAura.getValue() && TargetManager.isSearching()) {
            TargetManager.setSearching(false);
        }
    }
}