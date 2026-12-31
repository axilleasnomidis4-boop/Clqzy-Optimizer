package dev.optimizer.mixin;

import dev.optimizer.CrystalTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class ClientTickMixin {
    @Shadow
    public ClientWorld world;

    @Inject(method = "tick", at = @At("TAIL"))
    private void optimizer$tick(CallbackInfo ci) {
        CrystalTracker.tick(this.world);
    }
}
