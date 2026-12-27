package dev.euphoria.modules.impl.ghost;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.block.BlockAir;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.BlockPos;
import org.lwjgl.input.Keyboard;

public final class EagleModule extends Module {

    public EagleModule() {
        super("Eagle" , "Just like scaffold but legit and safe", ModuleCategory.GHOST);
    }

    private final NumberProperty delay = new NumberProperty("Delay", 50.0f, 0.0f, 200.0f, 10.0f);
    private final Property<Boolean> blockCheck = new Property<>("Block Check", true);
    private final Property<Boolean> dirCheck = new Property<>("Direction Check", false);

    private boolean wasOver = false;
    private long lastSneakTime = 0;

    @EventHook
    public void onTick(ClientTickEvent event) {

        if (!blockCheck.getValue() || (mc.thePlayer.getHeldItem() != null && mc.thePlayer.getHeldItem().getItem() instanceof ItemBlock) && !dirCheck.getValue() || mc.thePlayer.moveForward < 0) {
            if (mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 1, mc.thePlayer.posZ)).getBlock() instanceof BlockAir && mc.thePlayer.onGround) {
                mc.gameSettings.keyBindSneak.pressed = true;
                wasOver = true;

            } else if (mc.thePlayer.onGround) {
                if (wasOver) {
                    lastSneakTime = System.currentTimeMillis();
                }

                long currentTime = System.currentTimeMillis();
                long delayTime = delay.getValue().longValue();
                long randomizedDelay = (long) (delayTime * (Math.random() * 0.1 + 0.95));

                if (currentTime - lastSneakTime >= randomizedDelay) {
                    mc.gameSettings.keyBindSneak.pressed = Keyboard.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode());
                }

                wasOver = false;
            }
        } else {
            mc.gameSettings.keyBindSneak.pressed = Keyboard.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode());
        }
    }
}
