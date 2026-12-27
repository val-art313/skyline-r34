package taladro;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Lo que toca quien maneja, aparte de las teclas de moverse (esas ya las manda el juego). */
public record Boton(int que, int valor) implements CustomPacketPayload {
    /** BROCA: valor 1 prende, 0 apaga. MODO: numero de modo. */ public static final int BROCA = 0, MODO = 1;
    public static final Type<Boton> TYPE = new Type<>(Taladros.id("boton"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Boton> CODEC = StreamCodec.of((b, p) -> { b.writeByte(p.que); b.writeByte(p.valor); }, b -> new Boton(b.readByte(), b.readByte()));
    @Override public Type<Boton> type() { return TYPE; }
}
