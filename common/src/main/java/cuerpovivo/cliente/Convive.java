package cuerpovivo.cliente;

import java.lang.reflect.Method;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Para llevarse bien con otros mods que tambien le cambian la pose al jugador (Tabla Cometa, Arenas Vivas, Garras Mecanicas).
 * Se mira por nombre: si no estan instalados, no pasa nada.
 */
public final class Convive {
    private static Method tabla, arena; private static boolean buscado;
    private Convive() { }

    private static void buscar(HumanoidRenderState s) {
        if (buscado) return; buscado = true; tabla = metodo(s, "cometa$extra"); arena = metodo(s, "arena$cruza");
    }
    private static Method metodo(HumanoidRenderState s, String n) { try { return s.getClass().getMethod(n); } catch (ReflectiveOperationException | LinkageError e) { return null; } }
    private static Object extra(HumanoidRenderState s) { buscar(s); if (tabla == null) return null; try { return tabla.invoke(s); } catch (ReflectiveOperationException | RuntimeException e) { tabla = null; return null; } }
    private static Object campo(Object o, String n) { try { return o == null ? null : o.getClass().getField(n).get(o); } catch (ReflectiveOperationException | RuntimeException e) { return null; } }

    /** Arriba de la tabla voladora: las seis partes del cuerpo, o null. */
    public static float[] piezas(HumanoidRenderState s) { return campo(extra(s), "piezas") instanceof float[] f && f.length >= 36 ? f : null; }
    /** Lleva la tabla en una mano: 0 derecha, 1 izquierda, -1 no. */
    public static int brazoTomado(HumanoidRenderState s) { Object e = extra(s); return campo(e, "brazo") == null ? -1 : Boolean.TRUE.equals(campo(e, "izquierda")) ? 1 : 0; }
    /** Cuanto lugar le queda a la pose de este mod, de 0 a 1. */
    public static float lugar(HumanoidRenderState s) {
        if (piezas(s) != null) return 0; if (arena == null) return 1;
        try { return 1 - Math.clamp((Float) arena.invoke(s), 0F, 1F); } catch (ReflectiveOperationException | RuntimeException e) { arena = null; return 1; }
    }
    /** La camara es el ojo de Arenas Vivas o el sombrero de Clown Rat: ahi tambien se tiene que ver el cuerpo propio, y con los dos mods juntos uno le gana al otro. */
    public static boolean desdeAfuera(Entity camara) { String n = camara == null ? "" : camara.getClass().getName(); return n.equals("arena.Ojo") || n.equals("clown.Sombrero"); }
    /** Con las garras puestas, las paredes las trepan ellas. */
    public static boolean garras(LivingEntity e) { return e.getItemBySlot(EquipmentSlot.CHEST).getItem().toString().equals("garras_mecanicas:garras"); }
    /** Algo lo sostiene en el aire: no esta cayendo. */
    public static boolean sinPeso(LivingEntity e) { return e.getAttributeValue(Attributes.GRAVITY) < 1e-3; }
}
