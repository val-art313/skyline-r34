package arsenal;

import arsenal.nucleo.Arma;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Lado del servidor: a donde va cada bala y a quien le pega. */
public final class Disparo {
    private static final class Estado { float carga = 1; int antes; Arma arma; }
    private static final Map<ServerPlayer, Estado> ESTADOS = new WeakHashMap<>();
    /** Lo de los otros mods del autor que nunca hay que lastimar: la companera, el stand, la calabaza, los vehiculos... */
    private static final Set<String> AMIGOS = Set.of("amiga_bufona", "companera", "clown_stand", "arenas_vivas", "tabla_cometa", "skyline_r34", "taladradora", "ajedrez_pelusa", "portales_arcanos", "parlante_portatil");
    /** Tiros que se hicieron (lo mira la prueba). */
    public static int tiros;
    private Disparo() { }

    public static void recibir(Pide m, ServerPlayer p) {
        if (p == null || !p.isAlive() || p.isSpectator() || !m.vale()) return; Arma a = Arsenal.de(p.getMainHandItem()); if (a == null) return;
        switch (m.que()) {
            case Pide.TIRO -> { if (puede(p, a)) tirar(p, a, m.giro(), m.baja(), m.valor() == 1); }
            case Pide.APUNTA -> contar(p, new Eco(p.getId(), Pide.APUNTA, m.valor() == 1 ? 1 : 0), false);
            case Pide.RECARGA -> contar(p, new Eco(p.getId(), Pide.RECARGA, 0), false);
            default -> { }
        }
    }
    /** Nadie tira mas rapido que el arma; la demora de la red se perdona con un tiro guardado. */
    private static boolean puede(ServerPlayer p, Arma a) {
        Estado e = ESTADOS.computeIfAbsent(p, k -> new Estado()); int t = p.tickCount; if (e.arma != a || t < e.antes) { e.arma = a; e.carga = 1; } else e.carga = Math.min(a.automatica ? 4 : 1.25F, e.carga + (t - e.antes) / (float) a.cadencia); e.antes = t;
        if (e.carga < .8F) return false; e.carga -= 1; return true;
    }
    private static void contar(ServerPlayer p, Eco m, boolean yo) { for (ServerPlayer o : p.level().players()) if ((yo || o != p) && o.distanceToSqr(p) < 160 * 160) Arsenal.alJugador.accept(o, m); }

    private static void tirar(ServerPlayer p, Arma a, float giro, float baja, boolean mira) {
        tiros++; ServerLevel n = p.level(); Vec3 ojo = p.getEyePosition(), f = Vec3.directionFromRotation(baja, giro), d = Vec3.directionFromRotation(0, giro + 90), u = d.cross(f); var azar = n.getRandom();
        double abre = Math.tan(Math.toRadians(mira ? a.abreMira : a.abre)); if (!mira && p.isSprinting()) abre *= 1.5; float[] donde = new float[a.balas * 3]; byte[] toco = new byte[a.balas];
        for (int i = 0; i < a.balas; i++) {
            double r = abre * Math.sqrt(azar.nextDouble()), g = azar.nextDouble() * Math.PI * 2; if (a.balas > 1 && i == 0) r = 0; // la primera siempre al medio
            Vec3 v = f.add(d.scale(Math.cos(g) * r)).add(u.scale(Math.sin(g) * r)).normalize(), fin = ojo.add(v.scale(a.alcance)); BlockHitResult b = n.clip(new ClipContext(ojo, fin, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)); byte que = Eco.marca(Eco.AIRE, 0);
            if (b.getType() != HitResult.Type.MISS) { fin = b.getLocation(); que = Eco.marca(Eco.BLOQUE, b.getDirection().get3DDataValue()); }
            Entity mejor = null; Vec3 punto = null; double cerca = ojo.distanceToSqr(fin);
            for (Entity e : n.getEntities(p, new AABB(ojo, fin).inflate(1), e -> sirve(e, p))) {
                AABB c = e.getBoundingBox().inflate(.06 + e.getPickRadius()); Optional<Vec3> q = c.contains(ojo) ? Optional.of(ojo) : c.clip(ojo, fin); if (q.isEmpty()) continue; double k = ojo.distanceToSqr(q.get()); if (k <= cerca) { cerca = k; mejor = e; punto = q.get(); }
            }
            if (mejor != null) {
                boolean cabeza = mejor instanceof LivingEntity && mejor.getBbHeight() > 1.2F && punto.y > mejor.getY() + mejor.getBbHeight() * .80; double lejos = Math.sqrt(cerca);
                float danio = a.danio * (cabeza ? a.balas > 1 ? 1.3F : 1.75F : 1); if (a.balas > 1) danio *= 1 - .7F * (float) Math.clamp((lejos - 7) / 22, 0, 1); else danio *= 1 - .4F * (float) Math.clamp((lejos - 60) / 60, 0, 1);
                mejor.hurtServer(n, new DamageSource(n.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(Arsenal.BALA), p), danio); fin = punto; que = Eco.marca(cabeza ? Eco.CABEZA : Eco.CUERPO, 0);
                if (a.balas > 1 && lejos < 9 && mejor instanceof LivingEntity l && l.isAlive()) l.push(v.x * .055, .012, v.z * .055); // de cerca la escopeta empuja
            }
            donde[i * 3] = (float) (fin.x - ojo.x); donde[i * 3 + 1] = (float) (fin.y - ojo.y); donde[i * 3 + 2] = (float) (fin.z - ojo.z); toco[i] = que;
        }
        contar(p, new Eco(p.getId(), Pide.TIRO, a.ordinal(), donde, toco), true);
    }
    private static boolean sirve(Entity e, ServerPlayer p) {
        if (!e.isAlive() || e.isSpectator() || !(e instanceof LivingEntity || e instanceof EnderDragonPart || e instanceof EndCrystal) || e instanceof ArmorStand) return false;
        if (e.getRootVehicle() == p.getRootVehicle() || AMIGOS.contains(EntityType.getKey(e.getType()).getNamespace())) return false;
        return !(e instanceof OwnableEntity m && m.getOwner() == p); // las mascotas propias no
    }
}
