import sys;sys.path.insert(0,'herramientas');from poses import *
A={**gltf(),**fbx()}
def canal(r):
    N,Rb=r[1];T=N+Rb@np.array([0,12,0]);cy=T[1]-12;cz=T[2]; o=[cy,cz,euler(Rb)[0],euler(r[0][1])[0]]
    for l in (0,1):
        e=1 if l==0 else -1;p,R=r[4+l];a=euler(R);o+=[a[0],a[1]*e,a[2]*e,p[1]-12-cy,p[2]-cz]
    for l in (0,1):
        e=1 if l==0 else -1;p,R=r[2+l];a=euler(Rb.T@R);q=Rb.T@(p-N);o+=[a[0],a[1]*e,a[2]*e,2-q[1],-q[2]]
    return o
def java(clips,M=32):
    s='''package cuerpovivo.nucleo;

import static cuerpovivo.nucleo.Cuadro.*;

/**
 * Las animaciones de los dos modelos del autor, tomadas tal cual y guardadas en 32 momentos por vuelta (centesimos de pixel o de grado).
 * Modelo 1 "minecraft idle and walking animation": quieto y caminar. Modelo 2 "steve from minecraft": quieto, caminar y correr, con algo en la mano.
 * Todas arrancan cuando la pierna derecha esta bien adelante, para poder pasar de una a otra sin saltos. Se generan con herramientas/clips.py
 */
public final class Clips {
    private static final int MOMENTOS = 32, COLS = 24;
'''
    for n,(k,t0,doc) in clips.items():
        d,f=A[k];v=[canal(f(((i/M+t0)%1)*d)) for i in range(M)];v=np.array(v)
        s+='    /** %s */\n    public static final float[][] %s = leer(\n'%(doc,n)+' +\n'.join('        "%s "'%' '.join(str(int(round(x*100))) for x in w) for w in v)+');\n'
    return s+'''
    private Clips() { }
    private static float[][] leer(String s) {
        String[] p = s.trim().split(" "); float[][] o = new float[MOMENTOS][COLS]; for (int i = 0; i < p.length; i++) o[i / COLS][i % COLS] = Integer.parseInt(p[i]) / 100F; return o;
    }
    /** Suma a f el momento t (0 a 1, da vueltas) con ese peso. zurdo: el mismo movimiento en espejo. */
    public static void sumar(float[][] c, float t, float peso, boolean zurdo, Cuadro f) {
        if (peso <= 0) return; float x = Giro.resto(zurdo ? t + .5F : t) * MOMENTOS; int i = (int) x % MOMENTOS; float k = x - (int) x; float[] a = c[i], b = c[(i + 1) % MOMENTOS], v = f.v;
        v[CY] += en(a, b, 0, k) * peso; v[CZ] += en(a, b, 1, k) * peso; v[PP] += en(a, b, 2, k) * peso; v[KP] += en(a, b, 3, k) * peso;
        for (int l = 0; l < 2; l++) {
            int d = zurdo ? 1 - l : l, p = PIERNA + d * POR_PIERNA, r = BRAZO + d * POR_BRAZO; for (int j = 0; j < 5; j++) v[p + j] += en(a, b, 4 + l * 5 + j, k) * peso;
            int h = 14 + l * 5; v[r + BP] += en(a, b, h, k) * peso; v[r + BG] += en(a, b, h + 1, k) * peso; v[r + BR] += en(a, b, h + 2, k) * peso; v[r + HA] += en(a, b, h + 3, k) * peso; v[r + HF] += en(a, b, h + 4, k) * peso;
        }
    }
    private static float en(float[] a, float[] b, int j, float k) { return a[j] + (b[j] - a[j]) * k; }
}
'''
c={'QUIETO_1':('g_still_test',0,'Modelo 1, quieto: 2 segundos.'),'CAMINA_1':('g_walking_test',0,'Modelo 1, caminar.'),'QUIETO_2':('s_Idle',0,'Modelo 2, quieto: 3 segundos.'),'CAMINA_2':('s_Walk',.25,'Modelo 2, caminar.'),'CORRE_2':('s_Run',.25,'Modelo 2, correr.')}
open('common/src/main/java/cuerpovivo/nucleo/Clips.java','w').write(java(c))
