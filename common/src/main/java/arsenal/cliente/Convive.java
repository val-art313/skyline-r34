package arsenal.cliente;

import java.lang.reflect.Method;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;

/** Para llevarse bien con Cuerpo Vivo, Tabla Cometa y Arenas Vivas. Se mira por nombre: si no estan, no pasa nada. */
public final class Convive {
    private static boolean buscado; private static Method ocupado, brazos, guardada, ficha, tabla, arena;
    private Convive() { }
    private static Class<?> clase(String n) { try { return Class.forName(n, false, Convive.class.getClassLoader()); } catch (ClassNotFoundException | LinkageError e) { return null; } }
    private static Method metodo(Class<?> c, String n, Class<?>... a) { if (c == null) return null; try { return c.getMethod(n, a); } catch (ReflectiveOperationException | LinkageError e) { return null; } }
    private static void buscar() {
        if (buscado) return; buscado = true; Class<?> c = clase("cuerpovivo.cliente.Cliente"), p = clase("cuerpovivo.cliente.Primera");
        ocupado = metodo(c, "ocupado"); ficha = metodo(c, "de", Entity.class); brazos = metodo(p, "brazos"); guardada = metodo(p, "guardada"); tabla = metodo(AvatarRenderState.class, "cometa$extra"); arena = metodo(AvatarRenderState.class, "arena$cruza");
    }
    private static Object llamar(Method m, Object a, Object... x) { buscar(); if (m == null) return null; try { return m.invoke(a, x); } catch (ReflectiveOperationException | RuntimeException e) { return null; } }
    private static Object campo(Object o, String n) { try { return o == null ? null : o.getClass().getField(n).get(o); } catch (ReflectiveOperationException | RuntimeException e) { return null; } }

    public static boolean hayCuerpo() { buscar(); return brazos != null && guardada != null && ocupado != null && ficha != null; }
    /** Cubierto con los brazos o colgado de un borde: no se dispara. */
    public static boolean ocupado() { buscar(); return Boolean.TRUE.equals(llamar(ocupado, null)); }
    /** Mirando para abajo Cuerpo Vivo muestra los brazos en el cuerpo: en la pantalla no tiene que quedar nada. */
    public static boolean brazosEnCuerpo() { buscar(); return Boolean.TRUE.equals(llamar(brazos, null)); }
    public static float guardada() { buscar(); return llamar(guardada, null) instanceof Float f ? f : 0; }
    /** Colgado de un borde: ahi se ve la mano que se agarra, y no el arma. */
    public static boolean colgado(Entity e) { buscar(); return ficha != null && campo(campo(llamar(ficha, null, e), "d"), "borde") instanceof Integer b && b != 0; }
    /** Ese jugador se cubre o esta colgado: los brazos los mueve Cuerpo Vivo. */
    public static boolean brazosTomados(Entity e, AvatarRenderState s) {
        buscar(); if (ficha != null) { Object d = campo(llamar(ficha, null, e), "d"); if (Boolean.TRUE.equals(campo(d, "cubre")) || campo(d, "borde") instanceof Integer b && b != 0) return true; }
        if (tabla != null && campo(llamar(tabla, s), "brazo") != null) return true; return arena != null && llamar(arena, s) instanceof Float f && f > .05F;
    }
}
