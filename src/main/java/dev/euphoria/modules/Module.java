package dev.euphoria.modules;

import com.google.gson.JsonObject;
import dev.euphoria.Euphoria;
import dev.euphoria.api.config.Serializable;
import dev.euphoria.api.properties.Property;
import dev.euphoria.utils.misc.IMinecraft;
import dev.euphoria.utils.misc.Manager;
import dev.euphoria.utils.misc.Translate;
import lombok.Getter;
import lombok.Setter;

import java.lang.reflect.Field;

@Getter
@Setter
public abstract class Module extends Manager<Property<?>> implements Serializable, IMinecraft {

    private final String label;
    private final String description;
    private final ModuleCategory category;

    private int key;
    private boolean enabled;
    private boolean hidden;

    private String suffix;

    private final Translate translate = new Translate(0.0, 0.0);

    public Module(String label, String description, ModuleCategory category) {
        this.label = label;
        this.description = description;
        this.category = category;
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean state) {
        if (this.enabled == state) return;

        this.enabled = state;

        if (state) {
            Euphoria.INSTANCE.getEventBus().subscribe(this);
            onEnable();
        } else {
            Euphoria.INSTANCE.getEventBus().unsubscribe(this);
            onDisable();
        }
    }

    public boolean isVisible() {
        return enabled && !hidden;
    }

    public void onEnable() {}
    public void onDisable() {}

    public void reflectProperties() {
        elements.clear();

        for (Field field : getClass().getDeclaredFields()) {
            if (!Property.class.isAssignableFrom(field.getType())) continue;

            field.setAccessible(true);

            try {
                Property<?> prop = (Property<?>) field.get(this);
                if (prop != null) {
                    elements.add(prop);
                }
            } catch (Exception ignored) {}
        }
    }

    public void resetPropertyValues() {
        for (Property<?> property : getElements()) {
            property.callFirstTime();
        }
    }

    @Override
    public JsonObject save() {
        return save(true);
    }

    public JsonObject save(boolean key) {
        JsonObject obj = new JsonObject();

        obj.addProperty("toggled", enabled);
        if (key) obj.addProperty("key", key);
        obj.addProperty("hidden", hidden);

        JsonObject props = new JsonObject();

        for (Property<?> p : getElements()) {
            props.add(p.getLabel(), p.serialize());
        }

        obj.add("properties", props);
        return obj;
    }

    @Override
    public void load(JsonObject obj) {
        load(obj, false);
    }

    public void load (JsonObject obj, boolean key) {
        if (obj.has("toggled"))
            setEnabled(obj.get("toggled").getAsBoolean());

        if (key)
            if (obj.has("key"))
                setKey(obj.get("key").getAsInt());

        if (obj.has("hidden"))
            setHidden(obj.get("hidden").getAsBoolean());

        if (!obj.has("properties")) return;

        JsonObject props = obj.getAsJsonObject("properties");

        for (Property<?> p : getElements()) {
            if (props.has(p.getLabel())) {
                p.deserialize(props.get(p.getLabel()));
            }
        }
    }
}
