package net.shune.hh.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.shune.hh.maozinha.FormacaoMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.sugar.Local;

@Mixin(LivingEntityRenderer.class)
public abstract class LiderSemSentarMixin {

    @ModifyExpressionValue(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isPassenger()Z"))
    private boolean holdinghands_naoSentar(boolean passageiro, @Local(argsOnly = true) LivingEntity entidade) {
        if (!passageiro) return false;
        Entity veiculo = entidade.getVehicle();
        return !(veiculo instanceof Player lider && FormacaoMaozinha.ehLiderComSeguidor(lider));
    }
}
