package movi;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del jugador al servidor: que esta haciendo. */
public record Orden(int que, int valor, float giro, double alto) implements CustomPacketPayload {
    /** GOLPE: valor = gesto (+64 con la otra mano). CUBRE: valor 1 o 0. CUERPO: valor = colgado, trepando o en la pared. SALTO: salto desde una pared. */
    public static final int GOLPE = 0, CUBRE = 1, CUERPO = 2, SALTO = 3, AGUANTO = 4;
    public static final Type<Orden> TYPE = new Type<>(Movi.id("orden"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Orden> CODEC = StreamCodec.of((b, m) -> { b.writeByte(m.que); b.writeByte(m.valor); b.writeFloat(m.giro); b.writeDouble(m.alto); }, b -> new Orden(b.readByte(), b.readByte(), b.readFloat(), b.readDouble()));
    @Override public Type<Orden> type() { return TYPE; }
}
