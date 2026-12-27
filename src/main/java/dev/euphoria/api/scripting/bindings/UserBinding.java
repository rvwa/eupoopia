package dev.euphoria.api.scripting.bindings;

import dev.euphoria.Euphoria;

public class UserBinding {
    public String uid() {
        return Euphoria.INSTANCE.getEuphoriaAccount().uid();
    }

    public String username() {
        return Euphoria.INSTANCE.getEuphoriaAccount().username();
    }
}
