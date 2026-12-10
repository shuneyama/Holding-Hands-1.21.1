package net.shune.hh.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.shune.hh.maozinha.RegrasSeguidorMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class QuebraBlocoSeguidorMixin {

    @Inject(method = "blockActionRestricted(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/GameType;)Z",
            at = @At("HEAD"), cancellable = true)
    private void holdinghands_impedirQuebra(Level nivel, BlockPos posicao, GameType modo, CallbackInfoReturnable<Boolean> cir) {
        if (RegrasSeguidorMaozinha.blocosBloqueados((Player) (Object) this)) cir.setReturnValue(true);
    }
}
