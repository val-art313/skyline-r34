package clown;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** El sombrero con ojo: con el mira y vuela el jugador mientras su cuerpo esta en la caja. */
public class Sombrero extends Suelta {
    public static final double LEJOS = 96;
    /** Quien lo maneja, cuando es la camara del cliente. */ public Player mira; /** Cuanto viaja por tick (cliente). */ public float vel;
    public Sombrero(EntityType<? extends Sombrero> t, Level l) { super(t, l); }
    @Override public int tarda() { return 10; }
    void lugar(Orden o, Player p) { double x = o.x() - p.getX(), y = o.y() - p.getY(), z = o.z() - p.getZ(); if (x * x + y * y + z * z < (LEJOS + 4) * (LEJOS + 4)) setPos(o.x(), o.y(), o.z()); }
    @Override public float getViewYRot(float pt) { return mira == null ? super.getViewYRot(pt) : mira.getViewYRot(pt); }
    @Override public float getViewXRot(float pt) { return mira == null ? super.getViewXRot(pt) : mira.getViewXRot(pt); }
}
