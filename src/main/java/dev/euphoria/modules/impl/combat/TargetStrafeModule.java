package dev.euphoria.modules.impl.combat;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.JumpEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.player.StrafeEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.TargetManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.movement.FlightModule;
import dev.euphoria.modules.impl.movement.SpeedModule;
import dev.euphoria.modules.impl.player.ScaffoldModule;
import dev.euphoria.utils.player.BlockUtils;
import dev.euphoria.utils.player.MoveUtils;
import dev.euphoria.utils.player.RotationUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vector3d;

import java.util.List;

public final class TargetStrafeModule extends Module {

    public TargetStrafeModule() {
        super("Target Strafe", "Strafes around your current target", ModuleCategory.COMBAT);
    }

    private final NumberProperty range = new NumberProperty("Range", 1, 0.2, 6, 0.1);
    public final Property<Boolean> holdJump = new Property<>("Hold Jump", false);

    private float yaw;
    private Entity target;
    private boolean left, colliding;
    private boolean active;

    @EventHook
    public void onJump(JumpEvent event) {
        if (target != null && active) {
            event.setYaw(yaw);
        }
    }

    @EventHook
    public void onStrafe(StrafeEvent event) {
        if (target != null && active) {
            event.setYaw(yaw);
        }
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        ScaffoldModule scaffold = Euphoria.INSTANCE.getModuleManager().getModule(ScaffoldModule.class);
        KillAuraModule killaura = Euphoria.INSTANCE.getModuleManager().getModule(KillAuraModule.class);

        if (scaffold == null || scaffold.isEnabled() || killaura == null || !killaura.isEnabled()) {
            active = false;
            return;
        }

        active = true;

        /*
         * Getting targets and selecting the nearest one
         */
        Module speed = Euphoria.INSTANCE.getModuleManager().getModule(SpeedModule.class);
        Module test = null;
        Module flight = Euphoria.INSTANCE.getModuleManager().getModule(FlightModule.class);

        if (holdJump.getValue() && !mc.gameSettings.keyBindJump.isKeyDown() || !(mc.gameSettings.keyBindForward.isKeyDown() &&
                ((flight != null && flight.isEnabled()) || ((speed != null && speed.isEnabled()) || (test != null && test.isEnabled()))))) {
            target = null;
            return;
        }

        final List<Entity> targets = KillAuraModule.targetList;

        if (targets.isEmpty()) {
            target = null;
            return;
        }

        if (mc.thePlayer.isCollidedHorizontally || !BlockUtils.isBlockUnder(5, false)) {
            if (!colliding) {
                MoveUtils.strafe();
                left = !left;
            }
            colliding = true;
        } else {
            colliding = false;
        }

        target = targets.get(0);

        if (target == null) {
            return;
        }

        float yaw = RotationUtils.calculate(target).getX() + (90 + 45) * (left ? -1 : 1);

        final double range = this.range.getValue() + Math.random() / 100f;
        final double posX = -MathHelper.sin((float) Math.toRadians(yaw)) * range + target.posX;
        final double posZ = MathHelper.cos((float) Math.toRadians(yaw)) * range + target.posZ;

        yaw = RotationUtils.calculate(new Vector3d(posX, target.posY, posZ)).getX();

        this.yaw = yaw;
        mc.thePlayer.movementYaw = this.yaw;
    };
}
