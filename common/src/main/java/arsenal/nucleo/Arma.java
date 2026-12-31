package arsenal.nucleo;

/** Los numeros de cada arma. Las medidas del modelo estan en unidades del modelo. */
public enum Arma {
    AK12("ak12", true, 2, 6F, 1, 1.5F, .12F, 120, .62F, .30F),
    ESCOPETA("escopeta", false, 18, 3.6F, 9, 4.6F, 2.6F, 34, 3.6F, 1.1F);

    public final String id; public final boolean automatica;
    /** Ticks entre tiro y tiro, dano de cada bala, balas por tiro, grados que se abre sin y con la mira, alcance en bloques, cuanto levanta la vista cada tiro y cuanto la mueve al costado. */
    public final int cadencia, balas; public final float danio, abre, abreMira, alcance, patada, patadaLado;

    // ---- en primera persona: tamano, lugar normal y con la mira (derecha, arriba, hacia uno), y giro normal
    public float escala; public Tr cadera, mira;
    /** Punta del cano, y por donde salen las vainas. */
    public float[] punta, sale;
    /** Cuanto se estira cada brazo para que no se vea el codo cortado: derecho, izquierdo. */
    public float largoD, largoI;
    // ---- en el cuerpo: pixeles por unidad, y de donde agarra cada mano
    public float px; public float[] agarreD, agarreI, cargador; /** Cuanto gira el torso al apuntar. */ public float perfil;

    Arma(String id, boolean auto, int cadencia, float danio, int balas, float abre, float abreMira, float alcance, float patada, float lado) { this.id = id; automatica = auto; this.cadencia = cadencia; this.danio = danio; this.balas = balas; this.abre = abre; this.abreMira = abreMira; this.alcance = alcance; this.patada = patada; patadaLado = lado; }

    static {
        Arma a = AK12; a.escala = .50F; a.cadera = new Tr(.30F, -.37F, -.66F, new Giro().grados(.5F, 2.6F, 0), 1); a.punta = new float[]{0, .385F, -2.70F}; a.sale = new float[]{.12F, .40F, -.42F};
        a.mira = Tr.en(0, -(.606F * .888F) * .50F - .004F, -.80F); a.largoD = 2.2F; a.largoI = 2.4F;
        a.px = 5.9F; a.agarreD = new float[]{0, -.20F, .22F}; a.agarreI = new float[]{0, -.10F, -.68F}; a.cargador = new float[]{0, -.28F, -.42F}; a.perfil = 30;
        a = ESCOPETA; a.escala = .335F; a.cadera = new Tr(.27F, -.27F, -.72F, new Giro().grados(1, 2.4F, 0), 1); a.punta = new float[]{.031F, .22F, -3.87F}; a.sale = new float[]{.13F, .20F, -1.1F};
        a.mira = Tr.en(-.031F * .335F, -.350F * .335F, -.76F); a.largoD = 4; a.largoI = 3.6F;
        a.px = 4.3F; a.agarreD = new float[]{.03F, -.38F, .30F}; a.agarreI = new float[]{.03F, -.52F, -1.62F}; a.cargador = new float[]{.03F, -.15F, -.9F}; a.perfil = 36;
    }

    private Modelo modelo;
    public synchronized Modelo modelo() { if (modelo == null) modelo = new Modelo(Arma.class.getResourceAsStream("/assets/arsenal_vivo/armas/" + id + ".bin")); return modelo; }
}
