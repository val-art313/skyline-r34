package arsenal;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del jugador al servidor: tiro (hacia donde mira y si apunta), apunta o deja de apuntar, o recarga. */
public record Pide(int que, int valor, float giro, float baja) implements CustomPacketPayload {
    public static final int TIRO = 0, APUNTA = 1, RECARGA = 2;
    public static final Type<Pide> TYPE = new Type<>(Arsenal.id("pide"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Pide> CODEC = StreamCodec.of((b, m) -> { b.writeByte(m.que); b.writeByte(m.valor); b.writeFloat(m.giro); b.writeFloat(m.baja); }, b -> new Pide(b.readByte(), b.readByte(), b.readFloat(), b.readFloat()));
    public boolean vale() { return Float.isFinite(giro) && Float.isFinite(baja) && Math.abs(baja) <= 90.01F; }
    @Override public Type<Pide> type() { return TYPE; }
}
