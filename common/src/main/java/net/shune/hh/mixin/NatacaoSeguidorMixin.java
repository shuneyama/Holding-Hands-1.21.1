package net.shune.hh.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.shune.hh.maozinha.FormacaoMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class NatacaoSeguidorMixin {

    @Inject(method = "updateSwimming()V", at = @At("HEAD"), cancellable = true)
    private void holdinghands_nadarJunto(CallbackInfo ci) {
        Entity entidade = (Entity) (Object) this;
        Player lider = FormacaoMaozinha.liderImitado(entidade);
        if (lider == null) return;
        entidade.setSwimming(lider.isSwimming() && entidade.isInWater());
        ci.cancel();
    }
}
