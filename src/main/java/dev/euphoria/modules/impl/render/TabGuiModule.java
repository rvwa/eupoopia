package dev.euphoria.modules.impl.render;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.KeyPressEvent;
import dev.euphoria.api.events.impl.render.Render2DEvent;
import dev.euphoria.api.font.CustomFontRenderer;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.DescriptorProperty;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.MultiModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.render.FontUtils;
import net.minecraft.client.gui.Gui;
import org.lwjgl.input.Keyboard;

import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public final class TabGuiModule extends Module {

    public TabGuiModule() {
        super("Tab GUI", "An old-school tab GUI for managing modules and settings", ModuleCategory.RENDER);
    }

    private static final int START_X = 2;
    private static int START_Y = 18;
    private static final int ROW_H = 13;
    private static final int PAD_X = 6;
    private static final int PAD_Y = 4;
    private static final int CAT_W = 72;
    private static final int MOD_W = 82;
    private static final int SET_W = 105;
    private static final int GAP = 4;
    private static final float LERP = 0.18f;

    private boolean inModules = false;
    private boolean inSettings = false;
    private int currentCategory = 0;
    private int moduleIndex = 0;
    private int settingIndex = 0;

    private float catSelY, catSelYTarget;
    private float modPanelX, modPanelXTarget;
    private float setPanelX, setPanelXTarget;
    private float modSelY, modSelYTarget;
    private float setSelY, setSelYTarget;

    @Override
    public void onEnable() {
        currentCategory = 0;
        moduleIndex = 0;
        settingIndex = 0;
        inModules = false;
        inSettings = false;

        catSelY = catSelYTarget = START_Y + PAD_Y / 2f + currentCategory * ROW_H;
        modPanelX = modPanelXTarget = START_X + CAT_W + GAP;
        setPanelX = setPanelXTarget = START_X + CAT_W + GAP + MOD_W + GAP;
        modSelY = modSelYTarget = START_Y + PAD_Y / 2f;
        setSelY = setSelYTarget = START_Y + PAD_Y / 2f;
    }

    @EventHook
    public void onRender2D(Render2DEvent event) {
        if (mc.gameSettings.showDebugInfo) return;

        START_Y = Euphoria.INSTANCE.getModuleManager().getModule(WatermarkModule.class).isEnabled() ? WatermarkModule.type.getValue()  == WatermarkModule.Type.EUPHORISENSE ? 18 : 12 : 8;

        CustomFontRenderer fr = FontUtils.getFont("sf", 18);

        catSelY += (catSelYTarget - catSelY) * LERP;
        modPanelX += (modPanelXTarget - modPanelX) * LERP;
        setPanelX += (setPanelXTarget - setPanelX) * LERP;
        modSelY += (modSelYTarget - modSelY) * LERP;
        setSelY += (setSelYTarget - setSelY) * LERP;

        renderCategories(fr);

        if (inModules || modPanelX < modPanelXTarget - 0.5f) {
            List<Module> modules = getModulesInCategory(ModuleCategory.values()[currentCategory]);
            renderModules(fr, modules);

            if (inSettings || setPanelX < setPanelXTarget - 0.5f) {
                Module selected = modules.isEmpty() ? null : modules.get(moduleIndex);
                if (selected != null) renderSettings(fr, selected);
            }
        }
    }

    private void renderCategories(CustomFontRenderer fr) {
        ModuleCategory[] cats = ModuleCategory.values();
        int h = cats.length * ROW_H + PAD_Y;

        Gui.drawRect(START_X, START_Y, START_X + CAT_W, START_Y + h,
                new Color(0, 0, 0, 160).getRGB());

        Gui.drawRect(START_X, (int) catSelY, START_X + 2, (int) (catSelY + ROW_H),
                ColorManager.getColor().getRGB());
        Gui.drawRect(START_X, (int) catSelY, START_X + CAT_W, (int) (catSelY + ROW_H),
                new Color(255, 255, 255, 30).getRGB());

        for (int i = 0; i < cats.length; i++) {
            boolean selected = i == currentCategory;
            int color = selected ? Color.WHITE.getRGB() : new Color(140, 140, 140).getRGB();
            fr.drawStringWithShadow(cats[i].getName(),
                    START_X + PAD_X,
                    START_Y + PAD_Y / 2f + i * ROW_H + 1.5f,
                    color);
        }
    }

    private void renderModules(CustomFontRenderer fr, List<Module> modules) {
        int x = (int) modPanelX;
        int h = modules.size() * ROW_H + PAD_Y;

        Gui.drawRect(x, START_Y, x + MOD_W, START_Y + h, new Color(0, 0, 0, 160).getRGB());

        Gui.drawRect(x, (int) modSelY, x + 2, (int) (modSelY + ROW_H), ColorManager.getColor().getRGB());
        Gui.drawRect(x, (int) modSelY, x + MOD_W, (int) (modSelY + ROW_H),
                new Color(255, 255, 255, 30).getRGB());

        for (int i = 0; i < modules.size(); i++) {
            Module mod = modules.get(i);
            boolean sel = i == moduleIndex;
            int color = mod.isEnabled() ? ColorManager.getColor().getRGB() : new Color(140, 140, 140).getRGB();
            if (sel) color = Color.WHITE.getRGB();

            String label = mod.getLabel();
            if (mod.getSuffix() != null) label += " §7" + mod.getSuffix();
            fr.drawStringWithShadow(label, x + PAD_X, START_Y + PAD_Y / 2f + i * ROW_H + 1.5f, color);

            if (!mod.getElements().isEmpty()) {
                fr.drawStringWithShadow("›", x + MOD_W - 8, START_Y + PAD_Y / 2f + i * ROW_H + 1.5f,
                        new Color(100, 100, 100).getRGB());
            }
        }
    }

    private void renderSettings(CustomFontRenderer fr, Module module) {
        List<Property<?>> props = module.getElements();
        if (props.isEmpty()) return;

        int x = (int) setPanelX;
        int h = props.size() * ROW_H + PAD_Y;

        Gui.drawRect(x, START_Y, x + SET_W, START_Y + h, new Color(0, 0, 0, 160).getRGB());

        Gui.drawRect(x, (int) setSelY, x + 2, (int) (setSelY + ROW_H), ColorManager.getColor().getRGB());
        Gui.drawRect(x, (int) setSelY, x + SET_W, (int) (setSelY + ROW_H),
                new Color(255, 255, 255, 30).getRGB());

        for (int i = 0; i < props.size(); i++) {
            Property<?> prop = props.get(i);
            float rowY = START_Y + PAD_Y / 2f + i * ROW_H + 1.5f;

            if (prop instanceof DescriptorProperty) {
                fr.drawStringWithShadow(prop.getLabel(), x + PAD_X, rowY,
                        new Color(220, 220, 220).getRGB());
                continue;
            }

            if (prop instanceof NumberProperty) {
                NumberProperty np = (NumberProperty) prop;
                double pct = (np.getValue() - np.getMin()) / (np.getMax() - np.getMin());

                Gui.drawRect(x + PAD_X, (int) rowY - 1, x + SET_W - PAD_X, (int) rowY + ROW_H - 3,
                        new Color(0, 0, 0, 60).getRGB());
                Gui.drawRect(x + PAD_X, (int) rowY - 1,
                        x + PAD_X + (int) ((SET_W - PAD_X * 2) * pct), (int) rowY + ROW_H - 3,
                        new Color(ColorManager.getColor().getRed(),
                                ColorManager.getColor().getGreen(),
                                ColorManager.getColor().getBlue(), 100).getRGB());

                String val = formatNum(np);
                fr.drawStringWithShadow(prop.getLabel() + "  " + val, x + PAD_X + 2, rowY,
                        Color.WHITE.getRGB());

            } else if (prop.getType() == Boolean.class) {
                boolean on = (Boolean) prop.getValueObj();
                String val = on ? "On" : "Off";
                int valCol = on ? ColorManager.getColor().getRGB() : new Color(140, 140, 140).getRGB();
                fr.drawStringWithShadow(prop.getLabel(), x + PAD_X, rowY, new Color(220, 220, 220).getRGB());
                fr.drawStringWithShadow(val,
                        x + SET_W - PAD_X - fr.getStringWidth(val), rowY, valCol);

            } else if (prop instanceof ModeProperty) {
                String val = String.valueOf(((ModeProperty<?>) prop).getValue());
                fr.drawStringWithShadow(prop.getLabel(), x + PAD_X, rowY, new Color(220, 220, 220).getRGB());
                fr.drawStringWithShadow(val,
                        x + SET_W - PAD_X - fr.getStringWidth(val), rowY,
                        new Color(160, 160, 160).getRGB());

            } else if (prop instanceof MultiModeProperty) {
                MultiModeProperty<?> mmp = (MultiModeProperty<?>) prop;
                String active = java.util.Arrays.stream(mmp.getValues())
                        .filter(mmp::isSelected)
                        .map(Object::toString)
                        .collect(Collectors.joining(", "));
                if (active.isEmpty()) active = "None";
                fr.drawStringWithShadow(prop.getLabel(), x + PAD_X, rowY, new Color(220, 220, 220).getRGB());
                int avail = SET_W - PAD_X * 2 - fr.getStringWidth(prop.getLabel()) - 4;
                String disp = active.length() > 8 ? active.substring(0, 7) + "…" : active;
                fr.drawStringWithShadow(disp,
                        x + SET_W - PAD_X - fr.getStringWidth(disp), rowY,
                        new Color(160, 160, 160).getRGB());

            } else if (prop.getValue() instanceof Integer) {
                String key = "[" + Keyboard.getKeyName((Integer) prop.getValue()) + "]";
                fr.drawStringWithShadow(prop.getLabel(), x + PAD_X, rowY, new Color(220, 220, 220).getRGB());
                fr.drawStringWithShadow(key,
                        x + SET_W - PAD_X - fr.getStringWidth(key), rowY,
                        new Color(160, 160, 160).getRGB());

            } else {
                String val = String.valueOf(prop.getValue());
                fr.drawStringWithShadow(prop.getLabel() + ": §7" + val, x + PAD_X, rowY,
                        new Color(220, 220, 220).getRGB());
            }
        }
    }

    @EventHook
    public void onKeyPress(KeyPressEvent event) {
        int key = event.getKey();
        if (!inModules) {
            handleCategory(key);
        } else if (!inSettings) {
            handleModule(key);
        } else {
            handleSetting(key);
        }
    }

    private void handleCategory(int key) {
        ModuleCategory[] cats = ModuleCategory.values();
        if (key == Keyboard.KEY_UP && currentCategory > 0) {
            currentCategory--;
        } else if (key == Keyboard.KEY_DOWN && currentCategory < cats.length - 1) {
            currentCategory++;
        } else if (key == Keyboard.KEY_RIGHT) {
            inModules = true;
            moduleIndex = 0;
            modPanelXTarget = START_X + CAT_W + GAP;
            syncModSelY();
        }
        catSelYTarget = START_Y + PAD_Y / 2f + currentCategory * ROW_H;
    }

    private void handleModule(int key) {
        List<Module> modules = getModulesInCategory(ModuleCategory.values()[currentCategory]);
        if (key == Keyboard.KEY_UP && moduleIndex > 0) {
            moduleIndex--;
        } else if (key == Keyboard.KEY_DOWN && moduleIndex < modules.size() - 1) {
            moduleIndex++;
        } else if (key == Keyboard.KEY_LEFT) {
            inModules = false;
            modPanelXTarget = START_X + CAT_W + GAP - MOD_W - GAP;
        } else if (key == Keyboard.KEY_RIGHT && !modules.get(moduleIndex).getElements().isEmpty()) {
            inSettings = true;
            settingIndex = 0;
            setPanelXTarget = START_X + CAT_W + GAP + MOD_W + GAP;
            syncSetSelY();
        } else if (key == Keyboard.KEY_RETURN) {
            modules.get(moduleIndex).toggle();
        }
        syncModSelY();
    }

    private void handleSetting(int key) {
        Module mod = getModulesInCategory(ModuleCategory.values()[currentCategory]).get(moduleIndex);
        List<Property<?>> props = mod.getElements();
        if (key == Keyboard.KEY_UP && settingIndex > 0) {
            settingIndex--;
        } else if (key == Keyboard.KEY_DOWN && settingIndex < props.size() - 1) {
            settingIndex++;
        } else if (key == Keyboard.KEY_LEFT) {
            inSettings = false;
            setPanelXTarget = START_X + CAT_W + GAP + MOD_W + GAP + SET_W + GAP;
        } else if (key == Keyboard.KEY_RIGHT || key == Keyboard.KEY_RETURN) {
            cycleProperty(props.get(settingIndex));
        }
        syncSetSelY();
    }

    private void syncModSelY() {
        modSelYTarget = START_Y + PAD_Y / 2f + moduleIndex * ROW_H;
    }

    private void syncSetSelY() {
        setSelYTarget = START_Y + PAD_Y / 2f + settingIndex * ROW_H;
    }

    private void cycleProperty(Property<?> prop) {
        if (prop.getType() == Boolean.class) {
            prop.setValueObj(!(Boolean) prop.getValueObj());
        } else if (prop instanceof ModeProperty<?>) {
            ModeProperty<?> mp = (ModeProperty<?>) prop;
            Enum<?>[] vals = mp.getValues();
            int cur = -1;
            for (int i = 0; i < vals.length; i++) {
                if (vals[i].equals(mp.getValue())) {
                    cur = i;
                    break;
                }
            }
            if (cur != -1) mp.setValue((cur + 1) % vals.length);
        } else if (prop instanceof MultiModeProperty<?>) {
            MultiModeProperty<?> mmp = (MultiModeProperty<?>) prop;
            Enum<?>[] vals = mmp.getValues();
            for (int i = 0; i < vals.length; i++) {
                if (!mmp.isSelected(vals[i])) {
                    mmp.setValue(i);
                    break;
                }
            }
        } else if (prop instanceof NumberProperty) {
            NumberProperty np = (NumberProperty) prop;
            double next = np.getValue() + np.getIncrement();
            if (next > np.getMax()) next = np.getMin();
            np.setValue(next);
        }
    }

    private static String formatNum(NumberProperty np) {
        double v = np.getValue();
        switch (np.getRepresentation()) {
            case INT:
                return String.valueOf((int) v);
            case PERCENTAGE:
                return (int) (v * 100) + "%";
            case MILLISECONDS:
                return (int) v + "ms";
            case DISTANCE:
                return v + "m";
            default:
                return String.format("%.2f", v);
        }
    }

    private List<Module> getModulesInCategory(ModuleCategory category) {
        return Euphoria.INSTANCE.getModuleManager().getModules().stream()
                .filter(m -> m.getCategory() == category)
                .collect(Collectors.toList());
    }
}