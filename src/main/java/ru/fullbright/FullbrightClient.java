package ru.fullbright;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public final class FullbrightClient implements ClientModInitializer {
    public static boolean enabled = false;
    public static boolean autoSprint = false;
    public static boolean speed = false;
    public static boolean noFall = false;
    public static boolean creativeFly = false;
    public static boolean playerGlow = false;
    public static boolean killAura = false;
    public static boolean aimAssist = false;
    public static boolean esp = false;
    private static KeyBinding openMenuKey;
    private static int auraDelay = 0;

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

        if (noFall && player.fallDistance > 2.0F) player.fallDistance = 0.0F;

        if (creativeFly && player.getAbilities().allowFlying) player.getAbilities().flying = true;

        if (esp || playerGlow) {
            for (LivingEntity entity : client.world.getEntitiesByClass(
                    LivingEntity.class, player.getBoundingBox().expand(128.0),
                    entity -> entity != player && entity.isAlive())) {
                entity.setGlowing(true);
            }
        } else {
            for (LivingEntity entity : client.world.getEntitiesByClass(
                    LivingEntity.class, player.getBoundingBox().expand(128.0),
                    entity -> entity != player && entity.isGlowing())) {
                entity.setGlowing(false);
            }
        }

        if ((killAura || aimAssist) && client.currentScreen == null && client.interactionManager != null) {
            PlayerEntity target = client.world.getPlayers().stream()
                    .filter(other -> other != player && other.isAlive() && !other.isSpectator()
                            && !other.isCreative() && player.distanceTo(other) <= 4.2F)
                    .min((a, b) -> Double.compare(player.squaredDistanceTo(a), player.squaredDistanceTo(b)))
                    .orElse(null);

            if (target != null) {
                if (aimAssist || killAura) {
                    double dx = target.getX() - player.getX();
                    double dy = target.getEyeY() - player.getEyeY();
                    double dz = target.getZ() - player.getZ();
                    double horizontal = Math.sqrt(dx * dx + dz * dz);
                    float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
                    float targetPitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
                    player.setYaw(player.getYaw() + MathHelper.wrapDegrees(targetYaw - player.getYaw()) * 0.35F);
                    player.setPitch(player.getPitch() + (targetPitch - player.getPitch()) * 0.35F);
                }
                if (killAura && auraDelay <= 0 && player.getAttackCooldownProgress(0.0F) >= 1.0F) {
                    client.interactionManager.attackEntity(player, target);
                    player.swingHand(Hand.MAIN_HAND);
                    auraDelay = 10;
                }
            }
        }
        if (auraDelay > 0) auraDelay--;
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
    public static void toggleKillAura() { killAura = !killAura; }
    public static void toggleAimAssist() { aimAssist = !aimAssist; }
    public static void toggleEsp() { esp = !esp; }
}
