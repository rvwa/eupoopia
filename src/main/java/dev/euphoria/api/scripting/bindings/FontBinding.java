package dev.euphoria.api.scripting.bindings;

import dev.euphoria.api.font.CustomFont;
import dev.euphoria.api.font.CustomFontRenderer;
import dev.euphoria.utils.misc.IMinecraft;
import dev.euphoria.utils.render.FontUtils;
import net.minecraft.client.gui.FontRenderer;

public class FontBinding implements IMinecraft {
    public CustomFontRenderer getCustomFont(String fontName, int fontSize) {
        return FontUtils.getFont(fontName, fontSize);
    }

    public FontRenderer getMinecraftFontRenderer() {
        return mc.fontRendererObj;
    }
}
