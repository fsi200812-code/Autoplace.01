package com.example.autoplace;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

public class EventHandler {
    private final AutoPlaceModule module;
    private final Settings settings;
    private final KeyBinding toggle;
    private final KeyBinding menu;

    public EventHandler(AutoPlaceModule module, Settings settings, KeyBinding toggle, KeyBinding menu) {
        this.module = module;
        this.settings = settings;
        this.toggle = toggle;
        this.menu = menu;
    }

    /** Клики, когда "использовать" назначено на кнопку мыши (коды мыши: кнопка - 100). */
    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (event.buttonstate
                && event.button - 100 == Minecraft.getMinecraft().gameSettings.keyBindUseItem.getKeyCode()) {
            module.onClick();
        }
    }

    /** Клики, когда "использовать" назначено на клавиатуру. */
    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent()
                && Keyboard.getEventKey() == Minecraft.getMinecraft().gameSettings.keyBindUseItem.getKeyCode()) {
            module.onClick();
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        // END: позиция и поворот этого тика уже отправлены серверу
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) {
            module.reset();
            return;
        }
        while (toggle.isPressed()) {
            settings.enabled = !settings.enabled;
            settings.save();
            module.reset();
            mc.thePlayer.addChatMessage(new ChatComponentText("AutoPlace: " + (settings.enabled ? "ON" : "OFF")));
        }
        while (menu.isPressed()) {
            mc.displayGuiScreen(new SettingsGui(settings));
        }
        module.onTickEnd(mc);
    }
}
