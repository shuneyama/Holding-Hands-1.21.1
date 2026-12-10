package net.shune.hh.mixin;

import net.minecraft.world.entity.player.Player;
import net.shune.hh.maozinha.FormacaoMaozinha;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Player.class)
public abstract class LiderSemSentarMixin {

    public boolean shouldRiderSit() {
        return !FormacaoMaozinha.ehLiderComSeguidor((Player) (Object) this);
    }
}
