package net.shune.hh.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.shune.hh.maozinha.ConfigMaozinha;
import net.shune.hh.maozinha.FormacaoMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LivingEntity.class)
public abstract class PesoMovimentoMaozinhaMixin {

    @ModifyArg(method = "travel(Lnet/minecraft/world/phys/Vec3;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"),
            index = 1)
    private Vec3 holdinghands_pesoNoMovimento(Vec3 movimento) {
        LivingEntity entidade = (LivingEntity) (Object) this;
        if (!FormacaoMaozinha.ehLiderComSeguidor(entidade)) return movimento;

        if (entidade.isInWater()) {
            ConfigMaozinha.Natacao natacao = ConfigMaozinha.servidor().swimming;
            if (!entidade.isSwimming() && entidade.onGround()) return movimento;
            return movimento.scale(natacao.speedMultiplier);
        }

        ConfigMaozinha.Elytra elytra = ConfigMaozinha.servidor().elytra;
        if (!entidade.isFallFlying() || entidade.isInLava()) return movimento;
        double fatorVertical = movimento.y < 0.0 ? elytra.descentMultiplier : elytra.speedMultiplier;
        return movimento.multiply(elytra.speedMultiplier, fatorVertical, elytra.speedMultiplier);
    }
}
