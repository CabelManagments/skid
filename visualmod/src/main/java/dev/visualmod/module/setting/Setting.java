package dev.visualmod.module.setting;

/**
 * Базовый класс настройки модуля.
 */
public abstract class Setting {

    private final String name;
    private final String description;

    protected Setting(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
