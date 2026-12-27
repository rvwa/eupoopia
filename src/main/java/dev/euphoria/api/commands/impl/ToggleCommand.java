package dev.euphoria.api.commands.impl;

import dev.euphoria.Euphoria;
import dev.euphoria.api.commands.Command;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ToggleCommand extends Command {
    public ToggleCommand() {
        super("toggle",
                "Toggle modules by commands.", "t");
    }

    @Override
    public void execute(String[] args) {

        if (args.length == 0) {
            return;
        }

        final String moduleName = args[0];
        final Module module = Euphoria.INSTANCE.getModuleManager().getModule(moduleName);

        if (module != null) {
            module.toggle();
        }
    }

    @Override
    public List<String> getArgumentSuggestions(String[] args)
    {
        if (args.length <= 1)
        {
            List<String> modlist = new ArrayList<>(Collections.emptyList());
            for (Module m : Euphoria.INSTANCE.getModuleManager().getModules()) {
                modlist.add(m.getLabel().replace(" ", ""));
            }
            return modlist;
        }
        return Collections.emptyList();
    }
}
