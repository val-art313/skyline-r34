package r34.core;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Malla del auto (3 niveles de detalle, todo en quads) y puntos donde se forman gotas. No depende de Minecraft. */
public final class CarModel {
    /** Bloques por metro del modelo: el techo y el aleron (1,3234 m) quedan a 2 bloques justos. */
    public static final double SCALE = 2 / 1.3234;
    public static final class Mesh {
        public int part, mat; public boolean inner;
        public float[] pos, nor, uv, ao; public int[] quads; // 4 indices por quad
        /** Los usa CarPainter para la suciedad. */ float[] spray; boolean[] swept;
    }
    // piezas
    public static final int BODY = 0, STEERING = 1, WIPER_R = 2, WIPER_L = 3, WHEEL = 4, HUB = 8;
    // materiales
    public static final int PAINT = 0, BASE = 1, COLOURED = 2, INTERIOR = 3, TILLING = 4, ENGINE = 5, BADGE = 6, CARBON = 7, GRILLE1 = 8, GRILLE2 = 9, GRILLE3 = 10,
            GRILLE4 = 11, LIGHT = 12, PLATE = 13, TEXTURED = 14, TIRE = 15, CAL_GLOSS = 16, CAL_M = 17, CAL_BADGE = 18, WINDOW = 19, LENS = 20, RED_GLASS = 21, AMBER_GLASS = 22;
    public static final double[][] PIVOT = {{0, 0, 0}, {-.361, .828, .322}, {-.654, .85, .868}, {.026, .875, 1.007},
            {.739, .3118, 1.395}, {-.739, .3118, 1.395}, {.744, .309, -1.274}, {-.744, .309, -1.274}, {.739, .3118, 1.395}, {-.739, .3118, 1.395}, {.744, .309, -1.274}, {-.744, .309, -1.274}};
    static final double[] STEER_AXIS = {0, -.29998, .95394}, WIPER_AXIS = {0, .92213, .38689};

    public final Mesh[][] lods;
    /** gotas quietas: x y z nx ny nz vidrio(0/1). */ public final float[] still; public final int stillCount;
    /** gotas que resbalan: recorridos de pathLen puntos x y z nx ny nz. */ public final float[] paths; public final int pathCount, pathLen;

    private CarModel(Mesh[][] l, float[] s, int sc, float[] p, int pc, int pl) { lods = l; still = s; stillCount = sc; paths = p; pathCount = pc; pathLen = pl; }

    public static CarModel load(InputStream mesh, InputStream drops) throws IOException {
        ByteBuffer b = ByteBuffer.wrap(mesh.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN);
        if (b.getInt() != 0x4D343352) throw new IOException("auto.bin no es valido");
        Mesh[][] lods = new Mesh[b.getInt()][];
        for (int l = 0; l < lods.length; l++) {
            lods[l] = new Mesh[b.getInt()];
            for (int i = 0; i < lods[l].length; i++) {
                Mesh m = new Mesh(); m.part = b.get(); m.mat = b.get(); m.inner = b.get() != 0; b.get();
                int n = b.getInt(), q = b.getInt(); m.pos = new float[n * 3]; m.nor = new float[n * 3]; m.uv = new float[n * 2]; m.ao = new float[n]; m.quads = new int[q * 4];
                for (int k = 0; k < n * 3; k++) m.pos[k] = b.getShort() / 8192f;
                for (int k = 0; k < n * 3; k++) m.nor[k] = b.get() / 127f;
                for (int k = 0; k < n * 2; k++) m.uv[k] = b.getShort() / 30000f;
                for (int k = 0; k < n; k++) m.ao[k] = (b.get() & 255) / 255f;
                for (int k = 0; k < q * 4; k++) m.quads[k] = b.getShort() & 0xFFFF;
                lods[l][i] = m;
            }
        }
        b = ByteBuffer.wrap(drops.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN);
        if (b.getInt() != 0x47343352) throw new IOException("gotas.bin no es valido");
        int sc = b.getInt(), pc = b.getInt(), pl = b.getInt(); float[] s = new float[sc * 7], p = new float[pc * pl * 6];
        for (int k = 0; k < s.length; k++) s[k] = b.getFloat(); for (int k = 0; k < p.length; k++) p[k] = b.getFloat();
        return new CarModel(lods, s, sc, p, pc, pl);
    }
}
