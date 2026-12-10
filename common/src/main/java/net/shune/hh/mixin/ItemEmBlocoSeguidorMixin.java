package net.shune.hh.mixin;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.shune.hh.maozinha.RegrasSeguidorMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemEmBlocoSeguidorMixin {

    @Inject(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"), cancellable = true)
    private void holdinghands_impedirItemEmBloco(UseOnContext contexto, CallbackInfoReturnable<InteractionResult> cir) {
        if (RegrasSeguidorMaozinha.itensBloqueados(contexto.getPlayer())) cir.setReturnValue(InteractionResult.PASS);
    }
}
