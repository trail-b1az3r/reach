package com.reachfly.mixin;

import com.reachfly.FreecamHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class FreecamInteractionMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void reachfly$noAttack(CallbackInfoReturnable<Boolean> ci) {
        if (FreecamHandler.isActive()) ci.setReturnValue(false);
    }
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void reachfly$noBreak(boolean held, CallbackInfo ci) {
        if (FreecamHandler.isActive()) ci.cancel();
    }
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void reachfly$noUse(CallbackInfo ci) {
        if (FreecamHandler.isActive()) ci.cancel();
    }
}