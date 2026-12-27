package dev.euphoria.api.scripting;

import dev.euphoria.Euphoria;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.misc.IMinecraft;
import lombok.Getter;

import javax.script.ScriptException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

@Getter
public class ScriptManager implements IMinecraft {
    private final File scriptDirectory = new File(mc.mcDataDir, "/Euphoria/Scripts");
    private final List<NazScript> scripts = new ArrayList<>();

    public ScriptManager() {
        if(!scriptDirectory.exists()) {
            scriptDirectory.mkdir();
        }
    }

    public void reloadScripts() {
        List<Module> moduleList = Euphoria.INSTANCE.getModuleManager().getModules();
        scripts.removeIf(NazScript::isReloadable);

        File[] scriptFiles = scriptDirectory.listFiles((dir, name) -> name.endsWith(".js"));
        if (scriptFiles == null) return;

        for (Module module : moduleList) {
            if (module.getCategory() == ModuleCategory.SCRIPTS) {

                ScriptModule scriptModule = (ScriptModule) module;

                if (scriptModule.isReloadable()) {
                    module.setEnabled(false);
                }
            }
        }

        moduleList.removeIf(module ->
                module.getCategory() == ModuleCategory.SCRIPTS
                        && ((ScriptModule) module).isReloadable()
        );

        for (File scriptFile : scriptFiles) {

            if (scripts.stream().anyMatch(script -> script.getFile().equals(scriptFile))) {
                continue;
            }

            try {
                scripts.add(new NazScript(scriptFile));
            } catch (Exception exception) {
                Euphoria.sendChatMessage(scriptFile + " failed to load");
                Euphoria.sendChatMessage(
                        exception.getMessage().replace("\r", "")
                                .replace("<eval>", "§l"
                                        + scriptFile.getName() + "§r")
                );
            }
        }

        for (NazScript script : scripts) {
            moduleList.add(script.getScriptModule());
        }

        for (NazScript script : scripts) {
            script.setReloadable(true);
            script.getScriptModule().setReloadable(true);
        }
    }

    public String[] getScriptFileNameList() {
        List<File> scriptFiles = Arrays.asList(Objects.requireNonNull(scriptDirectory.listFiles(((dir, name) -> name.endsWith(".js")))));
        HashMap<File, BasicFileAttributes> attributesHashMap = new HashMap<>();
        try {
            for (File scriptFile : scriptFiles) {
                attributesHashMap.put(scriptFile, Files.readAttributes(scriptFile.toPath(), BasicFileAttributes.class));
            }
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }

        scriptFiles.sort(Comparator.<File>comparingLong(file -> attributesHashMap.get(file).lastModifiedTime().toMillis()).reversed());

        return scriptFiles.stream().map(File::getName).toArray(String[]::new);
    }

    public boolean processScriptData(File scriptFile) {
        NazScript script;
        try {
            script = new NazScript(scriptFile);
        } catch (ScriptException scriptException) {
            Euphoria.sendChatMessage("NazScript error: " + scriptException.getMessage());
            return false;
        }

        if (script.getEventHashMap().isEmpty()) {
            Euphoria.sendChatMessage("You cannot upload empty scripts!");
            return false;
        }

        return true;
    }
}
