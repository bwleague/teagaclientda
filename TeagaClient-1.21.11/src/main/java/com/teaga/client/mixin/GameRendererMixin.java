package com.teaga.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.teaga.client.TeagaClient;
import com.teaga.client.TeagaNative;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    // bobHurt = tiltViewWhenHurt no Yarn
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void teaga$noHurtcam(CallbackInfo ci) {
        if (TeagaClient.on(TeagaClient.NO_HURTCAM)) ci.cancel();
    }

    @ModifyReturnValue(method = "getFov", at = @At("RETURN"))
    private float teaga$zoom(float fov, Camera camera, float partialTick, boolean useFovSetting) {
        if (!useFovSetting) return fov; // nao mexe no FOV da mao
        boolean held = Minecraft.getInstance().screen == null && TeagaClient.zoomKey.isDown();
        return fov * TeagaNative.zoom(held);
    }
}
