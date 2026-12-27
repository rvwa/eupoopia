package dev.euphoria.utils.client;

import dev.euphoria.api.scripting.ScriptModule;
import net.minecraft.util.ChatComponentText;

import java.io.File;

import static dev.euphoria.utils.misc.IMinecraft.mc;

public class LoggingUtils {
    public static void sendChatMessage(String message) {
        if (mc.thePlayer != null) {
            String msg = "§dEuphoria §8» §7" + message;
            mc.thePlayer.addChatMessage(new ChatComponentText(msg));
        }
    }

    public static void sendScriptsError(String message, ScriptModule scriptFile) {
        sendChatMessage("§cSCRIPT ERROR §8» §f"
                + scriptFile.getFile().getName()
                + " §7- §c" + message);
    }
}
