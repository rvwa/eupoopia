package dev.euphoria.api.scripting.bindings;

import dev.euphoria.Euphoria;
import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.impl.combat.KillAuraModule;
import dev.euphoria.utils.client.TimerUtils;
import dev.euphoria.utils.misc.IMinecraft;
import dev.euphoria.utils.misc.tuples.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.awt.*;

public class ClientBinding implements IMinecraft {
    public String getClientVersion() {
        return Euphoria.VERSION;
    }

    public TimerUtils createTimer() {
        return new TimerUtils();
    }

    public void sendClientMessage(String text) {
        Euphoria.sendChatMessage(text);
    }

    public float fps() {
        return Minecraft.getDebugFPS();
    }

    public EntityLivingBase getAuraTarget() {
        return KillAuraModule.target;
    }

    public Pair<Color, Color> getClientColors() {
        return ColorManager.getColors();
    }

    public boolean leftMouseButtonDown() {
        return Mouse.isButtonDown(0);
    }

    public boolean rightMouseButtonDown() {
        return Mouse.isButtonDown(1);
    }

    public boolean isKeyDown(int key) {
        return Keyboard.isCreated() && Keyboard.isKeyDown(key);
    }

    public Module getModule(String moduleName) {
        Module module = Euphoria.INSTANCE.getModuleManager().getModule(moduleName);
        if(module != null) {
            return module;
        } else {
            throw new NullPointerException("Module " + moduleName + " does not exist.");
        }
    }
}
