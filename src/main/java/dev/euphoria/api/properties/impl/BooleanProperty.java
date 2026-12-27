package dev.euphoria.api.properties.impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.euphoria.api.properties.Property;

import java.util.function.Supplier;

public class BooleanProperty extends Property<Boolean> {

    public BooleanProperty(String label, boolean value, Supplier<Boolean> dependency) {
        super(label, value, dependency);
    }

    public BooleanProperty(String label, boolean value) {
        super(label, value);
    }

    public void toggle() {
        setValue(!getValue());
    }

    @Override
    public JsonElement serialize() {
        return new JsonPrimitive(getValue());
    }

    @Override
    public void deserialize(JsonElement element) {
        setValue(element.getAsBoolean());
    }
}
