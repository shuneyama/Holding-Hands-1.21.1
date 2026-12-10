package net.shune.hh.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.shune.hh.maozinha.cliente.GeometriaMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerRenderer.class)
public abstract class RotacaoSeguidorMixin {

    @ModifyVariable(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
            at = @At("HEAD"), argsOnly = true)
    private AbstractClientPlayer holdinghands_deitarComOLider(AbstractClientPlayer jogador) {
        return GeometriaMaozinha.fonteDaPose(jogador) instanceof AbstractClientPlayer fonte ? fonte : jogador;
    }
}
