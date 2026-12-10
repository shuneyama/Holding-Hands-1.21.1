package net.shune.hh.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.shune.hh.maozinha.RegrasSeguidorMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class InteracaoClienteSeguidorMixin {

    @Inject(method = "useItemOn(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"), cancellable = true)
    private void holdinghands_impedirBloco(LocalPlayer jogador, InteractionHand mao, BlockHitResult alvo,
                                           CallbackInfoReturnable<InteractionResult> cir) {
        if (RegrasSeguidorMaozinha.blocosBloqueados(jogador)) cir.setReturnValue(InteractionResult.PASS);
    }

    @Inject(method = "useItem(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"), cancellable = true)
    private void holdinghands_impedirItem(Player jogador, InteractionHand mao, CallbackInfoReturnable<InteractionResult> cir) {
        if (RegrasSeguidorMaozinha.itensBloqueados(jogador)) cir.setReturnValue(InteractionResult.PASS);
    }
}
