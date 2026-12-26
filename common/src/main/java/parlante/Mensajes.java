package parlante;

import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Los mensajes entre el servidor y el cliente. */
public final class Mensajes {
    private Mensajes() { }
    public static final int PONER = 0, SONAR = 1, PAUSAR = 2, SALTAR = 3, VOLUMEN = 4, REPETIR = 5, PANTALLA = 6, QUITAR = 7, EMPEZO = 8, TERMINO = 9;
    public static final int PISO = 0, JUGADOR = 1, TIRADO = 2;

    /** Cliente a servidor. donde: numero de entidad, o -1 - casilla del inventario. */
    public record Accion(int donde, UUID id, int que, int version, double valor, String url) implements CustomPacketPayload {
        public static final Type<Accion> TYPE = new Type<>(Parlantes.id("accion"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Accion> CODEC = StreamCodec.of((b, p) -> { b.writeInt(p.donde); b.writeUUID(p.id); b.writeByte(p.que); b.writeVarInt(p.version); b.writeDouble(p.valor); b.writeUtf(p.url, 2000); },
            b -> new Accion(b.readInt(), b.readUUID(), b.readByte(), b.readVarInt(), b.readDouble(), b.readUtf(2000)));
        @Override public Type<Accion> type() { return TYPE; }
    }
    /** Como esta un parlante que hay cerca y quien lo tiene. */
    public record Estado(UUID id, String url, boolean sonando, boolean repetir, boolean mio, double pos, float volumen, float pantalla, int version, int lugar, int entidad, double x, double y, double z) implements CustomPacketPayload {
        public static final Type<Estado> TYPE = new Type<>(Parlantes.id("estado"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Estado> CODEC = StreamCodec.of((b, p) -> { b.writeUUID(p.id); b.writeUtf(p.url, 2000); b.writeByte((p.sonando ? 1 : 0) | (p.repetir ? 2 : 0) | (p.mio ? 4 : 0)); b.writeDouble(p.pos); b.writeFloat(p.volumen); b.writeFloat(p.pantalla); b.writeVarInt(p.version); b.writeByte(p.lugar); b.writeInt(p.entidad); b.writeDouble(p.x); b.writeDouble(p.y); b.writeDouble(p.z); },
            b -> { UUID i = b.readUUID(); String u = b.readUtf(2000); int f = b.readByte(); return new Estado(i, u, (f & 1) != 0, (f & 2) != 0, (f & 4) != 0, b.readDouble(), b.readFloat(), b.readFloat(), b.readVarInt(), b.readByte(), b.readInt(), b.readDouble(), b.readDouble(), b.readDouble()); });
        @Override public Type<Estado> type() { return TYPE; }
    }
    /** Ese parlante ya no esta cerca. */
    public record Fuera(UUID id) implements CustomPacketPayload {
        public static final Type<Fuera> TYPE = new Type<>(Parlantes.id("fuera"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Fuera> CODEC = StreamCodec.of((b, p) -> b.writeUUID(p.id), b -> new Fuera(b.readUUID()));
        @Override public Type<Fuera> type() { return TYPE; }
    }
}
