package dev.euphoria.modules;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ModuleCategory {
    COMBAT("Combat", "D"),
    MOVEMENT("Movement", "A"),
    PLAYER("Player", "B"),
    RENDER("Render", "C"),
    GHOST("Ghost", "G"),
    MISC("Misc", "F"),
    SCRIPTS("Scripts", "E")
        ;
    private final String name;
    private final String icon;
}
