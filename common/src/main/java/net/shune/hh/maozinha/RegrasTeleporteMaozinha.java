package net.shune.hh.maozinha;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.shune.hh.maozinha.cliente.CacheMaozinha;

public final class RegrasTeleporteMaozinha {

    private RegrasTeleporteMaozinha() {
    }

    public static boolean bloqueado(Entity entidade) {
        if (!(entidade instanceof Player jogador)) return false;
        if (ConfigMaozinha.servidor().teleport.allowWhileHoldingHands) return false;
        return jogador.level().isClientSide
                ? CacheMaozinha.parceiro(jogador.getUUID()) != null
                : GerenciadorMaozinha.estaSegurando(jogador.getUUID());
    }

    public static void avisarBloqueio(Entity entidade) {
        if (entidade instanceof ServerPlayer jogador) {
            jogador.displayClientMessage(Component.translatable("mensagem.holdinghands.maozinha.teleporte_bloqueado"), true);
        }
    }
}
