package dev.optimizer.mixin;

import dev.optimizer.CrystalTracker;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class NetworkHandlerMixin {
    @Inject(method = "onEntitiesDestroy", at = @At("TAIL"))
    private void optimizer$onDestroy(EntitiesDestroyS2CPacket packet, CallbackInfo ci) {
        packet.getEntityIds().forEach((int id) -> CrystalTracker.confirm(id));
    }
}
