package net.shune.hh.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ChorusFruitItem;
import net.shune.hh.maozinha.RegrasTeleporteMaozinha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChorusFruitItem.class)
public abstract class FrutaDoCoroMaozinhaMixin {

    @Redirect(method = "finishUsingItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;randomTeleport(DDDZ)Z"))
    private boolean holdinghands_bloquearFruta(LivingEntity entidade, double x, double y, double z, boolean efeito) {
        if (RegrasTeleporteMaozinha.bloqueado(entidade)) return false;
        return entidade.randomTeleport(x, y, z, efeito);
    }
}
