package net.shune.hh.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.commands.TeleportCommand;
import net.minecraft.world.entity.Entity;
import net.shune.hh.maozinha.EventosMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TeleportCommand.class)
public abstract class ComandoTeleporteMixin {

    @Inject(method = "performTeleport", at = @At("HEAD"), cancellable = true)
    private static void holdinghands_aoTeleportar(CallbackInfo ci, @Local(argsOnly = true) Entity entidade) {
        if (!EventosMaozinha.aoTeleportarPorComando(entidade)) ci.cancel();
    }
}
