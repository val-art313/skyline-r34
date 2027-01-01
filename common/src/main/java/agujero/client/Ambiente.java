package agujero.client;

import agujero.nucleo.Fases;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

/** Tinie el cielo de rojizo y naranja: arriba mas oscuro, en el horizonte mas naranja. */
public final class Ambiente {
    private static final Vector3f CIELO = new Vector3f(.50F, .115F, .045F), HORIZONTE = new Vector3f(.90F, .37F, .125F), LUZ = new Vector3f(1, .56F, .34F), NUBE = new Vector3f(.80F, .27F, .12F), AGUA = new Vector3f(.34F, .09F, .05F);
    private Ambiente() { }
    private static Vector3f mezcla(Vector3fc a, Vector3f b, float k, float oscuro) { return new Vector3f(a).lerp(b, k).mul(oscuro); }
    public static Object cambiar(EnvironmentAttribute<?> a, Object v, float pt) {
        float t = Cliente.ahora(pt); if (t < 0 || v == null) return v; float k = Fases.cielo(t), p = Fases.penumbra(t), o = 1 - .68F * p; if (k <= 0) return v; float pulso = Cliente.pulso(pt) * .25F;
        if (a == EnvironmentAttributes.SKY_COLOR) return mezcla((Vector3fc) v, CIELO, k, o * (1 + pulso)); if (a == EnvironmentAttributes.FOG_COLOR) return mezcla((Vector3fc) v, HORIZONTE, k, (1 - .45F * p) * (1 + pulso)); if (a == EnvironmentAttributes.WATER_FOG_COLOR) return mezcla((Vector3fc) v, AGUA, k * .7F, o);
        if (a == EnvironmentAttributes.SKY_LIGHT_COLOR) return mezcla((Vector3fc) v, LUZ, k, 1); if (a == EnvironmentAttributes.SKY_LIGHT_FACTOR) return (Float) v * (1 - .26F * k) * (1 - .62F * p) * (1 + pulso * .5F);
        if (a == EnvironmentAttributes.CLOUD_COLOR) { Vector4fc c = (Vector4fc) v; Vector3f q = mezcla(new Vector3f(c.x(), c.y(), c.z()), NUBE, k, o); return new Vector4f(q.x, q.y, q.z, c.w()); } if (a == EnvironmentAttributes.SUNRISE_SUNSET_COLOR) { Vector4fc c = (Vector4fc) v; return new Vector4f(c.x(), c.y(), c.z(), c.w() * (1 - k)); }
        if (a == EnvironmentAttributes.STAR_BRIGHTNESS) return Math.max((Float) v, .55F * Math.max(p, Fases.forma(t) * .6F)); return v;
    }
}
