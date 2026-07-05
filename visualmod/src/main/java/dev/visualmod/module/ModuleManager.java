package dev.visualmod.module;

import dev.visualmod.module.modules.ChinaHat;
import dev.visualmod.module.modules.JumpCircle;

import java.util.ArrayList;
import java.util.List;

/**
 * Реестр всех модулей мода.
 */
public final class ModuleManager {

    private static final ModuleManager INSTANCE = new ModuleManager();

    private final List<Module> modules = new ArrayList<>();

    private ModuleManager() {
        register(new ChinaHat());
        register(new JumpCircle());
    }

    public static ModuleManager getInstance() {
        return INSTANCE;
    }

    private void register(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getByCategory(ModuleCategory category) {
        return modules.stream()
                .filter(m -> m.getCategory() == category)
                .toList();
    }

    /** Обработка нажатия клавиши для биндов (вызывать из тик-хендлера, когда GUI закрыт). */
    public void onKeyPressed(int keyCode) {
        for (Module module : modules) {
            if (module.getKeyCode() == keyCode) {
                module.onBindPressed();
            }
        }
    }

    /** Обработка отпускания клавиши для биндов. */
    public void onKeyReleased(int keyCode) {
        for (Module module : modules) {
            if (module.getKeyCode() == keyCode) {
                module.onBindReleased();
            }
        }
    }

    /** Тик всех включённых модулей. */
    public void tick() {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onTick();
            }
        }
    }
}
