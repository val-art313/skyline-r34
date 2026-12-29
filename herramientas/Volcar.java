import clown.core.*;
import java.io.*;
import java.nio.*;

/** Saca los puntos de cada cuadro para verlos sin abrir el juego. Uso: Volcar salida tipo:tiempo ... */
public class Volcar {
    public static void main(String[] a) throws IOException {
        try (var o = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(a[0])))) {
            for (int k = 1; k < a.length; k++) {
                String[] q = a[k].split(":"); float t = Float.parseFloat(q[1]);
                switch (q[0]) {
                    case "caja" -> pon(o, "caja", Caja.armada(t, 0, 0, 0), null, 1, 0); case "rota" -> pon(o, "pedazos", Caja.rota(t, 1), null, 1, 0); case "sombrero" -> pon(o, "rata", Rata.sombrero(t, 0), null, 1, 0);
                    case "trampa" -> { pon(o, "caja", Caja.armada(1, 0, 0, 0), null, .6F, 0); for (int i = 0; i < Rata.ESPADAS; i++) { Modelo m = Modelo.de("luz"); pon(o, "luz", m.new Pose().lista(Rata.clavada(i, Curva.tramo(t, i / 14F, i / 14F + .2F), 1.8F, 1.8F)), null, 1, 0); } }
                    default -> { var e = new Rata.Estado(); e.edad = 40 + t; if (q[0].equals("sale")) e.sale = t; else if (q[0].equals("entra")) e.entra = t; else if (q[0].startsWith("golpe")) { e.golpe = q[0].charAt(5) - '0'; e.t = t; e.va = .5F; } else if (q[0].equals("va")) e.va = 1; else e.edad = t;
                        var f = Rata.figura(e); if (f.seVe) pon(o, "rata", f.pose, f.aprieta, 1, 0); if (f.hayCaja) { if (f.rota > 0) { if (f.rota < 1) pon(o, "pedazos", Caja.rota(f.rota, Rata.CAJA), null, Rata.CAJA, 0); } else pon(o, "caja", Caja.armada(f.caja, f.abre, f.tiembla, e.edad), null, Rata.CAJA, 0); } }
                }
                o.writeUTF("fin");
            }
        }
    }
    static void pon(DataOutputStream o, String n, Modelo.Pose s, Modelo.Cambio c, float e, float y) throws IOException { float[] p = s.modelo().puntos(s, c); o.writeUTF(n); o.writeInt(p.length); var b = ByteBuffer.allocate(p.length * 4); for (int k = 0; k < p.length; k++) b.putFloat(k % 6 < 3 ? p[k] * e + (k % 6 == 1 ? y : 0) : p[k]); o.write(b.array()); }
}
