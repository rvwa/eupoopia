package dev.euphoria.api.anticheat;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.modules.impl.misc.AnticheatModule;
import dev.euphoria.utils.client.FriendUtils;
import dev.euphoria.utils.client.ServerUtils;
import dev.euphoria.utils.misc.IMinecraft;
import dev.euphoria.utils.player.PlayerUtils;
import dev.euphoria.utils.player.packet.PacketUtils;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.util.BlockPos;

import java.util.HashMap;
import java.util.UUID;

public class Check implements IMinecraft {
    protected AnticheatModule anticheat;
    public String checkName;
    public HashMap<UUID, Integer> flags = new HashMap<>();

    public Check(String checkName, AnticheatModule anticheat) {
        this.checkName = checkName;
        this.anticheat = anticheat;
    }

    public void flag(EntityPlayer player, int vl) {
        if(!anticheat.isEnabled()) return;

        boolean whitelistTeam = anticheat.whitelistTeam.getValue();
        if(whitelistTeam && PlayerUtils.isEntityTeamSameAsPlayer(player)) return;
        if (player == mc.thePlayer) return;
        if (FriendUtils.isFriend(player)) return;

        UUID playerId = player.getGameProfile().getId();
        int newflags = flags.getOrDefault(playerId, 0) + vl;
        flags.put(playerId, newflags);

        Euphoria.sendChatMessage(player.getDisplayName().getFormattedText() + " §7flagged §7for§c " + checkName);

        if (anticheat.autoWdr.getValue() && ServerUtils.checkHypixel()) {
            PacketUtils.sendSilentPacket(new C01PacketChatMessage("/wdr "
                    + player.getGameProfile().getName() + " cheating"));
        }
    }

    public void onPreUpdate() {}
    public void onPacket(Packet packet) {}
    public void onBlock(BlockPos pos, IBlockState state) {}
}
