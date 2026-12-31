package arsenal;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del servidor a los que estan cerca: lo que hizo un jugador con su arma. En un tiro, donde pego cada bala: x y z desde los ojos, que toco y de que lado. */
public record Eco(int quien, int que, int valor, float[] donde, byte[] toco) implements CustomPacketPayload {
    public static final int AIRE = 0, BLOQUE = 1, CUERPO = 2, CABEZA = 3; private static final float[] F = {}; private static final byte[] B = {};
    public static final Type<Eco> TYPE = new Type<>(Arsenal.id("eco"));
    public Eco(int quien, int que, int valor) { this(quien, que, valor, F, B); }
    public static final StreamCodec<RegistryFriendlyByteBuf, Eco> CODEC = StreamCodec.of((b, m) -> { b.writeVarInt(m.quien); b.writeByte(m.que); b.writeByte(m.valor); b.writeByte(m.toco.length); for (float f : m.donde) b.writeFloat(f); for (byte t : m.toco) b.writeByte(t); }, b -> {
        int q = b.readVarInt(), k = b.readByte(), v = b.readByte(), n = Math.min(32, b.readByte() & 255); float[] f = new float[n * 3]; for (int i = 0; i < f.length; i++) f[i] = b.readFloat(); byte[] t = new byte[n]; for (int i = 0; i < n; i++) t[i] = b.readByte(); return new Eco(q, k, v, f, t); });
    /** Junta que toco y la cara del bloque en un numero. */
    public static byte marca(int que, int cara) { return (byte) (que | cara << 3); }
    public static int que(byte b) { return b & 7; } public static int cara(byte b) { return b >> 3 & 7; }
    @Override public Type<Eco> type() { return TYPE; }
}
