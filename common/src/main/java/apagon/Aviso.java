package apagon;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del servidor al jugador. CAMARAS: los lugares de las camaras (y primero el monitor). SUSTO: el numero de la entidad que lo agarro. */
public record Aviso(int que, int valor, long[] lugares) implements CustomPacketPayload {
    public static final int CAMARAS = 0, SUSTO = 1, NEGRO = 2;
    public static final Type<Aviso> TYPE = new Type<>(Apagon.id("aviso"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Aviso> CODEC = StreamCodec.of((b, p) -> { b.writeByte(p.que); b.writeVarInt(p.valor); b.writeVarInt(p.lugares.length); for (long l : p.lugares) b.writeLong(l); },
        b -> { int q = b.readByte(), v = b.readVarInt(), n = Math.min(64, b.readVarInt()); long[] l = new long[n]; for (int i = 0; i < n; i++) l[i] = b.readLong(); return new Aviso(q, v, l); });
    public Aviso(int que, int valor) { this(que, valor, new long[0]); }
    @Override public Type<Aviso> type() { return TYPE; }
}
