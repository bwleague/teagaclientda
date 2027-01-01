package com.teaga.client.mixin;

import com.teaga.client.TeagaNative;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void teaga$countClick(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        // action 1 = pressionado
        if (action == 1 && Minecraft.getInstance().screen == null) TeagaNative.click(info.button());
    }
}
