package movi;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del servidor a los que estan cerca: que esta haciendo otro jugador. */
public record Aviso(int quien, Orden orden) implements CustomPacketPayload {
    public static final Type<Aviso> TYPE = new Type<>(Movi.id("aviso"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Aviso> CODEC = StreamCodec.of((b, m) -> { b.writeVarInt(m.quien); Orden.CODEC.encode(b, m.orden); }, b -> new Aviso(b.readVarInt(), Orden.CODEC.decode(b)));
    @Override public Type<Aviso> type() { return TYPE; }
}
