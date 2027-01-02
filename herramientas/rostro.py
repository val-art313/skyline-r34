"""La cara de Agostina dibujada a mano en 64x64: se pinta 16 veces mas grande y se achica. Medidas en pixeles de 64."""
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
Z = 16; N = 64*Z
def hx(s): return np.array([int(s[i:i+2], 16) for i in (0,2,4)], float)
def bez(*p, n=40):
    t = np.linspace(0,1,n)[:,None]; p = [np.array(q, float) for q in p]
    while len(p) > 1: p = [a*(1-t)+b*t for a, b in zip(p, p[1:])]
    return [tuple(q) for q in np.broadcast_to(p[0], (n,2))]
class Papel:
    def __init__(s, c): s.a = np.ones((N,N,3))*c
    def masc(s, f, blur=0):
        m = Image.new('L', (N,N), 0); f(ImageDraw.Draw(m)); m = m.filter(ImageFilter.GaussianBlur(blur*Z)) if blur else m; return np.asarray(m, float)[...,None]/255
    def pon(s, m, c, k=1.0): m = m*k; s.a = s.a*(1-m) + np.asarray(c, float)*m
    def poli(s, p, c, k=1.0, blur=.25): s.pon(s.masc(lambda d: d.polygon([(x*Z,y*Z) for x,y in p], fill=255), blur), c, k)
    def elip(s, x, y, rx, ry, c, k=1.0, blur=.25): s.pon(s.masc(lambda d: d.ellipse(((x-rx)*Z,(y-ry)*Z,(x+rx)*Z,(y+ry)*Z), fill=255), blur), c, k)
    def linea(s, p, g0, g1, c, k=1.0, blur=.2):
        def f(d):
            for i, (x,y) in enumerate(p): r = (g0+(g1-g0)*i/(len(p)-1))*Z/2; d.ellipse((x*Z-r,y*Z-r,x*Z+r,y*Z+r), fill=255)
        s.pon(s.masc(f, blur), c, k)
PIEL, SOMBRA, RUBOR = hx('F1CBB2'), hx('CF977B'), hx('E67F80')
def espejo(p, lado): return [(x if lado < 0 else 64-x, y) for x, y in p]
def ojo(P, lado, abre, mira=0):
    """El de la izquierda de la imagen; lado=1 lo espeja. abre: 0 cerrado, 1 abierto, 2 sonrisa."""
    E = lambda p: espejo([(20.5+(x-20.5)*.84, 33+(y-33)*.80) for x, y in p], lado); LIN = hx('2E1B1A'); cx = 20.5 if lado < 0 else 43.5
    P.elip(cx, 30.8, 7, 3.2, hx('C98A86'), .42, 1.6)                                # sombra rosada del párpado
    if abre == 0:
        P.poli(E(bez((13.5,33),(17,28.5),(24,28.5),(27.3,34))+bez((27.3,34),(22,38),(17,37.5),(13.5,33))), hx('E3AFA0'), .8, .5)
        p = E(bez((12.6,33),(16.5,38.2),(23.5,38.2),(27.4,34.6))); P.linea(p, .8, 1.1, LIN)
        for i in (4,10,16,22,28,33): x, y = p[i]; P.linea([(x,y),(x+(-1 if lado<0 else 1)*(1.5-i*.05), y+1.9)], .5, .25, LIN, .9, .15)
        P.linea(E([(13,33),(11,31.2)]), .9, .3, LIN); return
    if abre == 2:
        p = E(bez((13,36),(16.5,29.4),(24,29.4),(27.4,35.6))); P.linea(p, 1.0, 1.0, LIN); P.linea(E([(13.3,35.5),(10.8,33.2)]), 1.0, .3, LIN); P.linea(E(bez((15,38.2),(20,39.8),(25.5,38))), .5, .5, SOMBRA, .7, .4); return
    sup = bez((13.4,34.2),(16.4,27.2),(24,27),(27.6,35)); inf = bez((27.6,35),(23,39.4),(17,38.9),(13.4,34.2)); forma = E(sup+inf)
    dentro = P.masc(lambda d: d.polygon([(x*Z,y*Z) for x,y in forma], fill=255), .12); G = Papel(hx('F7F1EC')); ix, iy = cx+mira, 32.9
    G.elip(ix, iy, 3.55, 3.6, hx('3A3320'), 1, .25); G.elip(ix, iy, 3.05, 3.1, hx('77703F'), 1, .3); G.elip(ix, iy+1, 2.4, 1.9, hx('A39B5A'), .75, .7); G.elip(ix, iy, 2.2, 2.2, hx('A07A3E'), .7, .5); G.elip(ix, iy, 1.25, 1.3, hx('15100E'), 1, .15)
    G.elip(cx, 28.9, 8, 3, hx('4A3632'), .62, .8); G.elip(ix-1.4, iy-1.6, .95, .95, hx('FFFFFF'), 1, .12); G.elip(ix+1.5, iy+1.5, .5, .5, hx('FFFFFF'), .65, .15); P.a = P.a*(1-dentro) + G.a*dentro
    P.linea(E(bez((14,31.6),(17,25.6),(24,25.4),(27,31.6))), .55, .4, hx('A9705F'), .75, .25)     # pliegue
    P.linea(E(sup), 1.25, .75, LIN, 1, .15); P.linea(E([(13.8,33.4),(12,32),(10,30.2)]), 1.3, .3, LIN, .95, .15)  # delineado
    for i, l in ((1,2.2),(5,2.1),(9,1.9),(13,1.7),(18,1.5),(24,1.2)): x, y = E(sup)[i]; P.linea([(x,y),(x+(-1 if lado<0 else 1)*(1.3-i*.05), y-l)], .5, .2, LIN, .85, .12)
    P.linea(E(inf), .35, .45, hx('8A544C'), .75, .2)
def ceja(P, lado, sube=0):
    R = np.random.default_rng(5); E = lambda p: espejo(p, lado); C = hx('57392B')
    P.poli(E([(x,y-sube) for x,y in bez((12,27.2),(17,22.6),(23,23.6),(27.6,24.6))+bez((27.6,26.4),(23,25.6),(17,24.8),(12,27.2))]), C, .72, .45)
    for x in np.arange(12.6, 27.6, .55): t = (x-12)/15.6; y = 27.2-7.2*t*(1-t)*1.5-1.6*t-sube+R.uniform(-.4,.5); P.linea(E([(x,y+.7),(x-.9,y-.5)]), .5, .25, C, .8, .12)
def cara(que, lado=64):
    """0 normal, 1 pestañeo, 2 feliz, 3 beso, 4 habla, 5 tierna."""
    P = Papel(PIEL); R = np.random.default_rng(2)
    P.pon(P.masc(lambda d: d.rectangle((0,0,N,N), fill=255))-P.masc(lambda d: d.ellipse((-8*Z,-20*Z,72*Z,76*Z), fill=255), 3), SOMBRA, .5)      # contorno
    P.elip(32, 20, 20, 9, hx('D8A68C'), .45, 3)                                    # sombra del flequillo
    P.elip(32, 27, 6, 7, hx('F8DCC8'), .5, 2.5); P.elip(32, 61, 8, 3, hx('F8DCC8'), .4, 2)
    k = 1.25 if que in (2,3,5) else 1
    for x in (12, 52): P.elip(x, 42, 8.5, 5, RUBOR, .40*k, 3.4); P.elip(x+(3 if x < 32 else -3), 38.6, 4, 1.6, hx('FBE3D4'), .5, 1.3)
    P.elip(32, 43, 4, 2.6, RUBOR, .3, 2)
    for l in (-1, 1): ojo(P, l, 0 if que in (1,3) else 2 if que == 2 else 1); ceja(P, l, 1.4 if que == 4 else .7 if que == 2 else 0)
    # nariz
    P.linea(bez((29,31),(29.4,37),(28.6,41)), 1.2, 1.2, SOMBRA, .32, 1); P.linea(bez((32.2,30),(32.3,36),(32.2,42)), 1.6, 2.6, hx('FBE6D8'), .75, .9); P.elip(32.1, 43.2, 2.4, 1.8, hx('FFF0E6'), .7, .7)
    P.linea(bez((27,42.8),(25.9,46),(28.9,46.7)), .7, .5, hx('B87A64'), .8, .35); P.linea(bez((37,42.8),(38.1,46),(35.1,46.7)), .7, .5, hx('B87A64'), .8, .35); P.linea(bez((29,46.8),(32,48.2),(35,46.8)), .7, .7, hx('B87A64'), .65, .4)
    for x in (29.9, 34.1): P.elip(x, 46.3, 1.15, .6, hx('6E3A30'), .85, .25)
    P.linea([(37.1+1.25*np.cos(a), 45.6+1.35*np.sin(a)) for a in np.linspace(-1.9,2.3,24)], .6, .6, hx('F4F6FA'), 1, .1); P.linea([(37.1+1.25*np.cos(a), 45.6+1.35*np.sin(a)) for a in np.linspace(.4,2.3,12)], .35, .35, hx('8D93A2'), .8, .1)   # arito
    # labios
    L1, L2, OS = hx('B9575F'), hx('D0757C'), hx('6B2129'); P.linea([(32,49),(32,50.5)], 1.6, 1.2, SOMBRA, .35, .5)
    if que == 3:
        P.poli(bez((26.6,54.6),(28.6,51.4),(30.6,50),(32,51.4))+bez((32,51.4),(33.4,50),(35.4,51.4),(37.4,54.6))+bez((37.4,54.6),(34.5,55.6),(29.5,55.6),(26.6,54.6)), L1, 1, .3); P.poli(bez((27,54.5),(30,55),(34,55),(37,54.5))+bez((37,54.5),(36,61),(28,61),(27,54.5)), L2, 1, .3); P.linea(bez((28,54.7),(30.5,54.3),(33.5,54.3),(36,54.7)), .6, .6, OS, .85, .25); P.elip(31.2, 57.2, 2.2, .9, hx('F5BDBD'), .8, .5)
        for a in range(-3,4): P.linea([(32+a*1.2,52),(32+a*.9,53.8)], .25, .2, OS, .3, .15); P.linea([(32+a*.9,55.2),(32+a*1.1,57)], .25, .2, OS, .22, .15)
    elif que == 2:
        P.poli(bez((22.5,51.4),(28,51.2),(30,50.2),(32,51))+bez((32,51),(34,50.2),(36,51.2),(41.5,51.4))+bez((41.5,51.4),(38,60.5),(26,60.5),(22.5,51.4)), L1, 1, .3); P.poli(bez((24.4,52.3),(29,52.4),(35,52.4),(39.6,52.3))+bez((39.6,52.3),(37,58),(27,58),(24.4,52.3)), OS, 1, .2); P.poli(bez((25,52.4),(30,52.5),(34,52.5),(39,52.4))+bez((39,52.4),(37,56.6),(27,56.6),(25,52.4)), hx('FBF7F2'), 1, .2); P.linea(bez((28,58.3),(32,59.2),(36,58.3)), .8, .8, hx('EDA3A6'), .8, .4)
        for x in (20.9, 43.1): P.linea([(x,49.8),(x+(.5 if x < 32 else -.5),52.6)], .5, .5, SOMBRA, .6, .4)
    else:
        c, s, a = (1.3, 0, 0) if que == 5 else (0, 0, 1.9) if que == 4 else (1.1, 0, 0)     # comisuras, -, apertura
        P.poli(bez((23.6,53.8-c),(28.4,51.6),(30.2,50),(32,51.3))+bez((32,51.3),(33.8,50),(35.6,51.6),(40.4,53.8-c))+bez((40.4,53.8-c),(36,54.6),(28,54.6),(23.6,53.8-c)), L1, 1, .28)
        P.poli(bez((24.2,53.9-c),(29,54.2+a),(35,54.2+a),(39.8,53.9-c))+bez((39.8,53.9-c),(36.5,59.6+a),(27.5,59.6+a),(24.2,53.9-c)), L2, 1, .3); P.elip(31, 56.4+a*.8, 3.2, .8, hx('F2B5B5'), .75, .5)
        if a: P.poli(bez((26,53.8),(30,52.8),(34,52.8),(38,53.8))+bez((38,53.8),(35,57.6),(29,57.6),(26,53.8)), OS, 1, .25); P.poli(bez((27.4,53.6),(31,53),(33,53),(36.6,53.6))+bez((36.6,53.6),(34,55.2),(30,55.2),(27.4,53.6)), hx('F8F2EC'), 1, .2)
        else: P.linea(bez((23.6,53.7-c),(29,54.9),(30.5,53.4),(32,54)), .5, .55, OS, .8, .2); P.linea(bez((32,54),(33.5,53.4),(35,54.9),(40.4,53.7-c)), .55, .5, OS, .8, .2)
        P.linea(bez((28.5,60.6+a*.5),(32,61.2+a*.5),(35.5,60.6+a*.5)), .8, .8, SOMBRA, .4, .7)
    for x, y, r in ((26.5,49.4,.55),(21.4,47,.3),(45,46.4,.3),(41,48.6,.28)): P.elip(x, y, r, r, hx('8C5440'), .75, .15)           # lunares
    for _ in range(14): x, y = R.uniform(14,50), R.uniform(37,45); P.elip(x, y, .28, .28, hx('B97C60'), .3, .15)
    return Image.fromarray(np.clip(P.a, 0, 255).astype('uint8')).resize((lado,lado), Image.LANCZOS).convert('RGBA')
if __name__ == '__main__':
    o = Image.new('RGB', (64*6*5, 64*5))
    for i in range(6): o.paste(cara(i).convert('RGB').resize((320,320), Image.NEAREST), (i*320,0))
    o.save('/tmp/caras.png')
