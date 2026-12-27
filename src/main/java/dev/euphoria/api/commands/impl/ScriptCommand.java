package dev.euphoria.api.commands.impl;

import dev.euphoria.api.commands.Command;
import dev.euphoria.managers.ManagerWrapper;

public class ScriptCommand extends Command {

    public ScriptCommand() {
        super("scriptreload", "Reload Client Scripts", "sreload");
    }

    @Override
    public void execute(String[] args) {
        ManagerWrapper.getScriptManager().reloadScripts();
    }
}