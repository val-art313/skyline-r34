package clown;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del jugador al servidor: una tecla, o por donde anda el sombrero. */
public record Orden(int que, double x, double y, double z) implements CustomPacketPayload {
    public static final int STAND = 0, CAJA = 1, LUGAR = 2;
    public Orden(int que) { this(que, 0, 0, 0); }
    public static final Type<Orden> TYPE = new Type<>(Stand.id("orden"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Orden> CODEC = StreamCodec.of((b, m) -> { b.writeByte(m.que); b.writeDouble(m.x); b.writeDouble(m.y); b.writeDouble(m.z); }, b -> new Orden(b.readByte(), b.readDouble(), b.readDouble(), b.readDouble()));
    public boolean sano() { return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z); }
    @Override public Type<Orden> type() { return TYPE; }
}
