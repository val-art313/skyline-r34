package cuerpovivo.cliente;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** config/cuerpo_vivo.properties */
public final class Config {
    public static boolean animar = true, manos = true, cuerpo = true, trepar = true, paquete = true;
    private static Path archivo;
    private Config() { }

    static void leer(Path carpeta) {
        archivo = carpeta.resolve("config").resolve("cuerpo_vivo.properties"); Properties p = new Properties();
        try { if (Files.exists(archivo)) try (var r = Files.newBufferedReader(archivo)) { p.load(r); } } catch (IOException | IllegalArgumentException e) { return; }
        animar = si(p, "animar_cuerpo"); manos = si(p, "animar_manos_primera_persona"); cuerpo = si(p, "ver_cuerpo_primera_persona"); trepar = si(p, "trepar_bordes"); paquete = si(p, "usar_paquete_de_animaciones"); guardar();
    }
    static void guardar() {
        if (archivo == null) return;
        try {
            Files.createDirectories(archivo.getParent());
            Files.writeString(archivo, "# Cuerpo Vivo: true prende, false apaga. Se lee al abrir el juego.\nanimar_cuerpo=" + animar + "\nanimar_manos_primera_persona=" + manos + "\nver_cuerpo_primera_persona=" + cuerpo + "\ntrepar_bordes=" + trepar + "\nusar_paquete_de_animaciones=" + paquete + "\n");
        } catch (IOException e) { /* sin permiso para escribir: queda lo de siempre */ }
    }
    private static boolean si(Properties p, String k) { return !"false".equalsIgnoreCase(p.getProperty(k, "true").trim()); }
}
