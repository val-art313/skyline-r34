package apagon.client;

import apagon.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Lado del jugador: sonidos, linternas, camaras y el susto. */
public final class ApagonClient {
    public static int susto, negro; private static int agarrado, latido; /** 0 lejos, 1 encima. */ public static float miedo;
    private ApagonClient() { }
    public static void init() { Apagon.enCliente = ApagonClient::aparato; }
    private static void aparato(NodoBE b) {
        Aparato.Tipo t = b.tipo(); if (t != Aparato.Tipo.GENERADOR && t != Aparato.Tipo.TELE || !b.getBlockState().getValue(Aparato.ACTIVO)) return; if (b.sonido instanceof Lazo l && !l.isStopped() && (b.edad % 40 != 0 || Minecraft.getInstance().getSoundManager().isActive(l))) return; var p = Minecraft.getInstance().player; if (p == null || p.distanceToSqr(Vec3.atCenterOf(b.getBlockPos())) > 40 * 40) return;
        Lazo l = new Lazo(b, t == Aparato.Tipo.GENERADOR ? "motor" : "estatica", t == Aparato.Tipo.GENERADOR ? .8F : .16F); b.sonido = l; Minecraft.getInstance().getSoundManager().play(l);
    }
    public static void recibir(Aviso a) {
        switch (a.que()) { case Aviso.CAMARAS -> Vigilancia.abrir(a.lugares()); case Aviso.SUSTO -> { Minecraft m = Minecraft.getInstance(); Vigilancia.cerrar(m); if (m.gui.screen() != null) m.gui.setScreen(null); susto = 38; agarrado = a.valor(); } default -> negro = a.valor(); }
    }
    public static void tick(Minecraft m) {
        LocalPlayer p = m.player; if (p == null || m.level == null) { susto = negro = 0; miedo = 0; Haz.tick(m); return; } if (m.isPaused()) return; Vigilancia.tick(m); Haz.tick(m);
        double d = 1e9; for (Inquilino i : m.level.getEntitiesOfClass(Inquilino.class, p.getBoundingBox().inflate(20))) if (i.modo() != Inquilino.SENTADO) d = Math.min(d, i.distanceTo(p)); miedo += ((d > 18 ? 0 : (float) (1 - d / 18)) - miedo) * .08F;
        if (miedo > .08F && --latido <= 0) { latido = (int) (30 - 17 * miedo); p.playSound(Apagon.sonido("corazon"), .25F + .75F * miedo, .9F + .2F * miedo); }
        if (negro > 0) negro--; if (susto > 0) { susto--; if (susto == 0) negro = 26; Entity e = m.level.getEntity(agarrado); if (e != null) { Vec3 v = e.position().add(0, 2.25, 0).subtract(p.getEyePosition()); float g = (float) Math.toDegrees(Math.atan2(-v.x, v.z)), x = (float) -Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z))); p.setYRot(p.getYRot() + Mth.wrapDegrees(g - p.getYRot()) * .7F + (p.getRandom().nextFloat() - .5F) * 5); p.setXRot(p.getXRot() + (x - p.getXRot()) * .7F + (p.getRandom().nextFloat() - .5F) * 5); } }
    }
}
