package dev.euphoria.api.properties.impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.euphoria.api.properties.Property;

import java.util.function.Supplier;

public class TextProperty extends Property<String> {

    public TextProperty(String label, String value, Supplier<Boolean> dependency) {
        super(label, value, dependency);
    }

    public TextProperty(String label, String value) {
        super(label, value);
    }

    public void append(char c) {
        setValue(getValue() + c);
    }

    public void backspace() {
        String v = getValue();
        if (!v.isEmpty()) setValue(v.substring(0, v.length() - 1));
    }

    @Override
    public JsonElement serialize() {
        return new JsonPrimitive(getValue());
    }

    @Override
    public void deserialize(JsonElement element) {
        setValue(element.getAsString());
    }
}
