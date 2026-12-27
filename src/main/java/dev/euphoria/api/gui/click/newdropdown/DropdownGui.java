package dev.euphoria.api.gui.click.newdropdown;

import dev.euphoria.Euphoria;
import dev.euphoria.api.client.ClientSettings;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.modules.impl.render.ClickGuiModule;
import dev.euphoria.utils.misc.IMinecraft;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DropdownGui extends GuiScreen implements IMinecraft {

    private final List<CategoryComponent> categories = new ArrayList<>();

    public static final float BAR_Y = 12, CAT_GAP = 12, SLIDE_SPEED = 14f / 1000f, STAGGER = 0.12f, PADDING = 4;

    // Expansion stagger on open: expansion fires after slide reaches this threshold
    private static final float EXPAND_START = 0.80f, EXPAND_OPEN_SPEED = 10f / 1000f, EXPAND_OPEN_STAGGER = 0.18f;

    // slide animation: 0 = fully above screen, 1 = fully in place
    private float   slideAnim  = 0f;
    private boolean closing    = false;

    // per-category Y offsets set each frame — used by mouseClicked for hit-testing
    private float[] catYOffsets = new float[0];

    // open-sequence expansion stagger
    private float     openExpandAnim = 0f;
    private boolean[] savedExpansion = new boolean[0];
    private boolean[] autoExpanded   = new boolean[0];

    private final Minecraft mc = Minecraft.getMinecraft();
    private ClickGuiModule guiMod;

    CategoryComponent catComponent;

    @Override
    public void initGui() {
        if (guiMod == null) {
            guiMod = Euphoria.INSTANCE.getModuleManager().getModule(ClickGuiModule.class);
        }

        if (categories.isEmpty()) {
            for (ModuleCategory cat : ModuleCategory.values()) {
                if (cat == ModuleCategory.SCRIPTS) continue;

                catComponent = new CategoryComponent(cat);
                categories.add(catComponent);
            }
        }

        // All categories start collapsed; reset expandAnim so nothing lingers from last open
        for (CategoryComponent cat : categories) {
            cat.setExpanded(false);
            cat.setExpandAnim(0f);
        }

        // Load saved expansion targets from ClientSettings
        ClientSettings cs = Euphoria.INSTANCE.getClientSettings();
        savedExpansion = new boolean[categories.size()];
        autoExpanded   = new boolean[categories.size()];
        for (int i = 0; i < categories.size(); i++) {
            savedExpansion[i] = cs.getCategoryExpanded(categories.get(i).getCategory().getName());
        }

        catYOffsets    = new float[categories.size()];
        openExpandAnim = 0f;

        // Reset so slide-in plays every open
        slideAnim = 0f;
        closing   = false;

        layoutCategories();
        super.initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Background fades in/out with slideAnim — not affected by the slide offset

        Euphoria.INSTANCE.getEuphoriaBackground().render(mc, mouseX, mouseY, true, slideAnim);

        // Advance main slide animation
        float target = closing ? 0f : 1f;
        slideAnim += (target - slideAnim) * (1f - (float) Math.exp(-SLIDE_SPEED * RenderUtils.delta));

        if (closing && slideAnim < 0.1f) {
            mc.displayGuiScreen(null);
            return;
        }

        // Once the slide is mostly in, stagger-expand categories left→right per saved state
        if (!closing && slideAnim > EXPAND_START) {
            openExpandAnim += (1f - openExpandAnim) * (1f - (float) Math.exp(-EXPAND_OPEN_SPEED * RenderUtils.delta));
            for (int i = 0; i < categories.size(); i++) {
                if (!autoExpanded[i] && savedExpansion[i] && openExpandAnim > i * EXPAND_OPEN_STAGGER) {
                    categories.get(i).setExpanded(true);
                    autoExpanded[i] = true;
                }
            }
        }

        layoutCategories();

        int n = categories.size();
        for (int i = 0; i < n; i++) {
            CategoryComponent cat = categories.get(i);

            // On open:  left→right cascade  (staggerIdx = i)
            // On close: right→left cascade  (staggerIdx = n-1-i)
            int   staggerIdx = closing ? (n - 1 - i) : i;
            float start      = staggerIdx * STAGGER;
            // remap slideAnim [start, 1] → [0, 1];  naturally works for both
            // open (0→1) and close (1→0) directions
            float localAnim  = Math.max(0f, Math.min(1f, (slideAnim - start) / (1f - start)));

            float yOffset = (localAnim - 1f) * getFullPanelHeight();
            catYOffsets[i] = yOffset;

            GlStateManager.pushMatrix();
            GlStateManager.translate(0, yOffset, 0);

            cat.setWidth(140);
            cat.setHeight(16);
            // shift mouseY so hover detection lines up with translated position
            cat.draw(mouseX, (int) (mouseY - yOffset), yOffset);

            GlStateManager.popMatrix();
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    /**
     * Height of all slideable content — how far above screen the animation starts.
     * Uses the tallest possible category panel (all modules at full height + their settings).
     */
    public float getFullPanelHeight() {
        float maxHeight = 0;
        for (CategoryComponent cat : categories) {
            float total = 0;
            for (ModuleComponent mod : cat.getModules()) total += mod.getTotalHeight();
            maxHeight = Math.max(maxHeight, total);
        }
        return BAR_Y + 18 + maxHeight;
    }

    private void layoutCategories() {
        float totalWidth = 0;
        for (int i = 0; i < categories.size(); i++) {
            totalWidth += categories.get(i).getWidth();
            if (i < categories.size() - 1) totalWidth += CAT_GAP;
        }
        float curX = (width - totalWidth) / 2.0F;
        for (CategoryComponent cat : categories) {
            cat.setX(curX);
            cat.setY(BAR_Y);
            curX += cat.getWidth() + CAT_GAP;
        }
    }

    public void beginClose() {
        if (closing) return;
        closing = true;
        openExpandAnim = 0f;
        // Collapse all categories — their expandAnim animates to 0 while sliding up
        for (CategoryComponent cat : categories) {
            cat.setExpanded(false);
        }
    }

    public boolean isClosing() { return closing; }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        for (int i = 0; i < categories.size(); i++) {
            CategoryComponent cat = categories.get(i);
            float offset = i < catYOffsets.length ? catYOffsets[i] : 0f;
            int adjY = (int) (mouseY - offset);

            if (cat.isHovered(mouseX, adjY) && mouseButton != -1) {
                boolean nowExpanded = !cat.isExpanded();
                cat.setExpanded(nowExpanded);
                Euphoria.INSTANCE.getClientSettings().setCategoryExpanded(
                        cat.getCategory().getName(), nowExpanded
                );
                return;
            }

            for (ModuleComponent mod : cat.getModules()) {
                mod.mouseClicked(mouseX, adjY, mouseButton);
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        for (int i = 0; i < categories.size(); i++) {
            CategoryComponent cat = categories.get(i);
            float offset = i < catYOffsets.length ? catYOffsets[i] : 0f;
            int adjY = (int) (mouseY - offset);

            for (ModuleComponent mod : cat.getModules()) {
                mod.mouseReleased(mouseX, adjY, state);
            }
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        for (int i = 0; i < categories.size(); i++) {
            CategoryComponent cat = categories.get(i);
            float offset = i < catYOffsets.length ? catYOffsets[i] : 0f;
            int adjY = (int) (mouseY - offset);

            for (ModuleComponent mod : cat.getModules()) {
                mod.mouseClickMove(mouseX, adjY, clickedMouseButton, timeSinceLastClick);
            }
        }
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        // If any module is waiting for a key bind, give it the key first
        for (CategoryComponent cat : categories) {
            for (ModuleComponent mod : cat.getModules()) {
                if (mod.onKeyTyped(typedChar, keyCode)) return;
            }
        }

        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == guiMod.getKey()) {
            beginClose();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void onGuiClosed() {
        guiMod.setEnabled(false);
        super.onGuiClosed();
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
