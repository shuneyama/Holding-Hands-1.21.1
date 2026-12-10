package net.shune.hh.maozinha.cliente;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.shune.hh.maozinha.ConfigMaozinha;
import net.shune.hh.maozinha.FormacaoMaozinha;
import net.shune.hh.maozinha.rede.PacoteConfigMaozinha;
import net.shune.hh.maozinha.rede.PacoteEstadoMaozinha;
import net.shune.hh.maozinha.rede.PacoteSomMaozinha;

import java.util.UUID;

public class ManipuladoresMaozinhaCliente {

    public static void handleEstado(PacoteEstadoMaozinha payload) {
        switch (payload.fase()) {
            case OFERTA -> CacheMaozinha.ofertar(payload.lider(), payload.alvo());
            case SEGURANDO -> CacheMaozinha.ligar(payload.lider(), payload.alvo());
            case DESFEITA -> {
                soltar(payload.lider(), payload.alvo());
                CacheMaozinha.desfazer(payload.lider(), payload.alvo());
            }
        }
    }

    public static void handleConfig(PacoteConfigMaozinha payload) {
        if (!Minecraft.getInstance().hasSingleplayerServer()) ConfigMaozinha.receberServidor(payload.conteudo());
    }

    public static void handleSom(PacoteSomMaozinha payload) {
        ClientLevel nivel = Minecraft.getInstance().level;
        SoundEvent som = BuiltInRegistries.SOUND_EVENT.get(payload.som());
        if (nivel == null || som == null || !ConfigMaozinha.cliente().sounds) return;
        nivel.playLocalSound(payload.x(), payload.y(), payload.z(), som, SoundSource.PLAYERS, payload.volume(), payload.tom(), false);
    }

    public static void aoSairDoMundo() {
        CacheMaozinha.limpar();
        AnimacaoBracoMaozinha.limpar();
        FormacaoMaozinha.limparCliente();
    }

    private static void soltar(UUID idLider, UUID idSeguidor) {
        ClientLevel nivel = Minecraft.getInstance().level;
        if (nivel == null) return;
        Player lider = nivel.getPlayerByUUID(idLider);
        Player seguidor = nivel.getPlayerByUUID(idSeguidor);
        if (lider != null && seguidor != null && seguidor.getVehicle() == lider) seguidor.stopRiding();
    }
}
