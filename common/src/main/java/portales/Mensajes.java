package portales;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.syncher.SynchedEntityData;

/** Los mensajes entre el servidor y el cliente. */
public final class Mensajes {
    private Mensajes() { }

    /** Cliente a servidor: 0 poner portal, 1 volver al cuerpo. */
    public record Accion(int what) implements CustomPacketPayload {
        public static final Type<Accion> TYPE = new Type<>(Portales.id("accion"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Accion> CODEC = StreamCodec.of((b, p) -> b.writeByte(p.what), b -> new Accion(b.readByte()));
        @Override public Type<Accion> type() { return TYPE; }
    }
    /** Como va el viaje astral y como esta el cuerpo. */
    public record Estado(boolean active, int stage, float health, float max, float distance, boolean hit) implements CustomPacketPayload {
        public static final Type<Estado> TYPE = new Type<>(Portales.id("estado"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Estado> CODEC = StreamCodec.of((b, p) -> { b.writeBoolean(p.active); b.writeByte(p.stage); b.writeFloat(p.health); b.writeFloat(p.max); b.writeFloat(p.distance); b.writeBoolean(p.hit); },
            b -> new Estado(b.readBoolean(), b.readByte(), b.readFloat(), b.readFloat(), b.readFloat(), b.readBoolean()));
        @Override public Type<Estado> type() { return TYPE; }
    }
    /** El jugador acaba de cruzar. */
    public record Cruce(int portal) implements CustomPacketPayload {
        public static final Type<Cruce> TYPE = new Type<>(Portales.id("cruce"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Cruce> CODEC = StreamCodec.of((b, p) -> b.writeVarInt(p.portal), b -> new Cruce(b.readVarInt()));
        @Override public Type<Cruce> type() { return TYPE; }
    }
    /** Los bloques que hay del otro lado, comprimidos. x, y, z y yaw son los del portal de salida. */
    public record Vista(int portal, double x, double y, double z, float yaw, float pitch, boolean blind, byte[] data) implements CustomPacketPayload {
        public static final Type<Vista> TYPE = new Type<>(Portales.id("vista"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Vista> CODEC = StreamCodec.of((b, p) -> { b.writeVarInt(p.portal); b.writeDouble(p.x); b.writeDouble(p.y); b.writeDouble(p.z); b.writeFloat(p.yaw); b.writeFloat(p.pitch); b.writeBoolean(p.blind); b.writeByteArray(p.data); },
            b -> new Vista(b.readVarInt(), b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat(), b.readFloat(), b.readBoolean(), b.readByteArray()));
        public Marco frame() { return new Marco(x, y, z, yaw, pitch); }
        @Override public Type<Vista> type() { return TYPE; }
    }
    /** Un ser que esta del otro lado. data es null cuando no cambio nada que valga la pena mandar. */
    public record Ser(int id, int kind, double x, double y, double z, float yaw, float head, float pitch, List<SynchedEntityData.DataValue<?>> data) { }
    public record Seres(int portal, List<Ser> list) implements CustomPacketPayload {
        public static final Type<Seres> TYPE = new Type<>(Portales.id("seres"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Seres> CODEC = StreamCodec.of(Seres::write, Seres::read);
        private static void write(RegistryFriendlyByteBuf b, Seres p) {
            b.writeVarInt(p.portal); b.writeVarInt(p.list.size());
            for (Ser s : p.list) { b.writeVarInt(s.id); b.writeVarInt(s.kind); b.writeDouble(s.x); b.writeDouble(s.y); b.writeDouble(s.z); b.writeFloat(s.yaw); b.writeFloat(s.head); b.writeFloat(s.pitch); b.writeBoolean(s.data != null);
                if (s.data != null) { for (SynchedEntityData.DataValue<?> v : s.data) v.write(b); b.writeByte(255); } }
        }
        private static Seres read(RegistryFriendlyByteBuf b) {
            int portal = b.readVarInt(), n = b.readVarInt(); List<Ser> l = new ArrayList<>();
            for (int i = 0; i < n; i++) { int id = b.readVarInt(), kind = b.readVarInt(); double x = b.readDouble(), y = b.readDouble(), z = b.readDouble(); float yaw = b.readFloat(), head = b.readFloat(), pitch = b.readFloat(); List<SynchedEntityData.DataValue<?>> d = null;
                if (b.readBoolean()) { d = new ArrayList<>(); int k; while ((k = b.readUnsignedByte()) != 255) d.add(SynchedEntityData.DataValue.read(b, k)); }
                l.add(new Ser(id, kind, x, y, z, yaw, head, pitch, d)); }
            return new Seres(portal, l);
        }
        @Override public Type<Seres> type() { return TYPE; }
    }
}
