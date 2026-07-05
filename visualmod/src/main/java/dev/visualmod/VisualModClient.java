package dev.visualmod;

import dev.visualmod.gui.ClickGuiScreen;
import dev.visualmod.module.Module;
import dev.visualmod.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

/**
 * Точка входа клиентской части мода.
 * Открытие ClickGUI — RIGHT SHIFT.
 */
public class VisualModClient implements ClientModInitializer {

    private KeyBinding openGuiKey;

    /** Клавиши, которые были зажаты на прошлом тике (для detect press/release). */
    private final Set<Integer> pressedKeys = new HashSet<>();

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualmod.opengui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.visualmod"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // открытие GUI
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }

            // тик модулей
            ModuleManager.getInstance().tick();

            // обработка биндов модулей (только когда GUI закрыт)
            if (client.currentScreen == null && client.getWindow() != null) {
                long handle = client.getWindow().getHandle();
                for (Module module : ModuleManager.getInstance().getModules()) {
                    int key = module.getKeyCode();
                    if (key == -1) continue;

                    boolean down = InputUtil.isKeyPressed(handle, key);
                    boolean wasDown = pressedKeys.contains(key);

                    if (down && !wasDown) {
                        pressedKeys.add(key);
                        module.onBindPressed();
                    } else if (!down && wasDown) {
                        pressedKeys.remove(key);
                        module.onBindReleased();
                    }
                }
            }
        });
    }
}
