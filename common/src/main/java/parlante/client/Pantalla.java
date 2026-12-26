package parlante.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import parlante.Parlantes;
import parlante.core.Flujo;
import parlante.core.Medio;
import parlante.core.Yuv;

/** La imagen del video convertida en textura del juego. Los colores se convierten en otro hilo para no frenar el juego. */
final class Pantalla {
    private static final ExecutorService COLORES = Executors.newFixedThreadPool(2, r -> { Thread t = new Thread(r, "Parlante colores"); t.setDaemon(true); return t; }); private static int numero;
    private final Identifier id = Parlantes.id("pantalla/" + numero++); private NativeImage imagen; private TextureResources textura; private CompletableFuture<Flujo.Cuadro> trabajo; private int ancho, alto; private boolean lista, vieja; /** El ultimo cuadro que llego sin nadie que lo mirara (con el parlante en la mano): se muestra apenas se apoya. */ private Flujo.Cuadro guardado; int subidos;

    Identifier id() { return lista ? id : null; }
    float proporcion() { return alto == 0 ? 16F / 9 : (float) ancho / alto; }

    /** Solo desde el hilo de dibujo, y fuera de un pase de dibujo. */
    void avanzar(Medio m) {
        if (trabajo != null) {
            if (!trabajo.isDone()) return; Flujo.Cuadro c = trabajo.isCompletedExceptionally() ? null : trabajo.join(); trabajo = null;
            if (c != null) { if (textura == null) { textura = TextureResources.from2dImage(() -> "Parlante", imagen, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)); Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(textura)); } else imagen.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), textura.texture()); lista = !vieja; subidos++; m.devolver(c); } vieja = false;
        }
        Flujo.Cuadro nuevo = m.cuadro(), c = nuevo != null ? nuevo : guardado; if (nuevo != null && guardado != null) m.devolver(guardado); guardado = null; if (c == null) return; if (imagen == null || c.ancho() != ancho || c.alto() != alto) { soltar(); ancho = c.ancho(); alto = c.alto(); imagen = new NativeImage(ancho, alto, false); }
        NativeImage a = imagen; int w = ancho, h = alto; trabajo = CompletableFuture.supplyAsync(() -> { Yuv.convertir(c.datos(), w, h, a.getPixelBytes().asIntBuffer()); return c; }, COLORES);
    }
    void guardar(Medio m) { Flujo.Cuadro c = m.cuadro(); if (c == null) return; if (guardado != null) m.devolver(guardado); guardado = c; }
    private void soltar() { lista = false; if (textura != null) { Minecraft.getInstance().getTextureManager().release(id); textura.close(); textura = null; } if (imagen != null) { imagen.close(); imagen = null; } }
    /** Sin imagen hasta que llegue otra. */ void apagar() { lista = false; guardado = null; vieja = trabajo != null; }
    void cerrar() { guardado = null; CompletableFuture<Flujo.Cuadro> t = trabajo; trabajo = null; if (t != null && !t.isDone()) { try { t.join(); } catch (RuntimeException e) { /* se cierra igual */ } } soltar(); }
}
