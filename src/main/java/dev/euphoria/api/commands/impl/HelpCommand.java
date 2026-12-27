package dev.euphoria.api.commands.impl;

import dev.euphoria.api.commands.Command;
import dev.euphoria.managers.impl.CommandManager;
import dev.euphoria.utils.client.LoggingUtils;

public class HelpCommand extends Command {
    public HelpCommand() {
        super("help", "help meeee", "h");
    }

    @Override
    public void execute(String[] args) {
        for (Command command : CommandManager.INSTANCE.getCommands().values()) {
            LoggingUtils.sendChatMessage(command.getName() + " - " + command.getDescription() + " ["+command.getAlias()+"]");
        }
    }
}
