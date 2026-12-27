package dev.euphoria.api.scripting.bindings;

import dev.euphoria.api.scripting.objects.ScriptPlayerCapabilites;
import dev.euphoria.utils.misc.IMinecraft;
import dev.euphoria.utils.player.MoveUtils;
import dev.euphoria.utils.player.packet.PacketUtils;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.*;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

import java.util.Arrays;
import java.util.UUID;

public class PlayerBinding implements IMinecraft {

    //
    //   FUNCTIONS
    //

    public void respawn() {
        mc.thePlayer.respawnPlayer();
    }

    public void swingItem() {
        mc.thePlayer.swingItem();
    }

    public void setPitch(double pitch) {
        mc.thePlayer.rotationPitch = (float) pitch;
    }

    public void setYaw(double yaw) {
        mc.thePlayer.rotationYaw = (float) yaw;
    }

    public void setMotionX(double x) {
        mc.thePlayer.motionZ = x;
    }

    public void setMotionY(double y) {
        mc.thePlayer.motionY = y;
    }

    public void setMotionZ(double z) {
        mc.thePlayer.motionZ = z;
    }

    public void setPosition(double x, double y, double z) {
        mc.thePlayer.setPosition(x, y, z);
    }

    public void jump() {
        mc.thePlayer.jump();
    }

    public void setSpeed(double speed) {
        MoveUtils.setSpeed(speed);
    }

    public void setSneaking(boolean state) {
        mc.thePlayer.setSneaking(state);
    }

    public void setSprinting(boolean state) {
        mc.thePlayer.setSprinting(state);
    }

    public void setFallDistance(double fallDistance) {
        mc.thePlayer.setFallDistance((float) fallDistance);
    }

    public void leftClick() {
        mc.clickMouse();
    }

    public void rightClick() {
        mc.rightClickMouse();
    }

    public void setHeldItemSlot(int slot) {
        mc.thePlayer.inventory.currentItem = slot;
    }

    public void sendMessage(String msg) {
        mc.thePlayer.sendChatMessage(msg);
    }


    //
    //   BOOLEANS
    //
    public boolean collidedHorizontally() {
        return mc.thePlayer.isCollidedHorizontally;
    }

    public boolean collidedVertically() {
        return mc.thePlayer.isCollidedVertically;
    }

    public boolean collided() {
        return mc.thePlayer.isCollided;
    }

    public boolean moving() {
        return MoveUtils.isMoving();
    }

    public boolean sneaking() {
        return mc.thePlayer.isSneaking();
    }

    public boolean sprinting() {
        return mc.thePlayer.isSprinting();
    }

    public boolean eating() {
        return mc.thePlayer.isEating();
    }

    public boolean onGround() {
        return mc.thePlayer.onGround;
    }

    public boolean airBorne() {
        return mc.thePlayer.isAirBorne;
    }

    public boolean onLadder() {
        return mc.thePlayer.isOnLadder();
    }

    public boolean inWater() {
        return mc.thePlayer.isInWater();
    }

    public boolean inLava() {
        return mc.thePlayer.isInLava();
    }

    public boolean inWeb() {
        return mc.thePlayer.isInWeb;
    }

    public boolean inPortal() {
        return mc.thePlayer.inPortal;
    }

    public boolean usingItem() {
        return mc.thePlayer.isUsingItem();
    }

    public boolean burning() {
        return mc.thePlayer.isBurning();
    }

    public boolean dead() {
        return mc.thePlayer.isDead;
    }

    public boolean isPotionActive(int potionId) {
        return mc.thePlayer.isPotionActive(potionId);
    }

    public String name() {
        return mc.thePlayer.getName();
    }

    public int hurtTime() {
        return mc.thePlayer.hurtTime;
    }

    public int heldItemSlot() {
        return mc.thePlayer.inventory.currentItem;
    }

    public double ticksExisted() {
        return mc.thePlayer.ticksExisted;
    }

    public double fallDistance() {
        return mc.thePlayer.fallDistance;
    }

    public double health() {
        return mc.thePlayer.getHealth();
    }

    public double maxHealth() {
        return mc.thePlayer.getMaxHealth();
    }

    public double armorValue() {
        return mc.thePlayer.getTotalArmorValue();
    }

    public double hunger() {
        return mc.thePlayer.getFoodStats().getFoodLevel();
    }

    public double absorption() {
        return mc.thePlayer.getAbsorptionAmount();
    }

    public double pitch() {
        return mc.thePlayer.rotationPitch;
    }

    public double yaw() {
        return mc.thePlayer.rotationYaw;
    }

    public double x() {
        return mc.thePlayer.posX;
    }

    public double y() {
        return mc.thePlayer.posY;
    }

    public double z() {
        return mc.thePlayer.posZ;
    }

    public double prevX() {
        return mc.thePlayer.prevPosX;
    }

    public double prevY() {
        return mc.thePlayer.prevPosY;
    }

    public double prevZ() {
        return mc.thePlayer.prevPosZ;
    }

    public double motionX() {
        return mc.thePlayer.motionX;
    }

    public double motionY() {
        return mc.thePlayer.motionY;
    }

    public double motionZ() {
        return mc.thePlayer.motionZ;
    }

    public double speed() {
        return MoveUtils.getSpeed();
    }

    public double timerSpeed() {
        return mc.timer.timerSpeed;
    }

    public double getBaseMoveSpeed() {
        return MoveUtils.getBaseMoveSpeed();
    }
    public ItemStack getInventorySlot(int slot) {
        return mc.thePlayer.inventoryContainer.getSlot(slot).getStack();
    }

    public String getServerIP() {
        return mc.isSingleplayer()
                || mc.getCurrentServerData() == null
                ? "singleplayer" : mc.getCurrentServerData().serverIP;
    }

    public void sendPacket(int integer, Object... args) {
        Packet<?> packet = null;

        switch (integer) {
            case 36:
                packet = new C0APacketAnimation();
                break;

            case 37: {
                int id = (int) args[0];
                C0BPacketEntityAction.Action[] values = C0BPacketEntityAction.Action.values();

                C0BPacketEntityAction.Action c0bAction =
                        (id >= 0 && id < values.length) ? values[id] : null;

                packet = new C0BPacketEntityAction(mc.thePlayer, c0bAction);
                break;
            }

            case 38:
                packet = new C0CPacketInput(
                        (float) args[0],
                        (float) args[1],
                        (boolean) args[2],
                        (boolean) args[3]
                );
                break;

            case 39:
                packet = new C0DPacketCloseWindow((int) args[0]);
                break;

            case 5:
                packet = new C0FPacketConfirmTransaction(
                        (int) args[0],
                        (short) args[1],
                        (boolean) args[2]
                );
                break;

            case 6:
                packet = new C00PacketKeepAlive((int) args[0]);
                break;

            case 8: {
                int id = (int) args[1];
                C02PacketUseEntity.Action[] values = C02PacketUseEntity.Action.values();

                C02PacketUseEntity.Action c02Action =
                        (id >= 0 && id < values.length) ? values[id] : null;

                packet = new C02PacketUseEntity((Entity) args[0], c02Action);
                break;
            }

            case 9:
                packet = new C03PacketPlayer((boolean) args[0]);
                break;

            case 10:
                packet = new C03PacketPlayer.C04PacketPlayerPosition(
                        (double) args[0],
                        (double) args[1],
                        (double) args[2],
                        (boolean) args[3]
                );
                break;

            case 11:
                packet = new C03PacketPlayer.C05PacketPlayerLook(
                        ((Double) args[0]).floatValue(),
                        ((Double) args[1]).floatValue(),
                        (boolean) args[2]
                );
                break;

            case 12:
                packet = new C03PacketPlayer.C06PacketPlayerPosLook(
                        (double) args[0],
                        (double) args[1],
                        (double) args[2],
                        ((Double) args[3]).floatValue(),
                        ((Double) args[4]).floatValue(),
                        (boolean) args[5]
                );
                break;

            case 13: {
                int actionId = (int) args[0];
                int facingId = (int) args[4];

                C07PacketPlayerDigging.Action[] actions = C07PacketPlayerDigging.Action.values();
                EnumFacing[] facings = EnumFacing.values();

                C07PacketPlayerDigging.Action c07Action =
                        (actionId >= 0 && actionId < actions.length) ? actions[actionId] : null;

                EnumFacing facing =
                        (facingId >= 0 && facingId < facings.length) ? facings[facingId] : null;

                packet = new C07PacketPlayerDigging(
                        c07Action,
                        new BlockPos((double) args[1], (double) args[2], (double) args[3]),
                        facing
                );
                break;
            }

            case 14:
                packet = new C08PacketPlayerBlockPlacement(
                        new BlockPos((double) args[0], (double) args[1], (double) args[2]),
                        (int) args[3],
                        (ItemStack) args[4],
                        ((Double) args[5]).floatValue(),
                        ((Double) args[6]).floatValue(),
                        ((Double) args[7]).floatValue()
                );
                break;

            case 15:
                packet = new C09PacketHeldItemChange((int) args[0]);
                break;

            case 19:
                ScriptPlayerCapabilites abilities = (ScriptPlayerCapabilites) args[0];
                packet = new C13PacketPlayerAbilities(abilities.getActualAbilites());
                break;

            case 22: {
                int id = (int) args[0];
                C16PacketClientStatus.EnumState[] states = C16PacketClientStatus.EnumState.values();

                C16PacketClientStatus.EnumState state =
                        (id >= 0 && id < states.length) ? states[id] : null;

                packet = new C16PacketClientStatus(state);
                break;
            }

            case 24:
                packet = new C18PacketSpectate((UUID) args[0]);
                break;
        }

        if (packet != null) {
            PacketUtils.sendSilentPacket(packet);
        }
    }
}
