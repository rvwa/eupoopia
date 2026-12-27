package dev.euphoria.api.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collections;
import java.util.List;

@AllArgsConstructor
@Getter
public abstract class Command {
    private final String name, description, alias;

    public abstract void execute(String[] args);

    public boolean matches(String input) {
        if(input.equalsIgnoreCase(getName())) return true;
        String alias = getAlias();
        return input.equalsIgnoreCase(alias);
    }

    public List<String> getArgumentSuggestions(String[] args)
    {
        return Collections.emptyList();
    }
}
