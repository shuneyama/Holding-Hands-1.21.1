package net.shune.hh;

import net.shune.hh.maozinha.ConfigMaozinha;
import net.shune.hh.maozinha.EventosMaozinha;
import net.shune.hh.maozinha.config.VigiaConfig;
import net.shune.hh.maozinha.compatibilidade.IntegracaoWaystones;

public class HoldingHands {

    public static void init() {
        ConfigMaozinha.carregarServidor();
        VigiaConfig.iniciar(ConfigMaozinha.pasta(), EventosMaozinha::aoMudarArquivoConfig);
        IntegracaoWaystones.registrar();
    }
}
