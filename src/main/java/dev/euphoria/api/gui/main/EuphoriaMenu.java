package dev.euphoria.api.gui.main;

import dev.euphoria.Euphoria;
import dev.euphoria.api.gui.alt.EuphoriaAltMenu;
import dev.euphoria.api.gui.main.background.MenuButton;
import dev.euphoria.modules.impl.render.ClickGuiModule;
import dev.euphoria.utils.render.FontUtils;
import lombok.var;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GlStateManager;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class EuphoriaMenu extends GuiScreen {

    private final List<MenuButton> buttons = new ArrayList<>();

    private static final Color ERROR_COLOR = new Color(214, 64, 69);

    private float animX;
    private float animY;

    private ScaledResolution sr;

    private String currentLine;
    private boolean showError;

    private String[] lines = {
            "the edge you've been waiting for.",
            "not even billionaire can compete.",
            "watchdog? is that someone who will watch my dogs?",
            "optimized garbage collection.",
            "meow :3",
            "ring-0 river injected.",
            "bootstrapped uefi rat.",
    };

    private String[] errorLines = {
            "ERR: failed to load rat.dll (0x0000045A)",
            "WARNING: ring-0 driver rejected by signature check",
            "ERR: payload injection aborted, retrying in userland",
            "FATAL: kernel hook denied by anti-cheat heuristics",
            "ERR: could not establish handshake with c2.local",
            "WARNING: uefi bootkit checksum mismatch, ignoring",
            "ERR: ratatouille.exe stopped responding",
    };

    @Override
    public void initGui() {

        if (Euphoria.INSTANCE.getRpcManager() != null) Euphoria.INSTANCE.getRpcManager().updateStatus("Main Menu", "idle...");

        // lines

        Random rng = new Random();

        showError = rng.nextFloat() < 0.067f;

        currentLine = showError
                ? errorLines[rng.nextInt(errorLines.length)]
                : lines[rng.nextInt(lines.length)];

        // buttons

        buttons.clear();

        buttons.add(new MenuButton("Singleplayer", () -> mc.displayGuiScreen(new GuiSelectWorld(this))));
        buttons.add(new MenuButton("Multiplayer", () -> mc.displayGuiScreen(new GuiMultiplayer(this))));
        buttons.add(new MenuButton("Settings", () -> mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings))));
        buttons.add(new MenuButton("Click Gui", () -> Euphoria.INSTANCE
                .getModuleManager()
                .getModule(ClickGuiModule.class)
                .toggle()));
        buttons.add(new MenuButton("Accounts", () -> mc.displayGuiScreen(new EuphoriaAltMenu())));
        buttons.add(new MenuButton("Exit", () -> mc.shutdown()));

        if (sr == null) sr = new ScaledResolution(mc);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {

        sr = new ScaledResolution(mc);

        // background + the global corner toggle button now both come from
        // GuiScreen#drawDefaultBackground (patched), same as every other screen
        this.drawDefaultBackground();

        float w = sr.getScaledWidth();
        float h = sr.getScaledHeight();

        float mx = (mouseX - w / 2f) * 0.01f;
        float my = (mouseY - h / 2f) * 0.01f;

        animX += (mx - animX) * 0.05f;
        animY += (my - animY) * 0.05f;

        float center = w / 2;

        drawContent(w, h, mouseX, mouseY, center);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawContent(float w, float h, float mouseX, float mouseY, float center) {

        var font = FontUtils.getScaledFont("sf", 18, (float) sr.getScaleFactor() / 2);
        var font2 = FontUtils.getScaledFont("sf", 18, (float) sr.getScaleFactor() / 2);

        if (font == null || font2 == null) return;

        GlStateManager.pushMatrix();
        GlStateManager.translate(animX, animY, 0);

        font.drawCenteredString("euphoria.rip", center, h / 3 - 76, new Color(189, 164, 189).getRGB());

        drawButtons(center, h / 3 - 30, mouseX, mouseY);

        GlStateManager.popMatrix();

        font2.drawString("euphoria " + Euphoria.VERSION, 4, h - font2.getHeight() - 4, new Color(196, 199, 199, 70).getRGB());

        String text = "brought to you by: shxzu, nazuna, river and puhfy";

        font2.drawString(text, (float) width - font2.getStringWidth(text) - 4, h - font2.getHeight() - 4, new Color(196, 199, 199, 70).getRGB());

        int lineColor = showError
                ? new Color(ERROR_COLOR.getRed(), ERROR_COLOR.getGreen(), ERROR_COLOR.getBlue(), 160).getRGB()
                : new Color(189, 164, 189, 70).getRGB();

        font2.drawCenteredString(currentLine, center, h / 3 + font2.getHeight() + 8, lineColor);
    }

    private void drawButtons(float center, float y, float mx, float my) {

        int spacing = 24;

        drawRow(new MenuButton[]{buttons.get(0), buttons.get(1)}, center, y, spacing, mx, my);

        drawRow(new MenuButton[]{buttons.get(2), buttons.get(3), buttons.get(4), buttons.get(5)}, center, y + 26, spacing, mx, my);
    }

    private void drawRow(MenuButton[] row, float center, float y, float gap, float mx, float my) {

        var font = FontUtils.getScaledFont("sf", 18, (float) sr.getScaleFactor() / 2);

        if (font == null) return;

        float total = 0;

        for (int i = 0; i < row.length; i++) {
            total += font.getStringWidth(row[i].label);
            if (i != row.length - 1) total += gap;
        }

        float x = center - total / 2;

        for (MenuButton b : row) {

            float textWidth = font.getStringWidth(b.label);
            float textHeight = font.getStringHeight(b.label);

            b.layout(x, y, textWidth, textHeight);
            b.updateHover(mx, my);
            b.renderBox();

            font.drawString(b.label, x, y, b.getTextColor());

            x += textWidth + gap;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0) {
            for (MenuButton button : buttons) {
                if (button.isHovered(mouseX, mouseY)) {
                    button.mouseClicked();
                    return;
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }
}