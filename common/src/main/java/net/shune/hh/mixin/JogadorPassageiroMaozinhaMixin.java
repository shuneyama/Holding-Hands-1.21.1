package net.shune.hh.mixin;

import net.shune.hh.maozinha.FormacaoMaozinha;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class JogadorPassageiroMaozinhaMixin extends LivingEntity {

    protected JogadorPassageiroMaozinhaMixin(EntityType<? extends LivingEntity> tipo, Level nivel) {
        super(tipo, nivel);
    }

    @Inject(method = "wantsToStopRiding()Z", at = @At("HEAD"), cancellable = true)
    private void holdinghands_naoSoltarAoAgachar(CallbackInfoReturnable<Boolean> cir) {
        if (FormacaoMaozinha.ehSeguidor((Player) (Object) this)) cir.setReturnValue(false);
    }

    @Override
    public boolean showVehicleHealth() {
        return !FormacaoMaozinha.ehLiderComSeguidor((Player) (Object) this);
    }
}
