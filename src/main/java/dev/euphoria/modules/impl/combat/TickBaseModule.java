package dev.euphoria.modules.impl.combat;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.render.Render3DEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.TargetManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import lombok.RequiredArgsConstructor;
import net.minecraft.entity.Entity;
import net.minecraft.potion.Potion;

public final class TickBaseModule extends Module {

    private final NumberProperty rangeSetting = new NumberProperty("Range", 5, 1, 15, 0.1);
    private final Property<Boolean> swingCheck = new Property<>("Swing Check", true);

    private enum Mode {
        REDUCING("Reducing"),
        BASING("Basing"),
        NONE("None")
        ;

        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    private Mode MODE = Mode.NONE;
    private long time, balance;
    private double range, distance;

    private Entity target;

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix(MODE.toString());

        if(MODE.equals(Mode.REDUCING)) return;

        target = (Entity) TargetManager.getTargetList();
        if(target == null) return;

        if (swingCheck.getValue() && !mc.thePlayer.isSwingInProgress) {
            return;
        }

        distance = mc.thePlayer.getDistanceToEntity(target);
        double range = distance; // WTF

        if (range >= 1 && balance >= 50 && MODE.equals(Mode.BASING)) {
            balance -= 50;
            mc.timer.elapsedTicks += 1;
        } else {
            if (balance != 0) {
                Euphoria.sendChatMessage("Balance " + balance + " " + range);
            }
            balance = 0;
            MODE = Mode.NONE;
        }


        if ((range < rangeSetting.getValue() && this.range >=
                rangeSetting.getValue()) && MODE.equals(Mode.NONE)) {
            MODE = Mode.REDUCING;
            time = System.currentTimeMillis();
            balance = 0;
        }

        this.range = range;
    }

    @EventHook
    public void onRender3D(Render3DEvent event) {
        if (!MODE.equals(Mode.REDUCING) || target == null) return;

        if (distance <= 1 || System.currentTimeMillis()
                - time >= ((range / (mc.thePlayer.isPotionActive(Potion.moveSpeed)
                        ? 0.36 : 0.25)) * 25) + 25) {

            mc.timer.timerSpeed = 1;
            MODE = Mode.BASING;
            balance = System.currentTimeMillis() - time;
            return;
        }

        mc.timer.timerSpeed = 0;
    }

    public TickBaseModule() {
        super("Tick Base", "Shifts the ticks", ModuleCategory.COMBAT);
    }
}
