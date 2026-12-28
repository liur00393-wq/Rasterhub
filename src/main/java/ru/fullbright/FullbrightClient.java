package ru.fullbright;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class FullbrightClient implements ClientModInitializer {
    public static boolean enabled = false;
    public static boolean autoSprint = false;
    private static double previousGamma = 1.0;
    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fullbright.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_INSERT,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new FullbrightScreen());
                } else if (client.currentScreen instanceof FullbrightScreen) {
                    client.setScreen(null);
                }
            }

            if (autoSprint && client.player != null && client.currentScreen == null
                    && client.options.forwardKey.isPressed()
                    && !client.player.isSneaking()
                    && client.player.getHungerManager().getFoodLevel() > 6) {
                client.player.setSprinting(true);
            }
        });
    }

    public static void toggle() {
        var client = net.minecraft.client.MinecraftClient.getInstance();
        if (client == null) return;
        var gamma = client.options.getGamma();
        if (!enabled) {
            previousGamma = gamma.getValue();
            gamma.setValue(16.0);
            enabled = true;
        } else {
            gamma.setValue(previousGamma);
            enabled = false;
        }
    }

    public static void toggleAutoSprint() {
        autoSprint = !autoSprint;
        var client = net.minecraft.client.MinecraftClient.getInstance();
        if (!autoSprint && client != null && client.player != null) {
            client.player.setSprinting(false);
        }
    }
}
