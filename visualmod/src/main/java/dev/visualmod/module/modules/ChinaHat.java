package dev.visualmod.module.modules;

import dev.visualmod.module.Module;
import dev.visualmod.module.ModuleCategory;
import dev.visualmod.module.setting.BooleanSetting;
import dev.visualmod.module.setting.ModeSetting;
import dev.visualmod.module.setting.SliderSetting;

/**
 * China Hat — декоративная шляпа-конус над головой игрока.
 */
public class ChinaHat extends Module {

    public final SliderSetting radius = new SliderSetting(
            "Радиус", "Размер шляпы", 0.6, 0.3, 1.5, 0.1, "");

    public final SliderSetting height = new SliderSetting(
            "Высота", "Высота конуса шляпы", 0.4, 0.2, 1.0, 0.1, "");

    public final ModeSetting colorMode = new ModeSetting(
            "Цвет", "Режим окраски шляпы", "Rainbow",
            "Static", "Rainbow", "Pulse");

    public final BooleanSetting rotate = new BooleanSetting(
            "Вращение", "Шляпа медленно вращается", true);

    public ChinaHat() {
        super("China Hat", "Китайская шляпа над головой", ModuleCategory.VISUALS);
        addSettings(radius, height, colorMode, rotate);
    }

    /**
     * Отрисовка конуса.
     * TODO: подписаться на WorldRenderEvents.AFTER_ENTITIES (Fabric API) и
     * рисовать конус из треугольников вокруг позиции головы игрока,
     * используя настройки radius/height/colorMode/rotate.
     */
}
