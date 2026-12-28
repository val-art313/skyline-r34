package cometa;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del jugador al servidor: como va manejando (para que lo vean los demas), un truco, o "veni" a la tabla. */
public record Orden(int que, int valor) implements CustomPacketPayload {
    public static final int MARCHA = 0, TRUCO = 1, LLAMAR = 2;
    public static final Type<Orden> TYPE = new Type<>(Cometa.id("orden"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Orden> CODEC = StreamCodec.of((b, m) -> { b.writeByte(m.que); b.writeByte(m.valor); }, b -> new Orden(b.readByte(), b.readByte()));
    @Override public Type<Orden> type() { return TYPE; }
}
