package com.teaga.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.teaga.client.TeagaClient;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
public class CameraMixin {
    @WrapOperation(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
    private void teaga$orbit(Camera camera, float yaw, float pitch, Operation<Void> original) {
        if (TeagaClient.freelooking) original.call(camera, TeagaClient.freeYaw, TeagaClient.freePitch);
        else original.call(camera, yaw, pitch);
    }
}
