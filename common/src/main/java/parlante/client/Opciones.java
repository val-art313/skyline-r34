package parlante.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Lo que cada jugador elige para su computadora. */
final class Opciones {
    static final int[] CALIDADES = {360, 480, 720, 1080}; static int calidad = 720; /** Que hace la pantalla: te sigue, gira hacia vos o queda fija. */ static final String[] MODOS = {"sigue", "gira", "fija"}; static int modo; private static Path archivo;
    static void leer(Path a) { archivo = a; Properties p = new Properties(); if (Files.isRegularFile(a)) try (Reader r = Files.newBufferedReader(a)) { p.load(r); int c = Integer.parseInt(p.getProperty("calidad", "720").trim()); for (int x : CALIDADES) if (x == c) calidad = c; for (int i = 0; i < MODOS.length; i++) if (MODOS[i].equals(p.getProperty("pantalla", "sigue").trim())) modo = i; } catch (IOException | RuntimeException e) { /* quedan las de fabrica */ } }
    static void otraCalidad() { int i = 0; while (CALIDADES[i] != calidad) i++; calidad = CALIDADES[(i + 1) % CALIDADES.length]; guardar(); }
    static void otroModo() { modo = (modo + 1) % MODOS.length; guardar(); }
    private static void guardar() { Properties p = new Properties(); p.setProperty("calidad", "" + calidad); p.setProperty("pantalla", MODOS[modo]); try { Files.createDirectories(archivo.getParent()); try (Writer w = Files.newBufferedWriter(archivo)) { p.store(w, "Parlante Portatil"); } } catch (IOException e) { /* vale solo por ahora */ } }
}
