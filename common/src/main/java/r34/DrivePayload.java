package r34;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Estado del auto que manda quien maneja, una vez por tick. */
public record DrivePayload(int car, double x, double y, double z, float yaw, float pitch, float roll, float steer, float rpm, float speed, float slip, float impact, int gear, int flags) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DrivePayload> TYPE = new CustomPacketPayload.Type<>(R34.id("manejo"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DrivePayload> CODEC = StreamCodec.of(DrivePayload::write, DrivePayload::read);
    public static final int LOW = 1, HIGH = 2, BRAKE = 4, REVERSE = 8, LEFT = 16, RIGHT = 32, HORN = 64, ENGINE = 128, TOOL = 256;

    private static void write(RegistryFriendlyByteBuf b, DrivePayload p) {
        b.writeInt(p.car); b.writeDouble(p.x); b.writeDouble(p.y); b.writeDouble(p.z);
        b.writeFloat(p.yaw); b.writeFloat(p.pitch); b.writeFloat(p.roll); b.writeFloat(p.steer); b.writeFloat(p.rpm); b.writeFloat(p.speed); b.writeFloat(p.slip); b.writeFloat(p.impact);
        b.writeInt(p.gear); b.writeInt(p.flags);
    }
    private static DrivePayload read(RegistryFriendlyByteBuf b) {
        return new DrivePayload(b.readInt(), b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readInt(), b.readInt());
    }
    public boolean finite() { return Double.isFinite(x + y + z) && Float.isFinite(yaw + pitch + roll + steer + rpm + speed + slip + impact); }
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
