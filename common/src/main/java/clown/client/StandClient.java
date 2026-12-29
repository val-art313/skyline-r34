package clown.client;

import clown.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/** Lado del jugador: las teclas y la camara del sombrero. */
public final class StandClient {
    public static KeyMapping stand, caja; private static Sombrero camara; private static ClientLevel nivel; private static CameraType antes; private static float giro, mira; private static Vec3 vel = Vec3.ZERO, desde, hasta; private static int viaje; private static final int VIAJE = 16;
    private StandClient() { }
    public static void init() { }
    public static KeyMapping[] teclas(KeyMapping.Category c) { stand = new KeyMapping("key.clown_stand.stand", InputConstants.KEY_C, c); caja = new KeyMapping("key.clown_stand.caja", InputConstants.KEY_G, c); return new KeyMapping[]{stand, caja}; }
    public static boolean mirando() { return camara != null; } public static Sombrero camara() { return camara; }

    public static void tick(Minecraft m) {
        boolean ks = false, kc = false; while (stand.consumeClick()) ks = true; while (caja.consumeClick()) kc = true; LocalPlayer p = m.player;
        if (m.level != nivel || p == null || m.level == null) { if (camara != null) m.smartCull = true; camara = null; nivel = m.level; antes = null; if (p == null || m.level == null) return; } if (m.isPaused()) return;
        Nucleo a = ((Portador) p).clown$nucleo(); if (a != null && (a.isRemoved() || a.level() != m.level)) a = null;
        if (ks || kc) { if (a == null || a.sale() || !Stand.lleva(p)) p.sendOverlayMessage(Component.translatable("clown_stand.falta")); else { if (ks) manda(Orden.STAND); if (kc) manda(Orden.CAJA); } }
        boolean si = a != null && a.caja() && p.isAlive(); if (si && camara == null) empezar(m, p); else if (!si && camara != null) terminar(m, p); if (camara != null) mover(m, p);
    }
    private static void manda(int q) { Stand.alServidor.accept(new Orden(q)); }
    private static void empezar(Minecraft m, LocalPlayer p) {
        camara = new Sombrero(Stand.sombrero.get(), m.level); camara.mira = p; Vec3 e = p.getEyePosition(); desde = e.subtract(0, .25, 0); double g = Math.toRadians(p.getYRot()); hasta = p.position().add(Math.sin(g) * 5.2, 4.1, -Math.cos(g) * 5.2); viaje = 0; camara.snapTo(desde.x, desde.y, desde.z); vel = Vec3.ZERO; antes = m.options.getCameraType(); giro = p.getYRot(); mira = p.getXRot();
        m.options.setCameraType(CameraType.FIRST_PERSON); m.setCameraEntity(camara); p.sendOverlayMessage(Component.translatable("clown_stand.sombrero_ayuda", caja.getTranslatedKeyMessage(), m.options.keyTogglePerspective.getTranslatedKeyMessage()));
    }
    private static void terminar(Minecraft m, LocalPlayer p) { camara = null; m.smartCull = true; m.setCameraEntity(p); if (antes != null) m.options.setCameraType(antes); antes = null; p.setYRot(giro); p.setXRot(mira); p.yRotO = giro; p.xRotO = mira; p.yHeadRot = giro; }
    /** Primero sale solo para atras, asi se ve como se arma la caja. Despues vuela y atraviesa todo, como en modo espectador. */
    private static void mover(Minecraft m, LocalPlayer p) {
        if (m.getCameraEntity() != camara) m.setCameraEntity(camara); m.smartCull = false; camara.setOldPosAndRot(); Vec3 q;
        if (viaje < VIAJE) { viaje++; float t = clown.core.Curva.suave(viaje / (float) VIAJE); q = desde.lerp(hasta, t); float x = p.getXRot(), n = x + (32 - x) * .22F; p.setXRot(n); }
        else {
            var o = m.options; boolean libre = m.gui.screen() == null; double f = !libre ? 0 : (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0), l = !libre ? 0 : (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0), y = !libre ? 0 : (o.keyJump.isDown() ? 1 : 0) - (o.keyShift.isDown() ? 1 : 0), g = Math.toRadians(p.getYRot());
            Vec3 d = p.getLookAngle().scale(f).add(Math.cos(g) * l, y, Math.sin(g) * l); if (d.lengthSqr() > 1) d = d.normalize(); vel = vel.scale(.7).add(d.scale(o.keySprint.isDown() ? .42 : .2)); q = camara.position().add(vel);
        }
        Vec3 c = q.subtract(p.position()); if (c.length() > Sombrero.LEJOS) q = p.position().add(c.normalize().scale(Sombrero.LEJOS)); camara.vel += (Math.min(1, (float) vel.length() * .9F) - camara.vel) * .3F; camara.setPos(q.x, q.y, q.z); Stand.alServidor.accept(new Orden(Orden.LUGAR, q.x, q.y, q.z));
    }
    /** Solo la prueba automatica. */ public static boolean siempreVerme;
    /** Con la camara en el sombrero, el juego no dibuja el cuerpo propio: aca si, para verlo mientras se arma la caja. */ public static boolean verme() { return camara != null || siempreVerme; }
}
