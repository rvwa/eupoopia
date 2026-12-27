package dev.euphoria.api.commands.impl;

import dev.euphoria.Euphoria;
import dev.euphoria.api.commands.Command;
import dev.euphoria.api.config.Config;
import dev.euphoria.api.config.ConfigManager;
import dev.euphoria.modules.Module;
import dev.euphoria.utils.client.LoggingUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConfigCommand extends Command {

    public ConfigCommand() {
        super("config", "Manage your client configs.", "c");
    }

    @Override
    public void execute(String[] args) {
        if (args.length == 0) {
            LoggingUtils.sendChatMessage("Usage: .config save/load/list/delete");
            return;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "save": {
                if (args.length < 2) {
                    LoggingUtils.sendChatMessage("Usage: .config save <config name>");
                    return;
                }

                String name = args[1];
                Euphoria.INSTANCE.getConfigManager().saveConfig(name);
                LoggingUtils.sendChatMessage("Successfully saved config " + name + "!");
                break;
            }

            case "load": {
                if (args.length < 2) {
                    LoggingUtils.sendChatMessage("Usage: .config load <config name>");
                    return;
                }

                String name = args[1];
                Euphoria.INSTANCE.getConfigManager().loadConfig(name);
                LoggingUtils.sendChatMessage("Successfully loaded config " + name + "!");
                break;
            }

            case "list": {
                listConfigs();
                break;
            }

            case "delete": {
                if (args.length < 2) {
                    LoggingUtils.sendChatMessage("Usage: .config delete <config name>");
                    return;
                }

                String name = args[1];
                if (deleteConfig(name)) {
                    LoggingUtils.sendChatMessage("Successfully deleted config profile " + name + ".");
                } else {
                    LoggingUtils.sendChatMessage("The config " + name + " does not exist.");
                }
                break;
            }

            default:
                LoggingUtils.sendChatMessage("Usage: .config delete <config name>");
        }
    }

    private void listConfigs() {
        if (Euphoria.INSTANCE.getConfigManager().getElements().isEmpty()) {
            LoggingUtils.sendChatMessage("No configs found.");
            return;
        }
        for (Config config : Euphoria.INSTANCE.getConfigManager().getElements()) {
            LoggingUtils.sendChatMessage(config.getName());
        }
    }

    private boolean deleteConfig(String name) {
        Config config = Euphoria.INSTANCE.getConfigManager().findConfig(name);
        if (config == null) {
            File file = new File(ConfigManager.CONFIGS_DIR, name + ".json");
            return file.exists() && file.delete();
        }
        return false;
    }

    @Override
    public List<String> getArgumentSuggestions(String[] args)
    {
        String arg = args[0];
        if (args.length == 2 && !arg.equals("list")) {
            List<String> configlist = new ArrayList<>(Collections.emptyList());
            for (Config c : Euphoria.INSTANCE.getConfigManager().getElements()) {
                configlist.add(c.getName());
            }
            return configlist;
        }
        if (args.length <= 1)
        {
            return Arrays.asList("save", "load", "list", "delete");
        }
        return Collections.emptyList();
    }
}