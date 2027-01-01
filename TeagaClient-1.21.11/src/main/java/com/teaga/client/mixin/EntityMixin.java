package com.teaga.client.mixin;

import com.teaga.client.TeagaClient;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void teaga$freelook(double yaw, double pitch, CallbackInfo ci) {
        if (TeagaClient.freelooking && (Object) this instanceof LocalPlayer) {
            TeagaClient.freeYaw += (float) yaw * 0.15F;
            TeagaClient.freePitch = Mth.clamp(TeagaClient.freePitch + (float) pitch * 0.15F, -90F, 90F);
            ci.cancel();
        }
    }
}
