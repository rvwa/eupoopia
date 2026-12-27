package dev.euphoria.api.gui;

import java.awt.*;

public final class GuiTheme {

    public static final Color ACCENT = new Color(189, 164, 189);
    public static final Color PANEL = new Color(29, 29, 29);
    public static final Color MODULE_BG = new Color(40, 40, 40);
    public static final Color MODULE_HOVER = new Color(29, 29, 29);
    public static final Color OVERLAY = new Color(0, 0, 0, 120);

    private GuiTheme() {
    }

    public static Color getAccent() {
        return ACCENT;
    }
}
