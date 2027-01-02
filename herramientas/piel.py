"""Arma la figura (figura.txt) y pinta las texturas de Agostina: una por cada ropa. 2 pixeles de textura por pixel de Minecraft."""
import random, os, sys
import numpy as np
from PIL import Image, ImageDraw
AS = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../common/src/main/resources/assets/agostina')
# nombre, hueso, x0 y0 z0 x1 y1 z1 (en pixeles; frente = +z; su derecha = -x), ancho alto fondo en la textura
CAJAS = []
def caja(n, h, a, b, t): CAJAS.append([n, h, *a, *b, *t])
def infla(a, b, k, ky=None): ky = k if ky is None else ky; return (a[0]-k, a[1]-ky, a[2]-k), (b[0]+k, b[1]+ky, b[2]+k)
caja('cabeza', 'cabeza', (-4,24,-4), (4,32,4), (16,16,16))
caja('pelo', 'cabeza', (-4.4,24,-4.4), (4.4,32.5,4.3), (54,51,54))
caja('flequillo', 'cabeza', (-4.45,29.05,4.25), (4.45,32.3,4.8), (54,21,3))
caja('mechon_d', 'mechon_d', (-5,22.3,-2.2), (-4.3,32,4.1), (4,57,36))
caja('mechon_i', 'mechon_i', (4.3,22.3,-2.2), (5,32,4.1), (4,57,36))
caja('atras', 'pelo_atras', (-4.85,22,-5.2), (4.85,32.2,-2.1), (60,60,18))
caja('aro_d', 'mechon_d', (-5.2,21.3,.2), (-5.0,23.4,2.2), (1,5,4))
caja('aro_i', 'mechon_i', (5.0,21.3,.2), (5.2,23.4,2.2), (1,5,4))
caja('cuerpo', 'torso', (-4,12,-2), (4,24,2), (16,24,8))
caja('ropa', 'torso', (-4.25,11.7,-2.25), (4.25,24.15,2.25), (16,24,8))
caja('capucha', 'torso', (-3.7,21.6,-4), (3.7,25,-2.2), (14,6,4))
caja('pañuelo', 'torso', (-1.5,20.4,2.25), (1.5,23.6,2.85), (6,7,1))
for l, s in (('d', -1), ('i', 1)):
    x0, x1 = sorted((4*s, 7*s)); k0, k1 = sorted((0, 4*s))
    caja('brazo_'+l, 'brazo_'+l, (x0,18,-2), (x1,24,2), (6,12,8)); caja('mano_'+l, 'antebrazo_'+l, (x0,12,-2), (x1,18,2), (6,12,8))
    caja('manga_'+l, 'brazo_'+l, *infla((x0,18,-2), (x1,24,2), .27, .15), (6,12,8)); caja('puño_'+l, 'antebrazo_'+l, *infla((x0,12,-2), (x1,18,2), .27, .0), (6,12,8))
    caja('pierna_'+l, 'pierna_'+l, (k0,6,-2), (k1,12,2), (8,12,8)); caja('pie_'+l, 'canilla_'+l, (k0,0,-2), (k1,6,2), (8,12,8))
    e = -.01 if s > 0 else 0
    caja('jean_'+l, 'pierna_'+l, (k0-(.3 if s<0 else 0),5.9,-2.3+e), (k1+(.3 if s>0 else 0),12.1,2.3-e), (8,12,8))
    caja('bota_'+l, 'canilla_'+l, (k0-(.55 if s<0 else -.02),1,-2.6+e), (k1+(.55 if s>0 else -.02),6.15,2.6-e), (8,10,8))
caja('tallo', 'flor', (-5.7,11.6,1.6), (-5.3,12,5.6), (1,1,8))
caja('petalos', 'flor', (-6.6,10.7,5.3), (-4.4,12.9,6.6), (6,6,3))
# reparte las cajas en la textura
T = 512; CARA = 64; orden = sorted(CAJAS, key=lambda c: -(c[9]+c[10])); x = y = fila = 0
for c in orden:
    w, h = 2*(c[8]+c[10]), c[9]+c[10]
    if x + w > T: x, y, fila = 0, y + fila, 0
    c += [x, y]; x += w; fila = max(fila, h)
CARAS = y + fila
# la textura final: la ropa y la piel se pasan a 3 veces mas detalle
PELUDAS = ('pelo', 'flequillo', 'mechon_d', 'mechon_i', 'atras'); G = 1024; ALTA = {}; x = y = fila = 0
def por(c): return 1 if c[0] in PELUDAS else 3
for c in sorted(CAJAS, key=lambda c: -(c[9]+c[10])*por(c)):
    k = por(c); w, h = 2*(c[8]+c[10])*k, (c[9]+c[10])*k
    if x + w > G: x, y, fila = 0, y + fila, 0
    ALTA[c[0]] = (x, y, k); x += w; fila = max(fila, h)
CARAS_ALTA = y + fila; assert CARAS + CARA <= T and CARAS_ALTA + CARA <= G, (CARAS, CARAS_ALTA)
with open(AS + '/figura.txt', 'w', encoding='utf-8') as f:
    f.write('# caja hueso x0 y0 z0 x1 y1 z1 ancho alto fondo u v. Lo escribe herramientas/piel.py\ncaras %d\n' % CARAS_ALTA)
    for c in CAJAS: u, v, k = ALTA[c[0]]; f.write(' '.join(str(round(q, 3)) for q in c[2:8]).join((c[0]+' '+c[1]+' ', ' ')) + ' '.join(map(str, (c[8]*k, c[9]*k, c[10]*k, u, v))) + '\n')
C = {c[0]: c for c in CAJAS}

def hx(s): return tuple(int(s[i:i+2], 16) for i in (0, 2, 4))
def mez(a, b, k): return tuple(round(a[i]+(b[i]-a[i])*k) for i in range(3))
def luz(c, k): return tuple(max(0, min(255, round(v*k))) for v in c)
PIEL, SOMBRA, RUBOR = hx('F0C9AE'), hx('D9A58A'), hx('E8908A')
LADOS = ('der','frente','izq','atras')
PELO = [hx('4A3226'), hx('5E4131'), hx('74523C'), hx('8E694B'), hx('B48F69')]
R = random.Random(20)

class Lienzo:
    def __init__(s): s.i = Image.new('RGBA', (T, T), (0,0,0,0)); s.p = s.i.load()
    def cara(s, n, f):
        """Esquina y tamaño de una cara de la caja: frente, atras, der, izq, arriba, abajo."""
        c = C[n]; w, h, d, u, v = c[8:13]
        return {'der': (u, v+d, d, h), 'frente': (u+d, v+d, w, h), 'izq': (u+d+w, v+d, d, h), 'atras': (u+2*d+w, v+d, w, h), 'arriba': (u+d, v, w, d), 'abajo': (u+d+w, v, w, d)}[f]
    def px(s, n, f, x, y, c, a=255):
        X, Y, w, h = s.cara(n, f)
        if 0 <= x < w and 0 <= y < h: s.p[X+x, Y+y] = (*c, a) if a else (0,0,0,0)
    def pinta(s, n, fn, caras=('der','frente','izq','atras','arriba','abajo')):
        for f in caras:
            X, Y, w, h = s.cara(n, f)
            for y in range(h):
                for x in range(w):
                    c = fn(f, x, y, w, h)
                    if c is not None: s.p[X+x, Y+y] = (*c, 255)
    def borra(s, n): s.pinta(n, lambda *a: None); [s._b(n, f) for f in ('der','frente','izq','atras','arriba','abajo')]
    def _b(s, n, f):
        X, Y, w, h = s.cara(n, f)
        for y in range(h):
            for x in range(w): s.p[X+x, Y+y] = (0,0,0,0)

def piel(f, x, y, w, h): return luz(PIEL, {'frente':1,'izq':.97,'der':.97,'atras':.95,'arriba':1,'abajo':.9}[f] * (1+R.uniform(-.012,.012)))
def mechones(w, h, semilla, arriba=None, brillo=(.16,.34), punta=0):
    """Pelo lacio en detalle: cada columna es un mechon con su tono, y una franja de luz lo cruza. punta: cuanto se deshilacha abajo."""
    r = np.random.default_rng(semilla); tono = np.repeat(r.random(w//3+2), 3)[:w]*.6 + r.random(w)*.4; y = np.arange(h)[:,None]/max(1,h-1); a = np.array(PELO, float); ruido = np.cumsum(r.normal(0,.05,(h,w)), 0); ruido -= ruido.mean(0)
    k = np.clip(tono[None,:] + ruido*.5, 0, 1)[...,None]; c = a[1]*(1-k) + a[3]*k*.75 + a[2]*k*.25
    b = np.exp(-((y - (brillo[0]+brillo[1])/2 - (r.random(w)[None,:]-.5)*.09)/((brillo[1]-brillo[0])/2))**2) * (.28+.42*r.random(w))[None,:]; c = c*(1-b[...,None]) + np.array([196,160,122.])*b[...,None]
    surco = (r.random(w) < .13)[None,:,None]; c = np.where(surco, c*.74, c); c = c*(1 - .3*np.clip((y-.5)*2, 0, 1)[...,None]); largo = h - (r.random(w)**2*punta).astype(int) - (np.repeat(r.random(w//4+2),4)[:w]*punta*.6).astype(int); o = np.zeros((h,w,4), 'uint8'); o[...,:3] = np.clip(c,0,255); o[...,3] = np.where(np.arange(h)[:,None] < largo[None,:], 255, 0); return o
import rostro as dibujo
ROSTROS = [dibujo.cara(k) for k in range(6)]
def base():
    g = Lienzo(); R.seed(20)
    for n in ('cabeza','cuerpo','brazo_d','brazo_i','mano_d','mano_i','pierna_d','pierna_i','pie_d','pie_i'): g.pinta(n, piel)
    for n in ('cuerpo',):                                    # clavículas y cuello
        for x in (3,4,5,10,11,12): g.px(n, 'frente', x, 2, mez(PIEL, SOMBRA, .45))
    for k in range(6): g.i.paste(ROSTROS[k], (CARA*k, CARAS))
    for n in ('mano_d','mano_i','brazo_d','brazo_i'): g.pinta(n, lambda f,x,y,w,h: mez(PIEL, SOMBRA, .7), ('arriba','abajo'))
    # uñas oscuras y anillos
    for l in 'di':
        for x in range(0, 6, 2): g.px('mano_'+l, 'frente', x, 11, hx('5A2A48'))
        for f in ('frente','der','izq','atras'):
            for x in range(8): g.px('mano_'+l, f, x, 9, mez(PIEL, SOMBRA, .18))
        g.px('mano_'+l, 'frente', 1, 9, hx('DDE1E8')); g.px('mano_'+l, 'frente', 3, 9, hx('C9CED8'))
    # pelo: carré con flequillo recto
    def pega(n, f, o): X, Y, w, h = g.cara(n, f); g.i.paste(Image.fromarray(o), (X, Y))
    pega('pelo', 'atras', mechones(54, 51, 1)); pega('pelo', 'arriba', mechones(54, 54, 5, brillo=(.7,.95)))
    for lado, sem in (('der', 2), ('izq', 3)):
        o = mechones(54, 51, sem); y, x = np.mgrid[0:51,0:54]; z = x if lado == 'der' else 53-x; o[(z >= 46-np.clip(y-18,0,10)*.6) & (y > 15), 3] = 0; pega('pelo', lado, o)
    o = mechones(54, 51, 4, brillo=(.1,.24)); y, x = np.mgrid[0:51,0:54]; b = np.minimum(x, 53-x); o[(y > 15) & (b > 4.6-np.clip(y-24,0,30)*.13), 3] = 0; pega('pelo', 'frente', o)
    pega('flequillo', 'frente', mechones(54, 21, 9, brillo=(.3,.62), punta=3)); pega('flequillo', 'arriba', mechones(54, 3, 5)); pega('flequillo', 'der', mechones(3, 21, 6)); pega('flequillo', 'izq', mechones(3, 21, 7)); pega('flequillo', 'abajo', mechones(54, 3, 8, brillo=(5,6))//2+np.array([0,0,0,128],'uint8'))
    for n, sem in (('mechon_d', 20), ('mechon_i', 30)):
        for f in LADOS + ('arriba',): X, Y, w, h = g.cara(n, f); pega(n, f, mechones(w, h, sem+hash_(f), punta=7 if f in ('der','izq') else 3))
    for f in LADOS + ('arriba',): X, Y, w, h = g.cara('atras', f); pega('atras', f, mechones(w, h, 40+hash_(f), punta=7))
    for n in ('aro_d','aro_i'):                              # aros de plata
        for f in ('der','izq'):
            for x in range(4):
                for y in range(5):
                    if (x in (0,3) and 0 < y < 4) or (y in (0,4) and x in (1,2)): g.px(n, f, x, y, hx('EEF0F5') if y < 3 else hx('B9BECB'))
    g.pinta('tallo', lambda *a: hx('3E8A34')); g.pinta('petalos', lambda f,x,y,w,h: hx('3A2018') if f == 'izq_' else luz(hx('E0323A'), .85 + .3*R.random()))
    for x in (2,3):
        for y in (2,3): g.px('petalos', 'frente', x, y, hx('F7D24A'))
    return g
def hash_(f): return {'der':1,'izq':2,'frente':3,'atras':4,'arriba':5,'abajo':6}[f]
def tela(c, ruido=.05): return lambda f,x,y,w,h: luz(c, (1 if f != 'abajo' else .8) * (1+R.uniform(-ruido, ruido)))
def jean(c, costura):
    def q(f,x,y,w,h):
        k = 1 + R.uniform(-.05,.05)
        if f in ('der','izq') and x == w//2: return luz(costura, k)
        if f == 'frente' and 2 <= x <= 5: k *= 1.07                     # gastado al medio
        return luz(c, k)
    return q
def pantalon(g, fn, ancho=True, pie=None, suela=None):
    for l in 'di':
        g.pinta('pierna_'+l, fn); g.pinta('pie_'+l, fn)
        if ancho: g.pinta('jean_'+l, fn); g.pinta('bota_'+l, fn)
        if pie:
            g.pinta('pie_'+l, lambda f,x,y,w,h: None if f == 'arriba' or (f != 'abajo' and y < 8) else (suela if f == 'abajo' or y >= 11 else luz(pie, 1+R.uniform(-.05,.05))))
def cintura(g, c, hebilla=None):
    for f in LADOS:
        for x in range(16):
            for y in (22, 23): g.px('cuerpo', f, x, y, luz(c, .9 if y == 23 else 1))
    if hebilla: g.px('cuerpo','frente',7,22,hebilla); g.px('cuerpo','frente',8,22,hebilla)
def cadenita(g, n='cuerpo'):
    for x, y in ((5,0),(6,1),(7,2),(8,2),(9,1),(10,0)): g.px(n, 'frente', x, y, hx('DDE0E8'))
    g.px(n, 'frente', 7, 3, hx('F4F6FB')); g.px(n, 'frente', 8, 3, hx('F4F6FB'))

def rosa():
    g = base(); J = hx('9DB3C9'); R.seed(1); pantalon(g, jean(J, hx('7F97B0')), pie=hx('F4F1EC'), suela=hx('D9D4CC'))
    t = tela(hx('E5649A'), .04)
    g.pinta('cuerpo', lambda f,x,y,w,h: None if f == 'arriba' or y < (4 if f == 'frente' and 4 <= x <= 11 else 2 if f in ('frente','atras') and 3 <= x <= 12 else 0) else luz(t(f,x,y,w,h), .9 if (x+y//3) % 5 == 0 and y > 15 else 1)); cintura(g, J, hx('E8EAF0')); cadenita(g)
    for x in range(4, 12): g.px('cuerpo','frente',x,4,hx('F08FB6'))
    return g
def frutillas():
    g = base(); J = hx('B9B7AC'); R.seed(2); pantalon(g, jean(J, hx('97958A')), pie=hx('2E2C30'), suela=hx('E8E6E2')); t = tela(hx('232126'), .08)
    g.pinta('cuerpo', lambda f,x,y,w,h: None if f == 'arriba' or y > 20 or y < (2 if f in ('frente','atras') and 4 <= x <= 11 else 0) else t(f,x,y,w,h)); cintura(g, J, hx('C9A24A'))
    for l in 'di': g.pinta('manga_'+l, lambda f,x,y,w,h: t(f,x,y,w,h) if y < 9 or f == 'arriba' else None, LADOS+('arriba',))
    cadenita(g); return g
def buzo():
    g = base(); R.seed(3); J = hx('35405A'); pantalon(g, jean(J, hx('27304A')), pie=hx('F0EEEA'), suela=hx('C9C5BE')); t = tela(hx('1E1E22'), .1)
    g.pinta('cuerpo', t); g.pinta('ropa', lambda f,x,y,w,h: None if f == 'arriba' and 5 <= x <= 10 and y > 1 else luz(t(f,x,y,w,h), 1.35 if y >= 22 and f != 'arriba' else 1)); g.pinta('capucha', lambda f,x,y,w,h: luz(hx('2A2A30'), 1+R.uniform(-.1,.1)))
    for l in 'di': g.pinta('manga_'+l, t); g.pinta('puño_'+l, lambda f,x,y,w,h: None if f in ('arriba','abajo') or y > 9 else luz(t(f,x,y,w,h), 1.35 if y > 7 else 1))
    for y in range(4, 24): g.px('ropa','frente',7 if y % 2 else 8,y,hx('B8BCC8')); g.px('ropa','frente',8 if y % 2 else 7,y,hx('4A4C55'))
    for x in (5, 10):
        for y in range(2, 8): g.px('ropa','frente',x,y,hx('D9DADF'))
    for x in (*range(2,6), *range(10,14)): g.px('ropa','frente',x,16,hx('0F0F12'))
    return g
def brillos():
    g = base(); R.seed(4); J = hx('26242C'); pantalon(g, tela(J, .06), pie=hx('111114'), suela=hx('3A3A40'))
    def t(f,x,y,w,h):
        if f in ('arriba','abajo'): return None
        borde = {'frente': x*.55-1, 'atras': (15-x)*.55-1, 'der': -9, 'izq': 7.5}[f]
        if y < borde: return None
        return hx('C9CCE0') if R.random() < .07 else hx('6A6C88') if R.random() < .1 else luz(hx('17171E'), 1+R.uniform(-.1,.1))
    g.pinta('cuerpo', t); cintura(g, hx('1B1A20')); cadenita(g)
    for x in range(16):
        y = max(0, int(x*.55-1)+1); g.px('cuerpo','frente',x,y,hx('3A3A4A'))
    return g
def recepcion():
    g = base(); R.seed(5); N = hx('2C3A66'); O = hx('E3B84E'); pantalon(g, tela(hx('22242E'), .05), pie=hx('18181C'), suela=hx('0C0C0E')); t = tela(N, .04)
    g.pinta('cuerpo', tela(hx('F7F5F0'), .02)); g.pinta('ropa', lambda f,x,y,w,h: None if (f == 'frente' and y < 11 and abs(x-7.5) < (11-y)*.42+.6) or (f == 'arriba' and 5 <= x <= 10 and y > 2) else t(f,x,y,w,h))
    for y in range(0, 12):                                    # solapas
        for s in (-1, 1): x = round(7.5+s*((11-y)*.42+1.2)); g.px('ropa','frente',x,y,luz(N, 1.45))
    for y in (13, 17, 21): g.px('ropa','frente',8,y,O)
    for x in range(1, 5): g.px('ropa','frente',16-x-1,8,O); g.px('ropa','frente',16-x-1,9,hx('F4D98A') if x % 2 else hx('7A5A1A'))   # cartelito con el nombre
    for f in LADOS:
        for x in range(16): g.px('ropa',f,x,23,O)
    for l in 'di':
        g.pinta('manga_'+l, t); g.pinta('puño_'+l, lambda f,x,y,w,h: None if f in ('arriba','abajo') or y > 8 else O if y == 7 else hx('F7F5F0') if y == 8 else t(f,x,y,w,h))
    P = hx('D8343F')
    g.pinta('pañuelo', lambda f,x,y,w,h: luz(P, 1+R.uniform(-.08,.08)))
    for x, y in ((0,0),(5,0),(2,1),(3,1),(0,3),(5,3),(0,4),(5,4),(0,5),(5,5),(0,6),(1,6),(4,6),(5,6),(1,5),(4,5)):
        if y == 1: g.px('pañuelo','frente',x,y,hx('F0686E'))
        elif y: g.px('pañuelo','frente',x,y,P,0); g.px('pañuelo','atras',5-x,y,P,0)
    for f in ('der','izq','abajo'): g._b('pañuelo', f)
    return g
def suave_ruido(w, h, cx, cy, r):
    """Manchas suaves: pliegues de la tela."""
    a = Image.fromarray((r.random((max(2,h//cy+2), max(2,w//cx+2)))*255).astype('uint8')).resize((w, h), Image.BICUBIC); return np.asarray(a, float)/127.5-1
def detalle(n, f, a, trama, r):
    """Pliegues, trama, costuras y sombras para una cara ya agrandada. Lo que es piel queda liso."""
    h, w = a.shape[:2]; c = a[...,:3].astype(float); piel_ = np.abs(c-np.array(PIEL)).sum(-1) < 95; y, x = np.mgrid[0:h,0:w]; X = x/max(1,w-1); Y = y/max(1,h-1)
    borde = 1-.17*np.exp(-np.minimum(X,1-X)*w/3.2)*(w > 8) if f in LADOS else np.ones((h,w)); k = borde.copy()
    if f in LADOS:
        pl = suave_ruido(w, h, 9, 22, r)*.07 + np.sin((y*.55+suave_ruido(w,h,10,12,r)*7+(x-w/2)*.16)*.5)*.05*np.clip(1-np.abs(Y-(.9 if n[:4] in ('bota','jean') else .78))*2.6,0,1)*2
        te = (((x+y*2)%4 < 2)*.07-.035) if trama == 'jean' else (((x+y)%2)*.035-.017); k = k*np.where(piel_, 1+suave_ruido(w,h,14,16,r)*.02, 1+pl+te+r.normal(0,.014,(h,w)))
        if n in ('cuerpo','ropa') and f in ('frente','atras'):
            cintura_ = np.exp(-((Y-.56)/.2)**2); k *= 1-.10*cintura_*np.abs(X-.5)*2
            if f == 'atras': k *= 1-.07*np.exp(-((X-.5)*w/2.2)**2)
        if n.startswith(('brazo','mano')): k *= 1-.10*np.abs(X-.5)**2*4
        if n.startswith('bota'): k *= 1-.18*np.clip((Y-.86)*7,0,1)*(~piel_)
    o = a.copy(); o[...,:3] = np.clip(c*k[...,None], 0, 255); return o
def frutilla(d, x, y, e):
    d.polygon([(x-3.6*e,y-2*e),(x+3.6*e,y-2*e),(x+3.3*e,y+1.2*e),(x+1.4*e,y+4*e),(x,y+5*e),(x-1.4*e,y+4*e),(x-3.3*e,y+1.2*e)], fill=(206,38,50,255)); d.ellipse((x-2.6*e,y-1.8*e,x-.4*e,y+1.2*e), fill=(236,84,88,255))
    for sx, sy in ((-1.8,.2),(0,-.3),(1.8,.2),(-.9,1.9),(.9,1.9),(0,3.5)): d.ellipse((x+sx*e-.32*e,y+sy*e-.45*e,x+sx*e+.32*e,y+sy*e+.45*e), fill=(250,214,140,255))
    for a in (-3.2,-1.6,0,1.6,3.2): d.polygon([(x-.9*e,y-2.3*e),(x+.9*e,y-2.3*e),(x+a*e,y-.6*e-abs(a)*.35*e)], fill=(70,140,66,255))
    d.line((x,y-2.4*e,x+.8*e,y-4*e), fill=(60,120,58,255), width=max(1,round(.7*e)))
def alta(g, k):
    """Pasa lo pintado a la textura grande, con detalle."""
    o = Image.new('RGBA', (G, G), (0,0,0,0)); r = np.random.default_rng(50+k); trama = {0:'jean',1:'jean',2:'jean'}.get(k, '')
    for c in CAJAS:
        n = c[0]; U, V, z = ALTA[n]; w, h, d = c[8:11]
        for f, (a, b) in {'der': (0, d), 'frente': (d, d), 'izq': (d+w, d), 'atras': (2*d+w, d), 'arriba': (d, 0), 'abajo': (d+w, 0)}.items():
            X, Y, fw, fh = g.cara(n, f); q = g.i.crop((X, Y, X+fw, Y+fh))
            if z > 1:
                m = np.asarray(q); al = m[...,3] > 0
                if al.any() and not al.all():                                           # rellena lo transparente para que el borde no se ensucie
                    p = m.copy(); p[~al,:3] = m[al][:,:3].mean(0); q = Image.fromarray(p)
                t = (fw*z, fh*z); A = np.asarray(q.convert('RGB').resize(t, Image.BICUBIC)); L = np.asarray(Image.fromarray((al*255).astype('uint8')).resize(t, Image.BICUBIC)); m = np.dstack([A, np.where(L > 127, 255, 0).astype('uint8')])
                if n not in ('aro_d','aro_i','tallo','petalos'): m = detalle(n, f, m, trama if n.startswith(('pierna','pie','jean','bota')) else '', r)
                q = Image.fromarray(m.astype('uint8'))
                if k == 1 and n == 'cuerpo' and f == 'frente':
                    B = Image.new('RGBA', (fw*z*6, fh*z*6)); dd = ImageDraw.Draw(B); [frutilla(dd, x*6, y*6, 1.15*6) for x, y in ((12,37),(24,33),(36,37))]
                    pts = [(9+i*.5, 22+2.2*np.sin(i*1.05)*(1-.3*np.sin(i*.4))) for i in range(61)]; dd.line([(a*6,b*6) for a,b in pts], fill=(238,120,128,255), width=6); q.alpha_composite(B.resize(q.size, Image.LANCZOS))
            o.paste(q, (U+a*z, V+b*z))
    for i in range(6): o.paste(ROSTROS[i], (CARA*i, CARAS_ALTA))
    return o
ROPAS = [rosa, frutillas, buzo, brillos, recepcion]
if __name__ == '__main__':
    for k, r in enumerate(ROPAS): alta(r(), k).save(f'{AS}/textures/entity/ropa_{k}.png', optimize=True)
    print('caras en', CARAS_ALTA)
