package com.reachfly.mixin;

import com.reachfly.FreecamHandler;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class FreecamInputMixin extends ClientInput {
    @Inject(method = "tick", at = @At("TAIL"))
    private void reachfly$freezeInput(CallbackInfo ci) {
        if (FreecamHandler.isActive() || com.reachfly.FlyToCoordsHandler.ownsInput()) {
            keyPresses = Input.EMPTY;
            moveVector = Vec2.ZERO;
        }
    }
}