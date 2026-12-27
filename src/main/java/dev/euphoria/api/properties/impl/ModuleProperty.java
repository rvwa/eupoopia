package dev.euphoria.api.properties.impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.euphoria.api.properties.Property;
import dev.euphoria.modules.Module;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter @Setter
public class ModuleProperty extends Property<Void> {

    private final Module owner;
    private final List<Property<?>> properties = new CopyOnWriteArrayList<>();

    private boolean expanded;

    public ModuleProperty(String label, Module owner) {
        super(label, null);
        this.owner = owner;
    }

    public void add(Property<?>... properties) {
        this.properties.addAll(Arrays.asList(properties));
    }

    @Override
    public JsonElement serialize() {
        JsonObject object = new JsonObject();

        for (Property<?> property : properties) {
            object.add(property.getLabel(), property.serialize());
        }

        return object;
    }

    @Override
    public void deserialize(JsonElement element) {
        if (!element.isJsonObject()) return;

        JsonObject object = element.getAsJsonObject();

        for (Property<?> property : properties) {
            JsonElement child = object.get(property.getLabel());

            if (child != null) {
                property.deserialize(child);
            }
        }
    }
}