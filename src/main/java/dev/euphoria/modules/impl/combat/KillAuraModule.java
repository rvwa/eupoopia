package dev.euphoria.modules.impl.combat;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.client.PacketSendEvent;
import dev.euphoria.api.events.impl.player.HitSlowDownEvent;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.render.Render3DEvent;
import dev.euphoria.api.events.impl.world.WorldJoinEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.DescriptorProperty;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.MultiModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.BlinkManager;
import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.managers.impl.RotationManager;
import dev.euphoria.managers.impl.TargetManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.player.ScaffoldModule;
import dev.euphoria.utils.client.MathUtils;
import dev.euphoria.utils.client.TimerUtils;
import dev.euphoria.utils.player.InventoryUtils;
import dev.euphoria.utils.player.NoiseUtils;
import dev.euphoria.utils.player.RotationUtils;
import dev.euphoria.utils.player.packet.PacketUtils;
import dev.euphoria.utils.render.RenderUtils;
import dev.euphoria.utils.render.notifications.NotificationType;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class KillAuraModule extends Module {

    public KillAuraModule() {
        super("Kill Aura", "Attacks entities around you", ModuleCategory.COMBAT);
    }

    private final DescriptorProperty targetSettingsDescriptor = new DescriptorProperty("Target Settings");
    private final MultiModeProperty<TargetManager.Targets> targets = new MultiModeProperty<>("Targets", TargetManager.Targets.PLAYERS, TargetManager.Targets.HOSTILES, TargetManager.Targets.TEAMMATES, TargetManager.Targets.INVISIBLES);
    private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.SINGLE);
    private final NumberProperty switchSpeed = new NumberProperty("Switch Speed", 2, 0, 10, 1, () -> mode.getValue() == Mode.SWITCH);
    public static NumberProperty seekRange = new NumberProperty("Seek Range", 6.0, 3, 6, 0.1);
    private final DescriptorProperty attackSettingsDescriptor = new DescriptorProperty("Attack Settings");
    public static NumberProperty attackRange = new NumberProperty("Attack Range", 3, 3, 6, 0.1);
    public static NumberProperty blockRange = new NumberProperty("Block Range", 4.2, 3, 6, 0.1);
    public static final Property<Boolean> newCombat = new Property<>("1.9+ Combat Delays", false);
    private static final NumberProperty min = new NumberProperty("Min CPS", 9.0, 0.0, 20.0, 0.5, () -> !newCombat.getValue());
    private static final NumberProperty max = new NumberProperty("Max CPS", 13.0, 0.0, 20.0, 0.5, () -> !newCombat.getValue());
    public static ModeProperty<AutoBlock> ab = new ModeProperty<>("Auto Block", AutoBlock.FAKE);
    public static Property<Boolean> alwaysShowBlocking = new Property<>("Always Show Blocking", true, () -> ab.getValue() == AutoBlock.LEGIT);
    private final DescriptorProperty rotationSettingsDescriptor = new DescriptorProperty("Rotation Settings");
    public static ModeProperty<Rotations> rotations = new ModeProperty<>("Rotations", Rotations.REGULAR);
    private final NumberProperty minRotSpeed = new NumberProperty("Min Rotation Speed", 3, 0, 10, 0.5f);
    private final NumberProperty maxRotSpeed = new NumberProperty("Max Rotation Speed", 7, 0, 10, 0.5f);
    public static final Property<Boolean> rayTrace = new Property<>("Ray Trace", true);
    private final DescriptorProperty movementSettingsDescriptor = new DescriptorProperty("Movement Settings");
    public static final Property<Boolean> fix = new Property<>("Move Fix", true);
    public static final Property<Boolean> sprint = new Property<>("Keep Sprint", false);
    private final DescriptorProperty renderSettingsDescriptor = new DescriptorProperty("Render Settings");
    public static final Property<Boolean> targetEsp = new Property<>("Target ESP", true);
    public static final Property<Boolean> autoDisable = new Property<>("Auto Disable", true);

    public enum Mode {
        DYNAMIC("Dynamic"),
        SWITCH("Switch"),
        SINGLE("Single");

        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    public enum Rotations {
        REGULAR("Regular"),
        POLAR("Polar"),
        HVH("HVH"),
        NONE("None");

        public final String name;

        Rotations(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    public enum AutoBlock {
        NONE("None"),
        VANILLA("Vanilla"),
        FAKE("Fake"),
        BLINK("Blink"),
        SWAP_SLOT("Swap Slot"),
        LEGIT("Legit"),
        NCP("NCP");

        public final String name;

        AutoBlock(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    public static EntityLivingBase target;
    public static boolean autoBlocking = false;
    public static boolean canAttack = true;
    public static List<Entity> targetList = new CopyOnWriteArrayList<>();
    private static final TimerUtils attackTimer = new TimerUtils();
    int blockTicks = 0;
    static long delay = 0;
    static int elapsedTicks = 0;
    public int hitTicks;
    private int targetIndex;
    private static final TimerUtils switchTimer = new TimerUtils();
    private final NoiseUtils noise = new NoiseUtils();

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        setSuffix(mode.getValue().toString());


        if (mc.thePlayer == null || mc.theWorld == null) {
            resetCombatState(false);
            return;
        }

        TargetManager.setTargets(Arrays.asList(targets.getValues()));

        TargetManager.setSearching(true);

        targetList = TargetManager.getTargetList();
        getTarget();

        if (TargetManager.getTargetList() == null || target == null || Euphoria.INSTANCE.getModuleManager().getModule(ScaffoldModule.class).isEnabled()) {
            target = null;
            unblock();
            canAttack = true;
            return;
        }

        calculateRotations();
        if (ab.getValue() != AutoBlock.NONE) {
            if (mc.thePlayer.getDistanceToEntity(target) <= blockRange.getValue() && InventoryUtils.isHoldingSword()) {
                if (ab.getValue() != AutoBlock.NCP) {
                    autoblock();
                }
            }
        }
        attack();
        // bypasses on after attack lol
        if (ab.getValue() == AutoBlock.NCP) {
            autoblock();
        }
    }

    @EventHook
    public void onMotion(MotionEvent event) {
        if (event.isPre()) {
            this.hitTicks++;
        }
    }

    @EventHook
    public void onHitSlowDown(HitSlowDownEvent e) {
        if (sprint.getValue()) {
            e.setSprint(true);
            e.setSlowDown(1.0);
        }
    }

    @EventHook
    public void onWorldJoin(WorldJoinEvent e) {
        resetCombatState(true);

        if (autoDisable.getValue()) {
            Euphoria.INSTANCE.getNotificationManager().pop("Kill Aura", "Auto disabled upon joining a world", NotificationType.INFO);
            toggle();
        }
    }

    @EventHook
    public void onClientTick(ClientTickEvent e) {
        elapsedTicks++;
    }

    @EventHook
    public void onRender3D(Render3DEvent event) {
        render3D();
    }

    private void calculateRotations() {
        if (mc.thePlayer == null || target == null || rotations.getValue() == Rotations.NONE) return;

        float rotSpeed = (float) MathUtils.getRandom(minRotSpeed.getValue(), maxRotSpeed.getValue());

        Vector2f rotation = RotationUtils.calculate(target, false, seekRange.getValue());

        if (rotations.getValue() == Rotations.POLAR) {
            int speedFactor = 8;
            int existed = mc.thePlayer.ticksExisted * speedFactor;

            float horizontalScaleDevide = (float) (1.9f
                    + Math.max(-0.65, ((3 - mc.thePlayer.getDistanceToEntity(target)) / 3)));
            float verticalScaleDevide = (float) (1.5f
                    + Math.max(-0.65, ((3 - mc.thePlayer.getDistanceToEntity(target)) / 3)));

            double randomizedX = target.posX + (noise.GetNoise(existed + 50, existed + 250) / horizontalScaleDevide);
            double randomizedY = target.posY + 0.7
                    + (noise.GetNoise(existed + 100, existed + 100) / verticalScaleDevide);
            double randomizedZ = target.posZ + (noise.GetNoise(existed, existed + 150) / horizontalScaleDevide);

            rotation = new Vector2f(RotationUtils.getRotationFromPosition(randomizedX, randomizedY, randomizedZ)[0], RotationUtils.getRotationFromPosition(randomizedX, randomizedY, randomizedZ)[1]);
        }

        if (rotations.getValue() == Rotations.HVH) {
            rotation = RotationUtils.perfectRotations(target);
            rotSpeed = 10;
        }

        RotationManager.setRotations(rotation, rotSpeed, fix.getValue() ? RotationManager.MovementFix.NORMAL : RotationManager.MovementFix.OFF);
    }

    private void autoblock() {
        if (mc.thePlayer == null || mc.playerController == null) return;

        if (target == null || !InventoryUtils.isHoldingSword()) {
            if (autoBlocking) {
                unblock();
            }
            return;
        }

        double distance = mc.thePlayer.getDistanceToEntity(target);

        switch (ab.getValue()) {
            case FAKE:
                autoBlocking = true;
                break;

            case LEGIT:
                boolean shouldLegitBlock = distance < 3.8 && (hitTicks <= 4 || mc.thePlayer.hurtTime > 0);

                if (shouldLegitBlock) {
                    mc.gameSettings.keyBindUseItem.pressed = true;
                    autoBlocking = true;
                } else {
                    if (mc.gameSettings.keyBindUseItem.pressed) {
                        mc.gameSettings.keyBindUseItem.pressed = false;
                        autoBlocking = alwaysShowBlocking.getValue();
                    }
                }

                if (mc.thePlayer.isUsingItem()) {
                    blockTicks++;
                } else {
                    blockTicks = 0;
                }

                canAttack = blockTicks <= 1;
                break;

            case VANILLA:
            case NCP:
                PacketUtils.sendPacket(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
                autoBlocking = true;
                break;

            case BLINK:
                if (isObjectMouseOverBlock() && mc.playerController.getCurBlockDamageMP() != 0) {
                    blockTicks = 0;
                }

                autoBlocking = true;

                blockTicks++;
                if (blockTicks == 1) {
                    PacketUtils.sendPacket(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
                    BlinkManager.disable();
                } else if (blockTicks >= 2) {
                    if (mc.thePlayer.ticksExisted % 2 == 0) {
                        BlinkManager.enable();
                        PacketUtils.sendPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
                    }
                    if (blockTicks >= 3) blockTicks = 0;
                }
                break;

            case SWAP_SLOT:
                if (isObjectMouseOverBlock() && mc.playerController.getCurBlockDamageMP() != 0) {
                    blockTicks = 0;
                }

                autoBlocking = true;

                blockTicks++;
                if (blockTicks == 1) {
                    PacketUtils.sendPacket(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
                    PacketUtils.sendPacket(new C09PacketHeldItemChange((mc.thePlayer.inventory.currentItem + 1) % 9));
                } else if (blockTicks >= 2) {
                    PacketUtils.sendPacket(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
                    PacketUtils.sendPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
                    if (blockTicks >= 3) blockTicks = 0;
                }
                break;
        }
    }

    private void unblock() {
        if (!autoBlocking) {
            canAttack = true;
            return;
        }

        blockTicks = -1;

        if (ab.getValue() == AutoBlock.BLINK) {
            BlinkManager.disable();
        }

        if (ab.getValue() == AutoBlock.FAKE) {
            autoBlocking = false;
            canAttack = true;
            return;
        }

        if (ab.getValue() == AutoBlock.LEGIT && autoBlocking && mc.gameSettings.keyBindUseItem.isKeyDown()) {
            mc.gameSettings.keyBindUseItem.setPressed(false);
            autoBlocking = false;
            canAttack = true;
            return;
        }

        if (InventoryUtils.isHoldingSword() && ab.getValue() != AutoBlock.LEGIT) {
            PacketUtils.sendPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
        }

        autoBlocking = false;
        canAttack = true;
    }

    private void attack() {
        if (mc.thePlayer == null || mc.playerController == null || target == null || !canAttack) return;

        if (!hitTimerDone()) return;

        double dist = mc.thePlayer.getDistanceToEntity(target);
        if (dist > attackRange.getValue()) return;

        if (!rayTrace.getValue()) {
            mc.thePlayer.swingItem();
            mc.playerController.attackEntity(mc.thePlayer, target);
        } else {
            mc.clickMouse();
        }
        this.hitTicks = 0;
    }

    private static boolean hitTimerDone() {
        boolean returnVal = false;
        if (!newCombat.getValue()) {
            if (attackTimer.hasTimeElapsed(delay, false)) {
                double minVal = min.getValue();
                double maxVal = max.getValue();
                if (maxVal <= 0) maxVal = 1.0;
                if (minVal < 0) minVal = 0.0;
                if (minVal > maxVal) {
                    double t = minVal;
                    minVal = maxVal;
                    maxVal = t;
                }

                double cps = MathUtils.getRandom(minVal, maxVal);
                cps = Math.max(1.0, cps);

                returnVal = true;
                attackTimer.reset();
                delay = (long) (1000.0 / cps);
            }
        } else {
            if (elapsedTicks >= getNewCombatDelay()) {
                elapsedTicks = 0;
                returnVal = true;
            }
        }
        return returnVal;
    }

    private static int getNewCombatDelay() {
        if (mc.thePlayer == null || mc.thePlayer.inventory == null) {
            return 3;
        }

        int toolDelay = 3;
        if (mc.thePlayer.inventory.getCurrentItem() == null) {
            return toolDelay;
        } else {
            if (mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemSword) {
                toolDelay = 12;
            } else if (mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemAxe) {
                toolDelay = 25;
            } else if (mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemPickaxe) {
                toolDelay = 16;
            } else if (mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemTool) {
                toolDelay = 20;
            }
        }
        return toolDelay;
    }

    @Override
    public void onEnable() {
        double minVal = min.getValue();
        double maxVal = max.getValue();
        if (maxVal <= 0) maxVal = 1.0;
        if (minVal < 0) minVal = 0.0;
        if (minVal > maxVal) {
            double t = minVal;
            minVal = maxVal;
            maxVal = t;
        }
        double cps = MathUtils.getRandom(minVal, maxVal);
        cps = Math.max(1.0, cps);
        delay = (long) (1000.0 / cps);
        elapsedTicks = 0;
        canAttack = true;
        autoBlocking = false;
        blockTicks = -1;
        attackTimer.reset();
        super.onEnable();
    }

    public void onDisable() {
        resetCombatState(true);
        super.onDisable();
    }

    private void resetCombatState(boolean clearTargetList) {
        if (autoBlocking) {
            unblock();
        } else {
            canAttack = true;
        }

        target = null;
        elapsedTicks = 0;
        delay = 0;
        blockTicks = -1;
        attackTimer.reset();

        if (clearTargetList) {
            targetList.clear();
            TargetManager.setSearching(false);
        }
    }

    private boolean isObjectMouseOverBlock() {
        return mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
    }

    private void getTarget() {
        if (targetList.isEmpty()) {
            target = null;
            return;
        }

        if (mode.getValue() == Mode.SINGLE) {
            target = (EntityLivingBase) targetList.get(0);
        } else if (mode.getValue() == Mode.SWITCH) {
            if (targetIndex >= targetList.size()) {
                targetIndex = 0;
            }

            if (switchTimer.hasTimeElapsed(switchSpeed.getValue().longValue() * 100)) {
                targetIndex = (targetIndex + 1) % targetList.size();
                switchTimer.reset();
            }
            target = (EntityLivingBase) targetList.get(targetIndex);
        } else if (mode.getValue() == Mode.DYNAMIC) {
            targetList.sort(Comparator.comparingDouble(e -> mc.thePlayer.getDistanceToEntity(e)));
            target = (EntityLivingBase) targetList.get(0);
        }
    }

    public void render3D() {
        if (!targetEsp.getValue() || target == null) return;

        final float partialTicks = mc.timer.renderPartialTicks;

        EntityLivingBase player = (EntityLivingBase) target;

        final Color color = ColorManager.getColor();

        if (mc.getRenderManager() == null || player == null) return;

        final double x = player.prevPosX + (player.posX - player.prevPosX) * partialTicks - (mc.getRenderManager()).renderPosX;
        final double y = player.prevPosY + (player.posY - player.prevPosY) * partialTicks + Math.sin(System.currentTimeMillis() / 2E+2) + 1 - (mc.getRenderManager()).renderPosY;
        final double z = player.prevPosZ + (player.posZ - player.prevPosZ) * partialTicks - (mc.getRenderManager()).renderPosZ;

        GL11.glPushMatrix();
        GL11.glDisable(3553);
        GL11.glEnable(2848);
        GL11.glEnable(2832);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glHint(3154, 4354);
        GL11.glHint(3155, 4354);
        GL11.glHint(3153, 4354);
        GL11.glDepthMask(false);
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.0F);
        GL11.glShadeModel(GL11.GL_SMOOTH);
        GlStateManager.disableCull();
        GL11.glBegin(GL11.GL_TRIANGLE_STRIP);

        for (float i = 0; i <= Math.PI * 2 + ((Math.PI * 2) / 25); i += (float) ((Math.PI * 2) / 25)) {
            double vecX = x + 0.67 * Math.cos(i);
            double vecZ = z + 0.67 * Math.sin(i);

            RenderUtils.color(RenderUtils.withAlpha(color, (int) (255 * 0.25)));
            GL11.glVertex3d(vecX, y, vecZ);
        }

        for (float i = 0; i <= Math.PI * 2 + (Math.PI * 2) / 25; i += (Math.PI * 2) / 25) {
            double vecX = x + 0.67 * Math.cos(i);
            double vecZ = z + 0.67 * Math.sin(i);

            RenderUtils.color(RenderUtils.withAlpha(color, (int) (255 * 0.25)));
            GL11.glVertex3d(vecX, y, vecZ);

            RenderUtils.color(RenderUtils.withAlpha(color, 0));
            GL11.glVertex3d(vecX, y - Math.cos(System.currentTimeMillis() / 2E+2) / 2.0F, vecZ);
        }

        GL11.glEnd();
        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
        GlStateManager.enableCull();
        GL11.glDisable(2848);
        GL11.glDisable(2848);
        GL11.glEnable(2832);
        GL11.glEnable(3553);
        GL11.glPopMatrix();
        RenderUtils.color(ColorManager.getColor().getRGB());
    }
}
