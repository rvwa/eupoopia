package dev.euphoria.modules.impl.player;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.MoveEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.player.StrafeEvent;
import dev.euphoria.api.events.impl.render.Render2DEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.RotationManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.movement.SpeedModule;
import dev.euphoria.utils.client.MathUtils;
import dev.euphoria.utils.client.TimerUtils;
import dev.euphoria.utils.misc.EnumFacingOffset;
import dev.euphoria.utils.player.*;
import dev.euphoria.utils.player.packet.PacketUtils;
import dev.euphoria.utils.render.notifications.NotificationType;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.block.BlockAir;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.util.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.util.vector.Vector2f;

public final class ScaffoldModule extends Module {

    public ScaffoldModule() {
        super("Scaffold", "Builds a bridge underneath you", ModuleCategory.PLAYER);
    }

    private static final ModeProperty<Mode> mode = new ModeProperty<>("Mode", Mode.NORMAL);
    private static final ModeProperty<Rotations> rotations = new ModeProperty<>("Rotations", Rotations.NORMAL, () -> mode.getValue() != Mode.SLOW_TELLY && mode.getValue() != Mode.FAST_TELLY && mode.getValue() != Mode.HYPIXEL);
    public static final ModeProperty<SearchAlgorithm> searchAlgorithm = new ModeProperty<>("Search Algorithm", SearchAlgorithm.NORMAL);
    private final NumberProperty minRotationSpeed = new NumberProperty("Min Rotation Speed", 5, 0, 10, 1);
    private final NumberProperty maxRotationSpeed = new NumberProperty("Max Rotation Speed", 8, 0, 10, 1);
    private final ModeProperty<RayCast> rayCast = new ModeProperty<>("Ray Cast", RayCast.NORMAL);
    private final NumberProperty placeDelay = new NumberProperty("Place Delay", 0, 0, 10, 1);
    public Property<Boolean> packetSwing = new Property<>("Packet Swing", false, () -> rayCast.getValue() != RayCast.STRICT);
    private static final ModeProperty<SprintMode> sprintMode = new ModeProperty<>("Sprint Mode", SprintMode.NONE);
    private static final ModeProperty<TowerMode> towerMode = new ModeProperty<>("Tower Mode", TowerMode.NONE);
    private static final Property<Boolean> towerMove = new Property<>("Tower Move", true, () -> towerMode.getValue() != TowerMode.NONE);
    public static Property<Boolean> moveFix = new Property<>("Move Fix", true);
    public static Property<Boolean> autoJump = new Property<>("Auto Jump", false);
    public static Property<Boolean> keepY = new Property<>("Keep Y", false, autoJump::getValue);
    private static final Property<Boolean> sneak = new Property<>("Sneak", false);
    private final NumberProperty sneakEvery = new NumberProperty("Sneak Every", 1, 0, 10, 1, sneak::getValue);
    private static final Property<Boolean> safeWalk = new Property<>("Safe Walk", false);
    private static final Property<Boolean> safeWalkOnAir = new Property<>("Safe Walk On Air", false, safeWalk::getValue);
    private final NumberProperty expand = new NumberProperty("Expand", 0, 0, 4, 1);
    private static final ModeProperty<BlockCounter> blockCounter = new ModeProperty<>("Block Counter", BlockCounter.NONE);

    public enum Mode {
        NORMAL("Normal"), HYPIXEL("Hypixel"), SLOW_TELLY("Slow Telly"),
        FAST_TELLY("Fast Telly"), BREEZILY("Breezily"), GOD_BRIDGE("God Bridge");
        public final String name;

        Mode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    public enum Rotations {
        NORMAL("Normal"), STATIC_YAW("Static Yaw");
        public final String name;

        Rotations(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    public enum SprintMode {
        VANILLA("Vanilla"), LEGIT("Legit"), NONE("None");
        public final String name;

        SprintMode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    public enum TowerMode {
        VANILLA("Vanilla"), MATRIX("Matrix"), NCP("NCP"), NONE("None");
        public final String name;

        TowerMode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    public enum RayCast {
        NONE("None"), NORMAL("Normal"), STRICT("Strict");
        public final String name;

        RayCast(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    public enum SearchAlgorithm {
        NORMAL("Normal"), SECONDARY("Secondary");
        public final String name;

        SearchAlgorithm(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    public enum BlockCounter {
        BAR("Bar"), SIMPLE("Simple"), EUPHORIA("Euphoria"), NONE("None");
        public final String name;

        BlockCounter(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    private final TimerUtils delayTimer = new TimerUtils();
    private Vec3 targetBlock;
    private EnumFacingOffset enumFacing;
    public Vec3i offset = new Vec3i(0, 0, 0);
    private BlockPos blockFace;
    private float targetYaw, targetPitch, yawDrift, pitchDrift;
    @Getter
    @Setter
    private int ticksOnAir;
    public double startY;
    private boolean canPlace;
    private int directionalChange;
    private int blockCount;
    private float rotSpeed;
    private boolean overrided;
    public int recursions, recursion;
    private boolean stop;
    private int blocksPlaced;
    private float counterAlpha = 0f;
    private long lastRenderTime = -1L;
    private int initialBlockCount;

    @EventHook
    public void onMotion(MotionEvent event) {
        if (!event.isPre()) return;
        this.offset = new Vec3i(0, 0, 0);
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        resetBinds(false, false, true, true, false, false);

        setSuffix(mode.getValue().toString());

        if (safeWalk.getValue()) {
            mc.thePlayer.safeWalk = safeWalkOnAir.getValue() || mc.thePlayer.onGround;
        }

        sprint();
        sneak();
        tower();

        for (recursion = 0; recursion <= recursions; recursion++) {
            if (!overrided) {
                this.rotSpeed = (float) MathUtils.getRandom(this.minRotationSpeed.getValue(), this.maxRotationSpeed.getValue());
            }

            if (expand.getValue().intValue() != 0) {
                double direction = MoveUtils.direction(mc.thePlayer.rotationYaw,
                        mc.gameSettings.keyBindForward.isKeyDown() ? 1 : mc.gameSettings.keyBindBack.isKeyDown() ? -1 : 0,
                        mc.gameSettings.keyBindRight.isKeyDown() ? -1 : mc.gameSettings.keyBindLeft.isKeyDown() ? 1 : 0);

                for (int range = 0; range <= expand.getValue().intValue(); range++) {
                    if (BlockUtils.blockAheadOfPlayer(range, this.offset.getY() - 0.5) instanceof BlockAir) {
                        this.offset = this.offset.add(new Vec3i(
                                (int) (-Math.sin(direction) * (range + 1)), 0,
                                (int) (Math.cos(direction) * (range + 1))));
                        break;
                    }
                }
            }

            final boolean sameY = ((keepY.getValue() ||
                    Euphoria.INSTANCE.getModuleManager().getModule(SpeedModule.class).isEnabled()
                            && !mc.gameSettings.keyBindJump.isKeyDown()) && MoveUtils.isMoving());

            final int blockSlot = BlockUtils.findBlock();
            if (blockSlot == -1) {
                Euphoria.INSTANCE.getNotificationManager().pop(getLabel(), "Disabled due to no blocks", NotificationType.ERROR);
                this.toggle();
                return;
            }

            mc.thePlayer.inventory.currentItem = blockSlot;

            if (ScaffoldUtils.doesNotContainBlock(offset, 1) && (!sameY ||
                    (ScaffoldUtils.doesNotContainBlock(offset, 2)
                            && ScaffoldUtils.doesNotContainBlock(offset, 3)
                            && ScaffoldUtils.doesNotContainBlock(offset, 4)))) {
                ticksOnAir++;
            } else {
                ticksOnAir = 0;
            }

            canPlace = mc.thePlayer.inventory.currentItem == blockSlot
                    && ticksOnAir > 0
                    && delayTimer.hasTimeElapsed(placeDelay.getValue().longValue() * 20);

            targetBlock = PlayerUtils.getPlacePossibility(offset.getX(), offset.getY(), offset.getZ(), sameY ? (int) Math.floor(startY) : null);
            if (targetBlock == null) return;

            enumFacing = PlayerUtils.getEnumFacing(targetBlock, offset.getY() < 0);
            if (enumFacing == null) return;

            final BlockPos position = new BlockPos(targetBlock.xCoord, targetBlock.yCoord, targetBlock.zCoord);
            blockFace = position.add(enumFacing.getOffset().xCoord, enumFacing.getOffset().yCoord, enumFacing.getOffset().zCoord);

            if (blockFace == null || enumFacing.getEnumFacing() == null) return;

            this.doRotations();

            if (targetBlock == null || enumFacing == null || blockFace == null) return;

            if (startY - 1 != Math.floor(targetBlock.yCoord) && sameY) return;

            if (mc.thePlayer.inventory.getCurrentItem() == null ||
                    !(mc.thePlayer.inventory.getCurrentItem().getItem() instanceof net.minecraft.item.ItemBlock))
                return;

            if (canPlace && (RaytraceUtils.overBlock(enumFacing.getEnumFacing(), blockFace,
                    rayCast.getValue() == RayCast.STRICT) || rayCast.getValue() == RayCast.NONE)) {
                this.place();
                ticksOnAir = 0;
            }

            if (mc.gameSettings.keyBindJump.isKeyDown() && mc.thePlayer.posY % 1 > 0.5) {
                startY = Math.floor(mc.thePlayer.posY);
            }

            if ((mc.thePlayer.posY < startY || mc.thePlayer.onGround) && !MoveUtils.isMoving()) {
                startY = Math.floor(mc.thePlayer.posY);
            }
        }
    }

    @EventHook
    public void onStrafe(StrafeEvent event) {
        if (!moveFix.getValue()) MoveUtils.useDiagonalSpeed();
        if (!mc.gameSettings.keyBindJump.isPressed()) {
            this.jump();
            if (mode.getValue() == Mode.GOD_BRIDGE && !autoJump.getValue()) {
                if (blocksPlaced >= 8) {
                    if (mc.thePlayer.onGround) mc.thePlayer.jump();
                    blocksPlaced = 0;
                }
            }
        }
    }

    @EventHook
    public void onMove(MoveEvent event) {
        if (stop) {
            event.setForward(0);
            event.setStrafe(0);
            event.setJump(false);
        }
    }

    @EventHook
    public void onRender2D(Render2DEvent event) {
        renderBlockCounter();
    }

    @Override
    public void onEnable() {
        if (mc.thePlayer != null) {
            counterAlpha = 0f;
            targetYaw = mc.thePlayer.rotationYaw - 180;
            targetPitch = 90;
            pitchDrift = (float) ((Math.random() - 0.5) * (Math.random() - 0.5) * 10);
            yawDrift = (float) ((Math.random() - 0.5) * (Math.random() - 0.5) * 10);
            startY = Math.floor(mc.thePlayer.posY);
            targetBlock = null;
            overrided = false;
            recursions = 0;
            this.initialBlockCount = ScaffoldUtils.countBlocks();
        }
        lastRenderTime = -1L;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        if (mc.thePlayer != null) {
            mc.thePlayer.safeWalk = false;
            mc.timer.timerSpeed = 1.0f;
            overrided = false;
            stop = false;
            blocksPlaced = 0;
            blockCount = 0;
            initialBlockCount = 0;
        }
        resetBinds();
        super.onDisable();
    }

    private void renderBlockCounter() {
        if (blockCounter.getValue() == BlockCounter.NONE) {
            counterAlpha = 0f;
            lastRenderTime = -1L;
            return;
        }

        long now = System.currentTimeMillis();
        float delta = lastRenderTime < 0 ? 0f : (now - lastRenderTime) / 1000f;
        lastRenderTime = now;

        counterAlpha += ((isEnabled() ? 1f : 0f) - counterAlpha) * Math.min(1f, 4f * delta);

        if (counterAlpha < 0.01f) {
            if (!isEnabled()) blockCount = 0;
            return;
        }

        blockCount = ScaffoldUtils.countBlocks();

        ScaffoldUtils.renderBlockCounter(blockCounter.getValue().name, counterAlpha, blockCount, initialBlockCount);
    }

    public void resetBinds() {
        resetBinds(true, true, true, true, true, true);
    }

    public void resetBinds(boolean sneak, boolean jump, boolean right, boolean left, boolean forward, boolean back) {
        if (sneak)
            mc.gameSettings.keyBindSneak.setPressed(Keyboard.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode()));
        if (jump) mc.gameSettings.keyBindJump.setPressed(Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode()));
        if (right)
            mc.gameSettings.keyBindRight.setPressed(Keyboard.isKeyDown(mc.gameSettings.keyBindRight.getKeyCode()));
        if (left) mc.gameSettings.keyBindLeft.setPressed(Keyboard.isKeyDown(mc.gameSettings.keyBindLeft.getKeyCode()));
        if (forward)
            mc.gameSettings.keyBindForward.setPressed(Keyboard.isKeyDown(mc.gameSettings.keyBindForward.getKeyCode()));
        if (back) mc.gameSettings.keyBindBack.setPressed(Keyboard.isKeyDown(mc.gameSettings.keyBindBack.getKeyCode()));
    }

    public void doRotations() {
        RotationManager.MovementFix movementFix = moveFix.getValue()
                ? RotationManager.MovementFix.NORMAL
                : RotationManager.MovementFix.OFF;

        float[] target = {targetYaw, targetPitch};

        switch (mode.getValue()) {
            case NORMAL:
                mc.entityRenderer.getMouseOver(1);
                if (canPlace && !mc.gameSettings.keyBindPickBlock.isKeyDown()) {
                    if (mc.objectMouseOver.sideHit != enumFacing.getEnumFacing() || !mc.objectMouseOver.getBlockPos().equals(blockFace)) {
                        ScaffoldUtils.computeNormalRotations(blockFace, enumFacing, target, new float[]{yawDrift, pitchDrift},
                                searchAlgorithm.getValue(), rayCast.getValue() == RayCast.STRICT);
                        if (rotations.getValue() == Rotations.STATIC_YAW) {
                            target[0] = mc.thePlayer.rotationYaw - 180;
                        }
                    }
                }
                break;
            case GOD_BRIDGE:
                mc.entityRenderer.getMouseOver(1);
                if (canPlace && !mc.gameSettings.keyBindPickBlock.isKeyDown()) {
                    if (mc.objectMouseOver.sideHit != enumFacing.getEnumFacing() || !mc.objectMouseOver.getBlockPos().equals(blockFace)) {
                        ScaffoldUtils.computeNormalRotations(blockFace, enumFacing, target, new float[]{yawDrift, pitchDrift},
                                searchAlgorithm.getValue(), rayCast.getValue() == RayCast.STRICT);
                    }
                }
                directionalChange++;
                if (Math.abs(MathHelper.wrapAngleTo180_double(target[0] - RotationManager.lastServerRotations.getX())) > 10) {
                    directionalChange = (int) (Math.random() * 4);
                    yawDrift = (float) (Math.random() - 0.5) / 10f;
                    pitchDrift = (float) (Math.random() - 0.5) / 10f;
                }

                if (Math.random() > 0.99) {
                    yawDrift = (float) (Math.random() - 0.5) / 10f;
                    pitchDrift = (float) (Math.random() - 0.5) / 10f;
                }

                mc.gameSettings.keyBindSneak.setPressed(directionalChange <= 10);
                break;

            case BREEZILY:
                if (canPlace) {
                    if (enumFacing.getEnumFacing() == EnumFacing.UP) {
                        target[1] = 90;
                    } else {
                        target[0] = (float) ((Math.toDegrees(Math.atan2(
                                enumFacing.getOffset().zCoord, enumFacing.getOffset().xCoord)) % 360) - 90) + yawDrift;
                        target[1] = 80 + pitchDrift;
                    }
                } else if (Math.random() > 0.99 || targetPitch % 90 == 0) {
                    yawDrift = (float) (Math.random() - 0.5);
                    pitchDrift = (float) (Math.random() - 0.5);
                }

                if (mc.gameSettings.keyBindForward.isKeyDown() && !mc.gameSettings.keyBindJump.isKeyDown()) {
                    double off = 0, speed = 0;
                    switch (mc.thePlayer.getHorizontalFacing()) {
                        case NORTH:
                            off = mc.thePlayer.posX - Math.floor(mc.thePlayer.posX);
                            speed = mc.thePlayer.motionZ;
                            break;
                        case EAST:
                            off = mc.thePlayer.posZ - Math.floor(mc.thePlayer.posZ);
                            speed = mc.thePlayer.motionX;
                            break;
                        case SOUTH:
                            off = 1 - (mc.thePlayer.posX - Math.floor(mc.thePlayer.posX));
                            speed = mc.thePlayer.motionZ;
                            break;
                        case WEST:
                            off = 1 - (mc.thePlayer.posZ - Math.floor(mc.thePlayer.posZ));
                            speed = mc.thePlayer.motionX;
                            break;
                        default:
                            break;
                    }
                    speed = Math.abs(speed);

                    if (!(speed < 0.086 && Math.abs(off - 0.5) < 0.4 && placeDelay.getValue().intValue() <= 1)) {
                        if (off < 0.5 + ((Math.random() - 0.5) / 10)) {
                            mc.gameSettings.keyBindLeft.setPressed(false);
                            mc.gameSettings.keyBindRight.setPressed(true);
                        } else {
                            mc.gameSettings.keyBindRight.setPressed(false);
                            mc.gameSettings.keyBindLeft.setPressed(true);
                        }
                    }
                }
                break;

            case SLOW_TELLY:
                if (recursion == 0) {
                    if (mc.thePlayer.offGroundTicks <= 9 && mc.thePlayer.offGroundTicks > 3) {
                        mc.entityRenderer.getMouseOver(1);
                        if (canPlace && !mc.gameSettings.keyBindPickBlock.isKeyDown()) {
                            if (mc.objectMouseOver.sideHit != enumFacing.getEnumFacing() || !mc.objectMouseOver.getBlockPos().equals(blockFace)) {
                                ScaffoldUtils.computeNormalRotations(blockFace, enumFacing, target, new float[]{yawDrift, pitchDrift},
                                        searchAlgorithm.getValue(), rayCast.getValue() == RayCast.STRICT);
                            }
                        }
                    } else {
                        target[0] = mc.thePlayer.rotationYaw;
                        target[1] = mc.thePlayer.rotationPitch;
                        canPlace = false;
                    }
                }
                break;

            case FAST_TELLY:
                if (recursion == 0) {
                    mc.entityRenderer.getMouseOver(1);
                    if (mc.thePlayer.hurtTime == 0 && mc.thePlayer.onGround) {
                        target[0] = (float) Math.toDegrees(MoveUtils.direction());
                    }
                    if (mc.thePlayer.onGround && MoveUtils.isMoving()) {
                        target[0] = mc.thePlayer.rotationYaw;
                    } else if (canPlace && !mc.gameSettings.keyBindPickBlock.isKeyDown()) {
                        if (mc.objectMouseOver.sideHit != enumFacing.getEnumFacing() || !mc.objectMouseOver.getBlockPos().equals(blockFace)) {
                            ScaffoldUtils.computeNormalRotations(blockFace, enumFacing, target, new float[]{yawDrift, pitchDrift},
                                    searchAlgorithm.getValue(), rayCast.getValue() == RayCast.STRICT);
                        }
                    }
                }
                break;

            case HYPIXEL:
                overrided = true;
                boolean diagonal = RotationUtils.getMovementYaw() % 90.0f > 10.0f && RotationUtils.getMovementYaw() % 90.0f < 80.0f;
                if (recursion == 0) {
                    mc.entityRenderer.getMouseOver(1);
                    if (mc.thePlayer.onGround && MoveUtils.isMoving()) {
                        rotSpeed = 10f;
                        target[0] = mc.thePlayer.rotationYaw;
                        canPlace = false;
                    } else if (canPlace && !mc.gameSettings.keyBindPickBlock.isKeyDown()) {
                        if (mc.objectMouseOver.sideHit != enumFacing.getEnumFacing() || !mc.objectMouseOver.getBlockPos().equals(blockFace)) {
                            rotSpeed = diagonal ? 2f : 1.8f;
                            if (mc.gameSettings.keyBindJump.isKeyDown()) {
                                mc.gameSettings.keyBindSneak.setPressed(ScaffoldUtils.lumieHasALongDih());
                            } else if (mc.gameSettings.keyBindSneak.isPressed()) {
                                mc.gameSettings.keyBindSneak.setPressed(false);
                            }
                            ScaffoldUtils.computeNormalRotations(blockFace, enumFacing, target, new float[]{yawDrift, pitchDrift},
                                    searchAlgorithm.getValue(), rayCast.getValue() == RayCast.STRICT);
                            canPlace = true;
                        }
                    }
                }
                break;
        }

        targetYaw = target[0];
        targetPitch = target[1];

        if (rotSpeed != 0 && blockFace != null && enumFacing != null) {
            RotationManager.setRotations(new Vector2f(targetYaw, targetPitch), rotSpeed, movementFix);
        }
    }

    private void place() {
        Vec3 hitVec = ScaffoldUtils.computeHitVec(blockFace, enumFacing);
        if (rayCast.getValue() == RayCast.STRICT) {
            mc.rightClickMouse();
        } else {
            if (mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld,
                    mc.thePlayer.inventory.getCurrentItem(), blockFace, enumFacing.getEnumFacing(), hitVec)) {
                if (!packetSwing.getValue()) {
                    mc.thePlayer.swingItem();
                } else {
                    PacketUtils.sendPacket(new C0APacketAnimation());
                }
            }
        }
        blocksPlaced++;
        delayTimer.reset();
    }

    public void jump() {
        if (mc.gameSettings.keyBindJump.isKeyDown()) return;

        if (mode.getValue() == Mode.FAST_TELLY || mode.getValue() == Mode.SLOW_TELLY || mode.getValue() == Mode.HYPIXEL) {
            if (!autoJump.getValue()) autoJump.setValue(true);
        }

        if (keepY.getValue() && autoJump.getValue()) {
            if (mc.thePlayer.onGround && MoveUtils.isMoving() && mc.thePlayer.posY == startY) {
                handleJump();
            }
        }

        if (autoJump.getValue() && !keepY.getValue()) {
            if (mc.thePlayer.onGround && MoveUtils.isMoving()) {
                handleJump();
            }
        }
    }

    private void handleJump() {
        if (mode.getValue() == Mode.HYPIXEL && !(MoveUtils.getSpeed() <= 0.02) && mc.thePlayer.offGroundTicks >= 9)
            return;
        if (autoJump.getValue()) mc.thePlayer.jump();
    }

    private void sprint() {
        switch (sprintMode.getValue()) {
            case VANILLA:
                mc.thePlayer.setSprinting(MoveUtils.isMoving());
                break;
            case NONE:
                mc.gameSettings.keyBindSprint.setPressed(false);
                mc.thePlayer.setSprinting(false);
                break;
            default:
                break;
        }
    }

    private void sneak() {
        if (!sneak.getValue()) return;
        if (blocksPlaced >= sneakEvery.getValue().intValue() && !mc.gameSettings.keyBindSneak.isPressed()) {
            mc.gameSettings.keyBindSneak.setPressed(true);
            blocksPlaced = 0;
        } else {
            mc.gameSettings.keyBindSneak.setPressed(false);
        }
    }

    public void tower() {
        if (towerMode.getValue() == TowerMode.NONE || !mc.gameSettings.keyBindJump.isKeyDown()) return;
        if (!towerMove.getValue() && !MoveUtils.isMoving()) return;

        switch (towerMode.getValue()) {
            case NCP:
                if (mc.thePlayer.posY % 1.0D <= 0.00153598D) {
                    mc.thePlayer.setPosition(mc.thePlayer.posX, Math.floor(mc.thePlayer.posY), mc.thePlayer.posZ);
                    mc.thePlayer.motionY = 0.41998D;
                } else if (mc.thePlayer.posY % 1.0D < 0.1D && mc.thePlayer.onGround) {
                    mc.thePlayer.setPosition(mc.thePlayer.posX, Math.floor(mc.thePlayer.posY), mc.thePlayer.posZ);
                }
                break;
            case VANILLA:
                mc.gameSettings.keyBindJump.setPressed(MoveUtils.isMoving() && MoveUtils.isOnGround());
                break;
            default:
                break;
        }
    }
}