package ru.fullbright;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public final class FullbrightClient implements ClientModInitializer {
    public static boolean enabled, autoSprint, speed, noFall, creativeFly, playerGlow;
    public static boolean killAura, aimAssist, esp;
    public static boolean auraPlayers = true, auraAnimals = false, auraHostile = false;
    public static boolean espPlayers = true, espAnimals = true, espHostile = true;
    public static int auraCooldown = 10;
    public static double auraRange = 4.2, espRange = 48.0, speedMultiplier = 1.18;
    public static float aimStrength = 0.35F;
    public static float noFallThreshold = 2.0F;
    private static KeyBinding openMenuKey;
    private static int auraDelay;

    @Override public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fullbright.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_INSERT, KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new FullbrightScreen());
                else if (client.currentScreen instanceof FullbrightScreen) client.setScreen(null);
            }
            tickModules(client);
        });
    }

    private static boolean isHostile(LivingEntity e) {
        return e.getType().getSpawnGroup() == net.minecraft.entity.SpawnGroup.MONSTER;
    }
    private static boolean validAuraTarget(LivingEntity e, PlayerEntity self) {
        if (e == self || !e.isAlive() || self.distanceTo(e) > auraRange) return false;
        if (e instanceof PlayerEntity p) return auraPlayers && !p.isSpectator() && !p.isCreative();
        if (e instanceof AnimalEntity) return auraAnimals;
        return auraHostile && isHostile(e);
    }
    private static void tickModules(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        var player = client.player;
        if (autoSprint && client.currentScreen == null && client.options.forwardKey.isPressed()
                && !client.options.sneakKey.isPressed() && !player.isSneaking()
                && player.getHungerManager().getFoodLevel() > 6) player.setSprinting(true);
        if (speed && client.currentScreen == null && player.isOnGround()
                && (client.options.forwardKey.isPressed() || client.options.backKey.isPressed()
                || client.options.leftKey.isPressed() || client.options.rightKey.isPressed())) {
            var v = player.getVelocity();
            player.setVelocity(v.x * speedMultiplier, v.y, v.z * speedMultiplier);
        }
        if (noFall && player.fallDistance > noFallThreshold) player.fallDistance = 0.0F;
        if (creativeFly && player.getAbilities().allowFlying) player.getAbilities().flying = true;

        if (esp || playerGlow) {
            for (LivingEntity e : client.world.getEntitiesByClass(LivingEntity.class,
                    player.getBoundingBox().expand(espRange), e -> e != player && e.isAlive())) {
                boolean show = e instanceof PlayerEntity ? (espPlayers || playerGlow)
                        : e instanceof AnimalEntity ? (espAnimals || playerGlow) : (espHostile || playerGlow);
                e.setGlowing(show);
            }
        }

        if ((killAura || aimAssist) && client.currentScreen == null && client.interactionManager != null) {
            LivingEntity target = client.world.getEntitiesByClass(LivingEntity.class,
                    player.getBoundingBox().expand(auraRange), e -> validAuraTarget(e, player)).stream()
                    .min((a,b) -> Double.compare(player.squaredDistanceTo(a), player.squaredDistanceTo(b)))
                    .orElse(null);
            if (target != null) {
                double dx = target.getX() - player.getX(), dy = target.getEyeY() - player.getEyeY();
                double dz = target.getZ() - player.getZ(), horizontal = Math.sqrt(dx*dx + dz*dz);
                float yaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
                float pitch = (float)-Math.toDegrees(Math.atan2(dy, horizontal));
                if (aimAssist || killAura) {
                    player.setYaw(player.getYaw() + MathHelper.wrapDegrees(yaw-player.getYaw()) * aimStrength);
                    player.setPitch(player.getPitch() + (pitch-player.getPitch()) * aimStrength);
                }
                if (killAura && auraDelay <= 0 && player.getAttackCooldownProgress(0.0F) >= 1.0F) {
                    client.interactionManager.attackEntity(player, target);
                    player.swingHand(Hand.MAIN_HAND);
                    auraDelay = auraCooldown;
                }
            }
        }
        if (auraDelay > 0) auraDelay--;
    }

    public static void toggleFullbright() { enabled=!enabled; MinecraftClient c=MinecraftClient.getInstance(); if(c.world!=null)c.worldRenderer.reload(); }
    public static void toggleAutoSprint(){autoSprint=!autoSprint;}
    public static void toggleSpeed(){speed=!speed;}
    public static void toggleNoFall(){noFall=!noFall;}
    public static void toggleCreativeFly(){MinecraftClient c=MinecraftClient.getInstance();if(c.player!=null&&c.player.getAbilities().allowFlying){creativeFly=!creativeFly;if(!creativeFly)c.player.getAbilities().flying=false;}}
    public static void togglePlayerGlow(){playerGlow=!playerGlow;}
    public static void toggleKillAura(){killAura=!killAura;}
    public static void toggleAimAssist(){aimAssist=!aimAssist;}
    public static void toggleEsp(){esp=!esp;}
}
