package dev.euphoria.api.properties;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.euphoria.modules.Module;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class Property<T> {

    protected final String label;
    protected final Supplier<Boolean> dependency;
    private final List<ValueChangeListener<T>> valueChangeListeners = new ArrayList<>();
    protected T value;

    public Property(String label, T value, Supplier<Boolean> dependency) {
        this.label = label;
        this.value = value;
        this.dependency = dependency;
    }

    public Property(String label, T value) {
        this(label, value, () -> true);
    }

    public static Property getPropertyLabel(Module module, String name) {
        return module.getElements().stream().filter(property -> name.equalsIgnoreCase(property.getLabel().replaceAll(" ", ""))).findFirst().orElse(null);
    }

    public void addValueChangeListener(ValueChangeListener<T> valueChangeListener) {
        valueChangeListeners.add(valueChangeListener);
    }

    public boolean isAvailable() {
        return dependency.get();
    }

    public String getLabel() {
        return label;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        T oldValue = this.value;
        this.value = value;
        if (oldValue != value) {
            for (ValueChangeListener<T> valueChangeListener : valueChangeListeners)
                valueChangeListener.onValueChange(oldValue, value);
        }
    }

    public Object getValueObj() {
        return value;
    }

    public void setValueObj(Object value) {
        T oldValue = this.value;
        this.value = (T) value;
        if (oldValue != value) {
            for (ValueChangeListener<T> valueChangeListener : valueChangeListeners)
                valueChangeListener.onValueChange(oldValue, (T) value);
        }
    }

    public void callFirstTime() {
        for (ValueChangeListener<T> valueChangeListener : valueChangeListeners)
            valueChangeListener.onValueChange(value, value);
    }

    public Class<?> getType() {
        return value.getClass();
    }

    public JsonElement serialize() {
        if (value instanceof Boolean) return new JsonPrimitive((Boolean) value);
        if (value instanceof Integer) return new JsonPrimitive((Integer) value);
        if (value instanceof Double) return new JsonPrimitive((Double) value);
        if (value instanceof String) return new JsonPrimitive((String) value);
        return new JsonPrimitive(value.toString());
    }

    @SuppressWarnings("unchecked")
    public void deserialize(JsonElement element) {
        if (value instanceof Boolean) {
            setValue((T) Boolean.valueOf(element.getAsBoolean()));
        } else if (value instanceof Integer) {
            setValue((T) Integer.valueOf(element.getAsInt()));
        } else if (value instanceof Double) {
            setValue((T) Double.valueOf(element.getAsDouble()));
        } else if (value instanceof String) {
            setValue((T) element.getAsString());
        }
    }
}