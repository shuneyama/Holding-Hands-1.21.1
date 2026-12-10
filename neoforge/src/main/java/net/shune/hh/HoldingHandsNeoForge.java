package net.shune.hh;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.shune.hh.maozinha.EventosMaozinha;
import net.shune.hh.maozinha.rede.PacoteConfigMaozinha;
import net.shune.hh.maozinha.GerenciadorMaozinha;
import net.shune.hh.maozinha.cliente.ManipuladoresMaozinhaCliente;
import net.shune.hh.maozinha.rede.PacoteAcionarMaozinha;
import net.shune.hh.maozinha.rede.PacoteEstadoMaozinha;
import net.shune.hh.maozinha.rede.PacoteSomMaozinha;

@Mod(Constants.MOD_ID)
public class HoldingHandsNeoForge {

    public HoldingHandsNeoForge(IEventBus eventBus) {
        eventBus.addListener(HoldingHandsNeoForge::registrarRede);
        eventBus.addListener(FMLCommonSetupEvent.class, event -> HoldingHands.init());

        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> GerenciadorMaozinha.tick(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> EventosMaozinha.aoPararServidor());
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer jogador) EventosMaozinha.aoEntrar(jogador);
        });
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer jogador) EventosMaozinha.aoSair(jogador);
        });
        NeoForge.EVENT_BUS.addListener(LivingDeathEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer jogador) EventosMaozinha.aoMorrer(jogador);
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, EntityTeleportEvent.TeleportCommand.class,
                event -> {
                    if (!EventosMaozinha.aoTeleportarPorComando(event.getEntity())) event.setCanceled(true);
                });
        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, event -> EventosMaozinha.aoIniciarServidor(event.getServer()));
    }

    private static void registrarRede(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(PacoteConfigMaozinha.TYPE, PacoteConfigMaozinha.STREAM_CODEC,
                (pacote, contexto) -> contexto.enqueueWork(() -> ManipuladoresMaozinhaCliente.handleConfig(pacote)));
        registrar.playToClient(PacoteSomMaozinha.TYPE, PacoteSomMaozinha.STREAM_CODEC,
                (pacote, contexto) -> contexto.enqueueWork(() -> ManipuladoresMaozinhaCliente.handleSom(pacote)));
        registrar.playToServer(PacoteAcionarMaozinha.TYPE, PacoteAcionarMaozinha.STREAM_CODEC,
                (pacote, contexto) -> contexto.enqueueWork(() -> {
                    if (contexto.player() instanceof ServerPlayer jogador) EventosMaozinha.aoAcionar(pacote, jogador);
                }));
        registrar.playToClient(PacoteEstadoMaozinha.TYPE, PacoteEstadoMaozinha.STREAM_CODEC,
                (pacote, contexto) -> contexto.enqueueWork(() -> ManipuladoresMaozinhaCliente.handleEstado(pacote)));
    }
}
