package parlante;

import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Que esta pasando un parlante y como. El servidor es el que manda. */
public final class Ajustes {
    public static final float MINIMA = 1.5F, MAXIMA = 12F;
    public UUID id = UUID.randomUUID(), quien; public String url = ""; public boolean sonando, repetir; public float volumen = .8F, pantalla = 4; public int version;
    /** Segundos del video en el momento "desde" (en ticks del servidor). */ private double pos; private long desde;
    boolean medido; double quieto; /** Cambio algo que el objeto todavia no tiene guardado. */ boolean sucio; long cambio;

    public double posicion(long ahora) { return sonando ? pos + Math.max(0, ahora - desde) / 20.0 : pos; }
    public void posicion(double p, long ahora) { pos = Double.isFinite(p) ? Math.max(0, Math.min(p, 1e7)) : 0; desde = ahora; }

    public CompoundTag guardar(long ahora) {
        CompoundTag t = new CompoundTag(); t.putString("id", id.toString()); if (url.isEmpty() && volumen == .8F && pantalla == 4 && !repetir) return t;
        t.putString("url", url); t.putBoolean("sonando", sonando); t.putBoolean("repetir", repetir); t.putFloat("volumen", volumen); t.putFloat("pantalla", pantalla); t.putDouble("pos", posicion(ahora)); if (quien != null) t.putString("quien", quien.toString()); return t;
    }
    public static Ajustes leer(CompoundTag t, long ahora) {
        Ajustes a = new Ajustes(); UUID i = uuid(t.getStringOr("id", "")); if (i != null) a.id = i; a.url = java.util.Objects.requireNonNullElse(parlante.core.Red.limpiar(t.getStringOr("url", "")), ""); a.sonando = t.getBooleanOr("sonando", false) && !a.url.isEmpty(); a.repetir = t.getBooleanOr("repetir", false);
        a.volumen = entre(t.getFloatOr("volumen", .8F), 0, 1); a.pantalla = entre(t.getFloatOr("pantalla", 4), MINIMA, MAXIMA); a.quien = uuid(t.getStringOr("quien", "")); a.posicion(t.getDoubleOr("pos", 0), ahora); return a;
    }
    static UUID uuid(String s) { try { return s.length() == 36 ? UUID.fromString(s) : null; } catch (IllegalArgumentException e) { return null; } }
    static float entre(float v, float a, float b) { return Float.isFinite(v) ? Math.max(a, Math.min(b, v)) : a; }

    private static final String CLAVE = "parlante_portatil";
    /** El numero de este parlante, o null si es nuevo. */
    public static UUID idDe(ItemStack s) { CompoundTag t = datos(s); return t == null ? null : uuid(t.getStringOr("id", "")); }
    static CompoundTag datos(ItemStack s) { CustomData d = s.get(DataComponents.CUSTOM_DATA); if (d == null || d.isEmpty()) return null; return d.copyTag().getCompound(CLAVE).orElse(null); }
    void escribir(ItemStack s, long ahora) { CompoundTag t = guardar(ahora); CustomData.update(DataComponents.CUSTOM_DATA, s, c -> c.put(CLAVE, t)); sucio = false; }
    static void borrar(ItemStack s) { CustomData.update(DataComponents.CUSTOM_DATA, s, c -> c.remove(CLAVE)); }
}
