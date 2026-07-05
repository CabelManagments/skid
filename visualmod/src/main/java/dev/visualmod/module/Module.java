package dev.visualmod.module;

import dev.visualmod.module.setting.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

/**
 * Базовый класс модуля.
 */
public abstract class Module {

    /** Режим срабатывания бинда. */
    public enum BindMode { TOGGLE, HOLD }

    protected final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final List<Setting> settings = new ArrayList<>();

    private boolean enabled = false;

    // Бинды
    private int keyCode = -1; // GLFW key code, -1 = не назначен
    private BindMode bindMode = BindMode.TOGGLE;
    private boolean holdActive = false; // для режима HOLD

    protected Module(String name, String description, ModuleCategory category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    // ==== Жизненный цикл ====

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable();
        else onDisable();
    }

    protected void onEnable() {}
    protected void onDisable() {}

    /** Вызывается каждый тик, когда модуль включён. */
    public void onTick() {}

    // ==== Бинды ====

    /** Вызывается при нажатии клавиши бинда (вне GUI). */
    public void onBindPressed() {
        if (bindMode == BindMode.TOGGLE) {
            toggle();
        } else {
            holdActive = true;
            setEnabled(true);
        }
    }

    /** Вызывается при отпускании клавиши бинда (вне GUI). */
    public void onBindReleased() {
        if (bindMode == BindMode.HOLD && holdActive) {
            holdActive = false;
            setEnabled(false);
        }
    }

    // ==== Настройки ====

    protected void addSettings(Setting... newSettings) {
        settings.addAll(List.of(newSettings));
    }

    // ==== Геттеры / сеттеры ====

    public String getName() { return name; }
    public String getDescription() { return description; }
    public ModuleCategory getCategory() { return category; }
    public List<Setting> getSettings() { return settings; }
    public boolean isEnabled() { return enabled; }

    public int getKeyCode() { return keyCode; }
    public void setKeyCode(int keyCode) { this.keyCode = keyCode; }

    public BindMode getBindMode() { return bindMode; }
    public void setBindMode(BindMode bindMode) { this.bindMode = bindMode; }
}
