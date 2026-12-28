package ru.fullbright;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;

public final class FullbrightClient implements ClientModInitializer {
    public static boolean enabled = false;
    public static boolean autoSprint = false;
    public static boolean speed = false;
    public static boolean noFall = false;
    public static boolean creativeFly = false;
    public static boolean playerGlow = false;
    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fullbright.open_menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_INSERT, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new FullbrightScreen());
                else if (client.currentScreen instanceof FullbrightScreen) client.setScreen(null);
            }
            tickModules(client);
        });
    }

    private static void tickModules(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        var player = client.player;

        if (autoSprint && client.currentScreen == null
                && client.options.forwardKey.isPressed()
                && !client.options.sneakKey.isPressed()
                && !player.isSneaking()
                && player.getHungerManager().getFoodLevel() > 6) {
            player.setSprinting(true);
        }

        if (speed && client.currentScreen == null && player.isOnGround()
                && (client.options.forwardKey.isPressed() || client.options.backKey.isPressed()
                || client.options.leftKey.isPressed() || client.options.rightKey.isPressed())) {
            var velocity = player.getVelocity();
            player.setVelocity(velocity.x * 1.18, velocity.y, velocity.z * 1.18);
        }

        if (noFall && player.fallDistance > 2.0F) {
            // Client-side fall damage mitigation; servers may still apply their own fall checks.
            player.fallDistance = 0.0F;
        }

        if (creativeFly && player.getAbilities().allowFlying) {
            player.getAbilities().flying = true;
        }

        for (PlayerEntity other : client.world.getPlayers()) {
            if (other != player) other.setGlowing(playerGlow);
        }
    }

    public static void toggleFullbright() {
        enabled = !enabled;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null) client.worldRenderer.reload();
    }

    public static void toggleAutoSprint() { autoSprint = !autoSprint; }
    public static void toggleSpeed() { speed = !speed; }
    public static void toggleNoFall() { noFall = !noFall; }
    public static void toggleCreativeFly() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.player.getAbilities().allowFlying) {
            creativeFly = !creativeFly;
            if (!creativeFly) client.player.getAbilities().flying = false;
        }
    }
    public static void togglePlayerGlow() { playerGlow = !playerGlow; }
}
