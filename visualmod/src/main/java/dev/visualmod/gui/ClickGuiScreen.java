package dev.visualmod.gui;

import dev.visualmod.module.Module;
import dev.visualmod.module.ModuleCategory;
import dev.visualmod.module.ModuleManager;
import dev.visualmod.module.setting.BooleanSetting;
import dev.visualmod.module.setting.ModeSetting;
import dev.visualmod.module.setting.Setting;
import dev.visualmod.module.setting.SliderSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Главный экран ClickGUI.
 *
 * Структура:
 *  - слева сайдбар с категориями (Visuals / Player / Settings)
 *  - справа список модулей: карточка = имя + описание + тумблер + стрелка настроек
 *  - раскрытая карточка показывает настройки: тумблеры, слайдеры, дропдауны и бинд
 */
public class ClickGuiScreen extends Screen {

    // ==== Геометрия окна ====
    private static final int WINDOW_WIDTH = 420;
    private static final int WINDOW_HEIGHT = 260;
    private static final int SIDEBAR_WIDTH = 110;
    private static final int PADDING = 8;

    private int winX, winY; // левый верхний угол окна

    // ==== Состояние ====
    private ModuleCategory selectedCategory = ModuleCategory.VISUALS;
    private final Set<Module> expandedModules = new HashSet<>();
    private double scrollOffset = 0;
    private double maxScroll = 0;

    /** Модуль, для которого сейчас слушаем нажатие клавиши бинда. */
    private Module bindListening = null;

    /** Открытый дропдаун (чтобы рисовать поверх и ловить клики). */
    private ModeSetting openDropdown = null;
    private int dropdownX, dropdownY, dropdownWidth;

    /** Слайдер, который сейчас тащат мышью. */
    private SliderSetting draggingSlider = null;
    private int draggingSliderX, draggingSliderWidth;

    public ClickGuiScreen() {
        super(Text.literal("ClickGUI"));
    }

    @Override
    protected void init() {
        winX = (this.width - WINDOW_WIDTH) / 2;
        winY = (this.height - WINDOW_HEIGHT) / 2;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    // ============================================================
    // РЕНДЕР
    // ============================================================

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // затемнение фона игры
        ctx.fill(0, 0, this.width, this.height, 0x88000000);

        // окно
        ctx.fill(winX, winY, winX + WINDOW_WIDTH, winY + WINDOW_HEIGHT, Theme.BG_WINDOW);
        drawBorder(ctx, winX, winY, WINDOW_WIDTH, WINDOW_HEIGHT, Theme.BORDER);

        renderSidebar(ctx, mouseX, mouseY);
        renderHeader(ctx);
        renderModuleList(ctx, mouseX, mouseY);

        // дропдаун рисуем последним — поверх всего
        if (openDropdown != null) {
            renderDropdownList(ctx, mouseX, mouseY);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderSidebar(DrawContext ctx, int mouseX, int mouseY) {
        int x = winX;
        int y = winY;
        ctx.fill(x, y, x + SIDEBAR_WIDTH, y + WINDOW_HEIGHT, Theme.BG_SIDEBAR);

        // "логотип" + версия
        ctx.drawText(textRenderer, "VisualMod", x + PADDING, y + PADDING, Theme.ACCENT, false);
        ctx.drawText(textRenderer, "1.21.x", x + SIDEBAR_WIDTH - PADDING - textRenderer.getWidth("1.21.x"),
                y + PADDING, Theme.TEXT_MUTED, false);

        int itemY = y + 30;
        for (ModuleCategory category : ModuleCategory.values()) {
            boolean selected = category == selectedCategory;
            boolean hovered = isHovered(mouseX, mouseY, x + 4, itemY, SIDEBAR_WIDTH - 8, 16);

            if (selected) {
                ctx.fill(x + 4, itemY, x + SIDEBAR_WIDTH - 4, itemY + 16, Theme.ACCENT_DIM);
                // акцентная полоска слева
                ctx.fill(x + 4, itemY, x + 6, itemY + 16, Theme.ACCENT);
            } else if (hovered) {
                ctx.fill(x + 4, itemY, x + SIDEBAR_WIDTH - 4, itemY + 16, Theme.BG_CARD_HOVER);
            }

            int textColor = selected ? Theme.TEXT_PRIMARY : Theme.TEXT_SECONDARY;
            ctx.drawText(textRenderer, category.getDisplayName(), x + 12, itemY + 4, textColor, false);
            itemY += 20;
        }
    }

    private void renderHeader(DrawContext ctx) {
        int x = winX + SIDEBAR_WIDTH;
        // хлебные крошки: "Visuals / Modules"
        String crumb = selectedCategory.getDisplayName();
        ctx.drawText(textRenderer, crumb, x + PADDING, winY + PADDING, Theme.TEXT_SECONDARY, false);
        ctx.drawText(textRenderer, " / Modules",
                x + PADDING + textRenderer.getWidth(crumb), winY + PADDING, Theme.TEXT_MUTED, false);
        // разделитель под шапкой
        ctx.fill(x, winY + 24, winX + WINDOW_WIDTH, winY + 25, Theme.BORDER);
    }

    private void renderModuleList(DrawContext ctx, int mouseX, int mouseY) {
        int listX = winX + SIDEBAR_WIDTH + PADDING;
        int listWidth = WINDOW_WIDTH - SIDEBAR_WIDTH - PADDING * 2;
        int listTop = winY + 30;
        int listBottom = winY + WINDOW_HEIGHT - PADDING;

        // обрезка (scissor), чтобы карточки не вылезали за окно
        ctx.enableScissor(listX, listTop, listX + listWidth, listBottom);

        int cardY = listTop - (int) scrollOffset;
        List<Module> modules = ModuleManager.getInstance().getByCategory(selectedCategory);

        for (Module module : modules) {
            int cardHeight = getCardHeight(module);
            renderModuleCard(ctx, module, listX, cardY, listWidth, cardHeight, mouseX, mouseY);
            cardY += cardHeight + 6;
        }

        maxScroll = Math.max(0, (cardY + (int) scrollOffset) - listBottom);
        ctx.disableScissor();
    }

    private int getCardHeight(Module module) {
        int base = 34; // имя + описание
        if (expandedModules.contains(module)) {
            base += module.getSettings().size() * 22; // каждая настройка
            base += 26; // строка бинда
        }
        return base;
    }

    private void renderModuleCard(DrawContext ctx, Module module,
                                  int x, int y, int width, int height,
                                  int mouseX, int mouseY) {
        boolean hovered = isHovered(mouseX, mouseY, x, y, width, height);
        ctx.fill(x, y, x + width, y + height, hovered ? Theme.BG_CARD_HOVER : Theme.BG_CARD);
        drawBorder(ctx, x, y, width, height, Theme.BORDER);

        // имя и описание
        int nameColor = module.isEnabled() ? Theme.ACCENT : Theme.TEXT_PRIMARY;
        ctx.drawText(textRenderer, module.getName(), x + PADDING, y + 7, nameColor, false);
        ctx.drawText(textRenderer, module.getDescription(), x + PADDING, y + 19, Theme.TEXT_MUTED, false);

        // стрелка раскрытия настроек
        boolean expanded = expandedModules.contains(module);
        String arrow = expanded ? "v" : ">";
        ctx.drawText(textRenderer, arrow, x + width - 14, y + 12, Theme.TEXT_SECONDARY, false);

        // тумблер
        renderToggle(ctx, x + width - 46, y + 10, module.isEnabled());

        // настройки (если раскрыто)
        if (expanded) {
            int settingY = y + 36;
            for (Setting setting : module.getSettings()) {
                renderSetting(ctx, setting, x + PADDING, settingY, width - PADDING * 2, mouseX, mouseY);
                settingY += 22;
            }
            renderBindRow(ctx, module, x + PADDING, settingY, width - PADDING * 2, mouseX, mouseY);
        }
    }

    /** Пилюля-тумблер 24x12 с кружком. */
    private void renderToggle(DrawContext ctx, int x, int y, boolean on) {
        int w = 24, h = 12;
        ctx.fill(x, y, x + w, y + h, on ? Theme.ACCENT : Theme.TOGGLE_OFF);
        int knobX = on ? x + w - h + 2 : x + 2;
        ctx.fill(knobX, y + 2, knobX + h - 4, y + h - 2, on ? Theme.TEXT_ON_ACCENT : Theme.TOGGLE_KNOB);
    }

    private void renderSetting(DrawContext ctx, Setting setting,
                               int x, int y, int width, int mouseX, int mouseY) {
        ctx.drawText(textRenderer, setting.getName(), x, y + 4, Theme.TEXT_SECONDARY, false);

        if (setting instanceof BooleanSetting bool) {
            renderToggle(ctx, x + width - 26, y + 3, bool.getValue());

        } else if (setting instanceof SliderSetting slider) {
            int trackWidth = 90;
            int trackX = x + width - trackWidth;
            int trackY = y + 8;
            // значение над слайдером справа
            String valText = slider.getDisplayValue();
            ctx.drawText(textRenderer, valText,
                    trackX - textRenderer.getWidth(valText) - 6, y + 4, Theme.ACCENT, false);
            // трек
            ctx.fill(trackX, trackY, trackX + trackWidth, trackY + 2, Theme.SLIDER_TRACK);
            // заполненная часть
            int filled = (int) (trackWidth * slider.getFraction());
            ctx.fill(trackX, trackY, trackX + filled, trackY + 2, Theme.ACCENT);
            // ползунок
            ctx.fill(trackX + filled - 2, trackY - 3, trackX + filled + 2, trackY + 5, Theme.ACCENT);

        } else if (setting instanceof ModeSetting mode) {
            int boxWidth = 70;
            int boxX = x + width - boxWidth;
            ctx.fill(boxX, y, boxX + boxWidth, y + 16, Theme.BG_INPUT);
            drawBorder(ctx, boxX, y, boxWidth, 16, Theme.BORDER);
            ctx.drawText(textRenderer, mode.getValue(), boxX + 5, y + 4, Theme.TEXT_PRIMARY, false);
            ctx.drawText(textRenderer, "v", boxX + boxWidth - 10, y + 4, Theme.TEXT_MUTED, false);
        }
    }

    /** Строка бинда: [Кнопка] [HOLD|TOGGLE] */
    private void renderBindRow(DrawContext ctx, Module module,
                               int x, int y, int width, int mouseX, int mouseY) {
        ctx.drawText(textRenderer, "Бинд", x, y + 6, Theme.TEXT_SECONDARY, false);

        // кнопка клавиши
        String keyName = getKeyName(module);
        boolean listening = bindListening == module;
        int keyBoxWidth = 74;
        int keyBoxX = x + width - keyBoxWidth - 110;
        ctx.fill(keyBoxX, y, keyBoxX + keyBoxWidth, y + 18, Theme.BG_INPUT);
        drawBorder(ctx, keyBoxX, y, keyBoxWidth, 18, listening ? Theme.ACCENT : Theme.BORDER);
        String keyText = listening ? "..." : keyName;
        ctx.drawText(textRenderer, keyText,
                keyBoxX + (keyBoxWidth - textRenderer.getWidth(keyText)) / 2, y + 5,
                listening ? Theme.ACCENT : Theme.TEXT_PRIMARY, false);

        // переключатель HOLD / TOGGLE
        int modeWidth = 52;
        int holdX = x + width - modeWidth * 2 - 2;
        int toggleX = x + width - modeWidth;
        boolean isHold = module.getBindMode() == Module.BindMode.HOLD;

        ctx.fill(holdX, y, holdX + modeWidth, y + 18, isHold ? Theme.ACCENT : Theme.BG_INPUT);
        ctx.drawText(textRenderer, "HOLD",
                holdX + (modeWidth - textRenderer.getWidth("HOLD")) / 2, y + 5,
                isHold ? Theme.TEXT_ON_ACCENT : Theme.TEXT_SECONDARY, false);

        ctx.fill(toggleX, y, toggleX + modeWidth, y + 18, !isHold ? Theme.ACCENT : Theme.BG_INPUT);
        ctx.drawText(textRenderer, "TOGGLE",
                toggleX + (modeWidth - textRenderer.getWidth("TOGGLE")) / 2, y + 5,
                !isHold ? Theme.TEXT_ON_ACCENT : Theme.TEXT_SECONDARY, false);
    }

    private void renderDropdownList(DrawContext ctx, int mouseX, int mouseY) {
        List<String> modes = openDropdown.getModes();
        int itemHeight = 14;
        int listHeight = modes.size() * itemHeight;

        ctx.fill(dropdownX, dropdownY, dropdownX + dropdownWidth, dropdownY + listHeight, Theme.BG_DROPDOWN);
        drawBorder(ctx, dropdownX, dropdownY, dropdownWidth, listHeight, Theme.BORDER);

        for (int i = 0; i < modes.size(); i++) {
            int itemY = dropdownY + i * itemHeight;
            boolean selected = i == openDropdown.getIndex();
            boolean hovered = isHovered(mouseX, mouseY, dropdownX, itemY, dropdownWidth, itemHeight);
            if (hovered) {
                ctx.fill(dropdownX, itemY, dropdownX + dropdownWidth, itemY + itemHeight, Theme.BG_CARD_HOVER);
            }
            int color = selected ? Theme.ACCENT : Theme.TEXT_PRIMARY;
            ctx.drawText(textRenderer, modes.get(i), dropdownX + 5, itemY + 3, color, false);
            if (selected) {
                ctx.drawText(textRenderer, "+", dropdownX + dropdownWidth - 10, itemY + 3, Theme.ACCENT, false);
            }
        }
    }

    // ============================================================
    // ВВОД
    // ============================================================

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return super.mouseClicked(mouseX, mouseY, button);

        // 1) открытый дропдаун перехватывает клик
        if (openDropdown != null) {
            int itemHeight = 14;
            int listHeight = openDropdown.getModes().size() * itemHeight;
            if (isHovered(mouseX, mouseY, dropdownX, dropdownY, dropdownWidth, listHeight)) {
                int index = (int) ((mouseY - dropdownY) / itemHeight);
                openDropdown.setIndex(index);
            }
            openDropdown = null;
            return true;
        }

        // 2) сайдбар
        int itemY = winY + 30;
        for (ModuleCategory category : ModuleCategory.values()) {
            if (isHovered(mouseX, mouseY, winX + 4, itemY, SIDEBAR_WIDTH - 8, 16)) {
                selectedCategory = category;
                scrollOffset = 0;
                expandedModules.clear();
                bindListening = null;
                return true;
            }
            itemY += 20;
        }

        // 3) карточки модулей
        int listX = winX + SIDEBAR_WIDTH + PADDING;
        int listWidth = WINDOW_WIDTH - SIDEBAR_WIDTH - PADDING * 2;
        int cardY = winY + 30 - (int) scrollOffset;

        for (Module module : ModuleManager.getInstance().getByCategory(selectedCategory)) {
            int cardHeight = getCardHeight(module);

            if (isHovered(mouseX, mouseY, listX, cardY, listWidth, cardHeight)) {
                if (handleCardClick(module, listX, cardY, listWidth, mouseX, mouseY)) {
                    return true;
                }
            }
            cardY += cardHeight + 6;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Клик внутри карточки. Возвращает true, если клик обработан. */
    private boolean handleCardClick(Module module, int x, int y, int width,
                                    double mouseX, double mouseY) {
        // тумблер модуля
        if (isHovered(mouseX, mouseY, x + width - 48, y + 6, 30, 20)) {
            module.toggle();
            return true;
        }

        // заголовок карточки (раскрыть/свернуть)
        if (mouseY < y + 34) {
            if (expandedModules.contains(module)) expandedModules.remove(module);
            else expandedModules.add(module);
            return true;
        }

        if (!expandedModules.contains(module)) return false;

        // настройки
        int settingY = y + 36;
        int innerX = x + PADDING;
        int innerWidth = width - PADDING * 2;

        for (Setting setting : module.getSettings()) {
            if (mouseY >= settingY && mouseY < settingY + 22) {
                return handleSettingClick(setting, innerX, settingY, innerWidth, mouseX);
            }
            settingY += 22;
        }

        // строка бинда
        if (mouseY >= settingY && mouseY < settingY + 22) {
            return handleBindRowClick(module, innerX, settingY, innerWidth, mouseX);
        }

        return false;
    }

    private boolean handleSettingClick(Setting setting, int x, int y, int width, double mouseX) {
        if (setting instanceof BooleanSetting bool) {
            if (mouseX >= x + width - 30) {
                bool.toggle();
                return true;
            }

        } else if (setting instanceof SliderSetting slider) {
            int trackWidth = 90;
            int trackX = x + width - trackWidth;
            if (mouseX >= trackX - 4 && mouseX <= trackX + trackWidth + 4) {
                draggingSlider = slider;
                draggingSliderX = trackX;
                draggingSliderWidth = trackWidth;
                slider.setFromFraction((mouseX - trackX) / trackWidth);
                return true;
            }

        } else if (setting instanceof ModeSetting mode) {
            int boxWidth = 70;
            int boxX = x + width - boxWidth;
            if (mouseX >= boxX) {
                openDropdown = mode;
                dropdownX = boxX;
                dropdownY = y + 17;
                dropdownWidth = boxWidth;
                return true;
            }
        }
        return false;
    }

    private boolean handleBindRowClick(Module module, int x, int y, int width, double mouseX) {
        int keyBoxWidth = 74;
        int keyBoxX = x + width - keyBoxWidth - 110;
        int modeWidth = 52;
        int holdX = x + width - modeWidth * 2 - 2;
        int toggleX = x + width - modeWidth;

        if (mouseX >= keyBoxX && mouseX < keyBoxX + keyBoxWidth) {
            bindListening = module; // начинаем слушать следующую клавишу
            return true;
        }
        if (mouseX >= holdX && mouseX < holdX + modeWidth) {
            module.setBindMode(Module.BindMode.HOLD);
            return true;
        }
        if (mouseX >= toggleX && mouseX < toggleX + modeWidth) {
            module.setBindMode(Module.BindMode.TOGGLE);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button,
                                double deltaX, double deltaY) {
        if (draggingSlider != null) {
            draggingSlider.setFromFraction((mouseX - draggingSliderX) / draggingSliderWidth);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingSlider = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY,
                                 double horizontalAmount, double verticalAmount) {
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - verticalAmount * 14));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // режим прослушивания бинда
        if (bindListening != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                bindListening.setKeyCode(-1); // ESC сбрасывает бинд
            } else {
                bindListening.setKeyCode(keyCode);
            }
            bindListening = null;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    // ============================================================
    // УТИЛИТЫ
    // ============================================================

    private String getKeyName(Module module) {
        int key = module.getKeyCode();
        if (key == -1) return "Нет";
        return InputUtil.fromKeyCode(key, 0).getLocalizedText().getString().toUpperCase();
    }

    private boolean isHovered(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    private void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);             // верх
        ctx.fill(x, y + h - 1, x + w, y + h, color);     // низ
        ctx.fill(x, y, x + 1, y + h, color);             // лево
        ctx.fill(x + w - 1, y, x + w, y + h, color);     // право
    }
}
