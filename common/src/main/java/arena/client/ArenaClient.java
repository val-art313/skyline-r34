package arena.client;

import arena.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Lado del jugador: las teclas y la camara del ojo. */
public final class ArenaClient {
    public static KeyMapping doble, ojo, golem, escudo; private static Ojo camara; private static ClientLevel nivel; private static CameraType antes; private static float giro, mira; private static boolean atacaba; private static Vec3 vel = Vec3.ZERO; private static int t;
    private ArenaClient() { }
    public static void init() { }
    public static KeyMapping[] teclas(KeyMapping.Category c) { doble = new KeyMapping("key.arenas_vivas.doble", InputConstants.KEY_C, c); ojo = new KeyMapping("key.arenas_vivas.ojo", InputConstants.KEY_G, c); golem = new KeyMapping("key.arenas_vivas.golem", InputConstants.KEY_B, c); escudo = new KeyMapping("key.arenas_vivas.escudo", InputConstants.KEY_J, c); return new KeyMapping[]{doble, ojo, golem, escudo}; }
    public static boolean mirando() { return camara != null; } public static Ojo camara() { return camara; }
    /** La arena de un jugador, si lleva la calabaza. */
    public static Manto manto(ClientLevel l, net.minecraft.world.entity.player.Player p) { for (var e : l.entitiesForRendering()) if (e instanceof Manto m && m.duenio() == p) return m; return null; }

    public static void tick(Minecraft m) {
        boolean kc = false, kg = false, kb = false, kj = false; while (escudo.consumeClick()) kj = true; while (doble.consumeClick()) kc = true; while (ojo.consumeClick()) kg = true; while (golem.consumeClick()) kb = true; LocalPlayer p = m.player;
        if (m.level != nivel || p == null || m.level == null) { camara = null; nivel = m.level; antes = null; if (p == null || m.level == null) return; } if (m.isPaused()) return; t++;
        Manto a = manto(m.level, p); boolean ataca = m.options.keyAttack.isDown();
        if (a == null || a.sale()) { if (kc || kg || kb || kj) p.sendOverlayMessage(Component.translatable("arenas_vivas.falta")); }
        else { if (kc) manda(Orden.DOBLE); if (kg) manda(Orden.OJO); if (kb) manda(Orden.GOLEM); if (kj) manda(Orden.ESCUDO); if (ataca && !atacaba && !mirando()) manda(Orden.GOLPE); } atacaba = ataca;
        montado(m, p); boolean si = a != null && a.tiene(Manto.OJO) && p.isAlive(); if (si && camara == null) empezar(m, p); else if (!si && camara != null) terminar(m, p); if (camara != null) mover(m, p);
    }
    private static final net.minecraft.resources.Identifier LEJOS = Arena.id("camara"); private static CameraType vistaAntes; private static boolean arriba;
    /** Manejando el samurai la camara pasa a tercera persona y se aleja; al bajar vuelve como estaba. */
    private static void montado(Minecraft m, LocalPlayer p) {
        boolean si = p.getVehicle() instanceof Golem; var d = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.CAMERA_DISTANCE); if (d != null) { if (si && !d.hasModifier(LEJOS)) d.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(LEJOS, 9, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE)); else if (!si && d.hasModifier(LEJOS)) d.removeModifier(LEJOS); }
        if (si == arriba) return; arriba = si; if (si) { vistaAntes = m.options.getCameraType(); m.options.setCameraType(CameraType.THIRD_PERSON_BACK); p.sendOverlayMessage(Component.translatable("arenas_vivas.samurai_ayuda", m.options.keyAttack.getTranslatedKeyMessage(), m.options.keyJump.getTranslatedKeyMessage(), golem.getTranslatedKeyMessage())); } else if (vistaAntes != null) { m.options.setCameraType(vistaAntes); vistaAntes = null; }
    }
    private static void manda(int q) { Arena.alServidor.accept(new Orden(q)); }
    private static void empezar(Minecraft m, LocalPlayer p) {
        camara = new Ojo(Arena.ojo.get(), m.level); camara.mira = p; Vec3 a = Dibujo.punta(p, 1); camara.snapTo(a.x, a.y, a.z); vel = new Vec3(0, .16, 0); antes = m.options.getCameraType(); giro = p.getYRot(); mira = p.getXRot(); m.options.setCameraType(CameraType.FIRST_PERSON); m.setCameraEntity(camara);
        p.sendOverlayMessage(Component.translatable("arenas_vivas.ojo_ayuda", ojo.getTranslatedKeyMessage()));
    }
    private static void terminar(Minecraft m, LocalPlayer p) { camara = null; m.setCameraEntity(p); if (antes != null) m.options.setCameraType(antes); antes = null; p.setYRot(giro); p.setXRot(mira); p.yRotO = giro; p.xRotO = mira; p.yHeadRot = giro; }
    /** Vuela suave con las teclas de caminar y no atraviesa paredes. */
    private static void mover(Minecraft m, LocalPlayer p) {
        if (m.getCameraEntity() != camara) m.setCameraEntity(camara); var o = m.options; if (!o.getCameraType().isFirstPerson()) o.setCameraType(CameraType.FIRST_PERSON); double f = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0), l = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0), y = (o.keyJump.isDown() ? 1 : 0) - (o.keyShift.isDown() ? 1 : 0), g = Math.toRadians(p.getYRot());
        Vec3 d = p.getLookAngle().scale(f).add(Math.cos(g) * l, y, Math.sin(g) * l); if (d.lengthSqr() > 1) d = d.normalize(); vel = vel.scale(.72).add(d.scale(o.keySprint.isDown() ? .26 : .14)); Vec3 q = camara.position(); camara.setOldPosAndRot();
        for (int e = 0; e < 3; e++) { Vec3 s = q.add(e == 0 ? vel.x : 0, e == 1 ? vel.y : 0, e == 2 ? vel.z : 0); if (m.level.noCollision(camara, new AABB(s.x - .2, s.y, s.z - .2, s.x + .2, s.y + .45, s.z + .2)) || dentro(m, q)) q = s; }
        Vec3 c = q.subtract(p.position()); if (c.length() > Ojo.LEJOS) q = p.position().add(c.normalize().scale(Ojo.LEJOS)); camara.setPos(q.x, q.y, q.z); Arena.alServidor.accept(new Orden(Orden.LUGAR, q.x, q.y, q.z));
    }
    private static boolean dentro(Minecraft m, Vec3 q) { return !m.level.noCollision(camara, new AABB(q.x - .2, q.y, q.z - .2, q.x + .2, q.y + .45, q.z + .2)); }
}
