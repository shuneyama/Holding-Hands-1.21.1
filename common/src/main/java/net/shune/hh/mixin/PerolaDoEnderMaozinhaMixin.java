package net.shune.hh.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.shune.hh.maozinha.RegrasTeleporteMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderpearlItem.class)
public abstract class PerolaDoEnderMaozinhaMixin {

    @Inject(method = "use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;",
            at = @At("HEAD"), cancellable = true)
    private void holdinghands_bloquearPerola(Level nivel, Player jogador, InteractionHand mao,
                                             CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!RegrasTeleporteMaozinha.bloqueado(jogador)) return;
        RegrasTeleporteMaozinha.avisarBloqueio(jogador);
        cir.setReturnValue(InteractionResultHolder.fail(jogador.getItemInHand(mao)));
    }
}
