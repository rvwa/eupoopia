package dev.euphoria.utils.client;

import dev.euphoria.Euphoria;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.List;
import java.util.function.Predicate;

import static java.util.Arrays.stream;
import static java.util.Locale.ROOT;

// pasted from morphine.one -> coded by <3 with river :3
public class ServerUtils {

    public static boolean checkHypixel() {
        if(Minecraft.getMinecraft().isSingleplayer()) return false;
        final String ip = Euphoria.INSTANCE.serverip;
        if (ip == null) return false;
        final boolean hasModifiedHosts = hasModifiedHosts("hypixel.net");
        final boolean result = !hasModifiedHosts && ip.contains("hypixel.net");
        return result;
    }

    static boolean hasModifiedHosts(String lookFor) {
        try {
            File hostsFile = new File(System.getenv("WinDir")
                    + "\\system32\\drivers\\etc\\hosts");
            BufferedReader reader = new BufferedReader(new FileReader(hostsFile));
            String ln;
            StringBuilder builder = new StringBuilder();
            while ((ln = reader.readLine()) != null) {
                builder.append(ln);
                if (!ln.startsWith("#") && ln.toLowerCase().contains(lookFor.toLowerCase())) return true;
            }
            return builder.toString().toLowerCase(ROOT).contains("hypixel");
        } catch (Exception exception) {
            exception.printStackTrace();
            return true;
        }
    }

    public static boolean isSkywars() {
        List<String> sidebar = getScoreboard();
        return sidebar != null && ((sidebar.size() > 0 && RenderUtils.stripColor(sidebar.get(0)).contains("SKYWARS")) || (sidebar.size() > 8 && RenderUtils.stripColor(sidebar.get(8)).contains("SkyWars")));
    }

    public static boolean isPit() {
        List<String> sidebar = getScoreboard();
        return sidebar != null && RenderUtils.stripColor(sidebar.get(0)).contains("THE HYPIXEL PIT");
    }

    public static List<String> getScoreboard() {
        List<String> sidebarLines = MinecraftUtils.getSidebarLines();
        if (sidebarLines.isEmpty()) {
            return null;
        }
        return sidebarLines;
    }

    public static HypixelGameMode getGameMode() {
        if(Minecraft.getMinecraft().isSingleplayer()) return HypixelGameMode.NONE;
        if(!checkHypixel()) return HypixelGameMode.NONE;
        final EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if(player == null) return HypixelGameMode.NONE;
        final ItemStack stack = player.inventory.mainInventory[4];
        if(stack != null) {
            if (EnumChatFormatting.getTextWithoutFormattingCodes(stack.getDisplayName())
                    .contains("Collectibles"));
        }
        // final String gamemodeName = stripFormatting(mc.theWorld.getScoreboard().getScoreObjectives().iterator().next().getDisplayName());

        return stream(HypixelGameMode.values()).filter(mode -> mode.matcher.test("gamemodeName")).findFirst().orElse(HypixelGameMode.OTHER);
    }

    public enum HypixelGameMode {
        SKYWARS(str -> str.equalsIgnoreCase("skywars")),
        BEDWARS(str -> str.equalsIgnoreCase("bed wars")),
        UHCCHAMPIONS(str -> str.equalsIgnoreCase("uhc champions")),
        ARCADEGAMES(str -> str.equalsIgnoreCase("arcade games")),
        DUELS(str -> str.equalsIgnoreCase("duels")),
        PIT(str -> isPit()),
        LOBBY(str -> false),
        OTHER(str -> false),
        NONE(str -> false);

        public Predicate<String> matcher;

        HypixelGameMode(Predicate<String> matcher) {
            this.matcher = matcher;
        }
    }
}
