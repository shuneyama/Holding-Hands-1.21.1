package net.shune.hh.mixin;

import net.shune.hh.maozinha.ConfigMaozinha;
import net.shune.hh.maozinha.cliente.CacheMaozinha;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class InterfaceAvisoMontariaMaozinhaMixin {

    @Inject(method = "setOverlayMessage(Lnet/minecraft/network/chat/Component;Z)V", at = @At("HEAD"), cancellable = true)
    private void holdinghands_ocultarAvisoMontaria(Component mensagem, boolean animarCor, CallbackInfo ci) {
        if (!(mensagem.getContents() instanceof TranslatableContents traducao)) return;
        if (!ConfigMaozinha.cliente().messages && traducao.getKey().startsWith("mensagem.holdinghands.")) {
            ci.cancel();
            return;
        }
        if (!ConfigMaozinha.cliente().hideMountMessage || !"mount.onboard".equals(traducao.getKey())) return;
        LocalPlayer jogador = Minecraft.getInstance().player;
        if (jogador != null && CacheMaozinha.liderDe(jogador.getUUID()) != null) ci.cancel();
    }
}
