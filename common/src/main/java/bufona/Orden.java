package bufona;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del jugador al servidor: que tecla toco. */
public record Orden(int que) implements CustomPacketPayload {
    public static final int GATA = 0, MODELO = 1, BESO = 2;
    public static final Type<Orden> TYPE = new Type<>(Bufona.id("orden"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Orden> CODEC = StreamCodec.of((b, m) -> b.writeByte(m.que), b -> new Orden(b.readByte()));
    @Override public Type<Orden> type() { return TYPE; }
}
