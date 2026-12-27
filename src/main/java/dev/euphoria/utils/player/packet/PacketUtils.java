package dev.euphoria.utils.player.packet;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.events.impl.client.PacketSendEvent;
import dev.euphoria.utils.misc.IMinecraft;
import dev.euphoria.utils.player.BlockUtils;
import dev.euphoria.utils.player.InventoryUtils;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S2FPacketSetSlot;

import java.util.Arrays;
import java.util.Objects;

public class PacketUtils implements IMinecraft {


    public static void sendPacket(Packet<?> p) {
        PacketSendEvent sendEvent = new PacketSendEvent(p);
        Euphoria.INSTANCE.getEventBus().post(sendEvent);
        if (sendEvent.isCancelled()) {
            return;
        }
        mc.getNetHandler().getNetworkManager().sendPacket(p);
    }

    public static void sendSilentPacket(final Packet<?> p) {
        PacketSendEvent sendEvent = new PacketSendEvent(p);
        Euphoria.INSTANCE.getEventBus().post(sendEvent);
        if (sendEvent.isCancelled()) {
            return;
        }
        mc.getNetHandler().getNetworkManager().sendSilentPacket(p);
    }

    public static void receivePacket(final Packet p) {
        PacketReceivedEvent sendEvent = new PacketReceivedEvent(p);
        Euphoria.INSTANCE.getEventBus().post(sendEvent);
        if (sendEvent.isCancelled()) {
            return;
        }
        mc.getNetHandler().getNetworkManager().receivePacket(p);
    }

    public static void receiveSilentPacket(final Packet p) {
        PacketReceivedEvent sendEvent = new PacketReceivedEvent(p);
        Euphoria.INSTANCE.getEventBus().post(sendEvent);
        if (sendEvent.isCancelled()) {
            return;
        }
        mc.getNetHandler().getNetworkManager().receiveUnregisteredPacket(p);
    }

    public static boolean isClientPacket(final Packet<?> packet) {
        return Arrays.stream(PacketList.serverbound).anyMatch(clazz -> clazz == packet.getClass());
    }

    public static void queue(final Packet<?> packet) {
        if (packet == null) {
            System.out.println("Packet is null");
            return;
        }

        if (isClientPacket(packet)) {
            mc.getNetHandler().addToSendQueue(packet);
        } else {
            mc.getNetHandler().addToReceiveQueue(packet);
        }
    }

    public static void correctBlockCount(PacketReceivedEvent event) {
        if (mc.thePlayer == null) return;

        final Packet<?> packet = event.getPacket();

        if (packet instanceof S2FPacketSetSlot) {
            final S2FPacketSetSlot wrapper = ((S2FPacketSetSlot) packet);

            if (wrapper.item == null) {
                event.setCancelled(true);
            } else {
                try {
                    int slot = wrapper.windowId - 36;
                    if (slot < 0) return;
                    final ItemStack itemStack = mc.thePlayer.inventory.getStackInSlot(slot);
                    final Item item = wrapper.item.getItem();

                    if ((itemStack == null && wrapper.item.stackSize <= 6 && item instanceof ItemBlock && !BlockUtils.blacklist.contains(((ItemBlock) item).getBlock())) ||
                            itemStack != null && Math.abs(Objects.requireNonNull(itemStack).stackSize - wrapper.item.stackSize) <= 6 ||
                            wrapper.item == null) {
                        event.setCancelled(true);
                    }
                } catch (ArrayIndexOutOfBoundsException exception) {
                    exception.printStackTrace();
                }
            }
        }
    }

    public static class TimedPacket {
        private final Packet<?> packet;
        private final long time;

        public TimedPacket(final Packet<?> packet, final long time) {
            this.packet = packet;
            this.time = time;
        }

        public TimedPacket(final Packet<?> packet) {
            this.packet = packet;
            this.time = System.currentTimeMillis();
        }

        public Packet<?> getPacket() {
            return packet;
        }

        public long getTime() {
            return time;
        }
    }
}