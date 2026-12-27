package dev.euphoria.modules.impl.ghost;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.MovingObjectPosition;

import java.util.concurrent.ThreadLocalRandom;

public final class AutoClickerModule extends Module {

    public AutoClickerModule() {
        super("Auto Clicker", "Automatically clicks for you", ModuleCategory.GHOST);
    }

    private final Property<Boolean> leftClick = new Property<>("Left Click", true);
    private final Property<Boolean> rightClick = new Property<>("Right Click", false);

    private final NumberProperty leftMinCps = new NumberProperty("Left Min CPS", 10, 1, 20, 1, leftClick::getValue);
    private final NumberProperty leftMaxCps = new NumberProperty("Left Max CPS", 12, 1, 20, 1, leftClick::getValue);

    private final Property<Boolean> breakBlocks = new Property<>("Break Blocks", false);

    private final NumberProperty rightMinCps = new NumberProperty("Right Min CPS", 10, 1, 20, 1, rightClick::getValue);
    private final NumberProperty rightMaxCps = new NumberProperty("Right Max CPS", 12, 1, 20, 1, rightClick::getValue);

    // we all love takey for this. even after the recode I'm still keeping these comments LOL -lumie

    // left catogories
    private final Property<Boolean> leftWeapons = new Property<>("Left Weapons", true, leftClick::getValue);
    private final Property<Boolean> leftConsumables = new Property<>("Left Consumables", false, leftClick::getValue);
    private final Property<Boolean> leftBlocks = new Property<>("Left Blocks", false, leftClick::getValue);
    private final Property<Boolean> leftMisc = new Property<>("Left Misc", false, leftClick::getValue);

    // right catogories
    private final Property<Boolean> rightWeapons = new Property<>("Right Weapons", true, rightClick::getValue);
    private final Property<Boolean> rightConsumables = new Property<>("Right Consumables", true, rightClick::getValue);
    private final Property<Boolean> rightBlocks = new Property<>("Right Blocks", false, rightClick::getValue);
    private final Property<Boolean> rightMisc = new Property<>("Right Misc", false, rightClick::getValue);

    private long leftLastClick = 0;
    private long rightLastClick = 0;
    private long leftNextDelay = 0;
    private long rightNextDelay = 0;

    private boolean isAllowed(ItemStack stack, boolean weapons, boolean consumables, boolean blocks, boolean misc) {
        if (stack == null || stack.getItem() == null) return false;

        boolean isWeapon = stack.getItem() instanceof ItemSword || stack.getItem() instanceof ItemAxe;
        boolean isConsumable = stack.getItem() instanceof ItemFood || stack.getItem() instanceof ItemPotion;
        boolean isBlock = stack.getItem() instanceof ItemBlock;

        if (weapons && isWeapon) return true;
        if (consumables && isConsumable) return true;
        if (blocks && isBlock) return true;
        if (misc && !isWeapon && !isConsumable && !isBlock) return true;

        return false;
    }

    private long nextDelay(NumberProperty minProp, NumberProperty maxProp) {
        int min = minProp.getValue().intValue();
        int max = maxProp.getValue().intValue();
        int low = Math.min(min, max);
        int high = Math.max(min, max);
        int cps = ThreadLocalRandom.current().nextInt(low, high + 1);
        return 1000L / cps;
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        if (mc.thePlayer == null) return;

        ItemStack held = mc.thePlayer.getHeldItem();
        long currentTime = System.currentTimeMillis();

        if (rightClick.getValue() && mc.gameSettings.keyBindUseItem.isKeyDown() && !mc.gameSettings.keyBindAttack.isKeyDown()
                && isAllowed(held, rightWeapons.getValue(), rightConsumables.getValue(), rightBlocks.getValue(), rightMisc.getValue())
                && currentTime - rightLastClick >= rightNextDelay) {
            mc.rightClickMouse();
            rightLastClick = currentTime;
            rightNextDelay = nextDelay(rightMinCps, rightMaxCps);
        }

        boolean blockedByBreak = breakBlocks.getValue() && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;

        if (leftClick.getValue() && mc.gameSettings.keyBindAttack.isKeyDown() && !mc.gameSettings.keyBindUseItem.isKeyDown()  && !blockedByBreak
                && isAllowed(held, leftWeapons.getValue(), leftConsumables.getValue(), leftBlocks.getValue(), leftMisc.getValue())
                && currentTime - leftLastClick >= leftNextDelay) {
            mc.clickMouse();
            mc.leftClickCounter = 0;
            leftLastClick = currentTime;
            leftNextDelay = nextDelay(leftMinCps, leftMaxCps);
        }
    }

    @Override
    public void onEnable() {
        leftLastClick = 0;
        rightLastClick = 0;
        leftNextDelay = nextDelay(leftMinCps, leftMaxCps);
        rightNextDelay = nextDelay(rightMinCps, rightMaxCps);
    }
}