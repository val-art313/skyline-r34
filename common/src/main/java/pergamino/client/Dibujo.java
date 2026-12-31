package pergamino.client;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/** El enganche con el dibujo del mundo. Si algo falla se avisa una vez y se apaga, en lugar de cerrar el juego. */
public final class Dibujo {
    private static final Holograma HOLOGRAMA = new Holograma(); private static int fallas;
    private Dibujo() { }
    public static void mundo(LevelRenderState s, SubmitNodeCollector out) { if (fallas > 5 || Cliente.obra == null && Cliente.marca == null) return; try { HOLOGRAMA.dibujar(out, s.cameraRenderState); } catch (RuntimeException | LinkageError e) { if (fallas++ == 0) Cliente.LOG.error("No se pudo dibujar la construccion", e); } }
    /** Para la prueba. */ public static int fallas() { return fallas; }
}
