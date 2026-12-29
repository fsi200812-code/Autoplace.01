package com.example.autoplace;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

/** Состояние AutoPlace: когда он активен и когда можно ставить следующий блок. */
public class AutoPlaceModule {
    /** 20 тиков = 1 секунда. Всё считается в тиках, поэтому не зависит от FPS. */
    private static final int WINDOW = 20;
    /** Если кликов не было столько тиков, серия считается оконченной. */
    private static final int STOP_AFTER = 5;

    private final Settings settings;
    private final PlacementLogic logic = new PlacementLogic();

    /** Сколько кликов было в каждом из последних 20 тиков (кольцевой буфер). */
    private final int[] clicks = new int[WINDOW];
    private int slot = 0;
    private int sinceClick = STOP_AFTER + 1;
    private int cooldown = 0;

    public AutoPlaceModule(Settings settings) {
        this.settings = settings;
    }

    public void onClick() {
        clicks[slot]++;
        sinceClick = 0;
    }

    public void reset() {
        for (int i = 0; i < WINDOW; i++) {
            clicks[i] = 0;
        }
        sinceClick = STOP_AFTER + 1;
        cooldown = 0;
    }

    public void onTickEnd(Minecraft mc) {
        if (cooldown > 0) {
            cooldown--;
        }
        if (settings.enabled && cooldown == 0 && canAct(mc) && triggered(mc)) {
            if (logic.tryPlace(mc, settings)) {
                cooldown = settings.delayTicks;
            }
        }
        // сдвигаем окно кликов на следующий тик
        slot = (slot + 1) % WINDOW;
        clicks[slot] = 0;
        if (sinceClick <= STOP_AFTER) {
            sinceClick++;
        }
    }

    private boolean canAct(Minecraft mc) {
        return mc.currentScreen == null
                && mc.inGameHasFocus
                && !mc.thePlayer.isSpectator()
                && !mc.thePlayer.isUsingItem();
    }

    private boolean triggered(Minecraft mc) {
        if (!settings.clickMode) {
            return GameSettings.isKeyDown(mc.gameSettings.keyBindUseItem);
        }
        if (sinceClick > STOP_AFTER) {
            return false;
        }
        int total = 0;
        for (int c : clicks) {
            total += c;
        }
        return total >= settings.minCps;
    }
}
