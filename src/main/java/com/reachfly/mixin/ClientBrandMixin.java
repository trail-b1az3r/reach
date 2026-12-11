package com.reachfly.mixin;

import com.reachfly.ClientNetworkPolicy;
import net.minecraft.client.ClientBrandRetriever;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Only changes the self-reported brand, not Fabric channels or server validation. */
@Mixin(ClientBrandRetriever.class)
public class ClientBrandMixin {
    @Inject(method = "getClientModName", at = @At("HEAD"), cancellable = true)
    private static void reachfly$localBrand(CallbackInfoReturnable<String> cir) {
        if (ClientNetworkPolicy.isLocalOnly()) {
            cir.setReturnValue("vanilla");
        }
    }
}
