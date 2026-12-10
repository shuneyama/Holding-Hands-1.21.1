package net.shune.hh.maozinha.cliente;

import net.shune.hh.maozinha.ConstantesMaozinha;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.shune.hh.maozinha.ConfigMaozinha;

import java.util.UUID;

public class ManipuladorPuxaoCliente {

    private static long ultimoQuadro = 0L;

    public static void aoAtualizarMovimento(LocalPlayer jogador, Input entrada) {
        if (liderDe(jogador) == null) return;

        entrada.forwardImpulse = 0.0F;
        entrada.leftImpulse = 0.0F;
        entrada.up = false;
        entrada.down = false;
        entrada.left = false;
        entrada.right = false;
        entrada.jumping = false;
        entrada.shiftKeyDown = false;
        jogador.setSprinting(false);
    }

    public static void antesDoQuadro(float parcial) {
        long agora = System.nanoTime();
        double segundos = ultimoQuadro == 0L ? 0.0 : Math.min((agora - ultimoQuadro) / 1.0E9, 0.25);
        ultimoQuadro = agora;

        LocalPlayer jogador = Minecraft.getInstance().player;
        if (jogador == null) return;
        Player lider = liderDe(jogador);
        if (lider == null || !ConfigMaozinha.servidor().follower.limitView) return;

        float frente = OrientacaoLiderMaozinha.yaw(lider, parcial);
        float relativo = Mth.wrapDegrees(jogador.getYRot() - frente);
        float limite = ConfigMaozinha.servidor().follower.viewLimitDegrees;
        if (Math.abs(relativo) <= limite) return;

        float excesso = relativo - Math.signum(relativo) * limite;
        float novoExcesso = (float) (excesso * Math.exp(-ConstantesMaozinha.RETORNO_VISAO_POR_SEGUNDO * segundos));
        float excessoMaximo = ConstantesMaozinha.EXCESSO_MAXIMO_VISAO_GRAUS;
        novoExcesso = Mth.clamp(novoExcesso, -excessoMaximo, excessoMaximo);
        float ajuste = novoExcesso - excesso;

        jogador.setYRot(jogador.getYRot() + ajuste);
        jogador.yRotO += ajuste;
        jogador.setYHeadRot(jogador.getYHeadRot() + ajuste);
        jogador.yHeadRotO += ajuste;
    }

    private static Player liderDe(LocalPlayer jogador) {
        UUID idLider = CacheMaozinha.liderDe(jogador.getUUID());
        if (idLider == null) return null;
        return jogador.level().getPlayerByUUID(idLider);
    }
}
