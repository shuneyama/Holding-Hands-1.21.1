package net.shune.hh.mixin;

import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.shune.hh.maozinha.cliente.ManipuladorPuxaoCliente;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class EntradaMovimentoMixin {

    @Shadow
    public Input input;

    @Inject(method = "aiStep()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/Input;tick(ZF)V", shift = At.Shift.AFTER))
    private void holdinghands_aoAtualizarMovimento(CallbackInfo ci) {
        ManipuladorPuxaoCliente.aoAtualizarMovimento((LocalPlayer) (Object) this, this.input);
    }
}
