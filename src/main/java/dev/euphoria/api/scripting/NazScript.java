package dev.euphoria.api.scripting;

import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.render.Render3DEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.api.properties.impl.MultiModeProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.api.scripting.bindings.*;
import dev.euphoria.utils.client.FileUtils;
import dev.euphoria.utils.misc.IMinecraft;
import dev.euphoria.utils.render.DragUtils;
import jdk.nashorn.api.scripting.JSObject;
import jdk.nashorn.api.scripting.NashornScriptEngineFactory;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.GuiChat;

import javax.script.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.function.Function;

@Getter
public class NazScript implements IMinecraft {
    private final ArrayList<Property> settings = new ArrayList<>();
    private String name, description;
    private final HashMap<String, JSObject>eventHashMap = new HashMap<>();
    private ScriptModule scriptModule;
    private boolean initializedSettings = false;
    @Setter
    private boolean reloadable = true;

    private final File file;

    public NazScript(File file) throws ScriptException {
        this.file = file;

        final NashornScriptEngineFactory factory = new NashornScriptEngineFactory();
        final ScriptEngine scriptEngine = factory.getScriptEngine(new ScriptFilter());
        final Bindings manager = new SimpleBindings();

//        manager.put("notification", new NotificationBinding());
        manager.put("client", new ClientBinding());
        manager.put("player", new PlayerBinding());
        manager.put("packet", new PacketBinding());
        manager.put("render", new RenderBinding());
        manager.put("world", new WorldBinding());
        manager.put("user", new UserBinding());
        manager.put("font", new FontBinding());
        manager.put("potion", new PotionBinding());
        manager.put("initScript", new InitializeScript());
        manager.put("color", new ColorConstructor());
        manager.put("facing", new EnumFacingBinding());
        manager.put("action", new ActionBinding());
        manager.put("createDrag", new CreateDrag());


        scriptEngine.setBindings(manager, ScriptContext.GLOBAL_SCOPE);
        String scriptContent = FileUtils.readFile(file);
        scriptEngine.eval(scriptContent);

        if (name == null || description == null) {
            throw new ScriptException("Script is missing name property or description property.");
        }

        registerModule(name, description, file);

        scriptEngine.eval(scriptContent);
    }

    private void registerModule(String name, String description, File file) {
        scriptModule = new ScriptModule(name, description, eventHashMap, file);

        if (settings != null && !settings.isEmpty()) {
            List<Property<?>> safe = new ArrayList<>();

            for (Object o : settings) {
                safe.add((Property<?>) o);
            }

            scriptModule.getElements().addAll(safe);
        }
    }

    public Property<Boolean> booleanSetting(String name, boolean initialValue) {
        if (initializedSettings) {
            return scriptModule.getElements().stream()
                    .filter(property -> property.getValue() instanceof Boolean)
                    .map(property -> (Property<Boolean>) property)
                    .filter(property -> property.getLabel().equals(name))
                    .findFirst()
                    .orElse(null);
        }

        Property<Boolean> property = new Property<>(name, initialValue);
        settings.add(property);
        return property;
    }

    @SuppressWarnings("unchecked")
    public <T extends Enum<T>> ModeProperty<T> modeSetting(String name, T startMode) {
        if (initializedSettings) {
            return scriptModule.getElements().stream()
                    .filter(property -> property instanceof ModeProperty)
                    .map(property -> (ModeProperty<T>) property)
                    .filter(property -> property.getLabel().equals(name))
                    .findFirst()
                    .orElse(null);
        }

        ModeProperty<T> modeProperty = new ModeProperty<>(name, startMode);
        settings.add(modeProperty);
        return modeProperty;
    }

    @SuppressWarnings("unchecked")
    public NumberProperty numberSetting(String name, double defaultValue, double minValue, double maxValue, double increment) {
        if (initializedSettings) {
            return scriptModule.getElements().stream()
                    .filter(property -> property instanceof NumberProperty)
                    .map(property -> (NumberProperty) property)
                    .filter(property -> property.getLabel().equals(name))
                    .findFirst()
                    .orElse(null);
        }

        NumberProperty numberProperty = new NumberProperty(
                name, defaultValue,
                minValue, maxValue, increment
        );

        settings.add(numberProperty);
        return numberProperty;
    }

    @SuppressWarnings("unchecked")
    public Property<String> stringSetting(String name, String value) {
        if (initializedSettings) {
            return scriptModule.getElements().stream()
                    .filter(property -> property.getValue() instanceof String)
                    .map(property -> (Property<String>) property)
                    .filter(property -> property.getLabel().equals(name))
                    .findFirst()
                    .orElse(null);
        }

        Property<String> stringProperty = new Property<>(name, value);
        settings.add(stringProperty);
        return stringProperty;
    }

    @SuppressWarnings("unchecked")
    public <T extends Enum<T>> MultiModeProperty<T> multiModeProperty(
            String name,
            T... defaultValues) {

        if (initializedSettings) {
            return scriptModule.getElements().stream()
                    .filter(property -> property instanceof MultiModeProperty)
                    .map(property -> (MultiModeProperty<T>) property)
                    .filter(property -> property.getLabel().equals(name))
                    .findFirst()
                    .orElse(null);
        }

        MultiModeProperty<T> property =
                new MultiModeProperty<>(name, defaultValues);

        settings.add(property);
        return property;
    }

    public void onAttack(JSObject jsObject) {
        eventHashMap.put("attack", jsObject);
    }

    public void onRender2D(JSObject jsObject) {
        eventHashMap.put("render", jsObject);
    }

    public void onRender3D(JSObject jsObject) {
        eventHashMap.put("render3D", jsObject);
    }

    public void onMotion(JSObject jsObject) {
        eventHashMap.put("motion", jsObject);
    }

    public void onTick(JSObject jsObject) {
        eventHashMap.put("tick", jsObject);
    }

    public void onMove(JSObject jsObject) {
        eventHashMap.put("move", jsObject);
    }

    public void onPacketSend(JSObject jsObject) {
        eventHashMap.put("packetSend", jsObject);
    }

    public void onPacketReceive(JSObject jsObject) {
        eventHashMap.put("packetReceive", jsObject);
    }

    public class CreateDrag implements Function<JSObject, DragUtils.DraggableComponent> {

        @Override
        public DragUtils.DraggableComponent apply(JSObject obj) {
            if (mc.currentScreen instanceof GuiChat) {
                mc.displayGuiScreen(null);
            }

            int x = ((Number) obj.getMember("initialX")).intValue();
            int y = ((Number) obj.getMember("initialY")).intValue();
            String key = (String) obj.getMember("key");

            DragUtils.DraggableComponent component =
                    new DragUtils.DraggableComponent(x, y);

            DragUtils.components.put(key, component);

            return component;
        }
    }
    private static class ColorConstructor implements Function<JSObject, Color> {
        @Override
        public Color apply(JSObject jsObject) {

            if (jsObject.hasMember("hex")) {
                return new Color((int) jsObject.getMember("hex"));
            }

            int red = (int) jsObject.getMember("red");
            int green = (int) jsObject.getMember("green");
            int blue = (int) jsObject.getMember("blue");
            int alpha = 255;
            if (jsObject.hasMember("alpha")) {
                alpha = (int) jsObject.getMember("alpha");
            }
            return new Color(red, green, blue, alpha);
        }
    }

    private class InitializeScript implements Function<JSObject, NazScript> {
        @Override
        public NazScript apply(JSObject jsObject) {
            name = (String) jsObject.getMember("name");
            description = (String) jsObject.getMember("description");
            return NazScript.this;
        }
    }
}
