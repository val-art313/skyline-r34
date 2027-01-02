"""Arma el cuerpo de Agostina (agostina.bin) y sus cinco texturas, a partir de dos modelos 3D que paso val_313 (no estan en el repo).
Del primero (AngelF.glb) salen el cuerpo, las manos y la forma del pelo; del segundo (Girl.glb), el pantalon y las zapatillas. La cara, la ropa y los colores son nuevos.
uso: cuerpo.py AngelF.glb Girl.glb"""
import sys, os, struct, subprocess
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image, ImageDraw
from scipy.spatial import cKDTree
import girl, angel, rostro
AS = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../common/src/main/resources/assets/agostina')
K = 6.72                                      # pixeles de Minecraft por unidad del modelo
TORSO, CABEZA, MEC_D, MEC_I, ATRAS, BR_D, AN_D, FLOR, BR_I, AN_I, PI_D, CA_D, PI_I, CA_I = range(14)
ps, H, NJ = girl.carga(sys.argv[2]); cu, pa = ps[0], ps[3]
def hueso(n):
    s = n[-5:]
    if '.L.' in n or '.R.' in n:
        i = '.L.' in n; k = int(n[-3:])
        if k == 10: return BR_I if i else BR_D
        if k in (11,12): return AN_I if i else AN_D
        if k in (14,5,6): return PI_I if i else PI_D
        if k in (1,2,3,13): return CA_I if i else CA_D
        return TORSO
    return {'Bone.003': -1, 'Bone.004': CABEZA, 'Bone.005': CABEZA, 'Bone.006': CABEZA, 'Bone.007': CABEZA}.get(n, TORSO)
M = np.zeros((len(NJ), 14))
for i, n in enumerate(NJ):
    h = hueso(n)
    if h < 0: M[i,TORSO] = M[i,CABEZA] = .5
    else: M[i,h] = 1
pesos = np.einsum('nk,nkh->nh', cu['W'], M[cu['J'].astype(int)])
# una cadera mas pareja con los hombros
def talle(P): P = P.copy(); b = np.exp(-((P[:,1]-1.9)/.45)**2); P[:,0] *= 1-.13*b; P[:,2] = np.where(P[:,2] < -.05, -.05+(P[:,2]+.05)*(1-.22*b), P[:,2]); return P
def simplifica(P, F, meta):
    e = f'{len(P)} {len(F)} {meta}\n' + '\n'.join('%.6f %.6f %.6f 0 0' % tuple(p) for p in P) + '\n' + '\n'.join('%d %d %d' % tuple(f) for f in F); o = subprocess.run(['/tmp/qem'], input=e, capture_output=True, text=True).stdout.split('\n'); n, t = map(int, o[0].split())
    return np.array([[float(x) for x in l.split()[:3]] for l in o[1:n+1]]), np.array([[int(x) for x in l.split()] for l in o[n+1:n+1+t]])
def normales(P, F):
    c = np.cross(P[F[:,1]]-P[F[:,0]], P[F[:,2]]-P[F[:,0]]); N = np.zeros_like(P); [np.add.at(N, F[:,i], c) for i in range(3)]; return N/(np.linalg.norm(N, axis=1, keepdims=True)+1e-12)
def suaviza(P, F, n, k=.5, fijo=None):
    V = [set() for _ in P]; [(V[a].update((b,c)), V[b].update((a,c)), V[c].update((a,b))) for a,b,c in F]; P = P.copy()
    for _ in range(n): Q = np.array([P[list(v)].mean(0) if v else P[i] for i, v in enumerate(V)]); d = (Q-P)*k; d = d if fijo is None else d*(1-fijo)[:,None]; P = P+d
    return P
arb = cKDTree(cu['P']); 
def pesa(P, k=6):
    d, i = arb.query(P, k); w = 1/(d+.01); w /= w.sum(1, keepdims=True); return np.einsum('nk,nkh->nh', w, pesos[i])
# ---- el cuerpo nuevo
An, HA, _ = angel.carga(sys.argv[1]); mat_ = lambda m: [p for p in An if p['mat'] == m][0]; cb, cf, ch = mat_('Body'), mat_('Face'), mat_('Hair')
def hueso2(n):
    i = n.endswith('.L') or '.L.' in n
    if any(q in n for q in ('upper_arm',)): return BR_I if i else BR_D
    if any(q in n for q in ('forearm','hand','f_','thumb','palm')): return AN_I if i else AN_D
    if 'thigh' in n: return PI_I if i else PI_D
    if any(q in n for q in ('shin','foot','toe','heel')): return CA_I if i else CA_D
    if n.endswith(('spine.005','spine.006')) or 'head' in n: return CABEZA
    return -1 if n.endswith('spine.004') else TORSO
M2 = np.zeros((len(cb['huesos']), 14))
for i, n in enumerate(cb['huesos']):
    h = hueso2(n)
    if h < 0: M2[i,TORSO], M2[i,CABEZA] = .65, .35
    else: M2[i,h] = 1
def talle2(P): P = P.copy(); b = np.exp(-((P[:,1]-2.15)/.42)**2); P[:,0] *= 1-.15*b; z = P[:,2]; P[:,2] = np.where(z < -.12, -.12+(z+.12)*(1-.30*b), z); be = np.exp(-((P[:,1]-2.8)/.35)**2)*np.clip((z-.1)/.2, 0, 1); P[:,2] -= .05*be; return P
def une(P, F): u, r = np.unique(P.round(4), axis=0, return_inverse=True); F = r.reshape(-1)[F]; F = F[(F[:,0]!=F[:,1])&(F[:,1]!=F[:,2])&(F[:,0]!=F[:,2])]; return u, F
def parte(P, F):
    m = {}; Q = list(map(tuple, P)); o = []
    def me(a, b):
        k = (min(a,b), max(a,b))
        if k not in m: m[k] = len(Q); Q.append(tuple((np.array(Q[a])+np.array(Q[b]))/2))
        return m[k]
    for a,b,c in F: x, y, z = me(a,b), me(b,c), me(c,a); o += [(a,x,z),(x,b,y),(z,y,c),(x,y,z)]
    return np.array(Q), np.array(o)
PB, FB = une(cb['P'], cb['F']); arb = cKDTree(cb['P']); pesos = np.einsum('nk,nkh->nh', cb['W'], M2[cb['J'].astype(int)]); WB = pesa(PB, 4); brazo_ = WB[:,[BR_D,AN_D,BR_I,AN_I]].sum(1); PB = np.where(brazo_[:,None] < .5, talle2(PB), PB); entero = (PB.copy(), FB.copy(), normales(PB, FB))
c = PB[FB].mean(1); ok = (c[:,1] > 2.63) | (brazo_[FB].mean(1) > .5); manos = (c[:,1] < 2.46) & ok & (brazo_[FB].mean(1) > .5)
def recorta(P, F): u, r = np.unique(F, return_inverse=True); return P[u], r.reshape(-1,3)
Pm, Fm = simplifica(*recorta(PB, FB[manos]), 2600); Pt, Ft = simplifica(*recorta(PB, FB[ok & ~manos]), 4600); Pc, Fc = une(np.vstack([Pt, Pm]), np.vstack([Ft, Fm+len(Pt)]))
arb = cKDTree(entero[0]); pesos = WB; Wc = pesa(Pc, 4); Nc = normales(Pc, Fc); q_ = Wc[:,[PI_D,CA_D,PI_I,CA_I]].sum(1); Wc[:,TORSO] += q_; Wc[:,[PI_D,CA_D,PI_I,CA_I]] = 0; es_b = Wc[:,[BR_D,AN_D,BR_I,AN_I]].sum(1)
# de la medida nueva a la del dibujo de la ropa (que se hizo para el cuerpo anterior)
def q_torso(P): return np.stack([P[:,0]*.76, np.interp(P[:,1], [2.20,2.74,3.69,3.85,4.1], [2.02,2.46,3.10,3.225,3.45]), P[:,2]*.8], 1)
def q_brazo(P): return np.stack([P[:,0]*.8, np.interp(P[:,1], [2.0,2.40,2.91,3.69,3.85], [1.50,1.96,2.55,3.10,3.225]), P[:,2]*.95], 1)
PIEZAS = []
def pieza(nom, P, F, W, N=None, doble=False, casco=None, Q=None, uv=None, voltea=True):
    if doble and voltea:
        c = P.mean(0); v = np.einsum('ij,ij->i', P[F[:,0]]-c, np.cross(P[F[:,1]]-c, P[F[:,2]]-c)).sum()
        if v < 0: F = F[:,[0,2,1]]
    PIEZAS.append(dict(n=nom, P=P, F=F, W=W, N=normales(P, F) if N is None else N, doble=doble, casco=casco, Q=P if Q is None else Q, uv=uv))
cc = Pc[Fc].mean(1); br = es_b[Fc].mean(1) > .5; izq = cc[:,0] > 0; QT, QB = q_torso(Pc), q_brazo(Pc); TR = {'torso': ~br, 'brazo_i': br & izq, 'brazo_d': br & ~izq}
for n, m in TR.items(): pieza(n, Pc, Fc[m], Wc, Nc, Q=QT if n == 'torso' else QB)
# zapatillas y pantalon: del otro modelo, llevados a estas piernas
P0 = cu['P']; c = P0[cu['F']].mean(1); Po, Fo = une(P0, cu['F'][c[:,1] < .36]); Po, Fo = simplifica(Po, Fo, 1500); sg = np.where(Po[:,0] > 0, 1, -1); Pz = Po.copy(); Pz[:,0] = sg*(.185+(np.abs(Po[:,0])-.55)*1.0); Pz[:,1] = Po[:,1]*.98; Pz[:,2] = -.17+(Po[:,2]+.26)*.90; Wz = np.zeros((len(Pz),14)); Wz[:,CA_I] = Pz[:,0] > 0; Wz[:,CA_D] = Pz[:,0] <= 0; m = Po[Fo].mean(1)[:,0] > 0
for n, q in (('pie_i', m), ('pie_d', ~m)): pieza(n, Pz, Fo[q], Wz, Q=Po)
Pp, Fp = une(pa['P'], pa['F']); Pp, Fp = simplifica(Pp, Fp, 4200); Pp = talle(Pp); b = np.clip((1.45-Pp[:,1])/.5, 0, 1); b = b*b*(3-2*b); sg = np.where(Pp[:,0] > 0, 1, -1); cx = sg*np.interp(Pp[:,1], [.2,1.2,1.45], [.52,.42,.38]); cz = np.interp(Pp[:,1], [.2,.8,1.45], [-.24,-.27,-.10]); Pp[:,0] = cx+(Pp[:,0]-cx)*(1-.24*b); Pp[:,2] = cz+(Pp[:,2]-cz)*(1-.22*b); Qp = Pp.copy()
yo = Pp[:,1]; yn = np.interp(yo, [.2,1.55,2.10,2.46], [.10,2.02,2.45,2.76]); t = np.clip((yo-1.30)/.40, 0, 1); t = t*t*(3-2*t); cx = np.interp(yo, [.2,1.2,1.45,1.7], [.52,.42,.38,.30]); cz = np.interp(yo, [.2,.8,1.45,1.7], [-.24,-.27,-.10,-.04]); nx = np.interp(yn, [.1,1.2,2.0], [.205,.205,.25]); nz = np.interp(yn, [.1,.4,.9,1.3,2.0], [-.16,-.165,-.175,-.08,-.06])
pierna = np.stack([sg*(nx+(np.abs(Pp[:,0])-cx)*.92), yn, nz+(Pp[:,2]-cz)*.92], 1); cad = np.stack([Pp[:,0]*.98, yn, -.05+Pp[:,2]*1.0], 1); Pn = pierna*(1-t)[:,None]+cad*t[:,None]; Pn[:,0] = np.where(t < .5, sg*np.maximum(np.abs(Pn[:,0]), .012), Pn[:,0])
E0, E1, E2 = entero; k = WB[:,[BR_D,AN_D,BR_I,AN_I]].sum(1) < .2; E0, E2 = E0[k], E2[k]; ar2 = cKDTree(E0)
for it in range(14):
    d, i = ar2.query(Pn, 4); ho = np.einsum('nkj,nkj->nk', Pn[:,None]-E0[i], E2[i]).min(1); nn = E2[i].mean(1); nn /= np.linalg.norm(nn, axis=1, keepdims=True)+1e-9; mar = .026+.030*np.clip((Pn[:,1]-2.55)/.12, 0, 1); Pn = Pn+nn*(np.clip(mar-ho, 0, .05)*(d[:,0] < .2)*.8)[:,None]
    if it < 12: Pn = suaviza(Pn, Fp, 1, .22)
Pp = Pn; s = np.clip(Pp[:,0]/.16*.5+.5, 0, 1); al = np.clip((Pp[:,1]-2.08)/.48, 0, 1); al = al*al*(3-2*al); rod = np.clip((Pp[:,1]-1.08)/.36, 0, 1); rod = rod*rod*(3-2*rod); Wp = np.zeros((len(Pp),14))
Wp[:,TORSO] = al; Wp[:,PI_I] = (1-al)*rod*s; Wp[:,PI_D] = (1-al)*rod*(1-s); Wp[:,CA_I] = (1-al)*(1-rod)*s; Wp[:,CA_D] = (1-al)*(1-rod)*(1-s); cp = Qp[Fp].mean(1); Np = normales(Pp, Fp)
for n, m in (('pant_i', cp[:,0] > 0), ('pant_d', cp[:,0] <= 0)): pieza(n, Pp, Fp[m], Wp, Np, Q=Qp)
# la tela: una copia del cuerpo un poco mas grande y suavizada
gr = .036+.016*np.clip((3.5-Pc[:,1])/.6, 0, 1)*(es_b < .5)+.016*es_b; gr *= np.clip((3.93-Pc[:,1])/.12, .25, 1); gr *= np.where(es_b < .5, np.clip((Pc[:,1]-2.66)/.25, .30, 1), 1); fijo = np.clip((Pc[:,1]-3.72)/.1, 0, 1); Ps = suaviza(Pc+Nc*gr[:,None], Fc, 16, .5, np.maximum(fijo, np.where(es_b > .5, .6, np.clip((2.95-Pc[:,1])/.15, 0, .8)))); Fs = Fc[(cc[:,1] > 2.36)]; Ns = normales(Ps, Fs); QT2, QB2 = q_torso(Ps), q_brazo(Ps)
for n, t_ in (('tela', 'torso'), ('manga_i', 'brazo_i'), ('manga_d', 'brazo_d')): m = TR[t_] & ~((cc[:,1] < 2.37) & br) & (cc[:,1] < 3.93); pieza(n, Ps, Fc[m], Wc, Ns, casco=(t_, np.cumsum(TR[t_])-1, np.where(m)[0]), Q=QT2 if n == 'tela' else QB2)
def grilla(a, b): return np.array([t for j in range(a-1) for i in range(b-1) for t in ((j*b+i,(j+1)*b+i,(j+1)*b+i+1),(j*b+i,(j+1)*b+i+1,j*b+i+1))])
def bola(c, r, a=7, b=10): th = np.linspace(0, np.pi, a); ph = np.linspace(0, 2*np.pi, b); return np.array([[c[0]+r[0]*np.sin(t)*np.sin(p), c[1]+r[1]*np.cos(t), c[2]+r[2]*np.sin(t)*np.cos(p)] for t in th for p in ph]), grilla(a, b)
def radio(th, y, puntos):
    a = np.arctan2(puntos[:,0], puntos[:,2]-.05); r = np.hypot(puntos[:,0], puntos[:,2]-.05); k = (np.abs(puntos[:,1]-y) < .11) & (np.abs((a-th+np.pi)%(2*np.pi)-np.pi) < .28); return r[k].max() if k.any() else 0
tv = np.unique(Fc[TR['torso']]); nube = np.vstack([Ps[tv], Pp[Pp[:,1] > 2.2]]); TH = np.linspace(-np.pi, np.pi, 41); YS = np.linspace(3.50, 2.22, 14); R_ = np.array([[radio(t, y, nube) for t in TH] for y in YS])
for _ in range(4): R_ = (R_ + np.roll(R_[:,:-1], 1, 1)[:, list(range(40))+[0]] + np.roll(R_[:,:-1], -1, 1)[:, list(range(40))+[0]])/3; R_[1:-1] = (R_[:-2]+R_[1:-1]*2+R_[2:])/4
R_ = R_+(.030*np.clip((3.50-YS)/.14, .05, 1))[:,None]; g = np.array([[R_[j,i]*np.sin(t), y, .05+R_[j,i]*np.cos(t)] for j, y in enumerate(YS) for i, t in enumerate(TH)]); Wg = np.zeros((len(g),14)); b_ = np.clip((2.60-g[:,1])/.45, 0, 1)*.5; si = np.clip(g[:,0]/.3*.5+.5, 0, 1); Wg[:,TORSO] = 1-b_; Wg[:,PI_I] = b_*si; Wg[:,PI_D] = b_*(1-si); pieza('saco', g, grilla(len(YS), len(TH)), Wg, doble=True, Q=np.stack([g[:,0]*.76, np.interp(g[:,1], [2.22,3.5], [2.03,2.97]), g[:,2]*.8], 1))
n1, n2 = 22, 11; P = []
for i in range(n1):
    f = np.radians(-128+256*i/(n1-1)); e = np.sin(np.pi*i/(n1-1))**.5; ra = .20; c0 = np.array([ra*1.15*np.sin(f), 3.80+.03*e, -.09-ra*np.cos(f)*1.0]); nn = np.array([np.sin(f), 0, -np.cos(f)])
    for j in range(n2): a = 2*np.pi*j/(n2-1); P.append(c0+nn*(.062*e+.012)*np.cos(a)+np.array([0,1,0])*(.08*e+.012)*np.sin(a)-np.array([0,1,0])*.05*e*(np.cos(a) > .2))
P = np.array(P); W = np.zeros((len(P),14)); W[:,TORSO] = 1; pieza('capucha', P, grilla(n1, n2), W, doble=True)
zt = Ps[tv]; z1 = zt[(np.abs(zt[:,0]) < .08) & (np.abs(zt[:,1]-3.62) < .06)][:,2].max(); P, F = bola((0,3.625,z1+.014), (.058,.046,.036)); W = np.zeros((len(P),14)); W[:,TORSO] = 1; pieza('nudo', P, F, W, doble=True)
# ---- la cabeza: sin las orejas; la cara se hace lisa (tapa los huecos de los ojos y la boca) y se le da la forma de la suya
solo = lambda P: np.eye(14)[np.full(len(P), CABEZA)]
def alarga(P): P = P.copy(); y = P[:,1]; P[:,1] = np.where(y < 4.25, 4.25-(4.25-y)*1.34, y); P[:,0] *= 1+.035*np.exp(-((P[:,1]-3.97)/.10)**2)*np.clip((P[:,2]+.1)/.2, 0, 1)+.02*np.exp(-((P[:,1]-4.13)/.1)**2); return P
def lleva(P): return np.stack([P[:,0]*.85, 3.95+(P[:,1]-3.95)*.87+.075, -.08+(P[:,2]+.08)*.86], 1)
PF, FF = une(cf['P'], cf['F']); c = PF[FF].mean(1); fn = np.cross(PF[FF[:,1]]-PF[FF[:,0]], PF[FF[:,2]]-PF[FF[:,0]]); fn /= np.linalg.norm(fn, axis=1, keepdims=True)+1e-12; oreja = np.abs(c[:,0]) > .325; ojo_ = ((np.abs(c[:,0])-.155)/.15)**2+((c[:,1]-4.245)/.10)**2 < 1; boca_ = (c[:,0]/.12)**2+((c[:,1]-4.055)/.045)**2 < 1; nar_ = (np.abs(c[:,0]) < .055) & (c[:,1] > 4.10) & (c[:,1] < 4.30)
bu = (fn[:,2] > .05) & (c[:,2] > .02) & ~oreja & ~ojo_ & ~boca_ & ~nar_; v = np.unique(FF[bu]); S = PF[v]; S = S[(S[:,2] > .0) & (S[:,1] < 4.52)]
from scipy.interpolate import RBFInterpolator
gx, gy = 53, 61; XX, YY = np.meshgrid(np.linspace(-.30,.30,gx), np.linspace(4.50,3.925,gy)); pts = np.stack([XX.ravel(), YY.ravel()], 1); ZZ = RBFInterpolator(S[:,:2], S[:,2], neighbors=90, smoothing=2e-4)(pts); dist = cKDTree(S[:,:2]).query(pts)[0]; dentro = (dist < .03) | (((np.abs(pts[:,0])-.155)/.15)**2+((pts[:,1]-4.245)/.10)**2 < 1.1) | ((pts[:,0]/.13)**2+((pts[:,1]-4.055)/.06)**2 < 1.1) | ((np.abs(pts[:,0]) < .07) & (pts[:,1] > 4.05) & (pts[:,1] < 4.32)); dentro &= ZZ > .03
x, y = pts[:,0], pts[:,1]; G2 = lambda a, b, sa, sb: np.exp(-((x-a)/sa)**2-((y-b)/sb)**2); ax = np.abs(x)
ZZ = ZZ + .052*G2(0,4.138,.030,.024) + .030*G2(0,4.19,.022,.05) + .020*(np.exp(-((ax-.032)/.018)**2-((y-4.130)/.018)**2)) - .016*np.exp(-((ax-.135)/.075)**2-((y-4.255)/.035)**2) + .018*np.exp(-((ax-.135)/.05)**2-((y-4.248)/.026)**2) + .012*np.exp(-((ax-.14)/.09)**2-((y-4.335)/.03)**2) + .017*G2(0,4.073,.055,.012) + .018*G2(0,4.052,.048,.013) - .010*G2(0,4.030,.05,.010) + .016*G2(0,3.975,.06,.03) + .012*np.exp(-((ax-.17)/.07)**2-((y-4.13)/.06)**2)
fuera_ = pts[~dentro]; bo = np.array([(a, b) for a in (-.3125, .3125) for b in np.linspace(3.91,4.51,80)]+[(a, b) for a in np.linspace(-.31,.31,80) for b in (3.915,4.51)]); orilla = cKDTree(np.vstack([fuera_, bo])).query(pts)[0]; hunde = np.clip(1-orilla/.034, 0, 1)   # el borde se mete debajo de la cabeza: no se ve el corte
PG = np.stack([x, y, ZZ+.005-.034*hunde], 1); FG = grilla(gy, gx); FG = FG[dentro[FG].all(1)]; n_ = np.cross(PG[FG[:,1]]-PG[FG[:,0]], PG[FG[:,2]]-PG[FG[:,0]])[:,2].sum(); FG = FG if n_ > 0 else FG[:,[0,2,1]]; PG, FG = simplifica(*recorta(PG, FG), 3200); A = alarga(PG); B = lleva(A); Nr = .45*normales(B, FG)+.55*normales(suaviza(B, FG, 25), FG); Nr /= np.linalg.norm(Nr, axis=1, keepdims=True); pieza('rostro', B, FG, solo(A), Nr, Q=A); or2 = cKDTree(pts)
ca3 = cKDTree(PG[:,:2]); tapa = (ca3.query(c[:,:2])[0] < .016) & (c[:,2] > .0) & (orilla[or2.query(c[:,:2])[1]] > .026); Ph, Fh = recorta(PF, FF[~oreja & ~tapa]); Ph, Fh = simplifica(Ph, Fh, 1100); A = alarga(Ph); B = lleva(A); Nh = normales(B, Fh); k = np.clip((A[:,2]+.10)/.12, 0, 1)*np.clip((4.15-A[:,1])/.1, 0, 1)*.8*np.clip((.21-np.abs(A[:,0]))/.08, 0, 1); fr_ = np.stack([A[:,0]*2.2, A[:,0]*0+.05, A[:,0]*0+1], 1); fr_ /= np.linalg.norm(fr_, axis=1, keepdims=True); Nh = Nh*(1-k)[:,None]+fr_*k[:,None]; Nh /= np.linalg.norm(Nh, axis=1, keepdims=True)+1e-9; pieza('cabeza', B, Fh, solo(A), Nh, Q=np.stack([A[:,0]*.85, np.interp(A[:,1], [3.84,4.25,4.40,4.73], [3.33,3.62,3.74,3.98]), A[:,2]*.85], 1))
# el pelo: la misma forma, cortado a la altura de los hombros
e = f"{len(ch['P'])} {len(ch['F'])} 7600\n"+'\n'.join('%.6f %.6f %.6f %.6f %.6f' % (*p, *u) for p, u in zip(ch['P'], ch['UV']))+'\n'+'\n'.join('%d %d %d' % tuple(f) for f in ch['F']); o = subprocess.run(['/tmp/qem'], input=e, capture_output=True, text=True).stdout.split('\n'); n, t = map(int, o[0].split()); L = np.array([[float(x) for x in l.split()[:5]] for l in o[1:n+1]]); Fe = np.array([[int(x) for x in l.split()] for l in o[n+1:n+1+t]]); Pe, Ue = L[:,:3].copy(), L[:,3:]
b = np.clip((4.22-Pe[:,1])/.97, 0, 1); Pe[:,1] = np.where(Pe[:,1] < 4.22, 4.22-(4.22-Pe[:,1])*.56, Pe[:,1]); Pe[:,0] *= 1-.19*b-.15*b*b; Pe[:,2] = -.05+(Pe[:,2]+.05)*(1-.34*b); u_, inv = np.unique(Pe.round(4), axis=0, return_inverse=True); inv = inv.reshape(-1); Ne = normales(u_, inv[Fe])[inv]; P = lleva(Pe+[0,.018,0])
lado = np.clip((Pe[:,2]+.06)/.14*.5+.5, 0, 1); b = np.clip((4.30-Pe[:,1])/.5, 0, 1)**1.2*((np.abs(Pe[:,0]) > .22) | (Pe[:,2] < -.05)); W = np.zeros((len(P),14)); W[:,CABEZA] = 1-b; W[:,ATRAS] = b*(1-lado); W[:,MEC_I] = b*lado*(P[:,0] > 0); W[:,MEC_D] = b*lado*(P[:,0] <= 0); pieza('pelo', P, Fe, W, Ne, uv=Ue, doble=True, voltea=False)
for s_ in (1, -1):
    P = np.array([[s_*(.318+.004*np.cos(a)), 4.055+(.046+.006*np.sin(b))*np.cos(a), .06+(.046+.006*np.sin(b))*np.sin(a)+.004*np.cos(b)] for a in np.linspace(0,2*np.pi,17) for b in np.linspace(0,2*np.pi,5)]); pieza('aro', lleva(P), grilla(17,5), solo(P), doble=True)
ma = HA['DEF-palm.02.R']*.5+HA['DEF-f_middle.02.R']*.5+np.array([.02,0,.03]); wf = lambda P: np.eye(14)[np.full(len(P), FLOR)]
P = np.array([[ma[0]+.011*np.cos(a), ma[1]+.011*np.sin(a), ma[2]+z] for z in np.linspace(-.12,.56,5) for a in np.linspace(0,2*np.pi,7)]); pieza('tallo', P, grilla(5,7), wf(P), doble=True)
for k in range(7):
    a = 2*np.pi*k/6; c0 = (ma[0]+(.07*np.cos(a) if k < 6 else 0), ma[1]+(.07*np.sin(a) if k < 6 else 0), ma[2]+(.59 if k < 6 else .62)); P, F = bola(c0, (.062,.062,.034) if k < 6 else (.036,.036,.028), 5, 8); pieza('petalo' if k < 6 else 'centro', P, F, wf(P), doble=True)
print('triangulos', {q['n']: len(q['F']) for q in PIEZAS}, sum(len(q['F']) for q in PIEZAS)); print('mano', ma)

# ---- textura: cada pieza se proyecta de frente, de atras y de los costados
T = 1536; DEN = 168; CARA = 224; PEL = 420; FX, FY0, FE = .3757, 4.25-31*.0120, .0120   # el dibujo de la cara en la cabeza
DIR = {'f': lambda P: (P[:,0], P[:,1]), 'a': lambda P: (-P[:,0], P[:,1]), 'i': lambda P: (-P[:,2], P[:,1]), 'd': lambda P: (P[:,2], P[:,1])}
CH = []; CHICAS = {'aro': 'E8EAF0', 'tallo': '3F8A38', 'petalo': 'D8303C', 'centro': 'F2C640', 'nudo': 'D8343F'}
V = {k: [] for k in ('p','n','uv','w','cara','liso')}; TRI = []; nv = 0
for q in PIEZAS:
    P, F, N = q['Q'], q['F'], q['N']; fn = np.cross(P[F[:,1]]-P[F[:,0]], P[F[:,2]]-P[F[:,0]]); fn /= np.linalg.norm(fn, axis=1, keepdims=True)+1e-12
    if q['doble']:                                                # para afuera
        c = P.mean(0); 
    if q['n'] in ('rostro','pelo'): CH.append(dict(q=q, d='f', t=np.arange(len(F)))); continue
    if q['n'] == 'saco': fn = P[F].mean(1)*[1,0,1]-[0,0,.05]
    if q['n'] in CHICAS: d = np.full(len(F), 0)
    else:
        sc = np.stack([fn[:,2]*1.25, -fn[:,2]*1.25, fn[:,0], -fn[:,0]], 1)
        if q['n'] == 'cabeza': sc[:,0] = np.where((fn[:,2] > .12), 9, sc[:,0])
        d = sc.argmax(1)
    for k in range(4):
        m = np.where(d == k)[0]
        if len(m): CH.append(dict(q=q, d='faid'[k], t=m))
tam = []
for c in CH:
    q = c['q']; P = q['Q'][np.unique(q['F'][c['t']])]; c['rostro'] = q['n'] == 'rostro'; c['pelo'] = q['n'] == 'pelo'
    if c['rostro'] or c['pelo']: c['z'] = 1; c['wh'] = (PEL, PEL) if c['pelo'] else (0, 0); continue
    if q['n'] in CHICAS: c['wh'] = (8, 8); c['z'] = 0; continue
    a, b = DIR[c['d']](P); c['o'] = (a.min(), b.max()); z = DEN*(1.15 if q['n'] in ('tela','saco') else 1); c['z'] = z; c['wh'] = (int((a.max()-a.min())*z)+5, int((b.max()-b.min())*z)+5)
x = y = f_ = 0
for c in sorted(CH, key=lambda c: -c['wh'][1]):
    if c.get('rostro'): continue
    w, h = c['wh']
    if x+w > T: x, y, f_ = 0, y+f_, 0
    c['xy'] = (x, y); x += w; f_ = max(f_, h)
FILA = y+f_; print('textura usada', FILA); assert FILA+CARA <= T; FIL = T-CARA
for c in CH:
    q = c['q']; F = q['F'][c['t']]; u, r = np.unique(F, return_inverse=True); P = q['P'][u]; a, b = DIR[c['d']](q['Q'][u]) if c['z'] else (0, 0)
    if c.get('rostro'): uv = np.stack([np.clip((a+FX)/(2*FX), .004, .996)*CARA, FIL+np.clip(1-(b-FY0)/(64*FE), .004, .996)*CARA], 1)
    elif c['pelo']: uv = np.array(c['xy'])+np.clip(q['uv'][u], .002, .998)*PEL
    elif c['z']: uv = np.stack([c['xy'][0]+2+(a-c['o'][0])*c['z'], c['xy'][1]+2+(c['o'][1]-b)*c['z']], 1)
    else: uv = np.tile(np.array(c['xy'])+4., (len(u),1))
    V['p'].append(P); V['n'].append(q['N'][u]); V['uv'].append(uv/T); V['w'].append(q['W'][u]); V['cara'].append(np.full(len(u), c['rostro'])); V['liso'].append(np.full(len(u), 1. if q['n'] in ('cabeza','torso','rostro') else 0.)); c['ini'] = nv; c['tri'] = r.reshape(-1,3)+nv; nv += len(u)
V = {k: np.concatenate(v) for k, v in V.items()}
# ---- colores
def hx(s): return np.array([int(s[i:i+2], 16) for i in (0,2,4)], float)
PIEL = hx('F1CBB2'); SOM = hx('CF977B'); RUB = hx('E9A18F')
def ruido(w, h, cx, cy, r): a = Image.fromarray((r.random((h//cy+3, w//cx+3))*255).astype('uint8')).resize((w, h), Image.BICUBIC); return np.asarray(a, float)/127.5-1
def mez(a, b, k): return a*(1-k[...,None])+b*k[...,None]
def g_(x, c, s): return np.exp(-((x-c)/s)**2)
def piel(n, d, X, Y, r):
    c = np.ones(X.shape+(3,))*PIEL; c = mez(c, RUB, (.02 if n == 'cabeza' else .06)+.03*ruido(X.shape[1], X.shape[0], 30, 30, r))
    if n.startswith('brazo'): c = mez(c, RUB, .30*g_(Y, 2.5, .07)*(d == 'a')+.12*g_(Y, 1.62, .12)); c = mez(c, SOM, .25*g_(Y, 1.945, .010)*(d == 'f'))
    if n == 'torso' and d == 'f':
        c = mez(c, SOM, .55*g_(Y-.05*np.abs(X)/.2, 3.135, .014)*(np.abs(X) > .035)*(np.abs(X) < .22)); c = mez(c, SOM, .25*g_(X, 0, .02)*g_(Y, 3.17, .03)); ca = np.abs(Y-(3.20-.13*(1-(np.abs(X)/.115)**2))) < .006; ca &= np.abs(X) < .115; c[ca] = hx('E9ECF3'); co = (np.abs(X)+np.abs(Y-3.045)*.9) < .018; c[co] = hx('F8FAFF')
        c = mez(c, SOM, .8*(np.hypot(X, (Y-2.50)*.7) < .010))
    if n == 'cabeza': zf = -X if d == 'i' else X if d == 'd' else X*0-1 if d == 'a' else X*0+1; c = mez(c, hx('3E2A20'), np.maximum(np.clip((Y-3.66)/.05, 0, 1), np.maximum(np.clip((.05-zf)/.03, 0, 1), (np.abs(X) > .225)*(d == 'f'))*np.clip((Y-3.40)/.03, 0, 1)))
    if n.startswith('brazo'):                                     # uñas y anillos
        c = np.where((Y < 1.545)[...,None], hx('5E2848'), c)
    return c, np.ones(X.shape, bool)
def tela(c, X, Y, r, pl=1, trama=.02):
    h, w = X.shape; f = ruido(w, h, 14, 40, r)*.07*pl + np.sin(Y*46+ruido(w, h, 30, 26, r)*5+X*6)*.035*pl*(.4+.6*g_(Y, 2.45, .25)) + r.normal(0, trama, (h, w)); return c*(1+f)[...,None]
def pies(n, d, X, Y, r, k):
    b, s = [('F3F0EA','DAD5CC'), ('2C2A2E','ECEAE6'), ('F1EFEA','C9C5BE'), ('141418','2E2E34'), ('17171B','0C0C0E'), ('6E4468','D9B45A')][k]; c = tela(np.ones(X.shape+(3,))*hx(b), X, Y, r, .4); c = np.where((Y < .035)[...,None], hx(s), c)
    if k < 3 and d == 'f': c = np.where(((Y > .07) & (np.sin(Y*190) > .5) & (np.abs(np.abs(X)-.56) < .05))[...,None], hx('FFFFFF' if k != 0 else 'C9C4BA'), c)
    return c, np.ones(X.shape, bool)
PANT = ['9DB5CE', 'BDBAAE', '35415E', '232229', '23252F', '6F4269']
def pantalon(n, d, X, Y, r, k):
    b = hx(PANT[k]); h, w = X.shape; c = np.ones((h,w,3))*b; lado = X if d == 'f' else -X; fuera = (d == n[-1]); s = 1 if n[-1] == 'i' else -1; xx = X*s if d == 'f' else -X*s if d == 'a' else X*0+.3   # xx: distancia al medio del cuerpo
    je = k < 3; f = ruido(w, h, 16, 34, r)*.06 + np.sin(Y*30+ruido(w, h, 26, 30, r)*5)*.05*(g_(Y, 1.15, .16)+g_(Y, .42, .16)+g_(Y, 1.9, .12)*.7); c = c*(1+f+r.normal(0, .028 if je else .012, (h,w)))[...,None]
    if je:
        y_, x_ = np.mgrid[0:h,0:w]; c *= (1+(((x_+y_*2)%4 < 2)*.05-.025))[...,None]; gas = (.20*g_(Y, 1.55, .32)*g_(xx, .30, .12)+.14*g_(Y, 1.12, .12)*g_(xx, .36, .12))*(d in 'fa'); c = mez(c, np.minimum(b*1.35+20, 255), gas); hilo = hx('C9A36A') if k == 2 else b*.72
        if fuera: c = mez(c, b*.62, g_(X, .10 if d == 'd' else -.10+.12, .006)*.0+g_(X, (-.02 if d == 'd' else .10), .007)*.9)
        if d == 'a' : bo = (np.abs(xx-.25) < .11) & (np.abs(Y-2.06) < .12); ma_ = bo & ((np.abs(np.abs(xx-.25)-.105) < .007) | (np.abs(np.abs(Y-2.06)-.115) < .007)); c = np.where(ma_[...,None], hilo, c)
        if d == 'f':
            bol = np.abs(Y-(2.37-.9*np.clip(xx-.16,0,1)**1.0*1.1)) < .008; bol &= (xx > .15) & (xx < .40); c = np.where(bol[...,None], hilo*.9, c); br_ = (np.abs(xx-.035-.02*np.clip((2.15-Y)/.2,0,1)) < .005) & (Y > 2.08) & (Y < 2.38); c = np.where(br_[...,None] & (n[-1] == 'i'), hilo, c)
        c = mez(c, b*.7, .8*(np.abs(Y-.285) < .006))
    if k == 4 and d in 'fa': c = mez(c, b*1.5, .5*g_(xx, .36, .008))
    if k == 5:
        bri = r.random((h,w)); c = np.where((bri < .012)[...,None], hx('F3DCF0'), c); c = mez(c, hx('DDB561'), .95*((np.abs(Y-.245) < .012) | (fuera & (np.abs(X-(-.02 if d == 'd' else .10)) < .009))))
    c = mez(c, b*.55, .8*g_(Y, 2.375, .006)); ci = Y > 2.38; c = np.where(ci[...,None], c*1.04, c)
    if d in 'fa': c = np.where((ci & (np.abs(np.abs(xx)-.17) < .011))[...,None], b*.8, c)
    if d == 'f' and k != 2: he = (np.abs(X) < .028) & (np.abs(Y-2.42) < .022); c = np.where(he[...,None], hx('E6E8EE' if k in (0,3) else 'D9B45A'), c)
    return mez(c, b*.5, .55*np.clip((.26-Y)/.06, 0, 1)), np.ones((h,w), bool)
def remera(n, d, X, Y, r, k):
    """Color y donde hay tela, para el torso y las mangas de cada ropa."""
    h, w = X.shape; man = n.startswith('manga'); wx = X if d == 'f' else -X if d == 'a' else np.full(X.shape, .3 if d == 'i' else -.3); ax = np.abs(wx); um = np.ones((h,w,3))
    if k == 0:
        c = tela(um*hx('E8659B'), X, Y, r, 1.1); cuello = (2.985 if d == 'f' else 3.03)+.32*np.clip((ax-.085)/.075, 0, 1)**1.5; sisa = 2.93+.42*np.clip((.216-ax)/.04, 0, 1); al = (Y < cuello) & (Y < sisa) & (not man) & (Y > 2.425); ri = al & ((Y > cuello-.018) | (Y > sisa-.016)); return np.where(ri[...,None], hx('F7A3C3'), c), al
    if k == 1:
        c = tela(um*hx('252328'), X, Y, r, 1.3); al = (Y > 2.76) if man else (Y > 2.515) & (Y < (3.155+.35*np.clip(ax-.10, 0, 1) if d in 'fa' else 3.16)); ri = al & ((Y < 2.785) if man else (Y > 3.13+.35*np.clip(ax-.10, 0, 1)) | (Y < 2.535)); return np.where(ri[...,None], hx('17161A'), c), al
    if k == 2:
        c = tela(um*hx('212126'), X, Y, r, 1.6, .03); al = (Y > 1.985) if man else Y < 3.225
        if man: c = np.where((Y < 2.06)[...,None], c*(1.25+.25*np.sin(X*230))[...,None], c)
        else:
            if d == 'f':
                z = ax < .011; c = np.where(z[...,None], np.where((np.sin(Y*420) > 0)[...,None], hx('C6CAD4'), hx('5A5D68')), c); co = (np.abs(ax-.062) < .007) & (Y > 2.80) & (Y < 3.15); c = np.where(co[...,None], hx('E4E5EA'), c); bo = (np.abs(ax-(.10+(2.42-Y)*.35)) < .007) & (Y < 2.48) & (Y > 2.22); c = np.where(bo[...,None], hx('0E0E11'), c)
            c = np.where((Y < 2.10)[...,None], c*(1.25+.25*np.sin(X*230))[...,None], c)
        return c, al
    if k == 3:
        c = tela(um*hx('18181F'), X, Y, r, .8); bri = r.random((h,w)); c = np.where((bri < .035)[...,None], hx('DADDF0'), c); c = np.where(((bri > .035) & (bri < .11))[...,None], hx('6E7090'), c); tira = 3.035-.80*wx
        al = (Y > 3.07) & (n[-1] == 'd') if man else (Y > 2.425) & (Y < 2.93+.9*np.clip((.215-wx)/.05, 0, 1)) & (Y < (tira if d in 'fa' else 2.84 if d == 'i' else 3.15)); ri = al & (not man) & (d in 'fa') & (Y > tira-.016); return np.where(ri[...,None], hx('3D3D50'), c), al
    if k == 5:
        c = tela(um*hx('8E5484'), X, Y, r, .8, .015); bri = r.random((h,w)); c = np.where((bri < .02)[...,None], hx('F6E2F4'), c); O = hx('DDB561'); cu_ = 3.10+.5*np.clip(ax-.11, 0, 1) if d in 'fa' else np.full(X.shape, 3.16)
        al = (Y > 1.985) if man else (Y > 2.405) & (Y < cu_); ri = ((Y < 2.012) | (np.abs(Y-2.79) < .009)) if man else (Y > cu_-.018) | (Y < 2.43); c = np.where((ri & al)[...,None], O, c)
        if not man and d == 'f': cz_ = (np.abs(ax*1.0) < (.030-np.abs(Y-2.965)*.9)) | (np.hypot(ax-.013, Y-2.975) < .015); c = np.where((cz_ & (Y > 2.93))[...,None], O, c)
        return c, al
    c = tela(um*hx('2B3A69'), X, Y, r, .9, .012); O = hx('E6BC55'); al = (Y > 1.985) if man else Y < 3.225
    if man: c = np.where((np.abs(Y-2.055) < .010)[...,None], O, c); c = np.where((Y < 2.02)[...,None], hx('F7F5F0'), c)
    else:
        if d == 'f':
            v = np.clip((Y-2.66)*.36, 0, .2); sh = (ax < v) & (Y > 2.66); c = np.where(sh[...,None], tela(um*hx('F8F6F1'), X, Y, r, .5), c); so = (ax >= v) & (ax < v+.045) & (Y > 2.66); c = np.where(so[...,None], c*1.35, c); c = mez(c, hx('141B36'), .9*((np.abs(ax-v-.045) < .004) & (Y > 2.66)) + .8*((ax < .004) & (Y < 2.66)))
            pan = sh & (((ax < .028+(3.05-Y)*.16) & (Y > 2.86) & (Y < 3.06) & (ax > (3.0-Y)*.07-.004)) | (Y > 3.055)); c = np.where(pan[...,None], tela(um*hx('D8343F'), X, Y, r, 1), c)
            for yb in (2.60, 2.44, 2.28): c = np.where((np.hypot(wx-.03, Y-yb) < .014)[...,None], O, c)
            pl = (np.abs(wx-.145) < .052) & (np.abs(Y-2.875) < .019); c = np.where(pl[...,None], O, c); c = np.where((pl & (np.abs(Y-2.875) < .007) & (np.sin(wx*520) > -.2))[...,None], hx('5A4214'), c); bo = (np.abs(ax-.17) < .065) & (np.abs(Y-2.33) < .008); c = np.where(bo[...,None], hx('18203E'), c)
        else: c = np.where((Y > 3.17)[...,None], hx('F7F5F0'), c)
        c = np.where((np.abs(Y-2.055) < .007)[...,None], O, c)
    return c, al
OSC, MED, CLA = hx('50382B'), hx('7B5740'), hx('B98F68')
def cabello(n, d, X, Y, r):
    h, w = X.shape; th = {'f': np.arcsin(np.clip(X/.335, -1, 1)), 'a': np.pi-np.arcsin(np.clip(-X/.335, -1, 1)), 'i': np.pi/2+np.arcsin(np.clip(X/.37, -1, 1)), 'd': -np.pi/2+np.arcsin(np.clip(X/.37, -1, 1))}[d]; th = (th+np.pi)%(2*np.pi)-np.pi
    R0 = np.random.default_rng(7); tono = R0.random(900); tono = (tono+np.roll(tono,1)+np.roll(tono,2)*.6)/2.6; gr_ = R0.random(160); i = ((th+np.pi)/(2*np.pi)*898).astype(int); m = .55*tono[i]+.45*gr_[(i//6)]; c = mez(np.ones((h,w,3))*OSC, MED, np.clip(m*1.5-.15, 0, 1))
    luz = g_(Y, 3.80+.02*np.sin(th*9)+.03*(tono[i]-.5), .045)*.62 + g_(Y, 3.35, .07)*.20*(np.abs(th) > .9); c = mez(c, CLA, np.clip(luz*(.5+.9*m), 0, 1)); c *= (1-.28*np.clip((3.38-Y)/.28, 0, 1))[...,None]; c *= np.where(R0.random(900)[i] < .10, .72, 1)[...,None]
    pu = R0.random(900)[i]; pg = R0.random(160)[i//6]; at = np.abs(th)
    if n == 'flequillo': al = (Y > 3.675+.022*pu*pg+.02*pg-.030*np.clip((at-.55)/.5, 0, 1)) & (at < 1.08)
    else:
        ab = .86-.16*np.clip((3.66-Y)/.5, 0, 1); al = Y > 3.115+.05*pu*pg+(.03 if n == 'capa' else 0); al &= ~((at < ab+.03*(pg-.5)) & (Y < 3.74))
        if n == 'capa': al &= (gr_[(i//6)] > .42) & (at > ab+.05)
    return c, al
l_ = np.asarray(ch['img'].convert('L').resize((PEL,PEL), Image.LANCZOS), float); l_ = np.clip((l_-np.percentile(l_,4))/(np.percentile(l_,97)-np.percentile(l_,4)), 0, 1); PELO_ = np.clip(mez(mez(np.ones((PEL,PEL,3))*hx('3E2A20'), hx('6E4C38'), np.clip(l_*1.35, 0, 1)), hx('A47C58'), np.clip(l_**1.5*1.5-.75, 0, .7)), 0, 255)
CARAS = [np.asarray(rostro.cara(k).convert('RGB').resize((CARA,CARA), Image.LANCZOS)) if False else np.asarray(rostro.cara(k, CARA).convert('RGB')) for k in range(6)]
def textura(k):
    o = np.zeros((T,T,4), 'uint8')
    for j, c in enumerate(CH):
        if c.get('rostro'): continue
        n = c['q']['n']; w, h = c['wh']; x0, y0 = c['xy']; r = np.random.default_rng(1000+j)
        if c['pelo']: o[y0:y0+h, x0:x0+w, :3] = PELO_; o[y0:y0+h, x0:x0+w, 3] = 255; continue
        if not c['z']: o[y0:y0+h, x0:x0+w] = (*hx(CHICAS[n]), 255); continue
        X = c['o'][0]+(np.arange(w)+.5-2)/c['z']; Y = c['o'][1]-(np.arange(h)+.5-2)/c['z']; X, Y = np.meshgrid(X, Y); d = c['d']
        if n in ('torso','cabeza') or n.startswith('brazo'): q = piel(n, d, X, Y, r)
        elif n.startswith('pie'): q = pies(n, d, X, Y, r, k)
        elif n.startswith('pant'): q = pantalon(n, d, X, Y, r, k)
        elif n in ('pelo','flequillo','capa'): q = cabello(n, d, X, Y, r)
        elif n == 'capucha': q = (tela(np.ones(X.shape+(3,))*hx('29292F'), X, Y, r, 1.5, .03), np.full(X.shape, k == 2))
        elif n == 'saco': c2, a2 = remera('saco', d, X, Y, r, k); q = (c2, a2 & (k in (2,4)))
        else:
            q = remera(n, d, X, Y, r, k)
            if k == 1 and n == 'tela' and d == 'f':
                S = 6; B = Image.new('RGBA', (w*S, h*S)); dd = ImageDraw.Draw(B); ax = lambda x, y: ((x-c['o'][0])*c['z']*S+2*S, (c['o'][1]-y)*c['z']*S+2*S)
                for a, b in ((-.115,2.755),(0,2.785),(.115,2.755)): frutilla(dd, *ax(a,b), .0125*c['z']*S)
                dd.line([ax(-.16+.32*t, 2.93+.016*np.sin(t*34)*(1+.5*np.sin(t*9))) for t in np.linspace(0,1,160)], fill=(238,120,128,255), width=int(S*1.1)); B = np.asarray(B.resize((w,h), Image.LANCZOS), float); q = (mez(q[0], B[...,:3], B[...,3]/255), q[1])
        col, al = q; o[y0:y0+h, x0:x0+w, :3] = np.clip(col, 0, 255); o[y0:y0+h, x0:x0+w, 3] = np.where(al, 255, 0)
    for i in range(6): o[FIL:FIL+CARA, i*CARA:(i+1)*CARA, :3] = CARAS[i]; o[FIL:FIL+CARA, i*CARA:(i+1)*CARA, 3] = 255
    return o
def frutilla(d, x, y, e):
    d.polygon([(x-3.6*e,y-2*e),(x+3.6*e,y-2*e),(x+3.3*e,y+1.2*e),(x+1.4*e,y+4*e),(x,y+5*e),(x-1.4*e,y+4*e),(x-3.3*e,y+1.2*e)], fill=(206,38,50,255)); d.ellipse((x-2.6*e,y-1.8*e,x-.4*e,y+1.2*e), fill=(236,84,88,255))
    for sx, sy in ((-1.8,.2),(0,-.3),(1.8,.2),(-.9,1.9),(.9,1.9),(0,3.5)): d.ellipse((x+sx*e-.32*e,y+sy*e-.45*e,x+sx*e+.32*e,y+sy*e+.45*e), fill=(250,214,140,255))
    for a in (-3.2,-1.6,0,1.6,3.2): d.polygon([(x-.9*e,y-2.3*e),(x+.9*e,y-2.3*e),(x+a*e,y-.6*e-abs(a)*.35*e)], fill=(70,140,66,255))
TEX = [textura(k) for k in range(6)]
# ---- que triangulos hacen falta con cada ropa: se sacan los transparentes y la piel que queda tapada
def opaco(tri):
    b = np.array([[1,0,0],[0,1,0],[0,0,1],[.5,.5,0],[0,.5,.5],[.5,0,.5],[1/3,1/3,1/3]]); uv = np.einsum('bk,tkd->tbd', b, V['uv'][tri])*T; i = np.clip(uv.astype(int), 0, T-1); return np.stack([t[i[...,1], i[...,0], 3] > 0 for t in TEX], 1)   # t,ropa,muestra
mask = {id(c): np.full(len(c['t']), 63) for c in CH}; lleno = {}
for c in CH:
    n = c['q']['n']
    if n in ('tallo','petalo','centro'): mask[id(c)][:] = 64; continue
    if n == 'nudo': mask[id(c)][:] = 16; continue
    op = opaco(c['tri']); hay = op.any(2); mask[id(c)] = (hay*(1 << np.arange(6))).sum(1)
    if c['q']['casco'] is not None:
        base, orden, idx = c['q']['casco']; L = lleno.setdefault(base, {}); [L.__setitem__(int(orden[idx[t]]), op[i].all(1)) for i, t in enumerate(c['t'])]
for c in CH:
    L = lleno.get(c['q']['n'])
    if L: mask[id(c)] = np.array([int(m) & ~sum(1 << r for r in range(6) if int(t) in L and L[int(t)][r]) for m, t in zip(mask[id(c)], c['t'])])
# ---- guardar
TR_ = np.concatenate([c['tri'] for c in CH]); MA = np.concatenate([mask[id(c)] for c in CH]); k = MA > 0; TR_, MA = TR_[k], MA[k]; us, r = np.unique(TR_, return_inverse=True); TR_ = r.reshape(-1,3); V = {a: b[us] for a, b in V.items()}
cab_ = np.clip((V['p'][:,1]-3.75)/.1, 0, 1)*V['liso']; V['n'] = V['n']+np.stack([cab_*0, .75*cab_, cab_*0], 1); V['n'] /= np.linalg.norm(V['n'], axis=1, keepdims=True)   # la luz del juego viene de arriba: asi la cara no queda oscura
V['n'] = np.nan_to_num(V['n'], nan=0); P = V['p'].copy(); P[:,2] += .07; P = P*K; W = V['w']; i3 = np.argsort(-W, 1)[:,:3]; w3 = np.take_along_axis(W, i3, 1); w3 /= w3.sum(1, keepdims=True); w3 = np.round(w3*255).astype(int); w3[:,0] += 255-w3.sum(1)
with open(AS+'/agostina.bin', 'wb') as f:
    f.write(struct.pack('>ii', len(P), len(TR_)))
    f.write(P.astype('>f4').tobytes()); f.write((V['n']*127).round().astype('i1').tobytes()); f.write(V['uv'].astype('>f4').tobytes()); f.write(i3.astype('u1').tobytes()); f.write(w3.astype('u1').tobytes()); f.write(V['cara'].astype('u1').tobytes()); f.write(TR_.astype('>u2').tobytes()); f.write(MA.astype('u1').tobytes())
for k, t in enumerate(TEX): Image.fromarray(t).save(AS+f'/textures/entity/ropa_{k}.png', optimize=True)
print('ejes', {n: ((HA[h]+[0,0,.07])*K).round(2).tolist() for n, h in dict(torso='DEF-spine', cuello='DEF-spine.004', hombro='DEF-upper_arm.L', codo='DEF-forearm.L', cadera='DEF-thigh.L', rodilla='DEF-shin.L').items()}, 'flor', ((ma+[0,0,.07])*K).round(2), 'alto', P[:,1].min(), P[:,1].max()); print('puntos', len(P), 'triangulos', len(TR_), 'por ropa', [int(((MA >> k) & 1).sum()) for k in range(6)]); assert len(P) < 65536
