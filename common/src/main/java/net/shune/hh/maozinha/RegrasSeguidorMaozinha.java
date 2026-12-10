package net.shune.hh.maozinha;

import net.minecraft.world.entity.player.Player;
import net.shune.hh.maozinha.cliente.CacheMaozinha;

public final class RegrasSeguidorMaozinha {

    private RegrasSeguidorMaozinha() {
    }

    public static boolean ehSeguidor(Player jogador) {
        if (jogador == null) return false;
        return jogador.level().isClientSide
                ? CacheMaozinha.liderDe(jogador.getUUID()) != null
                : GerenciadorMaozinha.liderDe(jogador.getUUID()) != null;
    }

    public static boolean blocosBloqueados(Player jogador) {
        return !ConfigMaozinha.servidor().follower.canUseBlocks && ehSeguidor(jogador);
    }

    public static boolean itensBloqueados(Player jogador) {
        return !ConfigMaozinha.servidor().follower.canUseItems && ehSeguidor(jogador);
    }
}
