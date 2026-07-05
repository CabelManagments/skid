package dev.visualmod.module.setting;

import java.util.List;

/**
 * Настройка-дропдаун с выбором одного режима из списка.
 */
public class ModeSetting extends Setting {

    private final List<String> modes;
    private int index;

    public ModeSetting(String name, String description, String defaultMode, String... modes) {
        super(name, description);
        this.modes = List.of(modes);
        this.index = Math.max(0, this.modes.indexOf(defaultMode));
    }

    public String getValue() {
        return modes.get(index);
    }

    public List<String> getModes() {
        return modes;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        if (index >= 0 && index < modes.size()) {
            this.index = index;
        }
    }
}
