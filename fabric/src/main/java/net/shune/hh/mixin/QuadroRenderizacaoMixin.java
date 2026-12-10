package net.shune.hh.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.shune.hh.maozinha.cliente.ManipuladorPuxaoCliente;
import net.shune.hh.maozinha.cliente.OrientacaoLiderMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class QuadroRenderizacaoMixin {

    @Inject(method = "render(Lnet/minecraft/client/DeltaTracker;Z)V", at = @At("HEAD"))
    private void holdinghands_antesDoQuadro(DeltaTracker contador, boolean renderizarNivel, CallbackInfo ci) {
        OrientacaoLiderMaozinha.alinharSeguidores();
        ManipuladorPuxaoCliente.antesDoQuadro(contador.getGameTimeDeltaPartialTick(false));
    }
}
