package dev.euphoria.modules.impl.player;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MoveEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.combat.KillAuraModule;
import dev.euphoria.utils.client.TimerUtils;
import dev.euphoria.utils.player.InventoryUtils;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public final class AutoArmorModule extends Module {

    public AutoArmorModule() {
        super("Auto Armor", "Automatically equips the best armor", ModuleCategory.PLAYER);
    }

    public TimerUtils startTimer = new TimerUtils();
    public TimerUtils timer = new TimerUtils();

    private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.OPEN);
    private final Property<Boolean> stop = new Property<>("Stop", true, () -> this.mode.getValue() == Mode.SPOOF);
    private final NumberProperty startDelay = new NumberProperty("Start Delay", 150.0, 0.0, 1000.0, 1.0);
    private final NumberProperty speed = new NumberProperty("Speed", 150.0, 0.0, 1000.0, 1.0);

    private enum Mode {
        OPEN("Open"),
        SPOOF("Spoof"),
        ;

        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    @EventHook
    public void onMove(MoveEvent event) {
        KillAuraModule auraModule = Euphoria.INSTANCE.getModuleManager().getModule(KillAuraModule.class);
        EntityLivingBase target = KillAuraModule.target;

        setSuffix(mode.getValue().toString());

        if (this.mode.getValue() != Mode.SPOOF || mc.currentScreen == null && target == null) {
            if (this.mode.getValue() == Mode.OPEN) {
                if (mc.currentScreen == null) {
                    this.startTimer.reset();
                }

                if (!this.startTimer.hasTimeElapsed(this.startDelay.getValue(), false)) {
                    return;
                }
            }

            if (InventoryUtils.timer.hasTimeElapsed(this.speed.getValue(), false)) {
                if (this.mode.getValue() == Mode.OPEN && !(mc.currentScreen instanceof GuiInventory)) {
                    return;
                }

                for (int type = 1; type < 5; type++) {
                    if (mc.thePlayer.inventoryContainer.getSlot(4 + type).getHasStack()) {
                        ItemStack is = mc.thePlayer.inventoryContainer.getSlot(4 + type).getStack();
                        if (!InventoryUtils.isBestArmor(is, type)) {
                            InventoryUtils.openInv(true);
                            InventoryUtils.drop(4 + type);
                            if (!this.stop.getValue()) {
                                InventoryUtils.closeInv(true);
                            }

                            InventoryUtils.timer.reset();
                            if (this.speed.getValue() != 0.0) {
                                break;
                            }
                        }
                    }
                }

                for (int typex = 1; typex < 5; typex++) {
                    if ((double) InventoryUtils.timer.getTime() > this.speed.getValue()) {
                        for (int i = 9; i < 45; i++) {
                            if (mc.thePlayer.inventoryContainer.getSlot(i).getHasStack()) {
                                ItemStack is = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
                                if (InventoryUtils.getProtection(is) > 0.0F && InventoryUtils.isBestArmor(is, typex) && !InventoryUtils.isBadStack(is, true, true)) {
                                    InventoryUtils.openInv(true);
                                    InventoryUtils.shiftClick(i);
                                    if (!this.stop.getValue()) {
                                        InventoryUtils.closeInv(true);
                                    }

                                    InventoryUtils.timer.reset();
                                    if (this.speed.getValue() != 0.0) {
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (InventoryUtils.timer.hasTimeElapsed(55.0, false)) {
                InventoryUtils.closeInv(true);
            }

            if (InventoryUtils.isInventoryOpen && this.stop.getValue()) {
                event.setForward(0);
                event.setStrafe(0);
                event.setJump(false);
                event.setSneak(false);
            }
        } else {
            InventoryUtils.closeInv(true);
        }
    }
}