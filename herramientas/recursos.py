"""Texturas, modelos, recetas y textos."""
import json,os; import numpy as np; from PIL import Image,ImageFilter
A='common/src/main/resources/assets/agujero_negro/';D='common/src/main/resources/data/';r=np.random.default_rng(67);I='agujero_negro:'
def js(p,o): os.makedirs(os.path.dirname(p),exist_ok=True); open(p,'w').write(json.dumps(o,indent=1,ensure_ascii=False)+'\n')
def img(p,a): os.makedirs(os.path.dirname(A+'textures/'+p),exist_ok=True); Image.fromarray(np.clip(a,0,255).astype('uint8'),'RGBA' if a.shape[2]==4 else 'RGB').save(A+'textures/'+p+'.png',optimize=True)
def hx(s): return tuple(int(s[i:i+2],16) for i in(0,2,4))+(255,)
# ---- paleta: grafito casi negro, con brasas
P={'.':(0,0,0,0),'0':hx('0b090c'),'1':hx('17141a'),'2':hx('242028'),'3':hx('363039'),'4':hx('4c444e'),'5':hx('6b606b'),'r':hx('5e1508'),'R':hx('a32c0c'),'o':hx('e0560f'),'O':hx('ff8a22'),'y':hx('ffc35a'),'Y':hx('fff0c0'),'m':hx('4a3020'),'M':hx('6e4a2e'),'n':hx('2f1d14'),'v':hx('2b1830')}
def dib(t): L=[l for l in t.strip('\n').split('\n')]; assert len(L)==16 and all(len(l)==16 for l in L),[len(l) for l in L]; return np.array([[P[c] for c in l] for l in L])
ITEM={
'singularita':'''
................
................
......3553......
....35OyyO53....
...3OyoRRoyO3...
...5yR0000Ry5...
..3Oo000000oO3..
oOyyo000000oyyOo
.roOyyo00oyyOor.
..3OoooooooOO3..
...5yR0000Ry5...
...3OyoRRoyO3...
....35OyyO53....
......3553......
................
................''',
'plantilla_singularita':'''
................
..0000000000000.
.014433333344110
.013222222223110
.0132220022231r0
.01322oOOo2231r0
.0132oy00yo231r0
.013oO0000Oo3110
.01OYo0000oYO110
.013oO0000Oo3110
.0132oy00yo231r0
.01322oOOo2231r0
.0132220022231r0
.013222222223110
..0111111111100.
................''',
'casco_singularita':'''
................
................
.....000000.....
...0034444300...
..033444444330..
..034oOOOOo430..
.03344oyyo44330.
.03334400443330.
.0r33300003330r.
.0R33oo00oo33R0.
.0o332o00o233o0.
.0R32200002230R0
.0r32200002230r.
..0220....0220..
..000......000..
................'''.replace('.0R32200002230R0','.0R32200002230R.').replace('.0r32200002230r.','.0r3220000223r0.').replace('.0R32200002230R.','.0R3220000223R0.'),
'pechera_singularita':'''
................
..0000....0000..
.034430..034430.
.0344430034443o.
.0r34444444430o.
.0R033oOOo330R0.
..0r3oy00yo3r0..
...03O0000O30...
...03O0000O30...
...03oy00yo30...
...0r3oOOo3r0...
...0R333333R0...
...0o322223o0...
...0R322223R0...
....00222200....
................''',
'grebas_singularita':'''
................
...0000000000...
...0344oo4430...
...0333OO3330...
...0R33oo33R0...
...0o3300330o0..
...0R320.0230R..
...0330...0330..
...0330...0330..
...0o30...03o0..
...0O30...03O0..
...0o30...03o0..
...0230...0320..
...0220...0220..
...0000...0000..
................''',
'botas_horizonte':'''
................
................
................
..0000....0000..
..0440....0440..
..0330....0330..
..0oo0....0oo0..
..0330....0330..
..0330....0330..
..0R30....0R30..
.00o300..00o300.
03433300343333o.
0R3333000R3333o.
0oOOyyO0oOOyyOO.
.00rRRr0.00rRRr.
................''',
'espada_singularita':'''
.............000
............0450
...........045O0
..........045Oy0
.........045Oy0.
........045Oy0..
.......045Oy0...
.00...045Oy0....
.0R0.045Oy0.....
.0oR045Oy0......
..0oo3Oy0.......
...0RoO0........
..0m0oo00.......
.0mM00oRo0......
0RoO0..000......
.000............''',
'pico_singularita':'''
................
.....000000.....
....05444430....
...0R4oOO4m0....
....0000oMm00...
.......0mM4O0...
......0mM04y40..
.....0mM0.0O40..
....0mM0..0o40..
...0mM0...0340..
..0mM0....0330..
.0mM0.....0R30..
0oM0.......0R0..
0Oo0........0...
.00.............
................'''}
VEST=('casco_singularita','pechera_singularita','grebas_singularita','botas_horizonte') # estos iconos los dibuja armadura.py
for n,t in ITEM.items():
    if n not in VEST: img('item/'+n,dib(t))
    js(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':I+'item/'+n}}); js(A+f'models/item/{n}.json',{'parent':'minecraft:item/'+('handheld' if n[:3] in('esp','pic') else 'generated'),'textures':{'layer0':I+'item/'+n}})
# ---- bloques
def mancha(n,k,s=16): # ruido que se repite
    a=np.zeros((s,s))
    for q,w in((4,.5),(8,.32),(16,.18)):
        b=r.random((q,q)); x=np.arange(s)*q/s; i=x.astype(int); f=(x-i); f=f*f*(3-2*f); g=lambda ix,iy:b[iy%q][:,ix%q]; a+=w*((g(i,i)*(1-f)+g(i+1,i)*f)*(1-f[:,None])+(g(i,i+1)*(1-f)+g(i+1,i+1)*f)*f[:,None])
    return (a-a.min())/(a.max()-a.min())
TON=np.array([hx(c)[:3] for c in('131015','1c181e','27222a','332c35','443b45','574c57')],float)
m=mancha(1,1); q=np.clip((m*6).astype(int),0,5); piedra=TON[q]
for cx,cy,R in((4,5,2.3),(11,11,2.8),(12,3,1.5),(3,13,1.6)):
    for y in range(-4,5):
        for x in range(-4,5):
            d=(x*x+y*y)**.5
            if d<R: piedra[(cy+y)%16,(cx+x)%16]=TON[0]*.8 if d<R-1 else (TON[5] if x+y>0 else TON[1])
piedra=np.dstack([piedra,np.full((16,16),255.)]); img('block/piedra_meteorito',piedra)
CRI=['.Oy.','OyYo','oyoR','.oR.']; PUN=[(2,2),(9,1),(6,7),(12,8),(1,10),(8,12),(13,13)]
def mena(k):
    a=piedra.copy()
    for i,(x,y) in enumerate(PUN):
        g=.78+.3*np.sin(k/8*2*np.pi+i*1.7)
        for j,l in enumerate(CRI):
            for h,c in enumerate(l):
                if c!='.': a[(y+j)%16,(x+h)%16]=np.r_[np.array(P[c][:3])*g,255]
        for h in range(4): a[(y+4)%16,(x+h)%16,:3]*=.55
    return a
def grieta(): # caminos de lava
    b=np.zeros((16,16)); 
    for x,y,a in((8,8,.2),(8,8,2.2),(8,8,4.1),(8,8,5.3),(2,14,1.),(13,2,3.5)):
        x=float(x);y=float(y)
        for _ in range(11): b[int(y)%16,int(x)%16]=1; a+=r.normal(0,.5); x+=np.cos(a); y+=np.sin(a)
    return b
G=grieta(); G2=np.maximum.reduce([np.roll(G,s,(0,1)) for s in((0,1),(1,0),(0,-1),(-1,0))])*(1-G)
def nucleo(k):
    a=piedra.copy(); yy,xx=np.mgrid[:16,:16]; d=np.hypot(xx-7.5,yy-7.5); g=.8+.28*np.sin(k/8*2*np.pi+d*.7)
    for M,c in((G2,'R'),(G,'y')): a[...,:3]=np.where(M[...,None]>0,np.array(P[c][:3])*g[...,None],a[...,:3])
    a[(d<4.3)&(d>=3.2)]=np.array(P['O']); a[(d<3.2)&(d>=2.3)]=np.array(P['Y']); a[d<2.3]=np.array(P['0']); return a
for n,fn in(('mena_singularita',mena),('nucleo_meteorito',nucleo)): img('block/'+n,np.vstack([fn(k) for k in range(8)])); js(A+f'textures/block/{n}.png.mcmeta',{'animation':{'frametime':4,'interpolate':True}})
def cofre(cara):
    a=np.array([[P['2'] for _ in range(16)] for _ in range(16)],float); a[...,:3]=TON[np.clip((mancha(1,1)*3).astype(int)+2,0,5)]
    a[0]=a[-1]=P['0']; a[:,0]=a[:,-1]=P['0']; a[1,1:15]=P['5']; a[1:15,1]=P['4']; a[14,1:15]=P['1']; a[1:15,14]=P['1']
    for x,y in((1,1),(14,1),(1,14),(14,14)): a[y,x]=P['O']
    if cara=='tapa':
        yy,xx=np.mgrid[:16,:16]; d=np.hypot(xx-7.5,yy-7.5); a[(d<5.2)&(d>=4.2)]=P['o']; a[(d<4.2)&(d>=3.2)]=P['y']; a[d<3.2]=P['0']; a[7:9,2:5]=P['O']; a[7:9,11:14]=P['O']
    else:
        a[5]=P['0']; a[6]=P['R']; a[7]=P['0']; a[6,2:14:2]=P['O']
        for x in(3,12): a[2:14,x]=P['1']; a[2:14:3,x]=P['o']
        if cara=='frente': a[4:10,6:10]=P['0']; a[5:9,7:9]=P['O']; a[6:8,7:9]=P['0']; a[4,6:10]=P['5']
    return a
for c in('tapa','lado','frente'): img('block/cofre_'+c,cofre(c))
for n in('piedra_meteorito','mena_singularita','nucleo_meteorito'): js(A+f'models/block/{n}.json',{'parent':'minecraft:block/cube_all','textures':{'all':I+'block/'+n}}); js(A+f'blockstates/{n}.json',{'variants':{'':{'model':I+'block/'+n}}}); js(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':I+'block/'+n}})
U={'uv':[0,0,16,16]}; js(A+'models/block/cofre_estelar.json',{'parent':'minecraft:block/block','textures':{'t':I+'block/cofre_tapa','l':I+'block/cofre_lado','f':I+'block/cofre_frente','particle':I+'block/piedra_meteorito'},'elements':[{'from':[1,0,1],'to':[15,14,15],'faces':{'up':{**U,'texture':'#t'},'down':{**U,'texture':'#t','cullface':'down'},'north':{**U,'texture':'#f'},'south':{**U,'texture':'#l'},'east':{**U,'texture':'#l'},'west':{**U,'texture':'#l'}}}]})
js(A+'blockstates/cofre_estelar.json',{'variants':{f'facing={d}':{'model':I+'block/cofre_estelar',**({'y':y} if y else {})} for d,y in(('north',0),('east',90),('south',180),('west',270))}}); js(A+'items/cofre_estelar.json',{'model':{'type':'minecraft:model','model':I+'block/cofre_estelar'}})
# ---- criatura y luces
def ruido(s,esc): a=np.zeros((s,s)); 
n=64; g=np.zeros((n,n))
for _ in range(26):
    x,y,a=r.random()*n,r.random()*n,r.random()*6.28
    for _ in range(int(r.integers(8,26))): g[int(y)%n,int(x)%n]=1; a+=r.normal(0,.55); x+=np.cos(a); y+=np.sin(a)*1.1
b=np.array(Image.fromarray((r.random((n,n))*255).astype('uint8')).filter(ImageFilter.BoxBlur(1)),float)/255; b=(b-b.min())/(b.max()-b.min()); piel=np.dstack([9+17*b,7+13*b,11+17*b,np.full((n,n),255.)]); hal=np.maximum.reduce([np.roll(g,s,(0,1)) for s in((0,1),(1,0),(0,-1),(-1,0))])*(1-g); piel[hal>0,:3]+=[34,8,3]; piel[g>0,:3]=[150,48,14]; img('entity/devorado',piel)
def negro(rgb): a=np.clip(rgb.max(2),0,255); return np.dstack([rgb*255/np.maximum(a,1)[...,None],a]) # la luz va en la transparencia
img('entity/devorado_brillo',negro(g[...,None]*np.array([235,92,22.])*(.55+.45*b[...,None])+hal[...,None]*np.array([46,9,2.])))
yy,xx=(np.mgrid[:32,:32]-15.5)/15.5; d=np.hypot(xx,yy); an=np.exp(-((d-.55)*7)**2); img('entity/pecho',negro(np.dstack([255*an,(150*an+70*an**4),60*an**2])))
yy,xx=(np.mgrid[:64,:64]-31.5)/31.5; d=np.clip(1-np.hypot(xx,yy),0,1); img('entity/brillo',negro(np.repeat((255*d**2.2)[...,None],3,2)))
yy=np.linspace(0,1,64)[:,None]; xx=np.linspace(-1,1,32)[None]; w=np.clip(1-np.abs(xx),0,1)**1.5*yy**1.6; rr=np.array(Image.fromarray((r.random((16,8))*255).astype('uint8')).resize((32,64),Image.BICUBIC),float)/255; img('entity/fuego',negro(np.repeat((255*w*(.45+.75*rr))[...,None],3,2)))
img('entity/rayo',negro(np.repeat((255*np.clip(1-np.abs(xx),0,1)**2.2*yy)[...,None],3,2)))
img('entity/hebra',np.full((8,8,4),255.))
g3=np.zeros((32,32))
for _ in range(11):
    x,y,a=r.random()*32,r.random()*32,r.random()*6.28
    for _ in range(16): g3[int(y)%32,int(x)%32]=1; a+=r.normal(0,.5); x+=np.cos(a); y+=np.sin(a)
img('entity/grietas',negro(g3[...,None]*np.array([255,140,40.])))
# ---- armadura puesta (planos de 64x32 del juego)
def plano(legs):
    a=np.zeros((32,64,4)); ru=TON[np.clip((np.tile(mancha(1,1),(2,4))*4).astype(int)+1,0,5)]
    def cara(x,y,w,h,claro=1.): a[y:y+h,x:x+w,:3]=ru[y:y+h,x:x+w]*claro; a[y:y+h,x:x+w,3]=255; a[y,x:x+w,:3]*=1.35; a[y+h-1,x:x+w,:3]*=.6
    def caja(u,v,w,h,p,y0=0,y1=None,tapa=True):
        y1=h if y1 is None else y1
        if tapa: cara(u+p,v,w,p,1.2)
        for x,W,c in((u,p,.8),(u+p,w,1.),(u+p+w,p,.8),(u+2*p+w,w,.9)): cara(x,v+p+y0,W,y1-y0,c)
    def px(l,c): 
        for x,y in l: a[y,x]=P[c]
    # solo la malla oscura de abajo: las placas van en 3D (armadura.py)
    if not legs: caja(0,0,8,8,8,0,8); caja(16,16,8,12,4); caja(40,16,4,12,4,0,9); caja(0,16,4,12,4,7,12,False)
    else: caja(16,16,8,12,4,6,12,False); caja(0,16,4,12,4,0,10)
    return a*0 # vacia: la armadura entera se dibuja con armadura.bin, para que nada tape el disenio
img('entity/equipment/humanoid/singularita',plano(0)); img('entity/equipment/humanoid_leggings/singularita',plano(1))
# bebes (zombis chiquitos): el juego pide otra imagen; se usa la misma
js(A+'equipment/singularita.json',{'layers':{'humanoid':[{'texture':I+'singularita'}],'humanoid_leggings':[{'texture':I+'singularita'}]}})
# ---- recetas: plantilla + netherita + mineral
REC={'casco_singularita':'netherite_helmet','pechera_singularita':'netherite_chestplate','grebas_singularita':'netherite_leggings','botas_horizonte':'netherite_boots','espada_singularita':'netherite_sword','pico_singularita':'netherite_pickaxe'}
for n,b in REC.items():
    js(D+f'agujero_negro/recipe/{n}.json',{'type':'minecraft:smithing_transform','template':I+'plantilla_singularita','base':'minecraft:'+b,'addition':I+'singularita','result':{'id':I+n}})
    js(D+f'agujero_negro/advancement/recipes/combat/{n}.json',{'parent':'minecraft:recipes/root','criteria':{'tiene':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':I+'singularita'}]}},'receta':{'trigger':'minecraft:recipe_unlocked','conditions':{'recipes':I+n}}},'requirements':[['receta','tiene']],'rewards':{'recipes':[I+n]}})
def suelta(n,pools): js(D+f'agujero_negro/loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':pools,'random_sequence':I+'blocks/'+n})
def item(n,*m): return {'type':'minecraft:item','name':I+n,**({'modifier':list(m)} if m else {})}
cant=lambda a,b:{'type':'minecraft:set_count','count':a if a==b else {'type':'minecraft:uniform','min':a,'max':b}}; ex={'type':'minecraft:survives_explosion'}
for n in('piedra_meteorito','cofre_estelar'): suelta(n,[{'rolls':1,'condition':ex,'entries':[item(n)]}])
suelta('mena_singularita',[{'rolls':1,'entries':[{'type':'minecraft:alternatives','children':[{**item('mena_singularita'),'condition':'minecraft:tool/can_silk_touch'},item('singularita',{'type':'minecraft:apply_bonus','enchantment':'minecraft:fortune','formula':'minecraft:ore_drops'},{'type':'minecraft:explosion_decay'})]}]}])
suelta('nucleo_meteorito',[{'rolls':1,'entries':[item('plantilla_singularita',cant(2,2))]},{'rolls':1,'entries':[item('singularita',cant(1,2))]}])
tag=lambda p,*v: js(D+p+'.json',{'values':[I+x for x in v]})
tag('minecraft/tags/block/mineable/pickaxe','piedra_meteorito','mena_singularita','nucleo_meteorito','cofre_estelar'); tag('minecraft/tags/block/needs_diamond_tool','mena_singularita','nucleo_meteorito'); tag('agujero_negro/tags/item/repara_singularita','singularita')
tag('minecraft/tags/item/head_armor','casco_singularita'); tag('minecraft/tags/item/chest_armor','pechera_singularita'); tag('minecraft/tags/item/leg_armor','grebas_singularita'); tag('minecraft/tags/item/foot_armor','botas_horizonte'); tag('minecraft/tags/item/swords','espada_singularita'); tag('minecraft/tags/item/pickaxes','pico_singularita')
# ---- textos
b='agujero_negro.'
ES={'item.'+b+'singularita':'Singularita','item.'+b+'plantilla_singularita':'Plantilla de singularita','item.'+b+'plantilla_singularita.para':'Equipo de netherita','item.'+b+'plantilla_singularita.con':'Singularita','item.'+b+'plantilla_singularita.base':'Poné una pieza de armadura, una espada o un pico de netherita','item.'+b+'plantilla_singularita.agregado':'Poné una singularita',
'item.'+b+'casco_singularita':'Casco de singularita','item.'+b+'pechera_singularita':'Pechera de singularita','item.'+b+'grebas_singularita':'Grebas de singularita','item.'+b+'botas_horizonte':'Botas de horizonte','item.'+b+'botas_horizonte.ayuda':'Saltás más alto y las caídas no te lastiman','item.'+b+'espada_singularita':'Espada de singularita','item.'+b+'pico_singularita':'Pico de singularita',
'block.'+b+'mena_singularita':'Mena de singularita','block.'+b+'nucleo_meteorito':'Núcleo de meteorito','block.'+b+'piedra_meteorito':'Piedra de meteorito','block.'+b+'cofre_estelar':'Cofre estelar','entity.'+b+'devorado':'Devorado','entity.'+b+'caida':'Algo que cae',
b+'cofre':'Era un sueño... pero algo está cayendo del cielo.',b+'mapa':'Mapa del sueño',b+'mapa.lugar':'X: %s   Z: %s',b+'mapa.ayuda':'Algo va a caer ahí cuando llegues',b+'agachate':'¡Te va a levantar! Agachate con %s o metete bajo techo',b+'lluvia':'El cielo se prende fuego...',
b+'comando.empezar':'La luna empieza a moverse hacia el sol',b+'comando.ya':'El evento ya está pasando',b+'comando.abrir':'El agujero negro está por abrirse',b+'comando.nada':'No hay ningún evento ahora',b+'comando.despertar':'Te vas a despertar',b+'comando.cuando':'Faltan %s días para el agujero negro',
'subtitles.'+b+'apertura':'El cielo se abre','subtitles.'+b+'aviso':'El agujero negro toma fuerza','subtitles.'+b+'pulso':'El agujero negro tira','subtitles.'+b+'colapso':'El agujero negro se traga todo','subtitles.'+b+'despertar':'Te despertás','subtitles.'+b+'meteorito':'Cae un meteorito','subtitles.'+b+'impacto':'Choca un meteorito','subtitles.'+b+'cofre_cae':'Algo baja del cielo','subtitles.'+b+'cofre_llega':'Se apoya un cofre','subtitles.'+b+'devorado':'Un Devorado gime','subtitles.'+b+'devorado_muere':'Un Devorado se deshace'}
ES.update({'item.'+b+'casco_singularita.ayuda':'Ves en la oscuridad','item.'+b+'pechera_singularita.ayuda':'Atrae lo que está tirado y devuelve los disparos','item.'+b+'grebas_singularita.ayuda':'Corrés más rápido y subís bloques sin saltar',b+'armadura.completa':'Las 4 piezas: el agujero negro no te levanta',b+'armadura.tecla':'%s: prende y apaga las habilidades',b+'armadura.prende':'Habilidades de la armadura: PRENDIDAS',b+'armadura.apaga':'Habilidades de la armadura: APAGADAS','key.'+b+'armadura':'Habilidades de la armadura','key.category.'+b+'teclas':'Agujero Negro','entity.'+b+'aullador':'Aullador','entity.'+b+'cuchillas':'Cuchillas','entity.'+b+'tejedora':'Tejedora','subtitles.'+b+'aullador':'Un Aullador grazna','subtitles.'+b+'chillido':'Un Aullador chilla','subtitles.'+b+'cuchillas':'Cuchillas gruñe','subtitles.'+b+'tajo':'Silba un filo','subtitles.'+b+'tejedora':'Una Tejedora chasquea','subtitles.'+b+'hebra':'Una Tejedora lanza una hebra','subtitles.'+b+'armadura_prende':'La armadura se prende','subtitles.'+b+'armadura_apaga':'La armadura se apaga'})
NEU=dict(ES); NEU.update({'item.'+b+'grebas_singularita.ayuda':'Corres más rápido y subes bloques sin saltar','item.'+b+'plantilla_singularita.base':'Pon una pieza de armadura, una espada o un pico de netherita','item.'+b+'plantilla_singularita.agregado':'Pon una singularita','item.'+b+'botas_horizonte.ayuda':'Saltas más alto y las caídas no te lastiman',b+'agachate':'¡Te va a levantar! Agáchate con %s o métete bajo techo','subtitles.'+b+'despertar':'Te despiertas'})
EN=dict(zip(ES,['Singularite','Singularite Template','Netherite Equipment','Singularite','Add a netherite armor piece, sword or pickaxe','Add a singularite','Singularite Helmet','Singularite Chestplate','Singularite Leggings','Horizon Boots','Jump higher and take no fall damage','Singularite Sword','Singularite Pickaxe','Singularite Ore','Meteorite Core','Meteorite Stone','Stellar Chest','Devoured','Falling Thing','It was a dream... but something is falling from the sky.','Dream Map','X: %s   Z: %s','Something will fall there when you arrive','It will lift you! Crouch with %s or get under a roof','The sky is on fire...','The moon starts moving toward the sun','The event is already happening','The black hole is about to open','There is no event right now','You are about to wake up','%s days until the black hole','The sky opens','Black hole gathers strength','Black hole pulls','Black hole swallows everything','You wake up','Meteorite falls','Meteorite crashes','Something descends','Chest lands','Devoured groans','Devoured crumbles','See in the dark','Pulls dropped items and returns projectiles','Run faster and step up full blocks','All 4 pieces: the black hole cannot lift you','%s: toggles the abilities','Armor abilities: ON','Armor abilities: OFF','Armor abilities','Black Hole','Screamer','Blades','Weaver','Screamer squawks','Screamer shrieks','Blades growls','Blade whistles','Weaver clicks','Weaver shoots a strand','Armor powers up','Armor powers down'])); assert len(EN)==len(ES)
for l in('es_ar','es_uy'): js(A+f'lang/{l}.json',ES)
for l in('es_es','es_mx'): js(A+f'lang/{l}.json',NEU)
js(A+'lang/en_us.json',EN)
# ---- muestra para mirar
H=Image.new('RGB',(16*9*6+20,16*6*4+40),(90,110,90)); fs=sorted(ITEM)+[]; x=10
for i,n in enumerate(fs): im=Image.open(A+f'textures/item/{n}.png').convert('RGBA').resize((96,96),0); H.paste(im,(10+i*106,10),im)
for i,n in enumerate(('piedra_meteorito','mena_singularita','nucleo_meteorito','cofre_tapa','cofre_lado','cofre_frente')): im=Image.open(A+f'textures/block/{n}.png').convert('RGB').crop((0,0,16,16)).resize((96,96),0); H.paste(im,(10+i*106,116))
for i,n in enumerate(('equipment/humanoid/singularita','equipment/humanoid_leggings/singularita')): im=Image.open(A+f'textures/entity/{n}.png').convert('RGBA').resize((384,192),0); H.paste(im,(10+i*400,222),im)
H.save('/tmp/muestra.png')
