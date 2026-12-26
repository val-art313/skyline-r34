package garras;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del jugador al servidor: si esta agarrado y si tiene los brazos guardados. */
public record Estado(boolean trepa, boolean guardadas) implements CustomPacketPayload {
    public static final Type<Estado> TYPE = new Type<>(Garras.id("estado"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Estado> CODEC = StreamCodec.of((b, p) -> b.writeByte((p.trepa ? 1 : 0) | (p.guardadas ? 2 : 0)), b -> { int f = b.readByte(); return new Estado((f & 1) != 0, (f & 2) != 0); });
    @Override public Type<Estado> type() { return TYPE; }
}
