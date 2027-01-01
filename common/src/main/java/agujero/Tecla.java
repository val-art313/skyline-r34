package agujero;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del jugador al servidor: aprieta la tecla de la armadura. */
public record Tecla() implements CustomPacketPayload {
    public static final Type<Tecla> TYPE = new Type<>(Agujero.id("tecla"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Tecla> CODEC = StreamCodec.of((b, p) -> { }, b -> new Tecla());
    @Override public Type<Tecla> type() { return TYPE; }
}
