package dev.euphoria.api.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.euphoria.Euphoria;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ClientSettings {

    private static final File FILE = new File(Euphoria.NAME, "settings.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    @RequiredArgsConstructor
    public enum BackgroundMode {
        WIREFRAME("Wireframe"),
        SNOW("Snow");

        private final String displayName;

        @Override
        public String toString() {
            return displayName;
        }
    }

    @Getter
    private BackgroundMode backgroundMode = BackgroundMode.WIREFRAME;

    private final Map<String, Boolean> clickGuiExpansion = new HashMap<>();

    public ClientSettings() {
        if (!FILE.exists()) {
            save();
            return;
        }

        load();
    }

    public void setBackgroundMode(BackgroundMode backgroundMode) {
        this.backgroundMode = backgroundMode;
        save();
    }

    public boolean getCategoryExpanded(String categoryName) {
        return clickGuiExpansion.getOrDefault(categoryName, false);
    }

    public void setCategoryExpanded(String categoryName, boolean expanded) {
        clickGuiExpansion.put(categoryName, expanded);
        save();
    }

    public void cycleBackgroundMode() {
        BackgroundMode[] modes = BackgroundMode.values();
        int next = (backgroundMode.ordinal() + 1) % modes.length;
        setBackgroundMode(modes[next]);
    }

    public void load() {

        try (FileReader reader = new FileReader(FILE)) {

            JsonObject obj = new JsonParser().parse(reader).getAsJsonObject();

            if (obj.has("backgroundMode")) {
                try {
                    backgroundMode = BackgroundMode.valueOf(obj.get("backgroundMode").getAsString());
                } catch (IllegalArgumentException ignored) {
                    // unknown/old value in the file, just keep the default
                }
            }

            if (obj.has("clickGui")) {
                for (Map.Entry<String, JsonElement> e : obj.getAsJsonObject("clickGui").entrySet()) {
                    clickGuiExpansion.put(e.getKey(), e.getValue().getAsBoolean());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void save() {

        File parent = FILE.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs()) return;
        }

        JsonObject obj = new JsonObject();
        obj.addProperty("backgroundMode", backgroundMode.name());

        JsonObject expansion = new JsonObject();
        for (Map.Entry<String, Boolean> e : clickGuiExpansion.entrySet()) {
            expansion.addProperty(e.getKey(), e.getValue());
        }
        obj.add("clickGui", expansion);

        try (FileWriter writer = new FileWriter(FILE)) {
            GSON.toJson(obj, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}