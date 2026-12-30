"""Texturas y modelos de los bloques e items. Todo por codigo."""
import sys,os,json;sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from util import *; from PIL import Image,ImageDraw,ImageFont,ImageFilter
R='common/src/main/resources/assets/apagon/'; 
for d in('textures/block','textures/item','textures/gui','textures/entity/cuarto','models/block','models/item','blockstates','items','malla','sounds','lang'): os.makedirs(R+d,exist_ok=True)
N=64
def guarda(n,a,carpeta='block'): a=np.asarray(a); im=Image.fromarray(np.clip(a,0,255).astype('u1')); im.save(R+f'textures/{carpeta}/{n}.png',optimize=True); return im
def metal(c,seed,gasto=.5,h=N,w=N,oxido=(96,52,26),rayas=.12):
  n=fbm(h,w,4,5,seed); f=ruido(h,w,32,seed+3); a=np.ones((h,w,3))*c*(.82+.3*n)[...,None]; a*=(1-rayas/2+rayas*ruido(h,w,w//2,seed+5)[:, :1]*0+rayas*f)[...,None]; m=fbm(h,w,5,5,seed+9); a=mez(a,oxido,ss(.62-.1*gasto,.72,m)*gasto); return a
def bisel(a,k=2,luz=1.28,som=.62):
  a=a.copy(); h,w=a.shape[:2]
  for i in range(k): t=(k-i)/k; a[i,i:w-i]*=1+(luz-1)*t; a[i:h-i,i]*=1+(luz-1)*t*.7; a[h-1-i,i:w-i]*=1-(1-som)*t; a[i:h-i,w-1-i]*=1-(1-som)*t*.8
  return a
def pinta(a,f,esc=8):
  h,w=a.shape[:2]; im=Image.fromarray(np.clip(a,0,255).astype('u1')).resize((w*esc,h*esc),Image.NEAREST); d=ImageDraw.Draw(im); f(d,esc); return np.asarray(im.resize((w,h),Image.LANCZOS)).astype(float)
def tornillos(a,ps,c=(170,168,160)):
  def f(d,e):
    for x,y in ps: d.ellipse(((x-2)*e,(y-2)*e,(x+2)*e,(y+2)*e),fill=(40,40,40)); d.ellipse(((x-1.5)*e,(y-1.6)*e,(x+1.4)*e,(y+1.3)*e),fill=c); d.line(((x-1)*e,(y-1)*e,(x+1)*e,(y+1)*e),fill=(60,58,54),width=e//2)
  return pinta(a,f)
T={}
T['rojo']=bisel(metal((168,34,26),1,.35)); T['negro']=metal((34,34,36),2,.35); T['gris']=metal((132,134,136),3,.45); T['oscuro']=metal((70,72,76),4,.4); T['crema']=metal((206,198,176),5,.3); T['blanco']=metal((222,224,222),6,.12); T['cobre']=metal((190,104,62),7,.35,oxido=(70,140,116)); T['verde']=metal((84,104,86),8,.45); T['goma']=metal((26,26,27),9,.1)
y=np.arange(N)[:,None]*np.ones((1,N)); T['aletas']=metal((120,120,120),10,.35)*(.45+.75*(np.sin(y/N*2*np.pi*10)*.5+.5))[...,None]
T['porcelana']=metal((226,220,206),11,.05)*(.62+.5*(np.sin(y/N*2*np.pi*4)*.5+.5))[...,None]
x=np.arange(N)[None]*np.ones((N,1)); v=(np.arange(N)%16)
ma=np.ones((N,N,3))*(108,72,42)*(.72+.5*fbm(N,N,3,5,12))[...,None]; ve=np.sin((x+9*fbm(N,N,3,4,14))*1.1)*.5+.5; ma*=(.82+.26*ve)[...,None]; ma[:, (np.arange(N)%16)==0]*=.45; ma[:,(np.arange(N)%16)==1]*=1.15; T['madera']=ma
T['madera_oscura']=ma*(.62,.58,.56)
# paneles pintados
def panel_gen(d,e):
  d.rectangle((3*e,3*e,61*e,61*e),fill=(30,30,32)); d.ellipse((7*e,7*e,29*e,29*e),fill=(12,12,12)); d.ellipse((8*e,8*e,28*e,28*e),fill=(226,222,206)); 
  for k in range(9): a=np.radians(200-k*27.5); d.line((18*e+np.cos(a)*7*e,19*e-np.sin(a)*7*e,18*e+np.cos(a)*9*e,19*e-np.sin(a)*9*e),fill=(30,30,30),width=e//2)
  d.line((18*e,19*e,(18+6)*e,(19-5)*e),fill=(200,30,20),width=e); d.ellipse((17*e,18*e,19*e,20*e),fill=(30,30,30))
  for i in range(2):
    X=36+i*13; d.rounded_rectangle((X*e,8*e,(X+11)*e,24*e),2*e,fill=(210,206,194)); d.rectangle(((X+3)*e,12*e,(X+4)*e,16*e),fill=(20,20,20)); d.rectangle(((X+7)*e,12*e,(X+8)*e,16*e),fill=(20,20,20)); d.ellipse(((X+4.4)*e,18*e,(X+6.6)*e,20.4*e),fill=(20,20,20))
  d.rectangle((7*e,35*e,20*e,42*e),fill=(170,28,20)); d.rectangle((9*e,36*e,18*e,38*e),fill=(230,120,110))
  for i in range(3): d.rounded_rectangle(((26+i*11)*e,34*e,(34+i*11)*e,44*e),e,fill=(54,54,58)); d.rectangle(((28+i*11)*e,36*e,(32+i*11)*e,39*e),fill=(120,120,124))
  d.polygon([(10*e,56*e),(17*e,47*e),(24*e,56*e)],fill=(238,190,20)); d.line((17*e,49*e,15.6*e,53*e,18*e,53*e,16.6*e,55.4*e),fill=(20,20,20),width=e//2); 
  for i in range(3): d.rectangle((29*e,(48+i*3)*e,(56-i*6)*e,(49+i*3)*e),fill=(150,150,146))
P=pinta(metal((40,40,42),20,.2),panel_gen); T['panel']=P*(.85+.3*fbm(N,N,4,5,21))[...,None]
def rayo(d,e,x,y,s,c): d.polygon([((x+.2*s)*e,(y-s)*e),((x-.5*s)*e,(y+.1*s)*e),((x-.05*s)*e,(y+.1*s)*e),((x-.2*s)*e,(y+s)*e),((x+.5*s)*e,(y-.2*s)*e),((x+.05*s)*e,(y-.2*s)*e)],fill=c)
def tab(on):
  def f(d,e):
    d.rectangle((3*e,3*e,61*e,61*e),outline=(60,62,62),width=e); d.rectangle((9*e,12*e,55*e,46*e),fill=(38,40,42))
    for r in range(2):
      for k in range(5): X=11+k*9; Y=14+r*16; d.rectangle((X*e,Y*e,(X+7)*e,(Y+14)*e),fill=(214,212,200)); u=on or (r*5+k)%3; d.rectangle(((X+2)*e,(Y+(3 if u else 7))*e,(X+5)*e,(Y+(7 if u else 11))*e),fill=(28,28,30)); d.rectangle(((X+1)*e,(Y+11.6)*e,(X+6)*e,(Y+12.8)*e),fill=(70,150,70) if u else (200,40,30))
    d.polygon([(26*e,58*e),(32*e,48.5*e),(38*e,58*e)],fill=(238,190,20)); rayo(d,e,32,54,3.2,(20,20,20)); d.ellipse((45*e,50*e,51*e,56*e),fill=(90,240,110) if on else (240,50,36))
  return f
T['tablero_on']=pinta(metal((150,154,152),22,.35),tab(1)); T['tablero_off']=pinta(metal((150,154,152),22,.35),tab(0))
def inte(on):
  def f(d,e): d.rounded_rectangle((5*e,5*e,59*e,59*e),6*e,fill=(232,228,214),outline=(150,146,132),width=e); d.rectangle((19*e,14*e,45*e,50*e),fill=(196,192,178)); a,b=(15,32) if on else (32,49); d.rectangle((20*e,a*e,44*e,b*e),fill=(250,248,238)); d.rectangle((20*e,(b-3 if not on else a)*e,44*e,(b if not on else a+3)*e),fill=(170,166,152))
  return f
T['interruptor_on']=pinta(metal((222,218,204),23,.1),inte(1)); T['interruptor_off']=pinta(metal((222,218,204),23,.1),inte(0))
r=np.hypot(x-31.5,y-31.5)/32; 
T['luz_on']=mez((255,214,138),(255,252,232),ss(1,.1,r)); T['luz_off']=mez((92,88,76),(140,136,120),ss(1,.2,r))*(.85+.3*fbm(N,N,5,4,25))[...,None]
T['tubo_on']=mez((206,232,255),(255,255,255),ss(30,4,np.abs(y-31.5))); T['tubo_off']=np.ones((N,N,3))*(150,154,152)*(.8+.3*fbm(N,N,4,4,26))[...,None]
T['pantalla_off']=mez((18,20,22),(46,50,52),ss(.9,.2,np.hypot(x-20,y-16)/40)); 
F=8; an=[]
for k in range(F): g=np.random.default_rng(90+k); q=g.random((N,N)); b=np.clip(1-np.abs(((y+k*8)%N)-20)/14,0,1); q=q*.75+.35*b; an.append(np.stack([q*190,q*205,q*220],-1)*(1-.35*r**2)[...,None])
T['pantalla_on']=np.concatenate(an); json.dump({'animation':{'frametime':2}},open(R+'textures/block/pantalla_on.png.mcmeta','w'))
def moni(d,e):
  for i in range(2):
    for j in range(2):
      X=5+i*28;Y=6+j*27; d.rectangle((X*e,Y*e,(X+26)*e,(Y+24)*e),fill=(28,58,44)); d.polygon([(X*e,(Y+24)*e),((X+9)*e,(Y+13)*e),((X+17)*e,(Y+13)*e),((X+26)*e,(Y+24)*e)],fill=(52,98,74)); d.rectangle(((X+9)*e,(Y+6)*e,(X+17)*e,(Y+13)*e),fill=(18,40,30)); d.rectangle(((X+2)*e,(Y+2)*e,(X+8)*e,(Y+4)*e),fill=(190,240,200)); d.ellipse(((X+21)*e,(Y+2)*e,(X+23.4)*e,(Y+4.4)*e),fill=(255,60,50))
T['monitor_on']=pinta(np.ones((N,N,3))*(10,16,14),moni)*(.86+.2*(y%4<2))[...,None]
def rejilla(d,e):
  for k in range(9): d.rectangle((8*e,(8+k*6)*e,56*e,(10.6+k*6)*e),fill=(16,16,18))
T['rejilla']=pinta(metal((52,54,58),27,.3),rejilla)
T['lente']=pinta(np.ones((N,N,3))*(20,20,22),lambda d,e:(d.ellipse((6*e,6*e,58*e,58*e),fill=(44,46,50)),d.ellipse((12*e,12*e,52*e,52*e),fill=(8,10,16)),d.ellipse((19*e,19*e,45*e,45*e),fill=(22,34,66)),d.ellipse((22*e,20*e,31*e,28*e),fill=(150,180,230))))
T['led_rojo']=np.ones((N,N,3))*(255,52,40); T['led_no']=np.ones((N,N,3))*(70,16,14); T['roja_on']=mez((220,20,14),(255,150,120),ss(1,.1,r)); T['roja_off']=mez((78,12,12),(140,34,30),ss(1,.2,r))
def tr(q):
  def f(d,e):
    d.rectangle((14*e,16*e,50*e,48*e),fill=(238,190,20) if not q else (90,74,34),outline=(20,20,20),width=e); rayo(d,e,32,32,13,(20,20,20))
  return f
T['trafo']=tornillos(pinta(metal((92,108,98),28,.45),tr(0)),[(6,6),(58,6),(6,58),(58,58)]); q=pinta(metal((60,64,58),28,.8),tr(1)); T['trafo_roto']=tornillos(mez(q,(10,9,8),ss(.38,.62,fbm(N,N,4,6,33))*.92),[(6,6),(58,6),(6,58),(58,58)])
# heladera: puertas crema gastadas, con manija e imanes
def hel(arriba):
  def f(d,e):
    d.rectangle((1*e,1*e,63*e,63*e),outline=(140,136,122),width=e)
    if arriba:
      d.rectangle((2*e,20*e,62*e,22*e),fill=(90,88,80)); d.rounded_rectangle((50*e,28*e,55*e,56*e),2*e,fill=(176,178,180),outline=(90,92,94),width=e//2); d.rounded_rectangle((50*e,6*e,55*e,17*e),2*e,fill=(176,178,180),outline=(90,92,94),width=e//2)
      d.rectangle((12*e,30*e,30*e,46*e),fill=(236,228,196)); [d.line((14*e,(33+k*3)*e,(27-k%2*4)*e,(33+k*3)*e),fill=(90,90,110),width=e//2) for k in range(4)]; d.ellipse((19*e,28*e,23*e,32*e),fill=(200,40,30)); d.rectangle((34*e,34*e,44*e,43*e),fill=(120,160,170)); d.ellipse((37*e,32*e,40.6*e,35.6*e),fill=(240,190,30)); d.rectangle((8*e,8*e,24*e,12*e),fill=(150,152,154))
    else:
      d.rectangle((6*e,52*e,58*e,60*e),fill=(40,40,42)); [d.rectangle((8*e,(53.5+k*2.2)*e,56*e,(54.4+k*2.2)*e),fill=(90,90,92)) for k in range(3)]
  return f
base=metal((214,206,178),29,.38); T['heladera_abajo']=pinta(base,hel(0)); T['heladera_arriba']=pinta(metal((214,206,178),30,.3),hel(1)); T['heladera_lado']=bisel(metal((206,198,172),31,.4),2)
def rop(arriba):
  def f(d,e):
    d.rectangle((31.3*e,0,32.7*e,64*e),fill=(26,16,10))
    for s in(0,1):
      X=4+s*31; d.rectangle((X*e,(5 if arriba else 2)*e,(X+25)*e,(62 if arriba else 58)*e),outline=(48,30,18),width=int(1.4*e))
      if arriba: [ (d.rectangle(((X+4)*e,(10+k*6)*e,(X+21)*e,(13.4+k*6)*e),fill=(18,11,7)),d.line(((X+4)*e,(13.6+k*6)*e,(X+21)*e,(13.6+k*6)*e),fill=(150,104,66),width=e//2)) for k in range(8)]
    d.ellipse(((26)*e,(56 if arriba else 3)*e,(30)*e,(60 if arriba else 7)*e),fill=(190,150,70)); d.ellipse(((34)*e,(56 if arriba else 3)*e,(38)*e,(60 if arriba else 7)*e),fill=(190,150,70))
  return f
T['ropero_arriba']=pinta(ma*.9,rop(1)); T['ropero_abajo']=pinta(ma*.9,rop(0))
def fus(d,e):
  d.rectangle((3*e,3*e,61*e,61*e),outline=(50,50,48),width=e); d.rectangle((9*e,9*e,55*e,45*e),fill=(26,26,28))
  for k in range(3): X=12+k*14; d.rectangle((X*e,12*e,(X+12)*e,42*e),fill=(62,58,52)); d.rectangle(((X+4)*e,14*e,(X+8)*e,18*e),fill=(180,110,60)); d.rectangle(((X+4)*e,36*e,(X+8)*e,40*e),fill=(180,110,60))
  rayo(d,e,32,54,5,(238,190,20))
T['fusiblera']=pinta(metal((110,110,104),34,.6),fus)
for n,a in T.items(): guarda(n,a)
# ------------------------------------------------ modelos
def caja(f,t,tex,solo=None,rot=None,**caras):
  x0,y0,z0=f;x1,y1,z1=t; fs={}
  for c in('north','south','east','west','up','down'):
    if solo and c not in solo: continue
    k=caras.get(c,tex); full=k.startswith('*'); k=k.lstrip('*')
    w,h=(x1-x0,y1-y0) if c in('north','south') else (z1-z0,y1-y0) if c in('east','west') else (x1-x0,z1-z0)
    if full: uv=[0,0,16,16]
    else: u=(x0+z0*3)%max(.01,16-w) if w<16 else 0; v=(y0*2+x0)%max(.01,16-h) if h<16 else 0; uv=[round(u,3),round(v,3),round(min(16,u+w),3),round(min(16,v+h),3)]
    fs[c]={'uv':uv,'texture':'#'+k}
    lim={'north':z0==0,'south':z1==16,'west':x0==0,'east':x1==16,'down':y0==0,'up':y1==16}[c]
    if lim: fs[c]['cullface']=c
  e={'from':list(f),'to':list(t),'faces':fs}
  if rot: e['rotation']={'origin':rot[0],'axis':rot[1],'angle':rot[2]}
  return e
MOD={}
def modelo(n,el,**cambia):
  tx={}
  for e in el:
    for c in e['faces'].values(): k=c['texture'][1:]; tx[k]='apagon:block/'+cambia.get(k,k)
  tx['particle']='apagon:block/'+list(tx.values())[0].split('/')[-1]; m={'parent':'block/block','textures':tx,'elements':el}; json.dump(m,open(R+f'models/block/{n}.json','w'),indent=1); MOD[n]=m
def brilla(e,n=15): e=dict(e); e['light_emission']=n; e['shade']=False; return e
ge=[]
for X in(1,14):
  for Z in(2,13): ge.append(caja((X,1,Z),(X+1,14,Z+1),'negro'))
  ge+= [caja((X,13,3),(X+1,14,13),'negro'),caja((X,2,3),(X+1,3,13),'negro')]
for Z in(2,13): ge+=[caja((2,13,Z),(14,14,Z+1),'negro'),caja((2,2,Z),(14,3,Z+1),'negro')]
ge+=[caja((2.5,9,3.5),(13.5,13,12.5),'rojo'),caja((7,13,7),(9,14.2,9),'oscuro'),caja((3,3,4),(9.5,9,12),'aletas'),caja((9.5,3.5,5),(13,8.5,11.5),'gris'),caja((3,3.6,3),(13,8.8,4),'negro',north='*panel'),caja((2,4,6.4),(3,8,10.4),'oscuro'),caja((1.4,5.4,7.8),(2,6.6,9),'goma'),caja((12.4,8,11),(14,15,12.6),'oscuro',up='goma'),caja((11,7,11.2),(12.4,8.4,12.4),'oscuro')]
for X in(0.2,14.3): ge.append(caja((X,0,10),(X+1.5,3.6,13.6),'goma'))
for X in(2,13): ge.append(caja((X,0,3),(X+1,2,4),'goma'))
modelo('generador',ge)
for s in('on','off'): modelo('tablero_'+s,[caja((3,1,13),(13,15,16),'gris',north='*tablero'),caja((7,15,14),(9,16,16),'oscuro'),caja((13,6,12.6),(13.4,9,13.4),'negro')],tablero='tablero_'+s)
for s in('','_roto'): modelo('transformador'+s,[caja((3,0,3),(13,12,13),'verde',north='*trafo'),caja((2.2,1,4),(3,11,12),'aletas'),caja((13,1,4),(13.8,11,12),'aletas'),caja((4,1,13),(12,11,13.8),'aletas'),caja((2.6,12,2.6),(13.4,13,13.4),'oscuro'),caja((4.5,13,7),(6.5,16,9),'porcelana'),caja((9.5,13,7),(11.5,16,9),'porcelana'),caja((7,13,7),(9,15.4,9),'porcelana')],trafo='trafo'+s,verde='verde' if not s else 'trafo_roto')
modelo('aislador',[caja((7,0,7),(9,6,9),'oscuro'),caja((5.4,5,5.4),(10.6,8,10.6),'porcelana'),caja((6.2,8,6.2),(9.8,9.4,9.8),'porcelana'),caja((5.4,9.4,5.4),(10.6,12,10.6),'porcelana'),caja((6.4,12,6.4),(9.6,14,9.6),'porcelana'),caja((7.2,14,7.2),(8.8,15.6,8.8),'cobre')])
for s in('on','off'): modelo('interruptor_'+s,[caja((5,4,15),(11,12,16),'crema',north='*tecla'),caja((6.8,7 if s=='on' else 6,14.4),(9.2,10 if s=='on' else 9,15),'blanco')],tecla='interruptor_'+s)
for s in('on','off'):
  l=[caja((7.4,8.6,7.4),(8.6,16,8.6),'goma'),caja((6.4,15,6.4),(9.6,16,9.6),'crema'),caja((6.6,7.4,6.6),(9.4,9,9.4),'cobre'),caja((5,6,5),(11,7.4,11),'verde'),caja((4,5,4),(12,6,12),'verde'),caja((3.6,4.6,3.6),(12.4,5,12.4),'verde'),caja((6.4,2,6.4),(9.6,5,9.6),'foco')]
  if s=='on': l[-1]=brilla(l[-1])
  modelo('lampara_'+s,l,foco='luz_'+s)
  l=[caja((0,14.4,5.4),(16,16,10.6),'blanco'),caja((.4,12.6,6.8),(1.4,14.4,9.2),'blanco'),caja((14.6,12.6,6.8),(15.6,14.4,9.2),'blanco'),caja((1.4,12.9,7.2),(14.6,14.1,8.8),'foco')]
  if s=='on': l[-1]=brilla(l[-1])
  modelo('tubo_'+s,l,foco='tubo_'+s)
  l=[caja((1,1.4,4),(15,12.4,12),'madera',south='rejilla'),caja((3,2.4,12),(13,11,13.4),'oscuro',south='*rejilla'),caja((1.6,2,3.2),(12,11.8,4),'negro'),caja((12,2,3.4),(14.6,11.8,4),'crema'),caja((12.5,9,2.8),(14,10.5,3.4),'oscuro'),caja((12.5,6.8,2.8),(14,8.3,3.4),'oscuro'),caja((12.4,2.8,3.2),(14.2,6,3.4),'rejilla'),caja((2.4,2.8,3),(11.2,11,3.2),'negro',north='*pantalla'),caja((2,0,5),(3.4,1.4,6.4),'madera_oscura'),caja((12.6,0,5),(14,1.4,6.4),'madera_oscura'),caja((2,0,10),(3.4,1.4,11.4),'madera_oscura'),caja((12.6,0,10),(14,1.4,11.4),'madera_oscura'),caja((7.6,12.4,8),(8,16,8.4),'gris',rot=([7.8,12.4,8.2],'z',22.5)),caja((8,12.4,8),(8.4,16,8.4),'gris',rot=([8.2,12.4,8.2],'z',-22.5))]
  if s=='on': l[7]=brilla(l[7],12)
  modelo('tele_'+s,l,pantalla='pantalla_'+s)
  l=[caja((6,7,15),(10,12,16),'crema'),caja((7.2,8.6,12),(8.8,10.2,15),'gris'),caja((5.8,7,6),(10.2,11,13),'blanco',rot=([8,9,12],'x',-22.5)),caja((5.4,11,5),(10.6,11.6,13),'crema',rot=([8,9,12],'x',-22.5)),caja((6.4,7.5,5),(9.6,10.6,6),'negro',north='*lente',rot=([8,9,12],'x',-22.5)),caja((9.4,10.2,5.6),(10,10.8,6),'led',rot=([8,9,12],'x',-22.5))]
  if s=='on': l[-1]=brilla(l[-1])
  modelo('camara_'+s,l,led='led_rojo' if s=='on' else 'led_no')
  l=[caja((4,0,5),(12,1,12),'negro'),caja((7,1,8),(9,3,10),'negro'),caja((1.4,3,5),(14.6,13.4,8),'negro'),caja((3,4,8),(13,12.4,11.6),'negro',south='*rejilla'),caja((2.2,3.8,4.8),(13.8,12.6,5),'negro',north='*pantalla')]
  if s=='on': l[-1]=brilla(l[-1],12)
  modelo('monitor_'+s,l,pantalla='monitor_on' if s=='on' else 'pantalla_off')
  l=[caja((4,4,15),(12,12,16),'oscuro'),caja((4.8,4.8,13),(11.2,11.2,15),'negro'),caja((5.4,5.4,10),(10.6,10.6,13),'foco')]
  if s=='on': l[-1]=brilla(l[-1])
  modelo('alarma_'+s,l,foco='roja_'+s)
modelo('heladera_abajo',[caja((0,0,1),(16,16,16),'heladera_lado',solo=('north','south','east','west','down'),north='*heladera_abajo'),caja((2.2,13,.2),(3.6,16,1),'gris')]); modelo('heladera_arriba',[caja((0,0,1),(16,16,16),'heladera_lado',solo=('north','south','east','west','up'),north='*heladera_arriba'),caja((2.2,2,.2),(3.6,9,1),'gris'),caja((2.2,12,.2),(3.6,14.6,1),'gris')])
modelo('ropero_abajo',[caja((0,0,0),(16,16,16),'madera',solo=('north','south','east','west','down'),north='*ropero_abajo')]); modelo('ropero_arriba',[caja((0,0,0),(16,16,16),'madera',solo=('north','south','east','west','up'),north='*ropero_arriba')])
modelo('fusiblera',[caja((2,1,14),(14,15,16),'oscuro',north='*fusiblera'),caja((6,15,14.6),(10,16,16),'negro')])
def inv(n,el): json.dump({'parent':'apagon:block/'+n},open(R+f'models/item/{el}.json','w'))
G={'north':0,'east':90,'south':180,'west':270}
def estados(n,on,off,extra=None):
  v={}
  for d,a in G.items():
    for l in('true','false'): v[f'facing={d},lit={l}']={'model':'apagon:block/'+(on if l=='true' else off),**({'y':a} if a else {})}
  json.dump({'variants':v},open(R+f'blockstates/{n}.json','w'),indent=1)
estados('generador','generador','generador'); estados('tablero','tablero_on','tablero_off'); estados('transformador','transformador','transformador_roto'); estados('aislador','aislador','aislador'); estados('fusiblera','fusiblera','fusiblera')
for n in('interruptor','lampara','tubo','tele','camara','monitor','alarma'): estados(n,n+'_on',n+'_off')
for n in('heladera','ropero'):
  v={}
  for d,a in G.items():
    for l in('true','false'):
      for h,m in(('lower','abajo'),('upper','arriba')): v[f'facing={d},half={h},lit={l}']={'model':f'apagon:block/{n}_{m}',**({'y':a} if a else {})}
  json.dump({'variants':v},open(R+f'blockstates/{n}.json','w'),indent=1)
MU=dict(generador='generador',tablero='tablero_on',transformador='transformador',aislador='aislador',interruptor='interruptor_on',lampara='lampara_on',tubo='tubo_on',tele='tele_on',camara='camara_on',monitor='monitor_on',alarma='alarma_on',fusiblera='fusiblera')
for n,m in MU.items(): json.dump({'model':{'type':'minecraft:model','model':'apagon:block/'+m}},open(R+f'items/{n}.json','w'))
def pinchado(m,disp): d=dict(m); d['display']=disp; return d
for n in('heladera','ropero'): # los dos pisos juntos, en chico
  el=[]
  for k,p in enumerate(('abajo','arriba')):
    for e in MOD[f'{n}_{p}']['elements']: e=json.loads(json.dumps(e)); [c.pop('cullface',None) for c in e['faces'].values()]; e['from']=[4+e['from'][0]/2,e['from'][1]/2+8*k,4+e['from'][2]/2]; e['to']=[4+e['to'][0]/2,e['to'][1]/2+8*k,4+e['to'][2]/2]; el.append(e)
  tx={**MOD[n+'_abajo']['textures'],**MOD[n+'_arriba']['textures']}; json.dump({'parent':'block/block','textures':tx,'elements':el},open(R+f'models/item/{n}.json','w')); json.dump({'model':{'type':'minecraft:model','model':'apagon:item/'+n}},open(R+f'items/{n}.json','w'))
# ------------------------------------------------ items: linterna en 3D, lo demas dibujado
def lint(on):
  e=[caja((6.6,6.6,2),(9.4,9.4,11),'negro'),caja((6,6,11),(10,10,12),'oscuro'),caja((5.4,5.4,12),(10.6,10.6,15),'negro',south='*foco'),caja((7.3,9.4,8),(8.7,9.9,10),'rojo'),caja((6.4,6.4,1.4),(9.6,9.6,2.6),'oscuro')]
  if on: q=caja((5.8,5.8,14.98),(10.2,10.2,15.02),'foco',solo=('south',),south='*foco'); e.append(brilla(q))
  tx={k:'apagon:block/'+k for k in('negro','oscuro','rojo')}; tx['foco']='apagon:block/luz_'+('on' if on else 'off'); tx['particle']=tx['negro']
  D={'gui':{'rotation':[30,225,0],'translation':[0,0,0],'scale':[1.15]*3},'ground':{'translation':[0,3,0],'scale':[.5]*3},'fixed':{'rotation':[0,90,0],'scale':[1]*3},'thirdperson_righthand':{'rotation':[0,180,0],'translation':[0,3,-2],'scale':[.7]*3},'thirdperson_lefthand':{'rotation':[0,180,0],'translation':[0,3,-2],'scale':[.7]*3},'firstperson_righthand':{'rotation':[4,186,0],'translation':[1.5,2.6,-2.5],'scale':[.62]*3},'firstperson_lefthand':{'rotation':[4,174,0],'translation':[1.5,2.6,-2.5],'scale':[.62]*3}}
  json.dump({'gui_light':'side','textures':tx,'elements':e,'display':D},open(R+'models/item/linterna'+('_on' if on else '')+'.json','w'))
lint(0);lint(1); json.dump({'model':{'type':'minecraft:condition','property':'minecraft:custom_model_data','index':0,'on_true':{'type':'minecraft:model','model':'apagon:item/linterna_on'},'on_false':{'type':'minecraft:model','model':'apagon:item/linterna'}}},open(R+'items/linterna.json','w'))
def item(n,f):
  im=Image.new('RGBA',(512,512),(0,0,0,0)); f(ImageDraw.Draw(im),16); im.resize((32,32),Image.LANCZOS).save(R+f'textures/item/{n}.png'); json.dump({'parent':'item/generated','textures':{'layer0':'apagon:item/'+n}},open(R+f'models/item/{n}.json','w')); json.dump({'model':{'type':'minecraft:model','model':'apagon:item/'+n}},open(R+f'items/{n}.json','w'))
def cable(d,e):
  for r,c in((13,(16,16,17)),(11.6,(58,58,62)),(10.4,(16,16,17)),(9,(58,58,62)),(7.8,(16,16,17)),(6.6,(58,58,62))): d.ellipse(((16-r)*e,(16-r*.86)*e,(16+r)*e,(16+r*.86)*e),fill=c)
  d.ellipse((10.6*e,11.4*e,21.4*e,20.6*e),fill=(0,0,0,0)); d.line((24*e,24*e,29*e,29*e),fill=(30,30,32),width=int(2.4*e)); d.line((28*e,28*e,31*e,31*e),fill=(206,118,66),width=int(1.6*e))
def pila(d,e): d.rounded_rectangle((10*e,6*e,22*e,29*e),1.4*e,fill=(26,26,28)); d.rectangle((10*e,6.8*e,22*e,13*e),fill=(200,120,54)); d.rectangle((13.4*e,3*e,18.6*e,6*e),fill=(196,196,190)); d.rectangle((11*e,7*e,12.4*e,28*e),fill=(255,255,255,70)); rayo(d,e,16,20,4.4,(240,196,40))
def fusi(d,e): d.rectangle((11*e,2*e,21*e,8*e),fill=(196,140,74)); d.rectangle((11*e,24*e,21*e,30*e),fill=(196,140,74)); d.rectangle((11.6*e,8*e,20.4*e,24*e),fill=(196,214,216)); d.line((16*e,8*e,14.6*e,13*e,17.4*e,18*e,16*e,24*e),fill=(60,60,60),width=int(.9*e)); d.rectangle((12.4*e,8*e,13.8*e,24*e),fill=(255,255,255)); d.rectangle((12*e,2.6*e,13.4*e,7.4*e),fill=(240,196,130)); d.rectangle((12*e,24.6*e,13.4*e,29.4*e),fill=(240,196,130))
item('cable',cable);item('pila',pila);item('fusible',fusi)
# ------------------------------------------------ pantalla
Y,X=np.mgrid[0:270,0:480]; r=np.hypot((X-240)/300,(Y-138)/205); al=ss(.30,1.0,r)*205; a=np.zeros((270,480,4)); a[...,:3]=(6,6,9); a[...,3]=al; w=ss(.42,.0,r)*26; a[...,:3]=np.where((w>al)[...,None],(255,240,200),a[...,:3]); a[...,3]=np.maximum(al,w); guarda('foco',a,'gui')
a=np.zeros((270,480,4)); a[...,:3]=np.array((30,19,12))*(.6+.6*fbm(270,480,6,4,44))[...,None]; a[...,3]=255; k=(Y-26)%30
hu=(Y>26)&(Y<236)&(k<17)&(((X>44)&(X<226))|((X>254)&(X<436))); a[...,3]=np.where(hu,ss(0,5,np.minimum(k,17-k).clip(0))*-215+225,255); a[...,:3]=np.where((hu&(k>13))[...,None],(66,44,28),a[...,:3]); guarda('rejas',a,'gui')
g=np.random.default_rng(3).random((64,64)); a=np.stack([g*255]*3+[26+g*84],-1); guarda('ruido',a,'gui'); a=np.zeros((128,128,4)); a[::3,:,3]=46; guarda('lineas',a,'gui')
guarda('cable',np.ones((16,16,3))*(28,28,30)*(.8+.4*fbm(16,16,4,3,55))[...,None],'entity')
