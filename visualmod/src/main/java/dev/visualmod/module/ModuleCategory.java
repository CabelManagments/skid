package dev.visualmod.module;

/**
 * Категории модулей для сайдбара.
 */
public enum ModuleCategory {
    VISUALS("Visuals"),
    PLAYER("Player"),
    SETTINGS("Settings");

    private final String displayName;

    ModuleCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
