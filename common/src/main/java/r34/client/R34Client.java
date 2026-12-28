package r34.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.io.InputStream;
import java.util.WeakHashMap;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import r34.DrivePayload;
import r34.R34;
import r34.R34Entity;
import r34.core.CarFrame;
import r34.core.CarModel;
import r34.core.CarPhysics;
import r34.core.CarSpec;
import r34.core.HeadlightMap;

/** Lado del jugador: teclas, luces, sonidos y datos que necesita el dibujo. */
public final class R34Client implements R34Entity.Driver {
    public static final R34Client INSTANCE = new R34Client();
    public static KeyMapping lights, horn, left, right, tool;
    /** Cuantas veces se callo la lluvia de afuera (lo mira la prueba). */ public static int rainMuted; public static float cabinRain;
    private static final java.util.Map<CarSpec, CarModel> MODELS = new java.util.HashMap<>();
    private final WeakHashMap<R34Entity, HeadlightMap> maps = new WeakHashMap<>(), works = new WeakHashMap<>(); private final WeakHashMap<R34Entity, EngineSounds> sounds = new WeakHashMap<>();
    private int beam; private boolean turnL, turnR, down; private float turned; private R34Entity current; private double throttle;

    private R34Client() { }

    /** Crea las teclas. Cada modloader las registra a su manera. */
    public static KeyMapping[] keys(KeyMapping.Category c) {
        lights = new KeyMapping("key.skyline_r34.luces", InputConstants.KEY_R, c); horn = new KeyMapping("key.skyline_r34.bocina", InputConstants.KEY_H, c);
        left = new KeyMapping("key.skyline_r34.giro_izq", InputConstants.KEY_Z, c); right = new KeyMapping("key.skyline_r34.giro_der", InputConstants.KEY_X, c); tool = new KeyMapping("key.skyline_r34.apero", InputConstants.KEY_B, c);
        return new KeyMapping[]{lights, horn, left, right, tool};
    }
    public static void init() { R34Entity.driver = INSTANCE; }

    public static synchronized CarModel model(CarSpec s) {
        return MODELS.computeIfAbsent(s, k -> { String d = "/assets/skyline_r34/" + k.dir + "/"; try (InputStream a = R34.class.getResourceAsStream(d + "auto.bin"); InputStream b = R34.class.getResourceAsStream(d + "gotas.bin")) { if (a == null || b == null) throw new IOException("faltan los archivos del modelo " + k.dir); return CarModel.load(a, b); } catch (IOException e) { throw new IllegalStateException("Skyline R34: no se pudo leer el modelo", e); } });
    }
    static R34Entity driving() { LocalPlayer p = Minecraft.getInstance().player; return p != null && p.getVehicle() instanceof R34Entity c && c.isLocalDriver() ? c : null; }

    @Override public boolean isLocal(Entity passenger) { return passenger == Minecraft.getInstance().player; }
    @Override public void read(R34Entity car, CarPhysics.Input in) {
        LocalPlayer p = Minecraft.getInstance().player; if (car != current) { current = car; int f = car.flags(); beam = (f & DrivePayload.HIGH) != 0 ? 2 : f & DrivePayload.LOW; turnL = turnR = false; down = car.toolDown(); }
        var k = p.input.keyPresses; in.throttle = k.forward() ? 1 : 0; in.brake = k.backward() ? 1 : 0; in.steer = (k.left() ? 1 : 0) - (k.right() ? 1 : 0); in.handbrake = k.jump(); throttle = in.throttle;
        // el guino se apaga solo al terminar la curva
        float s = (float) car.physics.steer; if (turnL != turnR) { float a = turnL ? s : -s; if (a > .12f) turned = 1; else if (turned > 0 && a < .02f) { turnL = turnR = false; turned = 0; } } else turned = 0;
    }
    @Override public int flags() { int f = beam == 0 ? 0 : beam == 1 ? DrivePayload.LOW : DrivePayload.LOW | DrivePayload.HIGH; if (turnL) f |= DrivePayload.LEFT; if (turnR) f |= DrivePayload.RIGHT; if (horn.isDown()) f |= DrivePayload.HORN; if (down) f |= DrivePayload.TOOL; return f; }

    /** Una vez por tick del cliente. */
    public static void tick(Minecraft mc) { INSTANCE.keysTick(mc); }
    private void keysTick(Minecraft mc) {
        R34Entity car = driving(); boolean l = false, a = false, b = false, t = false; while (tool.consumeClick()) t = true; while (lights.consumeClick()) l = true; while (left.consumeClick()) a = true; while (right.consumeClick()) b = true; if (car == null) { current = null; return; }
        if (l) beam = (beam + 1) % 3; if (a) { turnL = !turnL; turned = 0; } if (b) { turnR = !turnR; turned = 0; }
        if (t && car.spec.tool) down = !down;
        if (l || a || b) car.level().playLocalSound(car.getX(), car.getY() + 1, car.getZ(), R34.sound("giro"), SoundSource.NEUTRAL, .35F, .8F, false);
    }
    @Override public void clientTick(R34Entity car) {
        Minecraft mc = Minecraft.getInstance(); if (mc.player == null) return; double d = car.distanceToSqr(mc.player); boolean on = (car.flags() & 3) != 0;
        if (on && car.dark() > .1f && d < 56 * 56) { if ((car.tickCount + car.getId()) % 3 == 0 || car.working()) { CarFrame f = new CarFrame(); f.yaw = (float) -Math.toRadians(car.getYRot()); f.pitch = (float) Math.toRadians(car.getXRot()); f.roll = (float) Math.toRadians(car.rollNow); f.low = true; f.high = (car.flags() & DrivePayload.HIGH) != 0; maps.computeIfAbsent(car, c -> new HeadlightMap(c.spec)).update(car.getX(), car.getY(), car.getZ(), f, new BlockFaces(car.level())); if (car.working()) works.computeIfAbsent(car, c -> HeadlightMap.work(c.spec)).update(car.getX(), car.getY(), car.getZ(), HeadlightMap.rear(f, new CarFrame()), new BlockFaces(car.level())); else works.remove(car); } } else { maps.remove(car); works.remove(car); }
        if (car.isLocalDriver() && (car.flags() & (DrivePayload.LEFT | DrivePayload.RIGHT)) != 0 && car.tickCount % 7 == 0) car.level().playLocalSound(car.getX(), car.getY() + 1, car.getZ(), R34.sound("giro"), SoundSource.NEUTRAL, .3F, car.tickCount % 14 == 0 ? 1.05F : .92F, false);
        if (d < 72 * 72) sounds.computeIfAbsent(car, EngineSounds::new).tick(car.isLocalDriver() ? (float) throttle : -1); else sounds.remove(car);
    }
    HeadlightMap map(R34Entity car) { return maps.get(car); } HeadlightMap work(R34Entity car) { return works.get(car); }
}
