package com.example.autoplace;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = AutoPlaceMod.MODID, name = "AutoPlace", version = "2.0.0",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class AutoPlaceMod {
    public static final String MODID = "autoplace";

    private Settings settings;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        settings = new Settings(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        KeyBinding toggle = new KeyBinding("Toggle AutoPlace", Keyboard.KEY_R, "AutoPlace");
        KeyBinding menu = new KeyBinding("AutoPlace menu", Keyboard.KEY_RSHIFT, "AutoPlace");
        ClientRegistry.registerKeyBinding(toggle);
        ClientRegistry.registerKeyBinding(menu);
        MinecraftForge.EVENT_BUS.register(
                new EventHandler(new AutoPlaceModule(settings), settings, toggle, menu));
    }
}
