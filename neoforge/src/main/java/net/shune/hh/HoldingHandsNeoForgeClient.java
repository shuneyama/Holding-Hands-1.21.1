package net.shune.hh;

import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.shune.hh.maozinha.ConfigMaozinha;
import net.shune.hh.maozinha.cliente.ManipuladorPuxaoCliente;
import net.shune.hh.maozinha.cliente.ManipuladoresMaozinhaCliente;
import net.shune.hh.maozinha.cliente.OrientacaoLiderMaozinha;
import net.shune.hh.maozinha.cliente.TeclasMaozinhaCliente;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class HoldingHandsNeoForgeClient {

    public HoldingHandsNeoForgeClient(IEventBus eventBus) {
        ConfigMaozinha.carregarCliente();
        eventBus.addListener(RegisterKeyMappingsEvent.class, event -> event.register(TeclasMaozinhaCliente.TECLA_MAOZINHA));

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> TeclasMaozinhaCliente.aoTick());
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> ManipuladoresMaozinhaCliente.aoSairDoMundo());
        NeoForge.EVENT_BUS.addListener(MovementInputUpdateEvent.class, event -> {
            if (event.getEntity() instanceof LocalPlayer jogador) ManipuladorPuxaoCliente.aoAtualizarMovimento(jogador, event.getInput());
        });
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Pre.class, event -> {
            OrientacaoLiderMaozinha.alinharSeguidores();
            ManipuladorPuxaoCliente.antesDoQuadro(event.getPartialTick().getGameTimeDeltaPartialTick(false));
        });
    }
}
