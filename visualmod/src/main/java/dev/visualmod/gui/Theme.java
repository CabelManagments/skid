package dev.visualmod.gui;

/**
 * Цветовая схема ClickGUI.
 * Формат: ARGB (0xAARRGGBB)
 */
public final class Theme {

    private Theme() {}

    // Фоны
    public static final int BG_WINDOW      = 0xF0121212; // основное окно
    public static final int BG_SIDEBAR     = 0xFF161616; // сайдбар
    public static final int BG_CARD        = 0xFF1C1C1C; // карточка модуля
    public static final int BG_CARD_HOVER  = 0xFF232323;
    public static final int BG_INPUT       = 0xFF202020; // поля, дропдауны
    public static final int BG_DROPDOWN    = 0xFF1A1A1A;

    // Акцент (оранжевый)
    public static final int ACCENT         = 0xFFF97316;
    public static final int ACCENT_HOVER   = 0xFFFB8C3C;
    public static final int ACCENT_DIM     = 0x40F97316;

    // Текст
    public static final int TEXT_PRIMARY   = 0xFFEDEDED;
    public static final int TEXT_SECONDARY = 0xFF9A9A9A;
    public static final int TEXT_MUTED     = 0xFF5C5C5C;
    public static final int TEXT_ON_ACCENT = 0xFF141414;

    // Прочее
    public static final int BORDER         = 0xFF2A2A2A;
    public static final int TOGGLE_OFF     = 0xFF3A3A3A;
    public static final int TOGGLE_KNOB    = 0xFFDDDDDD;
    public static final int SLIDER_TRACK   = 0xFF303030;
}
