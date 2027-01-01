package com.teaga.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.teaga.client.TeagaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightTexture.class)
public class LightTextureMixin {
    // Altera o gamma so no calculo da luz, sem gravar valor invalido no options.txt
    @WrapOperation(method = "updateLightTexture",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"))
    private Object teaga$fullbright(OptionInstance<?> option, Operation<Object> original) {
        if (TeagaClient.on(TeagaClient.FULLBRIGHT) && option == Minecraft.getInstance().options.gamma()) {
            return 16.0D;
        }
        return original.call(option);
    }
}
