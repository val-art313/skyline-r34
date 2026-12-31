package pergamino.core;

import java.util.List;
import net.minecraft.world.level.block.state.BlockState;

/** Una construccion leida de un archivo. El 0 de la paleta siempre es aire. */
public final class Plano {
    public static final long MAXIMO = 48_000_000L;
    public final int ax, ay, az;
    public final BlockState[] paleta;
    public final int[] datos;
    public final String nombre, autor;
    /** Cuantos hay de cada uno de la paleta. */
    public final int[] cuantos;
    public final int bloques;
    /** Bloques que este juego no conoce (de otros mods); quedan como aire. */
    public final List<String> desconocidos;

    public Plano(int ax, int ay, int az, BlockState[] paleta, int[] datos, String nombre, String autor, List<String> desconocidos) {
        this.ax = ax; this.ay = ay; this.az = az; this.paleta = paleta; this.datos = datos; this.nombre = nombre; this.autor = autor; this.desconocidos = desconocidos;
        cuantos = new int[paleta.length]; int n = 0;
        for (int d : datos) { cuantos[d]++; if (d != 0) n++; }
        bloques = n;
    }
    public int indice(int x, int y, int z) { return (y * az + z) * ax + x; }
    public BlockState en(int x, int y, int z) { return paleta[datos[indice(x, y, z)]]; }
}
