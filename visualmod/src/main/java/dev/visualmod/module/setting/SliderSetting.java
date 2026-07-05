package dev.visualmod.module.setting;

/**
 * Настройка-слайдер с диапазоном значений.
 */
public class SliderSetting extends Setting {

    private final double min;
    private final double max;
    private final double step;
    private final String suffix; // например: " блока", "%"
    private double value;

    public SliderSetting(String name, String description,
                         double defaultValue, double min, double max, double step, String suffix) {
        super(name, description);
        this.min = min;
        this.max = max;
        this.step = step;
        this.suffix = suffix;
        this.value = clamp(defaultValue);
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        // округляем к ближайшему шагу
        double snapped = Math.round(value / step) * step;
        this.value = clamp(snapped);
    }

    /** Устанавливает значение по доле от 0.0 до 1.0 (позиция мыши на треке). */
    public void setFromFraction(double fraction) {
        setValue(min + (max - min) * Math.max(0, Math.min(1, fraction)));
    }

    /** Возвращает долю 0.0..1.0 для отрисовки ползунка. */
    public double getFraction() {
        return (value - min) / (max - min);
    }

    public double getMin() { return min; }
    public double getMax() { return max; }

    public String getDisplayValue() {
        String num = (step % 1 == 0)
                ? String.valueOf((int) value)
                : String.format("%.1f", value);
        return num + suffix;
    }

    private double clamp(double v) {
        return Math.max(min, Math.min(max, v));
    }
}
