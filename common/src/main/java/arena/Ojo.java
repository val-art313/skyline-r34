package arena;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Ojo de arena, como un modo espectador: el jugador mira y vuela con ella mientras la cupula cuida el cuerpo. Marca a los mobs que tiene cerca. */
public class Ojo extends Suelta {
    public static final double LEJOS = 96;
    /** Quien la maneja, cuando es la camara del cliente. */ public Player mira;
    public Ojo(EntityType<? extends Ojo> t, Level l) { super(t, l); }
    @Override public int tarda() { return 14; }
    void lugar(Orden o, Player p) { double x = o.x() - p.getX(), y = o.y() - p.getY(), z = o.z() - p.getZ(); if (x * x + y * y + z * z < (LEJOS + 4) * (LEJOS + 4)) setPos(o.x(), o.y(), o.z()); }
    @Override public void tick() { super.tick(); if (level() instanceof ServerLevel n && !isRemoved() && tickCount % 10 == 0) for (LivingEntity e : n.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(16), e -> !(e instanceof Player) && !(e instanceof Doble))) e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 25, 0, true, false)); }
    @Override public float getViewYRot(float pt) { return mira == null ? super.getViewYRot(pt) : mira.getViewYRot(pt); }
    @Override public float getViewXRot(float pt) { return mira == null ? super.getViewXRot(pt) : mira.getViewXRot(pt); }
}
