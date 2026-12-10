package net.shune.hh;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.shune.hh.maozinha.ConfigMaozinha;
import net.shune.hh.maozinha.cliente.ManipuladoresMaozinhaCliente;
import net.shune.hh.maozinha.rede.PacoteConfigMaozinha;
import net.shune.hh.maozinha.cliente.TeclasMaozinhaCliente;
import net.shune.hh.maozinha.rede.PacoteEstadoMaozinha;
import net.shune.hh.maozinha.rede.PacoteSomMaozinha;

public class HoldingHandsFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ConfigMaozinha.carregarCliente();
        ClientPlayNetworking.registerGlobalReceiver(PacoteConfigMaozinha.TYPE,
                (pacote, contexto) -> ManipuladoresMaozinhaCliente.handleConfig(pacote));
        ClientPlayNetworking.registerGlobalReceiver(PacoteSomMaozinha.TYPE,
                (pacote, contexto) -> ManipuladoresMaozinhaCliente.handleSom(pacote));
        KeyBindingHelper.registerKeyBinding(TeclasMaozinhaCliente.TECLA_MAOZINHA);
        ClientTickEvents.END_CLIENT_TICK.register(cliente -> TeclasMaozinhaCliente.aoTick());
        ClientPlayNetworking.registerGlobalReceiver(PacoteEstadoMaozinha.TYPE,
                (pacote, contexto) -> ManipuladoresMaozinhaCliente.handleEstado(pacote));
        ClientPlayConnectionEvents.DISCONNECT.register(
                (conexao, cliente) -> cliente.execute(ManipuladoresMaozinhaCliente::aoSairDoMundo));
    }
}
