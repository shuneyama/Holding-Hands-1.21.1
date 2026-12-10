package net.shune.hh.maozinha.config;

import net.shune.hh.Constants;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public final class VigiaConfig {

    private static final long ESPERA_GRAVACAO_MS = 200L;

    private static boolean iniciado;

    private VigiaConfig() {
    }

    public static synchronized void iniciar(Path pasta, Consumer<String> aoMudar) {
        if (iniciado) return;
        try {
            Files.createDirectories(pasta);
            WatchService servico = FileSystems.getDefault().newWatchService();
            pasta.register(servico, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_MODIFY);
            Thread linha = new Thread(() -> aguardar(servico, aoMudar), "holdinghands-config");
            linha.setDaemon(true);
            linha.start();
            iniciado = true;
        } catch (IOException e) {
            Constants.LOG.warn("Nao foi possivel observar a pasta de config {}", pasta, e);
        }
    }

    private static void aguardar(WatchService servico, Consumer<String> aoMudar) {
        try {
            while (true) {
                WatchKey chave = servico.take();
                Thread.sleep(ESPERA_GRAVACAO_MS);
                Set<String> arquivos = new HashSet<>();
                for (WatchEvent<?> evento : chave.pollEvents()) {
                    if (evento.context() instanceof Path caminho) arquivos.add(caminho.toString());
                }
                for (String arquivo : arquivos) {
                    try {
                        aoMudar.accept(arquivo);
                    } catch (RuntimeException e) {
                        Constants.LOG.warn("Falha ao recarregar a config {}", arquivo, e);
                    }
                }
                if (!chave.reset()) return;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
