package net.shune.hh.maozinha.rede;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.shune.hh.Constants;

public record PacoteSomMaozinha(ResourceLocation som, double x, double y, double z, float volume, float tom) implements CustomPacketPayload {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "maozinha_som");

    public static final Type<PacoteSomMaozinha> TYPE = new Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, PacoteSomMaozinha> STREAM_CODEC =
            StreamCodec.of(
                    (buf, pkt) -> {
                        buf.writeResourceLocation(pkt.som());
                        buf.writeDouble(pkt.x());
                        buf.writeDouble(pkt.y());
                        buf.writeDouble(pkt.z());
                        buf.writeFloat(pkt.volume());
                        buf.writeFloat(pkt.tom());
                    },
                    buf -> new PacoteSomMaozinha(buf.readResourceLocation(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                            buf.readFloat(), buf.readFloat())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
