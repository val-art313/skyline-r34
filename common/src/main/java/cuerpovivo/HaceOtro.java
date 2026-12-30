package cuerpovivo;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del servidor a los que estan cerca: lo que hace otro jugador. */
public record HaceOtro(int quien, Hace hace) implements CustomPacketPayload {
    public static final Type<HaceOtro> TYPE = new Type<>(CuerpoVivo.id("hace_otro"));
    public static final StreamCodec<RegistryFriendlyByteBuf, HaceOtro> CODEC = StreamCodec.of(
            (b, m) -> { b.writeVarInt(m.quien); Hace.CODEC.encode(b, m.hace); }, b -> new HaceOtro(b.readVarInt(), Hace.CODEC.decode(b)));
    @Override public Type<HaceOtro> type() { return TYPE; }
}
