package dev.visualmod.module.modules;

import dev.visualmod.module.Module;
import dev.visualmod.module.ModuleCategory;
import dev.visualmod.module.setting.BooleanSetting;
import dev.visualmod.module.setting.ModeSetting;
import dev.visualmod.module.setting.SliderSetting;

/**
 * Jump Circle — расширяющийся круг под ногами при прыжке.
 */
public class JumpCircle extends Module {

    public final SliderSetting maxRadius = new SliderSetting(
            "Радиус", "Максимальный радиус круга", 2.0, 1.0, 5.0, 0.5, " блока");

    public final SliderSetting lifetime = new SliderSetting(
            "Длительность", "Время жизни круга в тиках", 20, 10, 60, 5, " тиков");

    public final ModeSetting style = new ModeSetting(
            "Стиль", "Внешний вид круга", "Ring",
            "Ring", "Filled", "Double");

    public final BooleanSetting fade = new BooleanSetting(
            "Затухание", "Круг плавно исчезает", true);

    public JumpCircle() {
        super("Jump Circle", "Круг под ногами при прыжке", ModuleCategory.VISUALS);
        addSettings(maxRadius, lifetime, style, fade);
    }

    /**
     * Логика: отслеживать прыжок игрока (velocity.y > 0 после нажатия пробела),
     * спавнить "круг" с текущей позицией, каждый тик увеличивать радиус
     * до maxRadius и удалять по истечении lifetime.
     * TODO: рендер через WorldRenderEvents.AFTER_TRANSLUCENT (Fabric API).
     */
}
