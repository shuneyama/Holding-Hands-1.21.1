package net.shune.hh.mixin;

import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.shune.hh.maozinha.FormacaoMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PoseSeguidorMixin {

    @Inject(method = "updatePlayerPose()V", at = @At("HEAD"), cancellable = true)
    private void holdinghands_voarJunto(CallbackInfo ci) {
        Player jogador = (Player) (Object) this;
        Player lider = FormacaoMaozinha.liderImitado(jogador);
        if (lider == null || !lider.isFallFlying()) return;
        jogador.setPose(Pose.FALL_FLYING);
        ci.cancel();
    }
}
