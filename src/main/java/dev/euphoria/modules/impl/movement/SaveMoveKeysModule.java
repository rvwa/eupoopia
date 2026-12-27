package dev.euphoria.modules.impl.movement;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public final class SaveMoveKeysModule extends Module {

    public SaveMoveKeysModule() {
        super("Save Move Keys", "Saves the move keys on gui close.", ModuleCategory.MOVEMENT);
    }

    private final NumberProperty minDelay = new NumberProperty("Min Delay", 0f, 0f, 500f, 1f);
    private final NumberProperty maxDelay = new NumberProperty("Max Delay", 0f, 0f, 500f, 1f);

    private boolean lastInScreen, toPress;
    private long startTime, delay;

    @Override
    public void onEnable() {
        lastInScreen = mc.currentScreen != null;
        toPress = false;
        startTime = 0L;
        delay = 0L;
    }

    @Override
    public void onDisable() {
        toPress = false;
    }

    private void clampSettings() {
        if (minDelay.getValue() > maxDelay.getValue()) {
            minDelay.setValue(maxDelay.getValue());
        }
    }

    private double randomBetween(float min, float max) {
        if (min >= max) return min;
        return min + (Math.random() * (max - min));
    }

    @EventHook
    public void onTick(ClientTickEvent event) {
        if (mc == null || mc.gameSettings == null) return;

        clampSettings();

        boolean curInScreen = mc.currentScreen != null;

        if (lastInScreen && !curInScreen && !toPress) {
            toPress = true;

            float min = minDelay.getValue().floatValue();
            float max = maxDelay.getValue().floatValue();

            if (max > 0) {
                delay = (long) randomBetween(min, max);
            } else {
                delay = 0;
            }
            startTime = System.currentTimeMillis();
        }

        if (toPress) {
            if (System.currentTimeMillis() - startTime >= delay) {

                KeyBinding[] bindings = new KeyBinding[] {
                        mc.gameSettings.keyBindForward,
                        mc.gameSettings.keyBindLeft,
                        mc.gameSettings.keyBindBack,
                        mc.gameSettings.keyBindRight,
                        mc.gameSettings.keyBindJump,
                        mc.gameSettings.keyBindSneak
                };

                for (KeyBinding binding : bindings) {
                    if (binding != null) {
                        boolean isPhysicallyPressed = Keyboard.isKeyDown(binding.getKeyCode());
                        binding.setPressed(isPhysicallyPressed);
                    }
                }

                toPress = false;
            }
        }

        lastInScreen = curInScreen;
    }
}
