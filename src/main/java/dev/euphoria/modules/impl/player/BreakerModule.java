package dev.euphoria.modules.impl.player;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.annotations.EventPriority;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.render.Render2DEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.managers.impl.RotationManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.client.MathUtils;
import dev.euphoria.utils.player.RotationUtils;
import dev.euphoria.utils.player.ScaffoldUtils;
import dev.euphoria.utils.player.packet.PacketUtils;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.material.Material;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.potion.Potion;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Comparator;

public final class BreakerModule extends Module {

    public BreakerModule() {
        super("Breaker", "Automatically breaks beds for the Bed Wars minigame", ModuleCategory.PLAYER);
    }

    private static final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.NORMAL);
    public NumberProperty range = new NumberProperty("Range", 4.5, 3, 6, 0.1);
    private final NumberProperty minRotationSpeed = new NumberProperty("Min Rotation Speed", 5, 0, 10, 1);
    private final NumberProperty maxRotationSpeed = new NumberProperty("Max Rotation Speed", 8, 0, 10, 1);
    public static Property<Boolean> moveFix = new Property<>("Move Fix", true);
    public static Property<Boolean> swing = new Property<>("Swing", true);

    public enum Mode {
        NORMAL("Normal"), LEGIT("Legit");
        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    private final Map<BlockPos, Double> currentProgressMap = new HashMap<>();

    private BlockPos currentBedTarget = null;
    private BlockPos currentBlockTarget = null;
    private EnumFacing currentFacing = null;
    private List<BlockPos> pathToBed = new ArrayList<>();
    private int pathIndex = 0;
    private boolean isBreakingBed = false;

    @EventHook(value = EventPriority.HIGH)
    public void onPreUpdate(PreUpdateEvent event) {
        if (mode.getValue() == Mode.LEGIT) {
            handleLegitMode();
        } else {
            handleNormalMode();
        }
    }

    private void handleNormalMode() {
        int rangeValue = range.getValue().intValue();
        BlockPos playerPos = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);

        BlockPos targetPos = null;
        EnumFacing targetFacing = null;
        double closestDistance = (rangeValue + 2) * (rangeValue + 2);

        for (int x = -rangeValue; x <= rangeValue; x++) {
            for (int y = -rangeValue; y <= rangeValue; y++) {
                for (int z = -rangeValue; z <= rangeValue; z++) {
                    BlockPos currentPos = playerPos.add(x, y, z);
                    Block block = mc.theWorld.getBlockState(currentPos).getBlock();

                    if (block instanceof BlockBed) {
                        for (EnumFacing facing : EnumFacing.values()) {
                            BlockPos offsetPos = currentPos.offset(facing);
                            double distance = playerPos.distanceSq(offsetPos);

                            if (distance < closestDistance) {
                                targetPos = currentPos;
                                targetFacing = facing;
                                closestDistance = distance;
                            }
                        }
                    }
                }
            }
        }

        if (targetPos != null && targetFacing != null) {
            breakBlock(targetPos, targetFacing);
        }
    }

    private void handleLegitMode() {
        int rangeValue = range.getValue().intValue();
        BlockPos playerPos = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);

        BlockPos bedPos = findClosestBed(playerPos, rangeValue);

        if (bedPos == null) {
            resetLegitState();
            return;
        }

        if (isBedExposed(bedPos)) {
            if (!isBreakingBed) {
                isBreakingBed = true;
                currentBedTarget = bedPos;
                currentBlockTarget = bedPos;
                currentFacing = getFacingToBlock(bedPos);
            }

            if (currentBlockTarget != null && currentFacing != null) {
                breakBlock(currentBlockTarget, currentFacing);
                if (!isBedExists(bedPos)) {
                    resetLegitState();
                }
            }
        } else {
            isBreakingBed = false;

            if (currentBedTarget != bedPos || pathToBed.isEmpty()) {
                currentBedTarget = bedPos;
                pathToBed = findPathToBed(playerPos, bedPos, rangeValue);
                pathIndex = 0;
            }

            if (!pathToBed.isEmpty() && pathIndex < pathToBed.size()) {
                BlockPos nextBlock = pathToBed.get(pathIndex);
                EnumFacing facing = getFacingToBlock(nextBlock);

                if (facing != null) {
                    currentBlockTarget = nextBlock;
                    currentFacing = facing;
                    breakBlock(nextBlock, facing);

                    if (!blockExists(nextBlock)) {
                        pathIndex++;
                    }
                }
            }
        }
    }

    private BlockPos findClosestBed(BlockPos playerPos, int range) {
        BlockPos closest = null;
        double closestDist = Double.MAX_VALUE;

        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    if (mc.theWorld.getBlockState(pos).getBlock() instanceof BlockBed) {
                        double dist = playerPos.distanceSq(pos);
                        if (dist < closestDist) {
                            closestDist = dist;
                            closest = pos;
                        }
                    }
                }
            }
        }
        return closest;
    }

    private boolean isBedExposed(BlockPos bedPos) {
        for (EnumFacing facing : EnumFacing.values()) {
            BlockPos adjacent = bedPos.offset(facing);
            Block block = mc.theWorld.getBlockState(adjacent).getBlock();

            if (block.getMaterial() == Material.air || block instanceof BlockBed) {
                return true;
            }
        }
        return false;
    }

    private List<BlockPos> findPathToBed(BlockPos start, BlockPos bedPos, int range) {
        List<BlockPos> path = new ArrayList<>();
        PriorityQueue<BlockPos> queue = new PriorityQueue<>(Comparator.comparingDouble(
                pos -> pos.distanceSq(bedPos)
        ));

        queue.add(bedPos);
        Map<BlockPos, BlockPos> parentMap = new HashMap<>();
        Map<BlockPos, Double> costMap = new HashMap<>();
        costMap.put(bedPos, 0.0);

        while (!queue.isEmpty()) {
            BlockPos current = queue.poll();

            if (current.distanceSq(start) <= 4) {
                BlockPos node = current;
                while (node != null && !node.equals(bedPos)) {
                    if (!(mc.theWorld.getBlockState(node).getBlock() instanceof BlockBed)) {
                        path.add(0, node);
                    }
                    node = parentMap.get(node);
                }
                break;
            }

            for (EnumFacing facing : EnumFacing.values()) {
                BlockPos next = current.offset(facing);

                if (next.distanceSq(start) > range * range) continue;
                if (mc.theWorld.getBlockState(next).getBlock() instanceof BlockBed) continue;
                if (mc.theWorld.getBlockState(next).getBlock().getMaterial() == Material.air) continue;

                double cost = costMap.get(current) + getBlockHardness(
                        mc.theWorld.getBlockState(next).getBlock(),
                        mc.thePlayer.inventory.getCurrentItem(),
                        false,
                        true
                );

                if (!costMap.containsKey(next) || cost < costMap.get(next)) {
                    costMap.put(next, cost);
                    parentMap.put(next, current);
                    queue.add(next);
                }
            }
        }

        path.sort(Comparator.comparingDouble(pos -> pos.distanceSq(start)));
        return path;
    }

    private EnumFacing getFacingToBlock(BlockPos blockPos) {
        BlockPos playerPos = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
        EnumFacing bestFacing = null;
        double bestDist = Double.MAX_VALUE;

        for (EnumFacing facing : EnumFacing.values()) {
            BlockPos adjacent = blockPos.offset(facing);
            if (mc.theWorld.getBlockState(adjacent).getBlock().getMaterial() == Material.air) {
                double dist = playerPos.distanceSq(adjacent);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestFacing = facing.getOpposite();
                }
            }
        }

        if (bestFacing == null) {
            bestFacing = EnumFacing.UP;
        }

        return bestFacing;
    }

    private boolean blockExists(BlockPos pos) {
        return !(mc.theWorld.getBlockState(pos).getBlock().getMaterial() == Material.air);
    }

    private boolean isBedExists(BlockPos pos) {
        return mc.theWorld.getBlockState(pos).getBlock() instanceof BlockBed;
    }

    private void breakBlock(BlockPos targetPos, EnumFacing targetFacing) {
        double currentProgress = currentProgressMap.getOrDefault(targetPos, 0.0);
        Block block = mc.theWorld.getBlockState(targetPos).getBlock();
        double blockHardness = getBlockHardness(block, mc.thePlayer.inventory.getCurrentItem(), false, true);
        double progressIncrement = blockHardness * 0.25;

        currentProgress += progressIncrement;

        if (currentProgress > blockHardness) {
            currentProgress = blockHardness;
        }

        currentProgressMap.put(targetPos, currentProgress);

        float[] rots = RotationUtils.getRotationFromPosition(targetPos.getX(), targetPos.getY(), targetPos.getZ());
        RotationManager.setRotations(rots, (float) MathUtils.getRandom(this.minRotationSpeed.getValue(), this.maxRotationSpeed.getValue()), moveFix.getValue() ? RotationManager.MovementFix.NORMAL : RotationManager.MovementFix.OFF);


        if (!mc.thePlayer.isUsingItem()) {
            switch (mode.getValue()) {
                case NORMAL:
                    mc.playerController.onPlayerDamageBlock(targetPos, targetFacing);
                    this.doSwing();
                    break;
                case LEGIT:
                    mc.gameSettings.keyBindAttack.setPressed(true);
                    break;
            }
        }

        if (currentProgress >= blockHardness) {
            mc.gameSettings.keyBindAttack.setPressed(false);
            currentProgressMap.remove(targetPos);
        }
    }

    private void resetLegitState() {
        currentBedTarget = null;
        currentBlockTarget = null;
        currentFacing = null;
        pathToBed.clear();
        pathIndex = 0;
        isBreakingBed = false;
    }

    private void doSwing() {
        if (swing.getValue()) {
            mc.thePlayer.swingItem();
        } else {
            PacketUtils.sendPacket(new C0APacketAnimation());
        }
    }

    public static float getBlockHardness(final Block block, final ItemStack itemStack, boolean ignoreSlow, boolean ignoreGround) {
        final float getBlockHardness = block.getBlockHardness(mc.theWorld, null);
        if (getBlockHardness < 0.0f) {
            return 0.0f;
        }
        return (block.getMaterial().isToolNotRequired() || (itemStack != null && itemStack.canHarvestBlock(block))) ? (getToolDigEfficiency(itemStack, block, ignoreSlow, ignoreGround) / getBlockHardness / 30.0f) : (getToolDigEfficiency(itemStack, block, ignoreSlow, ignoreGround) / getBlockHardness / 100.0f);
    }

    public static float getToolDigEfficiency(ItemStack itemStack, Block block, boolean ignoreSlow, boolean ignoreGround) {
        float n = (itemStack == null) ? 1.0f : itemStack.getItem().getStrVsBlock(itemStack, block);
        if (n > 1.0f) {
            final int getEnchantmentLevel = EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, itemStack);
            if (getEnchantmentLevel > 0 && itemStack != null) {
                n += getEnchantmentLevel * getEnchantmentLevel + 1;
            }
        }
        if (mc.thePlayer.isPotionActive(Potion.digSpeed)) {
            n *= 1.0f + (mc.thePlayer.getActivePotionEffect(Potion.digSpeed).getAmplifier() + 1) * 0.2f;
        }
        if (!ignoreSlow) {
            if (mc.thePlayer.isPotionActive(Potion.digSlowdown)) {
                float n2;
                switch (mc.thePlayer.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) {
                    case 0: {
                        n2 = 0.3f;
                        break;
                    }
                    case 1: {
                        n2 = 0.09f;
                        break;
                    }
                    case 2: {
                        n2 = 0.0027f;
                        break;
                    }
                    default: {
                        n2 = 8.1E-4f;
                        break;
                    }
                }
                n *= n2;
            }
            if (mc.thePlayer.isInsideOfMaterial(Material.water) && !EnchantmentHelper.getAquaAffinityModifier(mc.thePlayer)) {
                n /= 5.0f;
            }
            if (!mc.thePlayer.onGround && !ignoreGround) {
                n /= 5.0f;
            }
        }
        return n;
    }

    @Override
    public void onEnable() {
        resetLegitState();
    }

    @Override
    public void onDisable() {
        resetLegitState();
        currentProgressMap.clear();
        if (mc.gameSettings.keyBindAttack.isKeyDown()) mc.gameSettings.keyBindAttack.setPressed(false);
    }
}