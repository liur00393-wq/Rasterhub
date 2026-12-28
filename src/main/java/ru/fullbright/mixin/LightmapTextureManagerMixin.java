package ru.fullbright.mixin;

import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.fullbright.FullbrightClient;

@Mixin(LightmapTextureManager.class)
public abstract class LightmapTextureManagerMixin {
    @Inject(method = "getBrightness(Lnet/minecraft/world/dimension/DimensionType;I)F",
            at = @At("HEAD"), cancellable = true)
    private static void rasterhub$fullbright(DimensionType type, int lightLevel,
                                              CallbackInfoReturnable<Float> cir) {
        if (FullbrightClient.enabled) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(method = "getBrightness(FI)F", at = @At("HEAD"), cancellable = true)
    private static void rasterhub$fullbright(float ambientLight, int lightLevel,
                                              CallbackInfoReturnable<Float> cir) {
        if (FullbrightClient.enabled) {
            cir.setReturnValue(1.0F);
        }
    }
}
