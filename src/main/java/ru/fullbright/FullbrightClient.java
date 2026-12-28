package ru.fullbright;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import org.lwjgl.glfw.GLFW;

public final class FullbrightClient implements ClientModInitializer {
    public static boolean enabled, autoSprint, speed, noFall, creativeFly, playerGlow;
    public static boolean killAura, aimAssist, esp, autoMace;
    public static boolean auraPlayers = true, auraAnimals = false, auraHostile = false;
    public static boolean espPlayers = true, espAnimals = true, espHostile = true;
    public static int auraCooldown = 10, maceCooldown = 8;
    public static float maceFallHeight = 1.5F;
    public static double auraRange = 4.2, espRange = 48.0, speedMultiplier = 1.18, maceRange = 5.0;
    public static float aimStrength = 0.35F;
    public static float noFallThreshold = 2.0F;
    private static KeyBinding openMenuKey;
    private static int auraDelay, maceDelay;
    private static float silentYaw, silentPitch;
    private static boolean silentInitialized;
    private static int macePhase, macePhaseTicks, maceSlot = -1, windSlot = -1;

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
        var hitbox = target.getBoundingBox();
        double aimX = (hitbox.minX + hitbox.maxX) * 0.5;
        double aimY = (hitbox.minY + hitbox.maxY) * 0.5;
        double aimZ = (hitbox.minZ + hitbox.maxZ) * 0.5;
        dx = aimX - player.getX();
        double dy = aimY - player.getEyeY();
        double dz = aimZ - player.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        return new float[]{(float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0),
                (float)-Math.toDegrees(Math.atan2(dy, horizontal))};
    }
    // Server-side rotation packet: the local camera/player yaw and pitch are never changed.
    private static void sendSilentRotation(MinecraftClient client, PlayerEntity player, float yaw, float pitch) {
        if (client.getNetworkHandler() != null) {
            client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                    yaw, MathHelper.clamp(pitch, -90.0F, 90.0F), player.isOnGround(), false));
        }
    }

    private static void aimAt(MinecraftClient client, PlayerEntity player, LivingEntity target, float strength) {
        float[] a = anglesTo(player, target);
        if (!silentInitialized) {
            silentYaw = player.getYaw();
            silentPitch = player.getPitch();
            silentInitialized = true;
        }
        silentYaw += MathHelper.wrapDegrees(a[0] - silentYaw) * strength;
        silentPitch += (a[1] - silentPitch) * strength;
        sendSilentRotation(client, player, silentYaw, silentPitch);
    }

    private static void selectSlot(MinecraftClient client, PlayerEntity player, int slot) {
        if (slot < 0 || slot > 8 || client.getNetworkHandler() == null) return;
        player.getInventory().setSelectedSlot(slot);
        client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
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

        // Auto Mace owns rotation while active; otherwise KillAura takes priority over AimAssist.
        if (!autoMace && (killAura || aimAssist) && client.currentScreen == null && client.interactionManager != null) {
            LivingEntity target = nearestTarget(client, auraRange);
            if (target != null) {
                aimAt(client, player, target, aimStrength);
                float[] desired = anglesTo(player, target);
                float yawError = Math.abs(MathHelper.wrapDegrees(desired[0] - silentYaw));
                float pitchError = Math.abs(desired[1] - silentPitch);
                if (killAura && auraDelay <= 0 && yawError < 22.0F && pitchError < 18.0F
                        && player.getAttackCooldownProgress(0.0F) >= 1.0F) {
                    client.interactionManager.attackEntity(player, target);
                    player.swingHand(Hand.MAIN_HAND);
                    auraDelay = Math.max(1, auraCooldown);
                }
            }
        }
        if (autoMace && client.currentScreen == null && client.interactionManager != null) tickAutoMace(client);
        renderEsp(client);
        if (auraDelay > 0) auraDelay--;
        if (maceDelay > 0) maceDelay--;
        if (!killAura && !aimAssist && !autoMace) silentInitialized = false;
    }

    private static void tickAutoMace(MinecraftClient client) {
        PlayerEntity player = client.player;
        LivingEntity target = nearestTarget(client, maceRange);
        if (target == null) { macePhase = 0; return; }

        if (macePhase == 0) {
            maceSlot = -1;
            windSlot = -1;
            for (int i = 0; i < 9; i++) {
                if (player.getInventory().getStack(i).isOf(Items.MACE)) maceSlot = i;
                if (player.getInventory().getStack(i).isOf(Items.WIND_CHARGE)) windSlot = i;
            }
            // Auto Mace requires both items in the hotbar.
            if (maceSlot < 0 || windSlot < 0 || maceDelay > 0 || !player.isOnGround()) return;
            selectSlot(client, player, windSlot);
            // interactItem builds its packet from the player's current rotation.
            // Temporarily set pitch only while creating/sending that packet, then restore
            // it in the same tick so the visible camera never stays pointed downward.
            float savedYaw = player.getYaw();
            float savedPitch = player.getPitch();
            // The server uses the last rotation packet to calculate Wind Charge direction.
            // Send a downward server rotation BEFORE the use-item packet.
            sendSilentRotation(client, player, savedYaw, 90.0F);
            client.interactionManager.interactItem(player, Hand.MAIN_HAND);
            // Keep the local camera untouched; the next Auto Mace phase silently aims at target.
            player.swingHand(Hand.MAIN_HAND);
            macePhase = 1;
            macePhaseTicks = 0;
            return;
        }

        macePhaseTicks++;
        if (macePhase == 1) {
            // Let the use-item packet leave first, then switch back to the mace.
            selectSlot(client, player, maceSlot);
            macePhase = 2;
            macePhaseTicks = 0;
            return;
        }

        aimAt(client, player, target, Math.max(0.25F, aimStrength));
        if (macePhase == 2) {
            // Wait for the Wind Charge explosion to launch the player.
            if (player.getVelocity().y > 0.05 || player.fallDistance > 0.2F) macePhase = 3;
            else if (macePhaseTicks > 24) macePhase = 0;
            return;
        }

        if (player.isOnGround()) { macePhase = 0; return; }
        float[] desired = anglesTo(player, target);
        float yawError = Math.abs(MathHelper.wrapDegrees(desired[0] - silentYaw));
        float pitchError = Math.abs(desired[1] - silentPitch);
        if (player.getVelocity().y < -0.08 && player.fallDistance >= maceFallHeight
                && player.distanceTo(target) <= 3.8F && yawError < 14.0F && pitchError < 14.0F
                && maceDelay <= 0 && player.getAttackCooldownProgress(0.0F) >= 1.0F) {
            client.interactionManager.attackEntity(player, target);
            player.swingHand(Hand.MAIN_HAND);
            maceDelay = maceCooldown;
            macePhase = 0;
        } else if (macePhaseTicks > 80) {
            macePhase = 0;
        }
    }

    private static void renderEsp(MinecraftClient client) {
        if (client.player == null || client.world == null || (!esp && !playerGlow)) return;
        try (var scope = client.worldRenderer.startDrawingGizmos()) {
            for (LivingEntity entity : client.world.getEntitiesByClass(LivingEntity.class,
                    client.player.getBoundingBox().expand(espRange),
                    e -> e != client.player && e.isAlive() && client.player.distanceTo(e) <= espRange)) {
                boolean show = entity instanceof PlayerEntity ? (espPlayers || playerGlow)
                        : entity instanceof AnimalEntity ? (espAnimals || playerGlow)
                        : (espHostile || playerGlow) && isHostile(entity);
                if (!show) continue;
                int color = entity instanceof PlayerEntity ? 0xFFB65CFF
                        : entity instanceof AnimalEntity ? 0xFF48E58A : 0xFFFF5B5B;
                GizmoDrawing.box(entity.getBoundingBox().expand(0.04),
                        DrawStyle.stroked(color, 2.0F)).ignoreOcclusion().withLifespan(100).fadeOut();
            }
        }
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
    public static void toggleAutoMace(){autoMace=!autoMace;if(!autoMace)macePhase=0;}
}
