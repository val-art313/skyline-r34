package garras.core;

/** La forma de los brazos y las garras, sacada del modelo del usuario ("Doc oc"): el contorno triangular del segmento, su perfil y los dedos. */
final class Modelo {
    private Modelo() { }
    /** Contorno del segmento (x, y), con todo el detalle que se nota de cerca y con el minimo para lejos. */
    static final float[] CERCA = {-0.9707F, -0.1257F, -0.7192F, -0.3641F, -0.3277F, -0.5321F, 0.3319F, -0.6456F, 0.5942F, -0.7778F, 0.6749F, -0.4408F, 0.6247F, -0.0177F, 0.3932F, 0.6102F, 0.3765F, 0.9035F, 0.0443F, 0.8049F, -0.297F, 0.5498F, -0.725F, 0.0354F},
        LEJOS = {-0.9707F, -0.1257F, -0.3277F, -0.5321F, 0.5942F, -0.7778F, 0.6247F, -0.0177F, 0.3765F, 0.9035F, -0.297F, 0.5498F};
    /** Perfil del segmento: altura (0 a 1), escala del contorno. */
    static final float[] PERFIL = {0, .41F, .175F, .41F, .175F, .835F, .391F, 1, .409F, .835F, .591F, .835F, .609F, 1, .825F, .835F, .825F, .41F, 1, .41F},
        PERFIL_LEJOS = {.12F, .5F, .175F, .835F, .391F, 1, .609F, 1, .825F, .835F, .88F, .5F};
    /** Alto de un segmento y escala del contorno, en bloques. */
    static final float ALTO = .11F, ANCHO = .11F;
    /** Un dedo: radio y altura del borde de afuera, radio y altura del de adentro, y medio ancho. La seccion CODO es la articulacion. */
    static final float[][] DEDO = {{0.0656F, 0.0278F, 0.0508F, 0.0402F, 0.0774F}, {0.1158F, 0.0897F, 0.1029F, 0.1006F, 0.0641F}, {0.1508F, 0.133F, 0.1392F, 0.1427F, 0.0548F}, {0.1817F, 0.1712F, 0.1713F, 0.1798F, 0.0466F}, {0.2116F, 0.2092F, 0.1996F, 0.2113F, 0.0391F}, {0.1882F, 0.2725F, 0.1787F, 0.269F, 0.0287F}, {0.1616F, 0.3417F, 0.1543F, 0.3391F, 0.0166F}, {0.1436F, 0.3886F, 0.1378F, 0.3865F, 0.0085F}, {0.1288F, 0.427F, 0.1243F, 0.4254F, 0.0019F}};
    static final int CODO = 4;
    /** Donde gira el dedo contra la palma, y donde gira la punta (radio, altura). */
    static final float BASE_R = .058F, BASE_Z = .034F, CODO_R = .2056F, CODO_Z = .2102F, PUNTA_R = .1266F, PUNTA_Z = .4262F;
    static final float PALMA = .121F, PALMA_ALTO = .042F;
}
