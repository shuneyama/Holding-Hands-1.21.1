package net.shune.hh.maozinha;

import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.shune.hh.maozinha.rede.PacoteAcionarMaozinha;
import net.shune.hh.maozinha.rede.PacoteConfigMaozinha;

public class EventosMaozinha {

    private static volatile MinecraftServer servidorAtivo;

    public static void aoIniciarServidor(MinecraftServer servidor) {
        ConfigMaozinha.carregarServidor();
        servidorAtivo = servidor;
    }

    public static void aoPararServidor() {
        servidorAtivo = null;
        GerenciadorMaozinha.limparTudo();
    }

    public static void aoMudarArquivoConfig(String arquivo) {
        if (ConfigMaozinha.ARQUIVO_CLIENTE.equals(arquivo)) {
            ConfigMaozinha.recarregarCliente();
            return;
        }
        MinecraftServer servidor = servidorAtivo;
        if (servidor == null || !ConfigMaozinha.ARQUIVO_SERVIDOR.equals(arquivo)) return;
        servidor.execute(() -> {
            if (!ConfigMaozinha.recarregarServidor()) return;
            servidor.getPlayerList().broadcastAll(new ClientboundCustomPayloadPacket(
                    new PacoteConfigMaozinha(ConfigMaozinha.servidorComoTexto())));
        });
    }

    public static void aoAcionar(PacoteAcionarMaozinha pacote, ServerPlayer jogador) {
        GerenciadorMaozinha.acionar(jogador, pacote.alvoId());
    }

    public static void aoEntrar(ServerPlayer jogador) {
        GerenciadorMaozinha.sincronizar(jogador);
    }

    public static void aoSair(ServerPlayer jogador) {
        GerenciadorMaozinha.limparJogador(jogador, GerenciadorMaozinha.Motivo.DESCONEXAO);
    }

    public static void aoMorrer(ServerPlayer jogador) {
        GerenciadorMaozinha.limparJogador(jogador, GerenciadorMaozinha.Motivo.ESTADO);
    }

    public static boolean aoTeleportarPorComando(Entity entidade) {
        if (!(entidade instanceof ServerPlayer jogador)) return true;
        if (ConfigMaozinha.servidor().teleport.blockCommandsToo && RegrasTeleporteMaozinha.bloqueado(jogador)) {
            RegrasTeleporteMaozinha.avisarBloqueio(jogador);
            return false;
        }
        GerenciadorMaozinha.marcarTeleporteComando(jogador);
        return true;
    }
}
