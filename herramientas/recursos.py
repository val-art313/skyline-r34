"""Icono, timbre, globo de texto y sonidos (todo hecho de cero)."""
import numpy as np, os, subprocess, wave
from PIL import Image, ImageDraw
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../common/src/main/resources/assets/agostina/')
h = lambda s: tuple(int(s[i:i+2], 16) for i in (0,2,4)) + (255,)
# timbre de mostrador, 16x16
M = ["................","................",".......RR.......","......RRRR......",".......PP.......","......OOOO......","....OOLLOOOO....","...OLLLOOOOOD...","..OLLOOOOOOODD..","..OLOOOOOOOODD..",".OLOOOOOOOOOODD.",".OOOOOOOOOOODDD.",".DDDDDDDDDDDDDD.","NNNNNNNNNNNNNNNN",".BBBBBBBBBBBBBB.","................"]
C = {'R': h('FF5C86'), 'P': h('C2C6D2'), 'O': h('F2C34E'), 'L': h('FFF0B0'), 'D': h('C08A2B'), 'N': h('5A3421'), 'B': h('7A4A2E')}
i = Image.new('RGBA', (16,16))
for y, f in enumerate(M):
    for x, c in enumerate(f):
        if c in C: i.putpixel((x,y), C[c])
i.save(A+'textures/item/timbre.png')
# globo: izquierda el rectangulo redondeado, derecha la punta
S = 8; g = Image.new('L', (64*S, 32*S), 0); d = ImageDraw.Draw(g); d.rounded_rectangle((0,0,32*S-1,32*S-1), 11*S, fill=255); d.polygon([(33*S,0),(63*S,0),(48*S,31*S)], fill=255); g = g.resize((64,32), Image.LANCZOS)
o = Image.new('RGBA', (64,32), (255,255,255,0)); o.putalpha(g); o.save(A+'textures/gui/globo.png')
open(A+'textures/gui/globo.png.mcmeta','w').write('{ "texture": { "blur": true, "clamp": true } }'); open(A+'textures/gui/retratos.png.mcmeta','w').write('{ "texture": { "blur": true, "clamp": true } }')
# icono: su retrato con un corazon
r = Image.open(A+'textures/gui/retratos.png').crop((256,0,384,128)).resize((256,256), Image.LANCZOS); k = Image.new('RGBA', (256,256)); q = k.load()
for y in range(256):
    for x in range(256): a = y/255; q[x,y] = (round(255-10*a), round(205-55*a), round(220-40*a), 255)
k.alpha_composite(r); d = ImageDraw.Draw(k)
for fila, t in enumerate(["..##.##..",".#######.",".#######.","..#####..","...###...","....#...."]):
    for x, c in enumerate(t):
        if c == '#': d.rectangle((196+x*6, 12+fila*6, 201+x*6, 17+fila*6), fill=h('FF3F6E'))
k.save(A+'icon.png')
SR = 44100
def guarda(n, s):
    s = np.clip(s/np.max(np.abs(s))*.82, -1, 1); w = wave.open('/tmp/s.wav','wb'); w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes((s*32767).astype('<i2').tobytes()); w.close()
    subprocess.run(['ffmpeg','-loglevel','error','-y','-i','/tmp/s.wav','-c:a','libvorbis','-q:a','4',A+f'sounds/{n}.ogg'], check=True)
t = np.arange(int(SR*1.5))/SR; guarda('timbre', sum(a*np.sin(2*np.pi*f*t)*np.exp(-t*k) for f,a,k in ((2093,1,3.2),(4196,.5,5),(5610,.35,7),(8320,.2,11)))*np.minimum(1,t*900))
R = np.random.default_rng(3); t = np.arange(int(SR*.24))/SR; ru = np.convolve(R.normal(size=t.size), np.ones(5)/5, 'same'); guarda('beso', ru*(.35*np.exp(-((t-.05)/.03)**2)+1.1*np.exp(-np.maximum(0,t-.12)*70)*(t>.12)) + .5*np.sin(2*np.pi*(700+2600*np.maximum(0,t-.1))*t)*np.exp(-np.maximum(0,t-.12)*45)*(t>.118))
# un vals original de cajita de musica: 3 tiempos, 10 compases de 1.5 s
B = .5; N = int(SR*15.6); m = np.zeros(N)
def nota(f, en, vol, dur=2.2, br=1):
    i = int(en*SR); t = np.arange(min(int(dur*SR), N-i))/SR; m[i:i+t.size] += vol*(np.sin(2*np.pi*f*t)*np.exp(-t*2.1)+.35*br*np.sin(2*np.pi*f*2*t)*np.exp(-t*4)+.18*br*np.sin(2*np.pi*f*4.02*t)*np.exp(-t*9))*np.minimum(1,t*500)
F = lambda n: 440*2**((n-69)/12)
acordes = [(48,64,67),(45,60,64),(41,60,65),(43,59,65),(48,64,67),(45,60,64),(41,57,60),(43,59,65),(41,57,60),(48,60,64)]
melodia = [(76,2),(79,1),(81,2),(79,1),(77,1),(76,1),(74,1),(79,3),(76,2),(84,1),(83,1),(81,1),(76,1),(77,2),(81,1),(79,1.5),(77,.5),(74,1),(77,1),(76,1),(74,1),(72,3)]
for k, (b, x, y) in enumerate(acordes):
    z = k*3*B; nota(F(b), z, .5, 2, .4)
    for q in (1,2): nota(F(x), z+q*B, .2, 1.2, .5); nota(F(y), z+q*B, .2, 1.2, .5)
z = 0
for n, d in melodia: nota(F(n), z, .62); z += d*B
m[-int(SR*1.2):] *= np.linspace(1,0,int(SR*1.2)); e = np.zeros(N)
for re, v in ((.09,.25),(.17,.16),(.29,.1)): k = int(re*SR); e[k:] += v*m[:-k]
guarda('baile', m+e)
