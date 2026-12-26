package parlante.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Lo que cada jugador elige para su computadora. */
final class Opciones {
    static final int[] CALIDADES = {360, 480, 720, 1080}; static int calidad = 720; private static Path archivo;
    static void leer(Path a) { archivo = a; Properties p = new Properties(); if (Files.isRegularFile(a)) try (Reader r = Files.newBufferedReader(a)) { p.load(r); int c = Integer.parseInt(p.getProperty("calidad", "720").trim()); for (int x : CALIDADES) if (x == c) calidad = c; } catch (IOException | RuntimeException e) { /* quedan las de fabrica */ } }
    static void otraCalidad() { int i = 0; while (CALIDADES[i] != calidad) i++; calidad = CALIDADES[(i + 1) % CALIDADES.length]; Properties p = new Properties(); p.setProperty("calidad", "" + calidad); try { Files.createDirectories(archivo.getParent()); try (Writer w = Files.newBufferedWriter(archivo)) { p.store(w, "Parlante Portatil"); } } catch (IOException e) { /* vale solo por ahora */ } }
}
