package dev.euphoria.modules.impl.movement;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.block.BlockAir;
import net.minecraft.util.BlockPos;

public final class SafeWalkModule extends Module {

    public SafeWalkModule() {
        super("Safe Walk", "Makes you safely walk across edges", ModuleCategory.MOVEMENT);
    }

    @EventHook
    public void onTick(ClientTickEvent event) {
        if(mc.thePlayer == null) return;

        if (mc.gameSettings.keyBindJump.isKeyDown()) {
            mc.thePlayer.safeWalk = false;
            return;
        }

        if(!mc.thePlayer.onGround) {
            mc.thePlayer.safeWalk = true;
            return;
        }

        BlockPos below = new BlockPos(
                mc.thePlayer.posX,
                mc.thePlayer.posY - 1.0,
                mc.thePlayer.posZ
        );

        mc.thePlayer.safeWalk =
                mc.theWorld.getBlockState(below).getBlock()
                        instanceof BlockAir
        ;
    }

    @Override
    public void onDisable() {
        mc.thePlayer.safeWalk = false;
    }
}
