package com.reachfly.mixin;

import com.reachfly.FreecamHandler;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MouseHandler.class)
public abstract class FreecamLookMixin {
    @Redirect(method = "turnPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void reachfly$cameraLook(LocalPlayer player, double x, double y) {
        if (!FreecamHandler.turn(x, y)) player.turn(x, y);
    }
}