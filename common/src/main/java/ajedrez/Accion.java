package ajedrez;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Lo que el jugador le pide al tablero. El servidor decide si se puede. */
public record Accion(int tablero, int que, int a, int b) implements CustomPacketPayload {
    public static final int EMPEZAR = 0, MOVER = 1, TABLAS = 2, RECLAMAR = 3, ABANDONAR = 4, GUARDAR = 5, ACARICIAR = 6, CONSEJO = 7, DESHACER = 8;
    public static final Type<Accion> TYPE = new Type<>(Ajedrez.id("accion"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Accion> CODEC = StreamCodec.of((b, p) -> { b.writeVarInt(p.tablero); b.writeByte(p.que); b.writeInt(p.a); b.writeInt(p.b); }, b -> new Accion(b.readVarInt(), b.readByte(), b.readInt(), b.readInt()));
    @Override public Type<Accion> type() { return TYPE; }
    /** En el servidor. */ public static void recibir(Accion m, ServerPlayer p) { if (p != null && !p.isSpectator() && p.isAlive() && p.level().getEntity(m.tablero) instanceof TableroEntity t && !t.isRemoved() && p.distanceToSqr(t) < 100) t.accion(p, m.que, m.a, m.b); }
}
