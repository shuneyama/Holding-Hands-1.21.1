package net.shune.hh.maozinha.cliente;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.shune.hh.maozinha.rede.PacoteAcionarMaozinha;
import org.lwjgl.glfw.GLFW;

public class TeclasMaozinhaCliente {

    public static final KeyMapping TECLA_MAOZINHA = new KeyMapping(
            "key.holdinghands.maozinha",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.categories.holdinghands"
    );

    public static void aoTick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        while (TECLA_MAOZINHA.consumeClick()) {
            if (minecraft.screen != null) continue;
            Entity mirado = minecraft.crosshairPickEntity;
            int alvoId = mirado instanceof Player ? mirado.getId() : -1;
            minecraft.player.connection.send(new ServerboundCustomPayloadPacket(new PacoteAcionarMaozinha(alvoId)));
        }
    }
}
