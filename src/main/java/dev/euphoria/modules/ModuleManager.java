package dev.euphoria.modules;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.KeyPressEvent;
import lombok.Getter;
import org.reflections.Reflections;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
public final class ModuleManager {

    private final List<Module> modules = new ArrayList<>();
    private final Map<Class<? extends Module>, Module> byClass = new HashMap<>();

    public ModuleManager() {
        scan();
        initModules();

        Euphoria.INSTANCE.getEventBus().subscribe(this);
    }

    private void scan() {
        Reflections reflections = new Reflections("dev.euphoria.modules");

        for (Class<? extends Module> clazz : reflections.getSubTypesOf(Module.class)) {
            if (Modifier.isAbstract(clazz.getModifiers())) continue;

            try {
                Module module = clazz.getDeclaredConstructor().newInstance();

                modules.add(module);
                byClass.put(clazz, module);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void initModules() {
        for (Module module : modules) {
            module.reflectProperties();
            module.resetPropertyValues();
        }
    }

    @EventHook
    public void onKey(KeyPressEvent e) {
        for (Module module : modules) {
            if (module.getKey() == e.getKey()) {
                module.toggle();
            }
        }
    }

    public void postInit() {
        modules.forEach(Module::resetPropertyValues);
    }

    public <T extends Module> T getModule(Class<T> clazz) {
        return (T) byClass.get(clazz);
    }

    public List<Module> getModulesForCategory(ModuleCategory category) {
        return modules.stream()
                .filter(m -> m.getCategory() == category)
                .collect(Collectors.toList());
    }

    public Module getModule(String name) {
        return modules.stream()
                .filter(m -> m.getLabel().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
}