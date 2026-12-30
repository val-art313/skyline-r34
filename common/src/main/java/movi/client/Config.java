package movi.client;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.Properties;

/** config/cuerpo_vivo.properties */
public final class Config {
    public static boolean cuerpo = true, manos = true, trepar = true, paredes = true;
    private Config() { }
    static void leer(File carpeta) {
        File f = new File(new File(carpeta, "config"), "cuerpo_vivo.properties"); Properties p = new Properties(); try { if (f.exists()) try (FileReader r = new FileReader(f)) { p.load(r); } } catch (Exception e) { return; }
        cuerpo = si(p, "animar_cuerpo"); manos = si(p, "animar_primera_persona"); trepar = si(p, "trepar_bordes"); paredes = si(p, "saltar_en_paredes");
        try { f.getParentFile().mkdirs(); try (FileWriter w = new FileWriter(f)) { w.write("# Cuerpo Vivo: true prende, false apaga. Se lee al abrir el juego.\nanimar_cuerpo=" + cuerpo + "\nanimar_primera_persona=" + manos + "\ntrepar_bordes=" + trepar + "\nsaltar_en_paredes=" + paredes + "\n"); } } catch (Exception e) { }
    }
    private static boolean si(Properties p, String k) { return !"false".equalsIgnoreCase(p.getProperty(k, "true").trim()); }
}
