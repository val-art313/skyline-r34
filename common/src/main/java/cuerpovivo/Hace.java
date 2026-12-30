package cuerpovivo;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Lo que hace un jugador, para contarselo al servidor. lado: 0 mano derecha, 1 izquierda. */
public record Hace(int que, int valor, int lado, float giro, double alto) implements CustomPacketPayload {
    public static final int GESTO = 0, TRABAJO = 1, CUBRE = 2, BORDE = 3, AGUANTA = 4;
    public static final Type<Hace> TYPE = new Type<>(CuerpoVivo.id("hace"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Hace> CODEC = StreamCodec.of(
            (b, m) -> { b.writeByte(m.que); b.writeByte(m.valor); b.writeByte(m.lado); b.writeFloat(m.giro); b.writeDouble(m.alto); },
            b -> new Hace(b.readByte(), b.readByte(), b.readByte() & 1, b.readFloat(), b.readDouble()));
    public boolean vale() { return Float.isFinite(giro) && Double.isFinite(alto); }
    @Override public Type<Hace> type() { return TYPE; }
}
