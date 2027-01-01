package agujero;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Del servidor al jugador. */
public record Aviso(int que, int valor) implements CustomPacketPayload {
    /** HORA: por donde va el evento, -1 si no hay. OJO: viene un pulso. PULSO: ya. DESPIERTA: abre los ojos. TIEMBLA: algo cayo cerca. */
    public static final int HORA = 0, OJO = 1, PULSO = 2, DESPIERTA = 3, TIEMBLA = 4, LLUVIA = 5, /** id del jugador * 2, mas 1 si esta prendida. */ ARMADURA = 6;
    public static final Type<Aviso> TYPE = new Type<>(Agujero.id("aviso"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Aviso> CODEC = StreamCodec.of((b, p) -> { b.writeByte(p.que); b.writeInt(p.valor); }, b -> new Aviso(b.readByte(), b.readInt()));
    @Override public Type<Aviso> type() { return TYPE; }
}
