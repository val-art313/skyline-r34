package parlante.client;

import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALC10;
import org.lwjgl.system.MemoryUtil;
import parlante.core.Sonido;

/** Una fuente de OpenAL propia, dentro del mismo dispositivo de sonido del juego. Si no hay sonido, lleva la cuenta con el reloj. */
final class SonidoAL implements Sonido {
    private static final int SEGUNDO = 48000 * 4, TROZO = SEGUNDO / 20, ESPACIAL = 0x1214, AUTO = 2; /** Una marca para reconocer nuestra fuente: si el juego reinicia el sonido, otra puede quedar con el mismo numero. */ private static final float SENA = 31.40625F;
    private int fuente; private long contexto; private final ArrayDeque<Integer> libres = new ArrayDeque<>(); private final ArrayDeque<int[]> cola = new ArrayDeque<>(); private byte[] resto = new byte[TROZO]; private int hay;
    private double base, mudo; private long antes = System.nanoTime(); private boolean pausa = true; private float volumen = 1; private boolean propio; private Vec3 lugar = Vec3.ZERO; /** Para la prueba: lo ultimo que se mando y su fuerza. */ static long mandados, fuerza;

    private boolean listo() {
        long c = ALC10.alcGetCurrentContext();
        if (c != contexto || fuente != 0 && !(AL10.alIsSource(fuente) && AL10.alGetSourcef(fuente, AL10.AL_REFERENCE_DISTANCE) == SENA)) { // el juego reinicio el sonido (F3+T, otro dispositivo): la fuente vieja ya no existe
            if (contexto != 0) { for (int[] b : cola) if (c == 0) mudo += b[1] / (double) SEGUNDO; else base += b[1] / (double) SEGUNDO; } else { base += mudo; mudo = 0; } contexto = c; fuente = 0; cola.clear(); libres.clear();
            if (c != 0) { AL10.alGetError(); fuente = AL10.alGenSources(); if (AL10.alGetError() != AL10.AL_NO_ERROR) fuente = 0; else { AL10.alSourcef(fuente, AL10.AL_ROLLOFF_FACTOR, 0); AL10.alSourcef(fuente, AL10.AL_REFERENCE_DISTANCE, SENA); AL10.alSourcef(fuente, AL10.AL_MIN_GAIN, 0); aplicar(); } }
        }
        return fuente != 0;
    }
    private void reloj() { long n = System.nanoTime(); double d = (n - antes) / 1e9; antes = n; if (fuente == 0 && !pausa) { double k = Math.min(mudo, d); mudo -= k; base += k; } }
    private void juntar() {
        int n = AL10.alGetSourcei(fuente, AL10.AL_BUFFERS_PROCESSED); while (n-- > 0 && !cola.isEmpty()) { int b = AL10.alSourceUnqueueBuffers(fuente); int[] c = cola.poll(); base += c[1] / (double) SEGUNDO; libres.add(b); }
        if (!pausa && !cola.isEmpty()) { int e = AL10.alGetSourcei(fuente, AL10.AL_SOURCE_STATE); if (e != AL10.AL_PLAYING) AL10.alSourcePlay(fuente); }
    }
    @Override public double encolado() {
        boolean l = listo(); reloj(); if (!l) return mudo + hay / (double) SEGUNDO; juntar(); double s = hay; for (int[] c : cola) s += c[1]; return Math.max(0, s / SEGUNDO - (cola.isEmpty() ? 0 : AL10.alGetSourcef(fuente, AL11.AL_SEC_OFFSET)));
    }
    @Override public void agregar(byte[] p) {
        for (int i = 0; i < p.length; ) { int k = Math.min(p.length - i, TROZO - hay); System.arraycopy(p, i, resto, hay, k); hay += k; i += k; if (hay == TROZO) mandar(); }
    }
    @Override public void fin() { if (hay > 0) mandar(); }
    private void mandar() {
        int n = hay; hay = 0; if (!listo()) { mudo += n / (double) SEGUNDO; return; } juntar(); if (cola.isEmpty()) AL10.alSourceRewind(fuente); /* en una fuente parada, lo que se agrega cuenta como ya escuchado */ ByteBuffer m = MemoryUtil.memAlloc(n);
        try { m.put(resto, 0, n).flip(); int b = libres.isEmpty() ? AL10.alGenBuffers() : libres.poll(); AL10.alBufferData(b, AL10.AL_FORMAT_STEREO16, m, 48000); AL10.alSourceQueueBuffers(fuente, b); cola.add(new int[]{b, n}); } finally { MemoryUtil.memFree(m); }
        mandados += n; long s = 0; for (int i = 0; i + 1 < n; i += 64) s += Math.abs((short) (resto[i] & 255 | resto[i + 1] << 8)); fuerza = s / Math.max(1, n / 64);
    }
    @Override public double sonado() { boolean l = listo(); reloj(); if (!l) return base; juntar(); return base + (cola.isEmpty() ? 0 : AL10.alGetSourcef(fuente, AL11.AL_SEC_OFFSET)); }
    @Override public void pausar(boolean si) { boolean l = listo(); reloj(); if (!si && hay > 0 && cola.isEmpty()) mandar(); pausa = si; if (!l) return; if (si) AL10.alSourcePause(fuente); else juntar(); }
    @Override public void vaciar() { if (listo()) { AL10.alSourceStop(fuente); juntar(); AL10.alSourcei(fuente, AL10.AL_BUFFER, 0); for (int[] c : cola) libres.add(c[0]); cola.clear(); AL10.alSourceRewind(fuente); } base = mudo = 0; hay = 0; }
    @Override public void cerrar() { if (listo()) { vaciar(); AL10.alDeleteSources(fuente); for (int b : libres) AL10.alDeleteBuffers(b); AL10.alGetError(); } libres.clear(); fuente = 0; contexto = -1; }

    /** volumen 0..1; propio: lo lleva uno mismo, entonces suena en estereo y no viene de ningun lado. */
    void poner(float v, Vec3 en, boolean propio) { volumen = v; lugar = en; this.propio = propio; if (contexto != -1 && listo()) aplicar(); }
    private void aplicar() {
        AL10.alSourcef(fuente, AL10.AL_GAIN, Math.max(0, Math.min(1, volumen))); AL10.alSourcei(fuente, AL10.AL_SOURCE_RELATIVE, propio ? 1 : 0); if (propio) AL10.alSource3f(fuente, AL10.AL_POSITION, 0, 0, 0); else AL10.alSource3f(fuente, AL10.AL_POSITION, (float) lugar.x, (float) lugar.y, (float) lugar.z);
        AL10.alSourcei(fuente, ESPACIAL, propio ? AUTO : 1); AL10.alGetError();
    }
    /** Lo que OpenAL tiene puesto de verdad (para la prueba). */ float real() { return listo() ? AL10.alGetSourcef(fuente, AL10.AL_GAIN) : -1; }
}
