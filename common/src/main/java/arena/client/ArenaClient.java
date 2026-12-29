package arena.client;

import arena.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/** Lado del jugador: las teclas y la camara del ojo. */
public final class ArenaClient {
    public static KeyMapping doble, ojo, golem, escudo; private static Ojo camara; private static ClientLevel nivel; private static CameraType antes; private static float giro, mira; private static Vec3 vel = Vec3.ZERO; private static int t;
    private ArenaClient() { }
    public static void init() { }
    public static KeyMapping[] teclas(KeyMapping.Category c) { doble = new KeyMapping("key.arenas_vivas.doble", InputConstants.KEY_J, c); ojo = new KeyMapping("key.arenas_vivas.ojo", InputConstants.KEY_G, c); golem = new KeyMapping("key.arenas_vivas.golem", InputConstants.KEY_B, c); escudo = new KeyMapping("key.arenas_vivas.cubrir", InputConstants.KEY_H, c); return new KeyMapping[]{doble, ojo, golem, escudo}; }
    public static boolean mirando() { return camara != null; } public static Ojo camara() { return camara; }
    /** La arena de un jugador, si lleva la calabaza. */
    public static Manto manto(ClientLevel l, net.minecraft.world.entity.player.Player p) { for (var e : l.entitiesForRendering()) if (e instanceof Manto m && m.duenio() == p) return m; return null; }

    public static void tick(Minecraft m) {
        boolean kc = false, kg = false, kb = false, kj = false; while (escudo.consumeClick()) kj = true; while (doble.consumeClick()) kc = true; while (ojo.consumeClick()) kg = true; while (golem.consumeClick()) kb = true; LocalPlayer p = m.player;
        if (m.level != nivel || p == null || m.level == null) { if (camara != null) m.smartCull = true; camara = null; mio = null; nivel = m.level; antes = null; if (p == null || m.level == null) return; } if (m.isPaused()) return; t++;
        Manto a = manto(m.level, p); boolean ataca = m.options.keyAttack.isDown();
        if (a == null || a.sale()) { if (kc || kg || kb || kj) p.sendOverlayMessage(Component.translatable("arenas_vivas.falta")); }
        else { if (kc) manda(Orden.DOBLE); if (kg) manda(Orden.OJO); if (kb) manda(Orden.GOLEM); if (kj) manda(Orden.ESCUDO); if (ataca && t % 5 == 0 && p.getVehicle() instanceof Golem) manda(Orden.GOLPE); }
        montado(m, p); boolean si = a != null && a.tiene(Manto.OJO) && p.isAlive(); if (si && camara == null) empezar(m, p); else if (!si && camara != null) terminar(m, p); if (camara != null) mover(m, p);
    }
    private static CameraType vistaAntes; private static boolean arriba; private static Golem mio;
    /** Cuanto se aleja la camara: crece con el samurai y vuelve cuando se deshace. */
    public static float lejos(net.minecraft.client.Camera c) { if (mio == null || mio.isRemoved() || camara != null) return 0; return 9 * Dibujo.suave(mio.hay(c.getCameraEntityPartialTicks(Minecraft.getInstance().getDeltaTracker()))); }
    /** Manejando el samurai la camara pasa a tercera persona; cuando termina de deshacerse vuelve como estaba. */
    private static void montado(Minecraft m, LocalPlayer p) {
        if (p.getVehicle() instanceof Golem g) mio = g; else if (mio != null && (mio.isRemoved() || mio.hay <= 0 || !mio.sale())) mio = null; boolean si = mio != null;
        if (si == arriba) return; arriba = si; if (si) { vistaAntes = m.options.getCameraType(); m.options.setCameraType(CameraType.THIRD_PERSON_BACK); p.sendOverlayMessage(Component.translatable("arenas_vivas.samurai_ayuda", m.options.keyAttack.getTranslatedKeyMessage(), m.options.keyJump.getTranslatedKeyMessage(), golem.getTranslatedKeyMessage())); } else if (vistaAntes != null) { m.options.setCameraType(vistaAntes); vistaAntes = null; }
    }
    private static void manda(int q) { Arena.alServidor.accept(new Orden(q)); }
    private static void empezar(Minecraft m, LocalPlayer p) {
        camara = new Ojo(Arena.ojo.get(), m.level); camara.mira = p; Vec3 a = Dibujo.punta(p, 1); camara.snapTo(a.x, a.y, a.z); vel = new Vec3(0, .3, 0); antes = m.options.getCameraType(); giro = p.getYRot(); mira = p.getXRot(); m.options.setCameraType(CameraType.FIRST_PERSON); m.setCameraEntity(camara);
        p.sendOverlayMessage(Component.translatable("arenas_vivas.ojo_ayuda", ojo.getTranslatedKeyMessage()));
    }
    private static void terminar(Minecraft m, LocalPlayer p) { camara = null; m.smartCull = true; m.setCameraEntity(p); if (antes != null) m.options.setCameraType(antes); antes = null; p.setYRot(giro); p.setXRot(mira); p.yRotO = giro; p.xRotO = mira; p.yHeadRot = giro; }
    /** Como un modo espectador: vuela suave y atraviesa todo. */
    private static void mover(Minecraft m, LocalPlayer p) {
        if (m.getCameraEntity() != camara) m.setCameraEntity(camara); m.smartCull = false; var o = m.options; double f = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0), l = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0), y = (o.keyJump.isDown() ? 1 : 0) - (o.keyShift.isDown() ? 1 : 0), g = Math.toRadians(p.getYRot());
        Vec3 d = p.getLookAngle().scale(f).add(Math.cos(g) * l, y, Math.sin(g) * l); if (d.lengthSqr() > 1) d = d.normalize(); vel = vel.scale(.7).add(d.scale(o.keySprint.isDown() ? .42 : .2)); Vec3 q = camara.position().add(vel), c = q.subtract(p.position()); camara.setOldPosAndRot();
        if (c.length() > Ojo.LEJOS) q = p.position().add(c.normalize().scale(Ojo.LEJOS)); camara.setPos(q.x, q.y, q.z); Arena.alServidor.accept(new Orden(Orden.LUGAR, q.x, q.y, q.z));
    }

    /** Cuanto tiene los brazos cruzados: lo mismo que tarda en cerrarse la bola o la piramide. */
    public static float cruza(net.minecraft.world.entity.player.Player p, float pt) { Manto m = ((Portador) p).arena$manto(); if (m == null || m.isRemoved() || p.isPassenger() || p.isSleeping()) return 0; return Dibujo.suave(Math.max(m.cupulaO + (m.cupula - m.cupulaO) * pt, m.vigiaO + (m.vigia - m.vigiaO) * pt) * 1.6F); }
    public static boolean ocupado() { var p = Minecraft.getInstance().player; return camara != null || p != null && p.getVehicle() instanceof Golem; }
    /** Un clic de ataque: si maneja el samurai, pega con el. Devuelve si el juego no tiene que hacer nada. */ public static boolean pega() { if (!ocupado()) return false; if (camara == null) manda(Orden.GOLPE); return true; }
    /** Adentro del samurai ya armado: el cuerpo no se dibuja, asi no se asoma. */ public static boolean tapado(net.minecraft.world.entity.Entity e) { return e instanceof net.minecraft.world.entity.player.Player && e.getVehicle() instanceof Golem g && g.hay > .8F; }
    /** Solo la prueba automatica. */ public static boolean siempreVerme;
    /** Con la camara en el ojo, el juego no dibuja el cuerpo propio: aca si, para verlo al entrar al escudo. */ public static boolean verme() { return camara != null || siempreVerme; }
}
