package com.example.autoplace;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import java.io.File;

/** Настройки мода. Хранятся в config/autoplace.cfg. */
public class Settings {
    private static final String CAT = Configuration.CATEGORY_GENERAL;

    public boolean enabled;
    /** true: работает при быстрых кликах ПКМ; false: пока ПКМ зажата. */
    public boolean clickMode;
    public int minCps;
    /** За сколько десятых блока до верха нового блока можно ставить. */
    public int heightWindow;
    /** Минимум тиков между установками (1 = каждый тик). */
    public int delayTicks;
    /** Сколько блоков вниз от ног разрешено. */
    public int depth;
    public boolean onlyFalling;
    public boolean onlyInAir;

    private final Configuration config;

    public Settings(File file) {
        config = new Configuration(file);
        config.load();
        enabled = bool("enabled", false);
        clickMode = bool("clickMode", false);
        minCps = number("minCps", 10, 3, 20);
        heightWindow = number("heightWindow", 6, 1, 15);
        delayTicks = number("delayTicks", 1, 1, 5);
        depth = number("depth", 2, 1, 3);
        onlyFalling = bool("onlyFalling", false);
        onlyInAir = bool("onlyInAir", true);
        save();
    }

    private boolean bool(String key, boolean def) {
        return config.get(CAT, key, def).getBoolean(def);
    }

    private int number(String key, int def, int min, int max) {
        int v = config.get(CAT, key, def).getInt(def);
        return Math.max(min, Math.min(max, v));
    }

    private void put(String key, boolean value) {
        config.get(CAT, key, value).set(value);
    }

    private void put(String key, int value) {
        Property p = config.get(CAT, key, value);
        p.set(value);
    }

    public void save() {
        put("enabled", enabled);
        put("clickMode", clickMode);
        put("minCps", minCps);
        put("heightWindow", heightWindow);
        put("delayTicks", delayTicks);
        put("depth", depth);
        put("onlyFalling", onlyFalling);
        put("onlyInAir", onlyInAir);
        if (config.hasChanged()) {
            config.save();
        }
    }
}
