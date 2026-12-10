package net.shune.hh.maozinha.compatibilidade;

import net.shune.hh.Constants;
import net.shune.hh.maozinha.ConfigMaozinha;
import net.shune.hh.maozinha.RegrasSeguidorMaozinha;
import net.shune.hh.maozinha.RegrasTeleporteMaozinha;
import net.shune.hh.maozinha.GerenciadorMaozinha;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.shune.hh.platform.Services;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class IntegracaoWaystones {

    private static final String MOD_WAYSTONES = "waystones";
    private static final String CLASSE_BALM = "net.blay09.mods.balm.api.Balm";
    private static final String CLASSE_EVENTOS_BALM = "net.blay09.mods.balm.api.event.BalmEvents";
    private static final String CLASSE_EVENTO_TELEPORTE = "net.blay09.mods.waystones.api.event.WaystoneTeleportEvent$Pre";
    private static final String CLASSE_CONTEXTO_TELEPORTE = "net.blay09.mods.waystones.api.WaystoneTeleportContext";

    private static final String PACOTE_CUSTOS = "net.blay09.mods.waystones.requirement.";
    private static final String CLASSE_CUSTO = "net.blay09.mods.waystones.api.requirement.WarpRequirement";

    private static Method obterContexto;
    private static Method obterCustos;
    private static Method definirCustos;
    private static Method cancelar;
    private static Method obterOrigem;
    private static Class<?> tipoCusto;
    private static Class<?> custoCombinado;
    private static Class<?> custoNiveis;
    private static Class<?> custoPontos;
    private static Method obterEntidade;
    private static Method adicionarEntidade;

    public static void registrar() {
        if (!Services.PLATFORM.isModLoaded(MOD_WAYSTONES)) return;

        try {
            Class<?> evento = Class.forName(CLASSE_EVENTO_TELEPORTE);
            obterContexto = evento.getMethod("getContext");
            adicionarEntidade = evento.getMethod("addAdditionalEntity", Entity.class);
            obterEntidade = Class.forName(CLASSE_CONTEXTO_TELEPORTE).getMethod("getEntity");

            obterCustos = evento.getMethod("getRequirements");
            obterOrigem = Class.forName(CLASSE_CONTEXTO_TELEPORTE).getMethod("getFromWaystone");
            cancelar = evento.getMethod("setCanceled", boolean.class);
            tipoCusto = Class.forName(CLASSE_CUSTO);
            definirCustos = evento.getMethod("setRequirements", tipoCusto);
            custoCombinado = Class.forName(PACOTE_CUSTOS + "CombinedRequirement");
            custoNiveis = Class.forName(PACOTE_CUSTOS + "ExperienceLevelRequirement");
            custoPontos = Class.forName(PACOTE_CUSTOS + "ExperiencePointsRequirement");

            Object eventos = Class.forName(CLASSE_BALM).getMethod("getEvents").invoke(null);
            Method aoEvento = Class.forName(CLASSE_EVENTOS_BALM).getMethod("onEvent", Class.class, Consumer.class);
            Consumer<Object> ouvinte = IntegracaoWaystones::antesDoTeleporte;
            aoEvento.invoke(eventos, evento, ouvinte);
        } catch (ReflectiveOperationException | LinkageError e) {
            Constants.LOG.warn("Nao foi possivel integrar a maozinha com a Waystones", e);
        }
    }

    private static void antesDoTeleporte(Object evento) {
        try {
            Object contexto = obterContexto.invoke(evento);
            if (!(obterEntidade.invoke(contexto) instanceof ServerPlayer jogador)) return;

            ServerPlayer parceiro = GerenciadorMaozinha.parceiroDe(jogador);
            if (parceiro == null) return;
            if (seguidorSemPermissao(jogador, obterContexto.invoke(evento))) {
                cancelar.invoke(evento, true);
                return;
            }
            if (RegrasTeleporteMaozinha.bloqueado(jogador)) {
                RegrasTeleporteMaozinha.avisarBloqueio(jogador);
                cancelar.invoke(evento, true);
                return;
            }

            ConfigMaozinha.Teleporte teleporte = ConfigMaozinha.servidor().teleport;
            if (!teleporte.bringPartnerOnWaystone) return;
            adicionarEntidade.invoke(evento, parceiro);
            definirCustos.invoke(evento, multiplicarXp(obterCustos.invoke(evento)));
        } catch (ReflectiveOperationException e) {
            Constants.LOG.warn("Falha ao levar o parceiro da maozinha no teleporte da Waystones", e);
        }
    }

    private static boolean seguidorSemPermissao(ServerPlayer jogador, Object contexto) throws ReflectiveOperationException {
        if (!RegrasSeguidorMaozinha.ehSeguidor(jogador)) return false;
        boolean porBloco = ((Optional<?>) obterOrigem.invoke(contexto)).isPresent();
        return porBloco ? RegrasSeguidorMaozinha.blocosBloqueados(jogador) : RegrasSeguidorMaozinha.itensBloqueados(jogador);
    }

    private static Object multiplicarXp(Object custo) throws ReflectiveOperationException {
        if (custoCombinado.isInstance(custo)) {
            List<Object> partes = new ArrayList<>();
            for (Object parte : (Collection<?>) custoCombinado.getMethod("getRequirements").invoke(custo)) {
                partes.add(multiplicarXp(parte));
            }
            Constructor<?> construtor = custoCombinado.getConstructor(Collection.class);
            return construtor.newInstance(partes);
        }
        if (custoNiveis.isInstance(custo)) return multiplicar(custoNiveis, "getLevels", custo);
        if (custoPontos.isInstance(custo)) return multiplicar(custoPontos, "getPoints", custo);
        return custo;
    }

    private static Object multiplicar(Class<?> tipo, String leitor, Object custo) throws ReflectiveOperationException {
        int valor = (int) tipo.getMethod(leitor).invoke(custo);
        int novo = (int) Math.round(valor * ConfigMaozinha.servidor().teleport.waystoneXpMultiplier);
        return tipo.getConstructor(int.class).newInstance(novo);
    }
}
