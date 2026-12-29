package com.example.autoplace;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

/** Меню: нажатие на кнопку переключает значение по кругу. */
public class SettingsGui extends GuiScreen {
    private static final int DONE = 100;
    private static final int COUNT = 8;

    private final Settings s;

    public SettingsGui(Settings settings) {
        this.s = settings;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        int top = Math.max(24, height / 2 - 110);
        for (int i = 0; i < COUNT; i++) {
            buttonList.add(new GuiButton(i, width / 2 - 110, top + i * 22, 220, 20, label(i)));
        }
        buttonList.add(new GuiButton(DONE, width / 2 - 60, top + COUNT * 22 + 4, 120, 20, "Готово"));
    }

    private String label(int id) {
        switch (id) {
            case 0: return "AutoPlace: " + onOff(s.enabled);
            case 1: return "Активация: " + (s.clickMode ? "быстрые клики" : "зажатая ПКМ");
            case 2: return "Мин. кликов в секунду: " + s.minCps;
            case 3: return "Чувствительность (высота): " + s.heightWindow / 10.0;
            case 4: return "Пауза между блоками, тиков: " + s.delayTicks;
            case 5: return "Глубина под ногами: " + s.depth;
            case 6: return "Только при падении: " + onOff(s.onlyFalling);
            default: return "Только в воздухе: " + onOff(s.onlyInAir);
        }
    }

    private static String onOff(boolean b) {
        return b ? "ВКЛ" : "ВЫКЛ";
    }

    private static int next(int value, int min, int max) {
        return value >= max ? min : value + 1;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case 0: s.enabled = !s.enabled; break;
            case 1: s.clickMode = !s.clickMode; break;
            case 2: s.minCps = next(s.minCps, 3, 20); break;
            case 3: s.heightWindow = next(s.heightWindow, 1, 15); break;
            case 4: s.delayTicks = next(s.delayTicks, 1, 5); break;
            case 5: s.depth = next(s.depth, 1, 3); break;
            case 6: s.onlyFalling = !s.onlyFalling; break;
            case 7: s.onlyInAir = !s.onlyInAir; break;
            default: mc.displayGuiScreen(null); return;
        }
        button.displayString = label(button.id);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "AutoPlace", width / 2, Math.max(10, height / 2 - 126), 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public void onGuiClosed() {
        s.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
