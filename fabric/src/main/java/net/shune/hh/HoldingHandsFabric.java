package net.shune.hh;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.shune.hh.maozinha.EventosMaozinha;
import net.shune.hh.maozinha.rede.PacoteConfigMaozinha;
import net.shune.hh.maozinha.GerenciadorMaozinha;
import net.shune.hh.maozinha.rede.PacoteAcionarMaozinha;
import net.shune.hh.maozinha.rede.PacoteEstadoMaozinha;
import net.shune.hh.maozinha.rede.PacoteSomMaozinha;

public class HoldingHandsFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(PacoteAcionarMaozinha.TYPE, PacoteAcionarMaozinha.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacoteEstadoMaozinha.TYPE, PacoteEstadoMaozinha.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PacoteAcionarMaozinha.TYPE,
                (pacote, contexto) -> EventosMaozinha.aoAcionar(pacote, contexto.player()));

        PayloadTypeRegistry.playS2C().register(PacoteConfigMaozinha.TYPE, PacoteConfigMaozinha.STREAM_CODEC);


        PayloadTypeRegistry.playS2C().register(PacoteSomMaozinha.TYPE, PacoteSomMaozinha.STREAM_CODEC);

        ServerLifecycleEvents.SERVER_STARTING.register(EventosMaozinha::aoIniciarServidor);
        ServerTickEvents.END_SERVER_TICK.register(GerenciadorMaozinha::tick);
        ServerPlayConnectionEvents.JOIN.register((conexao, remetente, servidor) -> EventosMaozinha.aoEntrar(conexao.player));
        ServerPlayConnectionEvents.DISCONNECT.register((conexao, servidor) -> EventosMaozinha.aoSair(conexao.player));
        ServerLifecycleEvents.SERVER_STOPPED.register(servidor -> EventosMaozinha.aoPararServidor());

        HoldingHands.init();
    }
}
