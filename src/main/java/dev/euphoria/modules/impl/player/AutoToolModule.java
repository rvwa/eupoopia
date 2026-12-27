package dev.euphoria.modules.impl.player;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.PlayerAttackEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.BlockPos;

public final class AutoToolModule extends Module {

    private final Property<Boolean> sneakOnly = new Property<>("Sneak Only", false);

    public AutoToolModule() {
        super("Auto Tool", "Switches to the best tool automatically", ModuleCategory.PLAYER);
    }

    public static boolean shouldSwap = true;

    @EventHook
    public void onMotion(MotionEvent event) {

        if (sneakOnly.getValue() && !mc.thePlayer.isSneaking()) {
            return;
        }

        if (!mc.gameSettings.keyBindAttack.isKeyDown() || mc.objectMouseOver == null) {
            return;
        }

        BlockPos pos = mc.objectMouseOver.getBlockPos();
        if (pos == null) {
            return;
        }

        int itemToUse = getBestToolSlot(pos);
        if (itemToUse == -1) {
            return;
        }

        if (shouldSwap) {
            mc.thePlayer.inventory.currentItem = itemToUse;
        }
    }

    @EventHook
    public void onAttack(PlayerAttackEvent event) {
        float bestStr = 0.0F;
        int itemToUse = -1;

        for (int i = 0; i < 9; i++) {
            ItemStack itemStack = mc.thePlayer.inventory.mainInventory[i];
            if (itemStack == null) continue;

            if (!(itemStack.getItem() instanceof ItemSword)) continue;

            ItemSword item = (ItemSword) itemStack.getItem();

            if (item.attackDamage > bestStr) {
                bestStr = item.attackDamage;
                itemToUse = i;
            }
        }
        if (itemToUse != -1) mc.thePlayer.inventory.currentItem = itemToUse;
    }

    private int getBestToolSlot(BlockPos pos) {
        Block block = mc.theWorld.getBlockState(pos).getBlock();

        float bestStr = 1.0F;
        int itemTouse = -1;

        for (int i = 0; i < 9; i++) {
            ItemStack itemStack = mc.thePlayer.inventory.mainInventory[i];
            if (itemStack == null) continue;

            if (itemStack.getStrVsBlock(block) > bestStr) {
                bestStr = itemStack.getStrVsBlock(block);
                itemTouse = i;
            }
        }

        return itemTouse;
    }
}
