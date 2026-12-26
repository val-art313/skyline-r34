package parlante.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Donde flota la pantalla: arriba del parlante cuando uno esta cerca, y al costado de la vista cuando se aleja. */
public final class Vuelo {
    private static final double CERCA = 8, LEJOS = 9.5, DISTANCIA = 6;
    /** El centro, el tamano (1 = el elegido) y hacia donde mira. */ public Vec3 centro = Vec3.ZERO; public float escala = 1, giro; /** Va con el jugador. */ public boolean siguiendo;
    private double mezcla, rumbo, libre = 1; private long antes; private boolean listo;

    void reiniciar() { listo = false; }

    /** Se llama en cada cuadro. parlante: donde esta apoyado; fijo: su giro; w y h: el tamano elegido. */
    void mover(Minecraft mc, Vec3 parlante, float fijo, float w, float h, int modo, int turno, float pt) {
        LocalPlayer p = mc.player; if (p == null) return; long n = System.nanoTime(); double dt = listo ? Math.min(.1, (n - antes) / 1e9) : 1; antes = n; Vec3 ojo = p.getEyePosition(pt), quieto = parlante.add(0, 1.05 + h / 2, 0); double lejos = ojo.distanceTo(parlante);
        double aparte = Math.abs(Mth.wrapDegrees(Math.toDegrees(Math.atan2(ojo.x - parlante.x, parlante.z - ojo.z)) - p.getViewYRot(pt))); // cuanto se corrio la vista del parlante
        siguiendo = modo == 0 && (lejos > (siguiendo ? CERCA : LEJOS) || lejos > 1.5 && aparte > (siguiendo ? 45 : 70)); mezcla = Math.clamp(mezcla + (siguiendo ? dt : -dt) * 1.6, 0.0, 1.0); double k = mezcla * mezcla * (3 - 2 * mezcla);
        // al costado de la mira, para que no tape lo que uno esta haciendo; una segunda pantalla va del otro lado
        double d = Math.max(DISTANCIA, w * 1.1), medio = Math.toDegrees(Math.atan2(w / 2, d)), lado = (Math.min(30, medio + 7) + turno / 2 * 45) * (turno % 2 == 0 ? 1 : -1), meta = p.getViewYRot(pt) + lado;
        if (!listo || mezcla == 0) rumbo = meta; else rumbo += Mth.wrapDegrees(meta - rumbo) * (1 - Math.exp(-dt * 7)); Vec3 hacia = Vec3.directionFromRotation(-9, (float) rumbo);
        if (k > 0) { double l = libre(p, ojo, hacia, d, w, h); libre = l < libre || !listo ? l : libre + (l - libre) * (1 - Math.exp(-dt * 5)); } else libre = 1;
        Vec3 va = ojo.add(hacia.scale(d * libre)); centro = quieto.lerp(va, k); escala = (float) Mth.lerp(k, 1, libre); listo = true;
        giro = modo == 2 ? fijo : (float) Math.toDegrees(Math.atan2(centro.x - ojo.x, ojo.z - centro.z));
    }
    /** Cuanto se puede alejar sin meterse en una pared (de 0 a 1). Se achica en la misma medida, asi se ve igual de grande. */
    private static double libre(LocalPlayer p, Vec3 ojo, Vec3 hacia, double d, float w, float h) {
        Vec3 costado = new Vec3(-hacia.z, 0, hacia.x).normalize(), c = ojo.add(hacia.scale(d)); double r = 1;
        for (int i = 0; i < 5; i++) { Vec3 a = i == 4 ? c : c.add(costado.scale((i & 1) == 0 ? w / 2 : -w / 2)).add(0, (i & 2) == 0 ? h / 2 : -h / 2, 0); HitResult g = p.level().clip(new ClipContext(ojo, a, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)); if (g.getType() != HitResult.Type.MISS) r = Math.min(r, g.getLocation().distanceTo(ojo) / a.distanceTo(ojo) * .93); }
        return Math.max(.12, r);
    }
}
