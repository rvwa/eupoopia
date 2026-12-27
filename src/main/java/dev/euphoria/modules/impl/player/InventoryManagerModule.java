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
import net.minecraft.init.Items;
import net.minecraft.item.*;

public final class InventoryManagerModule extends Module {

    public InventoryManagerModule() {
        super("Inventory Manager", "Automatically sorts your inventory", ModuleCategory.PLAYER);
    }

    private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.OPEN);
    private final Property<Boolean> stop = new Property<>("Stop", true, () -> this.mode.getValue() == Mode.SPOOF);
    private final Property<Boolean> throwUseless = new Property<>("Throw Useless", true);
    private final NumberProperty startDelay = new NumberProperty("Start Delay", 150.0, 0.0, 1000.0, 1.0);
    private final NumberProperty speed = new NumberProperty("Speed", 150.0, 0.0, 1000.0, 1.0);
    private final Property<Boolean> sword = new Property<>("Sword", true);
    private final NumberProperty swordSlot = new NumberProperty("Sword Slot", 1.0, 1.0, 9.0, 1.0, sword::getValue);
    private final Property<Boolean> axe = new Property<>("Axe", true);
    private final NumberProperty axeSlot = new NumberProperty("Axe Slot", 2.0, 1.0, 9.0, 1.0, axe::getValue);
    private final Property<Boolean> pickaxe = new Property<>("Pickaxe", true);
    private final NumberProperty pickaxeSlot = new NumberProperty("Pickaxe Slot", 3.0, 1.0, 9.0, 1.0, pickaxe::getValue);
    private final Property<Boolean> shovel = new Property<>("Shovel", false);
    private final NumberProperty shovelSlot = new NumberProperty("Shovel Slot", 4.0, 1.0, 9.0, 1.0, shovel::getValue);
    private final Property<Boolean> bow = new Property<>("Bow", false);
    private final NumberProperty bowSlot = new NumberProperty("Bow Slot", 5.0, 1.0, 9.0, 1.0, bow::getValue);
    private final Property<Boolean> blocks = new Property<>("Blocks", true);
    private final NumberProperty blockSlot = new NumberProperty("Block Slot", 6.0, 1.0, 9.0, 1.0, blocks::getValue);
    private final Property<Boolean> projectiles = new Property<>("Projectiles", true);
    private final NumberProperty projectileSlot = new NumberProperty("Projectile Slot", 7.0, 1.0, 9.0, 1.0, projectiles::getValue);
    private final Property<Boolean> waterBucket = new Property<>("Water Bucket", true);
    private final NumberProperty waterBucketSlot = new NumberProperty("Water Bucket Slot", 8.0, 1.0, 9.0, 1.0, waterBucket::getValue);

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


    @Override
    public void onDisable() {
        InventoryUtils.closeInv(true);
        super.onDisable();
    }

    public TimerUtils startTimer = new TimerUtils();
    public TimerUtils timer = new TimerUtils();

    @EventHook
    public void onMove(MoveEvent event) {

        if (this.mode.getValue() == Mode.SPOOF) {
            if (mc.currentScreen == null) {
                this.startTimer.reset();
            }
            if (!this.startTimer.hasTimeElapsed(this.startDelay.getValue(), false)) {
                return;
            }
        }
        KillAuraModule auraModule = Euphoria.INSTANCE.getModuleManager().getModule(KillAuraModule.class);
        EntityLivingBase target = auraModule.target;
        if (this.mode.getValue() == Mode.SPOOF && (mc.currentScreen != null || target != null)) {
            InventoryUtils.closeInv(true);
            return;
        }
        if (this.mode.getValue() == Mode.OPEN && !(mc.currentScreen instanceof GuiInventory)) {
            return;
        }
        int i = 9;

        while (i < 45) {
            if (mc.thePlayer.inventoryContainer.getSlot(i).getHasStack()) {
                ItemStack is = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
                if (InventoryUtils.timer.hasTimeElapsed(this.speed.getValue(), false)) {
                    if (this.swordSlot.getValue() != 0.0 && is.getItem() instanceof
                            ItemSword && is == InventoryUtils.bestSword() &&
                            mc.thePlayer.inventoryContainer.getInventory()
                                    .contains(InventoryUtils.bestSword())
                            && mc.thePlayer.inventoryContainer.getSlot((int)
                            (35.0 + this.swordSlot.getValue())).getStack() !=
                            is && this.sword.getValue()) {
                        InventoryUtils.openInv(true);
                        mc.playerController.windowClick(mc.thePlayer.inventoryContainer
                                .windowId, i, (int) (this.swordSlot.getValue() - 1.0),
                                2, mc.thePlayer);

                        if (!this.stop.getValue()) {
                            InventoryUtils.closeInv(true);
                        }
                        InventoryUtils.timer.reset();
                        if (this.speed.getValue() != 0.0) {
                            break;
                        }
                    } else if (this.bowSlot.getValue() != 0.0 && is.getItem()
                            instanceof ItemBow && is == InventoryUtils.bestBow()
                            && mc.thePlayer.inventoryContainer.getInventory().
                            contains(InventoryUtils.bestBow()) &&
                            mc.thePlayer.inventoryContainer.getSlot((int) (35.0
                                    + this.bowSlot.getValue())).getStack()
                                    != is && this.bow.getValue()) {
                        InventoryUtils.openInv(true);
                        mc.playerController.windowClick(mc.thePlayer.inventoryContainer
                                .windowId, i, (int) (this.bowSlot.getValue()
                                - 1.0), 2, mc.thePlayer);
                        if (!this.stop.getValue()) {
                            InventoryUtils.closeInv(true);
                        }
                        InventoryUtils.timer.reset();
                        if (this.speed.getValue() != 0.0) {
                            break;
                        }
                    } else if (this.pickaxeSlot.getValue() != 0.0 && is.getItem()
                            instanceof ItemPickaxe && is == InventoryUtils.bestPick()
                            && is != InventoryUtils.bestWeapon() &&
                            mc.thePlayer.inventoryContainer.getInventory()
                                    .contains(InventoryUtils.bestPick()) &&
                            mc.thePlayer.inventoryContainer.getSlot((int)
                                    (35.0 + this.pickaxeSlot.getValue()))
                                    .getStack() != is && this.pickaxe.getValue()) {
                        InventoryUtils.openInv(true);
                        mc.playerController.windowClick(mc.thePlayer.inventoryContainer.
                                windowId, i, (int) (this.pickaxeSlot.getValue()
                                - 1.0), 2, mc.thePlayer);
                        if (!this.stop.getValue()) {
                            InventoryUtils.closeInv(true);
                        }
                        InventoryUtils.timer.reset();
                        if (this.speed.getValue() != 0.0) {
                            break;
                        }
                    } else if (this.axeSlot.getValue() != 0.0 && is.getItem()
                            instanceof ItemAxe && is == InventoryUtils.bestAxe()
                            && is != InventoryUtils.bestWeapon() && mc.thePlayer.
                            inventoryContainer.getInventory().contains(InventoryUtils.
                                    bestAxe()) && mc.thePlayer.inventoryContainer.getSlot(
                                            (int) (35.0 + this.axeSlot.getValue()))
                            .getStack() != is && this.axe.getValue()) {
                        InventoryUtils.openInv(true);
                        mc.playerController.windowClick(mc.thePlayer.inventoryContainer.
                                        windowId, i, (int) (this.axeSlot.getValue() - 1.0),
                                2, mc.thePlayer);
                        if (!this.stop.getValue()) {
                            InventoryUtils.closeInv(true);
                        }
                        InventoryUtils.timer.reset();
                        if (this.speed.getValue() != 0.0) {
                            break;
                        }
                    } else if (this.swordSlot.getValue() != 0.0 && is.getItem()
                            instanceof ItemSpade && is == InventoryUtils.bestShovel()
                            && is != InventoryUtils.bestWeapon() &&
                            mc.thePlayer.inventoryContainer.getInventory()
                                    .contains(InventoryUtils.bestShovel())
                            && mc.thePlayer.inventoryContainer.getSlot((int)
                            (35.0 + this.shovelSlot.getValue())).getStack()
                            != is && this.shovel.getValue()) {
                        InventoryUtils.openInv(true);
                        mc.playerController.windowClick(mc.thePlayer.inventoryContainer.
                                windowId, i, (int) (this.shovelSlot.getValue()
                                - 1.0), 2, mc.thePlayer);
                        if (!this.stop.getValue()) {
                            InventoryUtils.closeInv(true);
                        }
                        InventoryUtils.timer.reset();
                        if (this.speed.getValue() != 0.0) {
                            break;
                        }
                    } else if (this.blockSlot.getValue() != 0.0 && is.getItem()
                            instanceof ItemBlock && is == InventoryUtils.
                            getBlockSlotInventory() && mc.thePlayer.inventoryContainer.
                            getInventory().contains(InventoryUtils.getBlockSlotInventory())
                            && mc.thePlayer.inventoryContainer.getSlot((int) (35.0 +
                            this.blockSlot.getValue())).getStack() != is &&
                            this.blocks.getValue()) {
                        if (mc.thePlayer.inventoryContainer.getSlot((int) (35.0 +
                                this.blockSlot.getValue())).getStack() !=
                                null && mc.thePlayer.inventoryContainer.getSlot((int)
                                (35.0 + this.blockSlot.getValue())).getStack().
                                getItem() instanceof ItemBlock && !InventoryUtils.
                                invalidBlocks.contains(((ItemBlock)
                                        mc.thePlayer.inventoryContainer.getSlot((int)
                                                (35.0 + this.blockSlot.getValue()))
                                                .getStack().getItem()).getBlock())) {
                            return;
                        }
                        InventoryUtils.openInv(true);
                        mc.playerController.windowClick(mc.thePlayer.inventoryContainer.
                                windowId, i, (int) (this.blockSlot.getValue()
                                - 1.0), 2, mc.thePlayer);
                        if (!this.stop.getValue()) {
                            InventoryUtils.closeInv(true);
                        }
                        InventoryUtils.timer.reset();
                        if (this.speed.getValue() != 0.0) {
                            break;
                        }
                    } else if (this.projectileSlot.getValue()
                            != 0.0 && is == InventoryUtils.getProjectileSlotInventory()
                            && mc.thePlayer.inventoryContainer.getInventory().contains(
                                    InventoryUtils.getProjectileSlotInventory())
                            && mc.thePlayer.inventoryContainer.getSlot((int)
                            (35.0 + this.projectileSlot.getValue())).getStack()
                            != is && this.projectiles.getValue()) {
                        if (mc.thePlayer.inventoryContainer.getSlot((int)
                                (35.0 + this.projectileSlot.getValue())).getStack() !=
                                null && (mc.thePlayer.inventoryContainer.getSlot((int)
                                (35.0 + this.projectileSlot.getValue())).
                                getStack().getItem() instanceof ItemSnowball
                                || mc.thePlayer.inventoryContainer.getSlot((int)
                                (35.0 + this.projectileSlot.getValue())).
                                getStack().getItem() instanceof ItemEgg ||
                                mc.thePlayer.inventoryContainer.getSlot((int)
                                        (35.0 + this.projectileSlot.getValue()))
                                        .getStack().getItem() instanceof ItemFishingRod)) {
                            return;
                        }
                        InventoryUtils.openInv(true);
                        mc.playerController.windowClick(mc.thePlayer.inventoryContainer
                                .windowId, i, (int) (this.projectileSlot.getValue() - 1.0), 2, mc.thePlayer);
                        if (!this.stop.getValue()) {
                            InventoryUtils.closeInv(true);
                        }
                        InventoryUtils.timer.reset();
                        if (this.speed.getValue() != 0.0) {
                            break;
                        }
                    } else if (this.waterBucketSlot.getValue() != 0.0
                            && is.getItem() == Items.water_bucket && is ==
                            InventoryUtils.getBucketSlotInventory() &&
                            mc.thePlayer.inventoryContainer.getInventory().
                                    contains(InventoryUtils.getBucketSlotInventory())
                            && mc.thePlayer.inventoryContainer.getSlot((int) (35.0 +
                            this.shovelSlot.getValue())).getStack() != is
                            && this.waterBucket.getValue()) {
                        if (mc.thePlayer.inventoryContainer.getSlot((int) (35.0 +
                                this.waterBucketSlot.getValue())).getStack() !=
                                null && mc.thePlayer.inventoryContainer.getSlot((int)
                                (35.0 + this.waterBucketSlot.getValue())).getStack()
                                .getItem() == Items.water_bucket) {
                            return;
                        }
                        InventoryUtils.openInv(true);
                        mc.playerController.windowClick(mc.thePlayer.inventoryContainer
                                .windowId, i, (int) (this.waterBucketSlot.getValue() - 1.0), 2, mc.thePlayer);
                        if (!this.stop.getValue()) {
                            InventoryUtils.closeInv(true);
                        }
                        InventoryUtils.timer.reset();
                        if (this.speed.getValue() != 0.0) {
                            break;
                        }
                    } else if (InventoryUtils.isBadStack(is, true,
                            true) && this.throwUseless.getValue()) {
                        InventoryUtils.openInv(true);
                        mc.playerController.windowClick(mc.thePlayer.inventoryContainer.
                                windowId, i, 1, 4, mc.thePlayer);
                        if (!this.stop.getValue()) {
                            InventoryUtils.closeInv(true);
                        }
                        InventoryUtils.timer.reset();
                        if (this.speed.getValue() != 0.0) break;
                    }
                    if (InventoryUtils.timer.hasTimeElapsed(55.0, false)) {
                        InventoryUtils.closeInv(true);
                    }
                }
            }
            ++i;
        }
        if (InventoryUtils.isInventoryOpen && this.stop.getValue()) {
            event.setForward(0);
            event.setStrafe(0);
            event.setJump(false);
            event.setSneak(false);
        }
    }
}
