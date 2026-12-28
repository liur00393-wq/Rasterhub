package ru.fullbright;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public final class FullbrightClient implements ClientModInitializer {
    public static boolean enabled, autoSprint, speed, noFall, creativeFly, playerGlow;
    public static boolean killAura, aimAssist, esp, autoMace;
    public static boolean auraPlayers = true, auraAnimals = false, auraHostile = false;
    public static boolean espPlayers = true, espAnimals = true, espHostile = true;
    public static int auraCooldown = 10;
    public static double auraRange = 4.2, espRange = 48.0, speedMultiplier = 1.18, maceRange = 5.0;
    public static float aimStrength = 0.35F;
    public static float noFallThreshold = 2.0F;
    private static KeyBinding openMenuKey;
    private static int auraDelay, maceDelay;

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
        WorldRenderEvents.AFTER_ENTITIES.register(FullbrightClient::renderEsp);
    }

    private static boolean isHostile(LivingEntity e) {
        return e.getType().getSpawnGroup() == net.minecraft.entity.SpawnGroup.MONSTER;
    }
    private static boolean validAuraTarget(LivingEntity e, PlayerEntity self) {
        if (e == self || !e.isAlive() || e.isRemoved() || self.distanceTo(e) > auraRange || !self.canSee(e)) return false;
        if (e instanceof PlayerEntity p) return auraPlayers && !p.isSpectator() && !p.isCreative();
        if (e instanceof AnimalEntity) return auraAnimals;
        return auraHostile && isHostile(e);
    }
    private static LivingEntity nearestTarget(MinecraftClient client, double range) {
        PlayerEntity self = client.player;
        if (self == null || client.world == null) return null;
        return client.world.getEntitiesByClass(LivingEntity.class, self.getBoundingBox().expand(range),
                e -> e != self && e.isAlive() && !e.isRemoved() && self.distanceTo(e) <= range
                        && self.canSee(e) && (e instanceof PlayerEntity p
                        ? auraPlayers && !p.isSpectator() && !p.isCreative()
                        : e instanceof AnimalEntity ? auraAnimals : auraHostile && isHostile(e)))
                .stream().min((a,b) -> Double.compare(self.squaredDistanceTo(a), self.squaredDistanceTo(b)))
                .orElse(null);
    }
    private static float[] anglesTo(PlayerEntity player, LivingEntity target) {
        double dx = target.getX() - player.getX();
        double dy = target.getEyeY() - player.getEyeY();
        double dz = target.getZ() - player.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        return new float[]{(float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0),
                (float)-Math.toDegrees(Math.atan2(dy, horizontal))};
    }
    private static void aimAt(PlayerEntity player, LivingEntity target, float strength) {
        float[] a = anglesTo(player, target);
        player.setYaw(player.getYaw() + MathHelper.wrapDegrees(a[0] - player.getYaw()) * strength);
        player.setPitch(player.getPitch() + (a[1] - player.getPitch()) * strength);
    }
    private static void tickModules(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        PlayerEntity player = client.player;
        if (autoSprint && client.currentScreen == null && client.options.forwardKey.isPressed()
                && !client.options.sneakKey.isPressed() && !player.isSneaking()
                && player.getHungerManager().getFoodLevel() > 6) player.setSprinting(true);
        if (speed && client.currentScreen == null && player.isOnGround()
                && (client.options.forwardKey.isPressed() || client.options.backKey.isPressed()
                || client.options.leftKey.isPressed() || client.options.rightKey.isPressed())) {
            Vec3d v = player.getVelocity();
            player.setVelocity(v.x * speedMultiplier, v.y, v.z * speedMultiplier);
        }
        if (noFall && player.fallDistance > noFallThreshold) player.fallDistance = 0.0F;
        if (creativeFly && player.getAbilities().allowFlying) player.getAbilities().flying = true;

        if ((killAura || aimAssist) && client.currentScreen == null && client.interactionManager != null) {
            LivingEntity target = nearestTarget(client, auraRange);
            if (target != null) {
                aimAt(player, target, aimStrength);
                float[] desired = anglesTo(player, target);
                float yawError = Math.abs(MathHelper.wrapDegrees(desired[0] - player.getYaw()));
                float pitchError = Math.abs(desired[1] - player.getPitch());
                if (killAura && auraDelay <= 0 && yawError < 22.0F && pitchError < 18.0F
                        && player.getAttackCooldownProgress(0.0F) >= 1.0F) {
                    client.interactionManager.attackEntity(player, target);
                    player.swingHand(Hand.MAIN_HAND);
                    auraDelay = Math.max(1, auraCooldown);
                }
            }
        }
        if (autoMace && client.currentScreen == null && client.interactionManager != null) tickAutoMace(client);
        if (auraDelay > 0) auraDelay--;
        if (maceDelay > 0) maceDelay--;
    }

    private static void tickAutoMace(MinecraftClient client) {
        PlayerEntity player = client.player;
        int maceSlot = -1;
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getStack(i).isOf(Items.MACE)) { maceSlot = i; break; }
        }
        if (maceSlot < 0) return;
        LivingEntity target = nearestTarget(client, maceRange);
        if (target == null) return;
        player.getInventory().selectedSlot = maceSlot;
        aimAt(player, target, Math.max(0.25F, aimStrength));
        if (player.isOnGround() && player.getAttackCooldownProgress(0.0F) >= 1.0F) {
            player.jump();
            return;
        }
        if (player.getVelocity().y < -0.12 && player.fallDistance >= 1.5F
                && player.distanceTo(target) <= 3.6F && maceDelay <= 0
                && player.getAttackCooldownProgress(0.0F) >= 1.0F) {
            client.interactionManager.attackEntity(player, target);
            player.swingHand(Hand.MAIN_HAND);
            maceDelay = 8;
        }
    }

    private static void renderEsp(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || (!esp && !playerGlow)
                || context.matrices() == null || context.consumers() == null) return;
        MatrixStack matrices = context.matrices();
        Vec3d camera = client.gameRenderer.getCamera().getPos();
        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());
        matrices.push();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        for (LivingEntity entity : client.world.getEntitiesByClass(LivingEntity.class,
                client.player.getBoundingBox().expand(espRange),
                e -> e != client.player && e.isAlive() && client.player.distanceTo(e) <= espRange)) {
            boolean show = entity instanceof PlayerEntity ? (espPlayers || playerGlow)
                    : entity instanceof AnimalEntity ? (espAnimals || playerGlow)
                    : (espHostile || playerGlow) && isHostile(entity);
            if (!show) continue;
            float red = entity instanceof PlayerEntity ? 0.75F : entity instanceof AnimalEntity ? 0.25F : 1.0F;
            float green = entity instanceof PlayerEntity ? 0.25F : entity instanceof AnimalEntity ? 1.0F : 0.2F;
            float blue = entity instanceof PlayerEntity ? 1.0F : entity instanceof AnimalEntity ? 0.35F : 0.15F;
            WorldRenderer.drawBox(matrices, lines, entity.getBoundingBox().expand(0.04),
                    red, green, blue, 0.95F);
        }
        matrices.pop();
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
    public static void toggleAutoMace(){autoMace=!autoMace;}
}
