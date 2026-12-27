package dev.euphoria.api.anticheat.checks.player;

import dev.euphoria.api.anticheat.Check;
import dev.euphoria.api.anticheat.utils.AnticheatUtils;
import dev.euphoria.modules.impl.misc.AnticheatModule;
import dev.euphoria.utils.player.MoveUtils;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;

public class ScaffoldB extends Check {
    public ScaffoldB(AnticheatModule anticheat) {
        super("Scaffold (B)", anticheat);
    }

    @Override
    public void onBlock(BlockPos pos, IBlockState state) {
        if(!anticheat.isEnabled() || !anticheat.scaffoldCheck.getValue()) {
            return;
        }

        if(state.getBlock() instanceof BlockLiquid) {
            return;
        }


        mc.theWorld.playerEntities.forEach(player -> {
            if (player.hurtTime == 0) {
                if (player.getDistance(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) < 2) {
                    if (player.onGround) {
                        if (MoveUtils.getSpeedByEntity(player) > 0.1
                                && player.rotationPitch > 60
                                && player.sneakTicks < 2 && AnticheatUtils.checkDir(player)) {
                            flag(player, 1);
                        }
                    }
                }
            }
        });
    }
}

