package novia;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del jugador al servidor: que le pide. */
public record Orden(int que, int dato) implements CustomPacketPayload {
    public static final int CHARLA = 0, LINDO = 1, RECUERDO = 2, BAILE = 3, ABRAZO = 4, BESO = 5, FLOR = 6, MANO = 7, QUEDATE = 8, ROPA = 9;
    public static final Type<Orden> TYPE = new Type<>(Amor.id("orden"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Orden> CODEC = StreamCodec.of((b, m) -> { b.writeByte(m.que); b.writeByte(m.dato); }, b -> new Orden(b.readByte(), b.readByte()));
    @Override public Type<Orden> type() { return TYPE; }
}
