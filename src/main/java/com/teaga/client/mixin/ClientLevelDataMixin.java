package com.teaga.client.mixin;

import com.teaga.client.TeagaClient;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.ClientLevelData.class)
public class ClientLevelDataMixin {
    @Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
    private void teaga$time(CallbackInfoReturnable<Long> cir) {
        if (TeagaClient.on(TeagaClient.TIME)) cir.setReturnValue((long) TeagaClient.DATA[9]);
    }
}
