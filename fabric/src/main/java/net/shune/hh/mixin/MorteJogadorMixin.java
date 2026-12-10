package net.shune.hh.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.shune.hh.maozinha.EventosMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class MorteJogadorMixin {

    @Inject(method = "die(Lnet/minecraft/world/damagesource/DamageSource;)V", at = @At("HEAD"))
    private void holdinghands_aoMorrer(DamageSource fonte, CallbackInfo ci) {
        EventosMaozinha.aoMorrer((ServerPlayer) (Object) this);
    }
}
