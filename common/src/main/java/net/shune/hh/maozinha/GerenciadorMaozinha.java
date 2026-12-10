package net.shune.hh.maozinha;

import net.shune.hh.maozinha.rede.PacoteConfigMaozinha;
import net.shune.hh.maozinha.rede.PacoteEstadoMaozinha;
import net.shune.hh.maozinha.rede.PacoteSomMaozinha;
import net.minecraft.util.Mth;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class GerenciadorMaozinha {

    public enum Motivo {
        VOLUNTARIA,
        DISTANCIA,
        ESTADO,
        DESCONEXAO
    }

    public record Oferta(UUID ofertante, UUID alvo, int expiraEm) {}

    private static final Map<UUID, Oferta> ofertas = new HashMap<>();
    private static final Map<UUID, UUID> segurandoPorLider = new HashMap<>();
    private static final Map<UUID, UUID> liderPorSeguidor = new HashMap<>();
    private static final Set<UUID> teleportesPendentes = new HashSet<>();

    public static void acionar(ServerPlayer jogador, int alvoId) {
        UUID id = jogador.getUUID();

        if (!ConfigMaozinha.servidor().handHolding.enabled) {
            avisar(jogador, Component.translatable("mensagem.holdinghands.maozinha.desativada"));
            return;
        }

        if (estaSegurando(id)) {
            desfazer(jogador.server, id, Motivo.VOLUNTARIA);
            return;
        }

        ServerPlayer alvo = resolverAlvo(jogador, alvoId);
        ServerPlayer ofertante = resolverOfertante(jogador, alvo);
        if (ofertante != null) {
            aceitar(jogador, ofertante);
            return;
        }

        if (alvo != null) {
            oferecer(jogador, alvo);
            return;
        }

        if (ofertas.containsKey(id)) {
            cancelarOferta(jogador);
            return;
        }

        avisar(jogador, Component.translatable("mensagem.holdinghands.maozinha.sem_alvo"));
    }

    private static ServerPlayer resolverAlvo(ServerPlayer jogador, int alvoId) {
        if (alvoId < 0) return null;
        Entity entidade = jogador.level().getEntity(alvoId);
        if (!(entidade instanceof ServerPlayer alvo) || alvo == jogador) return null;
        if (alvo.isSpectator() || alvo.isRemoved()) return null;
        if (alvo.distanceToSqr(jogador) > ConfigMaozinha.servidor().handHolding.offerRange * ConfigMaozinha.servidor().handHolding.offerRange) return null;
        return alvo;
    }

    private static ServerPlayer resolverOfertante(ServerPlayer jogador, ServerPlayer alvo) {
        ServerPlayer escolhido = null;
        for (Oferta oferta : ofertas.values()) {
            if (!oferta.alvo().equals(jogador.getUUID())) continue;
            ServerPlayer candidato = jogador.server.getPlayerList().getPlayer(oferta.ofertante());
            if (candidato == null || !podeAceitar(jogador, candidato)) continue;
            if (alvo != null && candidato == alvo) return candidato;
            if (escolhido == null) escolhido = candidato;
        }
        return escolhido;
    }

    private static boolean podeAceitar(ServerPlayer jogador, ServerPlayer ofertante) {
        return ofertante.level() == jogador.level()
                && !ofertante.isSpectator()
                && ofertante.distanceToSqr(jogador) <= ConfigMaozinha.servidor().handHolding.acceptRange * ConfigMaozinha.servidor().handHolding.acceptRange;
    }

    private static void oferecer(ServerPlayer jogador, ServerPlayer alvo) {
        if (estaSegurando(alvo.getUUID())) {
            avisar(jogador, Component.translatable("mensagem.holdinghands.maozinha.alvo_ocupado", alvo.getDisplayName()));
            return;
        }

        Oferta anterior = ofertas.get(jogador.getUUID());
        if (anterior != null) {
            if (anterior.alvo().equals(alvo.getUUID())) return;
            cancelarOferta(jogador);
        }

        int expiraEm = jogador.server.getTickCount() + validadeOfertaTicks();
        ofertas.put(jogador.getUUID(), new Oferta(jogador.getUUID(), alvo.getUUID(), expiraEm));
        transmitir(jogador.server, jogador.getUUID(), alvo.getUUID(), FaseMaozinha.OFERTA);

        avisar(jogador, Component.translatable("mensagem.holdinghands.maozinha.oferta_enviada", alvo.getDisplayName()));
        avisarOferta(alvo, jogador, validadeOfertaTicks());

        som(jogador, SoundEvents.ALLAY_ITEM_GIVEN, 1.0F, 1.2F);
        som(alvo, SoundEvents.ALLAY_ITEM_TAKEN, 1.0F, 1.2F);
    }

    private static int validadeOfertaTicks() {
        return Math.max(1, (int) Math.round(ConfigMaozinha.servidor().handHolding.offerDurationSeconds * 20.0));
    }

    private static void avisarOferta(ServerPlayer alvo, ServerPlayer ofertante, int ticksRestantes) {
        int segundos = Math.max(1, (ticksRestantes + 19) / 20);
        avisar(alvo, Component.translatable("mensagem.holdinghands.maozinha.oferta_recebida",
                ofertante.getDisplayName(), Component.keybind("key.holdinghands.maozinha"), segundos));
    }

    private static void cancelarOferta(ServerPlayer jogador) {
        Oferta oferta = ofertas.remove(jogador.getUUID());
        if (oferta == null) return;
        transmitir(jogador.server, oferta.ofertante(), oferta.alvo(), FaseMaozinha.DESFEITA);

        avisar(jogador, Component.translatable("mensagem.holdinghands.maozinha.oferta_cancelada"));
        ServerPlayer alvo = jogador.server.getPlayerList().getPlayer(oferta.alvo());
        if (alvo != null) {
            avisar(alvo, Component.translatable("mensagem.holdinghands.maozinha.oferta_retirada", jogador.getDisplayName()));
        }
    }

    private static void aceitar(ServerPlayer seguidor, ServerPlayer lider) {
        UUID idSeguidor = seguidor.getUUID();
        UUID idLider = lider.getUUID();

        if (estaSegurando(idLider)) {
            avisar(seguidor, Component.translatable("mensagem.holdinghands.maozinha.alvo_ocupado", lider.getDisplayName()));
            retirarOfertasDe(seguidor.server, idLider);
            return;
        }

        retirarOfertasDe(seguidor.server, idLider);
        retirarOfertasDe(seguidor.server, idSeguidor);
        retirarOfertasPara(seguidor.server, idLider);
        retirarOfertasPara(seguidor.server, idSeguidor);

        segurandoPorLider.put(idLider, idSeguidor);
        liderPorSeguidor.put(idSeguidor, idLider);
        transmitir(seguidor.server, idLider, idSeguidor, FaseMaozinha.SEGURANDO);
        montar(seguidor, lider);

        Component tecla = Component.keybind("key.holdinghands.maozinha");
        avisar(lider, Component.translatable("mensagem.holdinghands.maozinha.aceita_lider", seguidor.getDisplayName(), tecla));
        avisar(seguidor, Component.translatable("mensagem.holdinghands.maozinha.aceita_seguidor", lider.getDisplayName(), tecla));

        som(lider, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0F, 1.4F);
        som(seguidor, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0F, 1.4F);
    }

    private static void retirarOfertasDe(MinecraftServer servidor, UUID ofertante) {
        Oferta oferta = ofertas.remove(ofertante);
        if (oferta != null) transmitir(servidor, oferta.ofertante(), oferta.alvo(), FaseMaozinha.DESFEITA);
    }

    private static void retirarOfertasPara(MinecraftServer servidor, UUID alvo) {
        Iterator<Oferta> iterador = ofertas.values().iterator();
        while (iterador.hasNext()) {
            Oferta oferta = iterador.next();
            if (!oferta.alvo().equals(alvo)) continue;
            iterador.remove();
            transmitir(servidor, oferta.ofertante(), oferta.alvo(), FaseMaozinha.DESFEITA);
        }
    }

    public static void desfazer(MinecraftServer servidor, UUID participante, Motivo motivo) {
        UUID lider = segurandoPorLider.containsKey(participante) ? participante : liderPorSeguidor.get(participante);
        if (lider == null) return;
        UUID seguidor = segurandoPorLider.remove(lider);
        if (seguidor == null) return;
        liderPorSeguidor.remove(seguidor);

        ServerPlayer jogadorLider = servidor.getPlayerList().getPlayer(lider);
        ServerPlayer jogadorSeguidor = servidor.getPlayerList().getPlayer(seguidor);
        if (jogadorSeguidor != null && jogadorLider != null && jogadorSeguidor.getVehicle() == jogadorLider) {
            FormacaoMaozinha.marcarSoltura(seguidor);
            jogadorSeguidor.stopRiding();
            FormacaoMaozinha.consumirSoltura(seguidor);
            avisarVeiculo(jogadorLider);
        }
        transmitir(servidor, lider, seguidor, FaseMaozinha.DESFEITA);
        notificarSoltura(jogadorLider, jogadorSeguidor, participante.equals(lider), motivo);
        notificarSoltura(jogadorSeguidor, jogadorLider, participante.equals(seguidor), motivo);

        if (jogadorLider != null) som(jogadorLider, SoundEvents.WOOL_BREAK, 0.8F, 1.1F);
        if (jogadorSeguidor != null) som(jogadorSeguidor, SoundEvents.WOOL_BREAK, 0.8F, 1.1F);
    }

    private static void notificarSoltura(ServerPlayer destinatario, ServerPlayer outro, boolean foiOAutor, Motivo motivo) {
        if (destinatario == null) return;
        Component nome = outro != null ? outro.getDisplayName() : Component.translatable("mensagem.holdinghands.maozinha.alguem");
        String chave = switch (motivo) {
            case VOLUNTARIA -> foiOAutor ? "soltou_voce" : "soltou_outro";
            case DISTANCIA -> "escapou_distancia";
            case ESTADO -> "interrompida";
            case DESCONEXAO -> "soltou_outro";
        };
        avisar(destinatario, Component.translatable("mensagem.holdinghands.maozinha." + chave, nome));
    }

    public static void limparJogador(ServerPlayer jogador, Motivo motivo) {
        UUID id = jogador.getUUID();
        desfazer(jogador.server, id, motivo);
        retirarOfertasDe(jogador.server, id);
        retirarOfertasPara(jogador.server, id);
    }

    public static void limparTudo() {
        ofertas.clear();
        segurandoPorLider.clear();
        liderPorSeguidor.clear();
        teleportesPendentes.clear();
        FormacaoMaozinha.limparServidor();
    }

    public static void sincronizar(ServerPlayer jogador) {
        jogador.connection.send(new ClientboundCustomPayloadPacket(new PacoteConfigMaozinha(ConfigMaozinha.servidorComoTexto())));
        for (Oferta oferta : ofertas.values()) {
            enviar(jogador, new PacoteEstadoMaozinha(oferta.ofertante(), oferta.alvo(), FaseMaozinha.OFERTA));
        }
        for (Map.Entry<UUID, UUID> par : segurandoPorLider.entrySet()) {
            enviar(jogador, new PacoteEstadoMaozinha(par.getKey(), par.getValue(), FaseMaozinha.SEGURANDO));
        }
    }

    public static ServerPlayer parceiroDe(ServerPlayer jogador) {
        UUID id = jogador.getUUID();
        UUID parceiro = segurandoPorLider.containsKey(id) ? segurandoPorLider.get(id) : liderPorSeguidor.get(id);
        return parceiro != null ? jogador.server.getPlayerList().getPlayer(parceiro) : null;
    }

    public static UUID liderDe(UUID seguidor) {
        return liderPorSeguidor.get(seguidor);
    }

    public static boolean estaSegurando(UUID id) {
        return segurandoPorLider.containsKey(id) || liderPorSeguidor.containsKey(id);
    }

    public static void marcarTeleporteComando(ServerPlayer jogador) {
        if (ConfigMaozinha.servidor().teleport.bringPartnerOnCommand && estaSegurando(jogador.getUUID())) teleportesPendentes.add(jogador.getUUID());
    }

    private static void levarParceirosTeleportados(MinecraftServer servidor) {
        if (teleportesPendentes.isEmpty()) return;
        List<UUID> pendentes = new ArrayList<>(teleportesPendentes);
        teleportesPendentes.clear();

        for (UUID id : pendentes) {
            ServerPlayer jogador = servidor.getPlayerList().getPlayer(id);
            if (jogador == null || !jogador.isAlive()) continue;
            ServerPlayer parceiro = parceiroDe(jogador);
            if (parceiro == null || !parceiro.isAlive()) continue;

            parceiro.teleportTo(jogador.serverLevel(), jogador.getX(), jogador.getY(), jogador.getZ(),
                    parceiro.getYRot(), parceiro.getXRot());
        }
    }

    public static void tick(MinecraftServer servidor) {
        levarParceirosTeleportados(servidor);
        if (ofertas.isEmpty() && segurandoPorLider.isEmpty()) return;
        int agora = servidor.getTickCount();

        expirarOfertas(servidor, agora);
        lembrarOfertas(servidor, agora);
        validarLacos(servidor);
    }

    private static boolean virouDeCostas(ServerPlayer ofertante, ServerPlayer alvo) {
        double dx = alvo.getX() - ofertante.getX();
        double dz = alvo.getZ() - ofertante.getZ();
        if (dx * dx + dz * dz < 1.0E-4) return false;
        float direcao = (float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG);
        return Math.abs(Mth.wrapDegrees(direcao - ofertante.getYRot())) > ConfigMaozinha.servidor().handHolding.turnAwayAngleDegrees;
    }

    private static void lembrarOfertas(MinecraftServer servidor, int agora) {
        double segundos = ConfigMaozinha.servidor().handHolding.offerReminderIntervalSeconds;
        if (segundos <= 0.0) return;
        int intervalo = Math.max(1, (int) Math.round(segundos * 20.0));
        for (Oferta oferta : ofertas.values()) {
            int restante = oferta.expiraEm() - agora;
            if (restante % intervalo != 0) continue;
            ServerPlayer ofertante = servidor.getPlayerList().getPlayer(oferta.ofertante());
            ServerPlayer alvo = servidor.getPlayerList().getPlayer(oferta.alvo());
            if (ofertante != null && alvo != null) avisarOferta(alvo, ofertante, restante);
        }
    }

    private static void expirarOfertas(MinecraftServer servidor, int agora) {
        List<Oferta> vencidas = new ArrayList<>();
        List<ServerPlayer> deCostas = new ArrayList<>();
        for (Oferta oferta : ofertas.values()) {
            ServerPlayer ofertante = servidor.getPlayerList().getPlayer(oferta.ofertante());
            ServerPlayer alvo = servidor.getPlayerList().getPlayer(oferta.alvo());
            boolean invalida = ofertante == null || alvo == null
                    || ofertante.level() != alvo.level()
                    || ofertante.distanceToSqr(alvo) > ConfigMaozinha.servidor().handHolding.acceptRange * ConfigMaozinha.servidor().handHolding.acceptRange;
            if (invalida || agora >= oferta.expiraEm()) {
                vencidas.add(oferta);
            } else if (virouDeCostas(ofertante, alvo)) {
                deCostas.add(ofertante);
            }
        }

        for (ServerPlayer ofertante : deCostas) {
            cancelarOferta(ofertante);
        }

        for (Oferta oferta : vencidas) {
            ofertas.remove(oferta.ofertante());
            transmitir(servidor, oferta.ofertante(), oferta.alvo(), FaseMaozinha.DESFEITA);
            ServerPlayer ofertante = servidor.getPlayerList().getPlayer(oferta.ofertante());
            ServerPlayer alvo = servidor.getPlayerList().getPlayer(oferta.alvo());
            if (ofertante != null) {
                Component nome = alvo != null ? alvo.getDisplayName() : Component.translatable("mensagem.holdinghands.maozinha.alguem");
                avisar(ofertante, Component.translatable("mensagem.holdinghands.maozinha.oferta_expirou", nome));
            }
            if (alvo != null && ofertante != null) {
                avisar(alvo, Component.translatable("mensagem.holdinghands.maozinha.oferta_perdida", ofertante.getDisplayName()));
            }
        }
    }

    private static void validarLacos(MinecraftServer servidor) {
        List<UUID> lideres = new ArrayList<>(segurandoPorLider.keySet());
        for (UUID idLider : lideres) {
            UUID idSeguidor = segurandoPorLider.get(idLider);
            if (idSeguidor == null) continue;

            ServerPlayer lider = servidor.getPlayerList().getPlayer(idLider);
            ServerPlayer seguidor = servidor.getPlayerList().getPlayer(idSeguidor);
            if (lider == null || seguidor == null) {
                desfazer(servidor, idLider, Motivo.DESCONEXAO);
                continue;
            }

            if (!ConfigMaozinha.servidor().handHolding.enabled || !podeContinuar(lider) || !podeContinuar(seguidor) || seguidor.isFallFlying()
                    || (lider.isFallFlying() && !ConfigMaozinha.servidor().elytra.allowFlight) || lider.level() != seguidor.level()) {
                desfazer(servidor, idLider, Motivo.ESTADO);
                continue;
            }

            double maxima = ConfigMaozinha.servidor().handHolding.maxDistance;
            if (lider.distanceToSqr(seguidor) > maxima * maxima) {
                desfazer(servidor, idLider, Motivo.DISTANCIA);
                continue;
            }

            if (lider.isPassenger() || (seguidor.isPassenger() && seguidor.getVehicle() != lider)) {
                desfazer(servidor, idLider, Motivo.ESTADO);
                continue;
            }

            if (seguidor.getVehicle() != lider && !montar(seguidor, lider)) {
                desfazer(servidor, idLider, Motivo.ESTADO);
                continue;
            }

            if (ConfigMaozinha.servidor().follower.noFallDamage) seguidor.resetFallDistance();
        }
    }

    private static boolean montar(ServerPlayer seguidor, ServerPlayer lider) {
        if (!seguidor.startRiding(lider, true)) return false;
        avisarVeiculo(lider);
        return true;
    }

    private static void avisarVeiculo(ServerPlayer lider) {
        lider.connection.send(new ClientboundSetPassengersPacket(lider));
    }

    private static boolean podeContinuar(ServerPlayer jogador) {
        return jogador.isAlive()
                && !jogador.isSpectator()
                && !jogador.isSleeping()
                && !jogador.hasDisconnected();
    }

    private static void transmitir(MinecraftServer servidor, UUID lider, UUID alvo, FaseMaozinha fase) {
        servidor.getPlayerList().broadcastAll(new ClientboundCustomPayloadPacket(new PacoteEstadoMaozinha(lider, alvo, fase)));
    }

    private static void enviar(ServerPlayer jogador, PacoteEstadoMaozinha pacote) {
        jogador.connection.send(new ClientboundCustomPayloadPacket(pacote));
    }

    private static void avisar(ServerPlayer jogador, Component mensagem) {
        jogador.displayClientMessage(mensagem, true);
    }

    private static void som(ServerPlayer jogador, SoundEvent som, float volume, float tom) {
        PacoteSomMaozinha pacote = new PacoteSomMaozinha(som.getLocation(), jogador.getX(), jogador.getY(), jogador.getZ(), volume, tom);
        double alcance = 16.0 * Math.max(1.0F, volume);
        for (ServerPlayer ouvinte : jogador.serverLevel().players()) {
            if (ouvinte.distanceToSqr(jogador) <= alcance * alcance) ouvinte.connection.send(new ClientboundCustomPayloadPacket(pacote));
        }
    }
}
