package net.shune.hh.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.shune.hh.maozinha.RegrasSeguidorMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
public abstract class InteracaoServidorSeguidorMixin {

    @Inject(method = "useItemOn(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"), cancellable = true)
    private void holdinghands_impedirBloco(ServerPlayer jogador, Level nivel, ItemStack item, InteractionHand mao,
                                           BlockHitResult alvo, CallbackInfoReturnable<InteractionResult> cir) {
        if (RegrasSeguidorMaozinha.blocosBloqueados(jogador)) cir.setReturnValue(InteractionResult.PASS);
    }

    @Inject(method = "useItem(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"), cancellable = true)
    private void holdinghands_impedirItem(ServerPlayer jogador, Level nivel, ItemStack item, InteractionHand mao,
                                          CallbackInfoReturnable<InteractionResult> cir) {
        if (RegrasSeguidorMaozinha.itensBloqueados(jogador)) cir.setReturnValue(InteractionResult.PASS);
    }
}
