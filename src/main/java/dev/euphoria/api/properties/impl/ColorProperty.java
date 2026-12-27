package dev.euphoria.api.properties.impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.euphoria.api.properties.Property;

import java.awt.Color;
import java.util.function.Supplier;

public class ColorProperty extends Property<Integer> {

    public ColorProperty(String label, int argb, Supplier<Boolean> dependency) {
        super(label, argb, dependency);
    }

    public ColorProperty(String label, int argb) {
        super(label, argb);
    }

    public ColorProperty(String label, Color color, Supplier<Boolean> dependency) {
        super(label, color.getRGB(), dependency);
    }

    public ColorProperty(String label, Color color) {
        super(label, color.getRGB());
    }

    public Color getColor() {
        return new Color(getValue(), true);
    }

    public void setColor(Color color) {
        setValue(color.getRGB());
    }

    @Override
    public JsonElement serialize() {
        return new JsonPrimitive(String.format("#%08X", getValue()));
    }

    @Override
    public void deserialize(JsonElement element) {
        String s = element.getAsString();
        setValue((int) Long.parseLong(s.startsWith("#") ? s.substring(1) : s, 16));
    }
}
