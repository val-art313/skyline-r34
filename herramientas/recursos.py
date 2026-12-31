"""Arma todo lo que no es codigo: el modelo, los iconos, los textos y la receta."""
import os,sys,json,struct,math;A=os.path.dirname(os.path.abspath(__file__));sys.path.insert(0,A)
import numpy as np
from PIL import Image,ImageDraw,ImageFilter
from modelo import P,N,UV
from dibuja import render,rot
ID='pergamino_constructor';R=A+'/../common/src/main/resources/';S=R+'assets/'+ID+'/'
def abrir(p,m='w'):
    os.makedirs(os.path.dirname(p),exist_ok=True);return open(p,m)
def js(p,o):json.dump(o,abrir(p),indent=1,ensure_ascii=False)
def png(im,p):os.makedirs(os.path.dirname(S+p),exist_ok=True);im.save(S+p,optimize=True)
tex=Image.open(A+'/../modelo/ntxr000.jpeg').convert('RGB')
# ---- el modelo: el rollo y el papel abierto. La imagen se repite, asi que va en mosaico.
uv=UV.copy();u0=math.floor(uv[:,0].min()+1e-6);v0=math.floor(uv[:,1].min()+1e-6);nu=math.ceil(uv[:,0].max()-1e-6)-u0;nv=math.ceil(uv[:,1].max()-1e-6)-v0
W=4;H=4 if nv>2 else 2;assert nu<=W and nv<=H,(nu,nv)
m=Image.new('RGB',(256*W,256*H));[m.paste(tex,(256*i,256*j)) for i in range(W) for j in range(H)];png(m,'textures/item/pergamino_modelo.png')
U=np.stack([(uv[:,0]-u0)/W,1-(uv[:,1]-v0)/H],1)
# parado: el rollo arriba y el papel cayendo, mirando hacia +z; 1 = un bloque
B=np.array([[1,0,0],[0,0,-1],[0,1,0]],float);p=P@B.T;n=N@B.T;n/=np.linalg.norm(n,axis=1,keepdims=True)+1e-9
c=(p.min(0)+p.max(0))/2;p=(p-c)/np.ptp(p,0).max()*1.0+.5
print('caja',p.min(0),p.max(0),'uv',U.min(0),U.max(0),'mosaico',W,H)
with abrir(S+'malla/pergamino.bin','wb') as f:
    f.write(struct.pack('>i',len(p)//3))
    for i in range(len(p)):f.write(struct.pack('>8f',*p[i],*U[i],*n[i]))
# ---- icono del inventario
im=render(P,N,UV,tex,rot(38,-32,0)@np.eye(3),size=256,ss=2,amb=.75)
def claro(im,k):
    a=np.asarray(im).astype(float);a[...,:3]=np.clip(a[...,:3]*k,0,255);return Image.fromarray(a.astype('uint8'))
ic=claro(im,1.5);bb=ic.getbbox();ic=ic.crop(bb);l=max(ic.size);q=Image.new('RGBA',(l,l));q.paste(ic,((l-ic.size[0])//2,(l-ic.size[1])//2));q=q.resize((60,60),Image.LANCZOS)
al=q.getchannel('A').point(lambda v:255 if v>110 else 0);q.putalpha(al);o=Image.new('RGBA',(64,64));o.paste(q,(2,2));b=Image.new('RGBA',(64,64));borde=o.getchannel('A').filter(ImageFilter.MaxFilter(3));b.paste((34,14,54,255),(0,0),borde);b.alpha_composite(o);png(b,'textures/item/pergamino.png');icono=b
png(Image.new('RGBA',(8,8),(255,255,255,255)),'textures/gui/blanco.png')
# ---- el dibujo de espirales del pergamino, para el fondo del panel
e=np.asarray(tex.crop((9,33,128,223)).convert('L')).astype(float);e=1-np.clip((e-8)/36,0,1);e=Image.fromarray((e*255).astype('uint8')).resize((119,190));t=Image.new('RGBA',(128,192),(214,170,255,0));k=Image.new('L',(128,192));k.paste(e.resize((128,192),Image.LANCZOS));t.putalpha(k);png(t,'textures/gui/espirales.png');su=t.copy();su.putalpha(k.point(lambda v:v*26//255));png(su,'textures/gui/espirales_suave.png')
# ---- iconos de los botones
n_=32;K=4;L=n_*K
def ico(f):
    i=Image.new('L',(L,L));f(ImageDraw.Draw(i));return i.resize((n_,n_),Image.LANCZOS)
def flecha(d,a,cx=16,cy=16,l=11,w=7,g=4):
    c,s=math.cos(a),math.sin(a);T=lambda x,y:((cx+c*x-s*y)*K,(cy+s*x+c*y)*K)
    d.polygon([T(l,0),T(l-9,w+1),T(l-9,g/2+.5),T(-l,g/2+.5),T(-l,-g/2-.5),T(l-9,-g/2-.5),T(l-9,-w-1)],fill=255)
def giro(d,der):
    d.arc([6*K,7*K,26*K,27*K],-60 if der else 0+60-0,240 if der else 0,fill=255,width=4*K) if False else None
    a0,a1=(130,400) if der else (140,410);d.arc([6*K,6*K,26*K,26*K],a0,a1,fill=255,width=int(3.6*K))
    a=math.radians(a1 if der else a0);x,y=16+8.6*math.cos(a),16+8.6*math.sin(a);t=a+(math.pi/2 if der else -math.pi/2);c,s=math.cos(t),math.sin(t)
    d.polygon([((x+c*u-s*v)*K,(y+s*u+c*v)*K) for u,v in((8,0),(-1,6.5),(-1,-6.5))],fill=255)
def lin(d,*p,w=3):
    d.line([(x*K,y*K) for x,y in p],fill=255,width=int(w*K),joint='curve')
    for x,y in p:d.ellipse([(x-w/2)*K,(y-w/2)*K,(x+w/2)*K,(y+w/2)*K],fill=255)
def cubo(d,cx,cy,r,w=2.4):
    q=[(cx+r*math.cos(math.radians(30+60*i)),cy+r*math.sin(math.radians(30+60*i))) for i in range(6)];lin(d,*q,q[0],w=w);[lin(d,(cx,cy),q[i],w=w) for i in(1-1,2,4)] if False else [lin(d,(cx,cy),q[i],w=w) for i in(0+1,3,5)]
def rect(d,x0,y0,x1,y1,r=2,w=2.6,f=False):d.rounded_rectangle([x0*K,y0*K,x1*K,y1*K],r*K,outline=255,width=int(w*K),fill=255 if f else None)
pi=math.pi
def vert(d,s):
    flecha(d,-pi/2*s,16,14 if s>0 else 18,10);lin(d,(7,28 if s>0 else 4),(25,28 if s>0 else 4),w=3)
def lista(d):
    for y in(8,16,24):rect(d,5,y-3,11,y+3,1,2,True);lin(d,(15,y),(27,y),w=3)
def pin(d):rect(d,4,5,28,23,3);lin(d,(11,28),(21,28));lin(d,(9,11),(18,11),w=2.4);lin(d,(9,16),(15,16),w=2.4);d.ellipse([20*K,10*K,25*K,15*K],fill=255)
def rayo(d):d.polygon([(x*K,y*K) for x,y in((19,3),(7,18),(14.5,18),(12,29),(25,13),(17,13))],fill=255)
def pincel(d):
    for x in range(3):
        for y in range(3):rect(d,5+x*8,5+y*8,10.5+x*8,10.5+y*8,1,1,True)
def espejo(d):
    lin(d,(16,4),(16,28),w=2);d.polygon([(x*K,y*K) for x,y in((13,7),(13,25),(3,25))],fill=255);d.line([(19*K,7*K),(19*K,25*K),(29*K,25*K),(19*K,7*K)],fill=255,width=2*K)
def traer(d):
    d.ellipse([9*K,5*K,23*K,19*K],outline=255,width=int(3*K));d.polygon([(10.5*K,16*K),(21.5*K,16*K),(16*K,28*K)],fill=255);d.ellipse([13.5*K,9.5*K,18.5*K,14.5*K],fill=255)
def capas(d):
    for i,y in enumerate((10,16,22)):
        q=[(16,y-6),(28,y),(16,y+6),(4,y)];d.polygon([(a*K,b*K) for a,b in q],fill=0 if i else 255);lin(d,*q,q[0],w=2)
    d.polygon([(a*K,b*K) for a,b in((16,4),(28,10),(16,16),(4,10))],fill=255)
def guardar(d):rect(d,5,5,27,27,3);rect(d,10,5,21,13,1,2);rect(d,10,18,22,27,1,2,True)
def carpeta(d):d.polygon([(x*K,y*K) for x,y in((3,7),(12,7),(15,10),(29,10),(29,26),(3,26))],fill=255)
def quitar(d):lin(d,(8,8),(24,24),w=4);lin(d,(24,8),(8,24),w=4)
def ojo(d):d.ellipse([3*K,8*K,29*K,24*K],outline=255,width=int(2.8*K));d.ellipse([11*K,11*K,21*K,21*K],fill=255)
def pegar(d):cubo(d,16,16,12);
def buscar(d):d.ellipse([5*K,5*K,21*K,21*K],outline=255,width=int(3*K));lin(d,(20,20),(27,27),w=4)
F=[lambda d:giro(d,False),lambda d:giro(d,True),lambda d:vert(d,1),lambda d:vert(d,-1),lambda d:flecha(d,-pi/2),lambda d:flecha(d,pi/2),lambda d:flecha(d,0),lambda d:flecha(d,pi),lista,pin,rayo,pincel,espejo,traer,capas,guardar,carpeta,quitar,ojo,pegar,buscar]
at=Image.new('RGBA',(n_*8,n_*4),(255,255,255,0))
for i,f in enumerate(F):q=Image.new('RGBA',(n_,n_),(255,255,255,0));q.putalpha(ico(f));at.paste(q,(i%8*n_,i//8*n_))
png(at,'textures/gui/iconos.png')
# ---- icono del mod
z=Image.new('RGBA',(256,256));d=ImageDraw.Draw(z)
for y in range(256):d.line([(0,y),(256,y)],fill=(int(66-30*y/255),int(24-12*y/255),int(118-50*y/255),255))
f=Image.open(S+'textures/gui/espirales.png').resize((256,384));f.putalpha(f.getchannel('A').point(lambda v:v*50//255));z.alpha_composite(f.crop((0,0,256,256)))
def iso(d,x,y,s,al):
    c=[(196,140,255),(150,92,226),(112,60,190)];a=(x,y-s);h=s*.5;w=s*.87
    d.polygon([(x,y-s),(x+w,y-h),(x,y),(x-w,y-h)],fill=c[0]+(al,));d.polygon([(x-w,y-h),(x,y),(x,y+s),(x-w,y+h)],fill=c[1]+(al,));d.polygon([(x+w,y-h),(x,y),(x,y+s),(x+w,y+h)],fill=c[2]+(al,))
    for u in([(x,y-s),(x+w,y-h),(x,y),(x-w,y-h),(x,y-s)],[(x-w,y-h),(x-w,y+h),(x,y+s),(x+w,y+h),(x+w,y-h)],[(x,y),(x,y+s)]):d.line(u,fill=(236,214,255,255),width=2)
y=Image.new('RGBA',(256,256));dd=ImageDraw.Draw(y);s=30
for a,b,h in sorted([(i,j,k) for i in range(3) for j in range(3) for k in range(3) if k<=[[2,1,0],[1,1,0],[0,0,0]][i][j]],key=lambda t:(t[2],t[0]+t[1])):iso(dd,128+(b-a)*s*.87,(52+(a+b)*s*.5)-h*s+34,s,215)
z.alpha_composite(y);pz=claro(render(P,N,UV,tex,rot(42,-28),size=210,ss=2,amb=.75),1.45);so=Image.new('RGBA',(256,256));so.paste((0,0,0,150),(23,72),pz.getchannel('A'));z.alpha_composite(so.filter(ImageFilter.GaussianBlur(6)));z.alpha_composite(pz,(23,62));png(z.convert('RGB'),'icon.png')
# ---- modelos y receta
js(S+'items/pergamino.json',{'model':{'type':'minecraft:select','property':'minecraft:display_context','cases':[{'when':['gui'],'model':{'type':'minecraft:model','model':ID+':item/pergamino'}}],'fallback':{'type':'minecraft:special','base':ID+':item/pergamino_en_mano','model':{'type':ID+':pergamino'}}}})
js(S+'models/item/pergamino.json',{'parent':'minecraft:item/generated','textures':{'layer0':ID+':item/pergamino'}})
v=lambda r=(0,0,0),t=(0,0,0),s=1:{'rotation':list(r),'translation':list(t),'scale':[s]*3}
js(S+'models/item/pergamino_en_mano.json',{'gui_light':'front','textures':{'particle':ID+':item/pergamino'},'display':{'thirdperson_righthand':v((-20,0,0),(0,1,2.2),.62),'thirdperson_lefthand':v((-20,0,0),(0,1,2.2),.62),'firstperson_righthand':v((-6,-24,2),(-2.2,3.4,0),.62),'firstperson_lefthand':v((-6,24,-2),(-2.2,3.4,0),.62),'ground':v((90,0,0),(0,2,0),.6),'fixed':v((0,180,0),(0,0,0),1),'head':v((0,0,0),(0,8,0),.8)}})
js(R+'data/%s/recipe/pergamino.json'%ID,{'type':'minecraft:crafting_shaped','category':'equipment','pattern':['SPS','PTP','SPS'],'key':{'S':'minecraft:stick','P':'minecraft:paper','T':'minecraft:purple_dye'},'result':{'id':ID+':pergamino','count':1}})
js(R+'data/%s/advancement/recipes/tools/pergamino.json'%ID,{'parent':'minecraft:recipes/root','criteria':{'has_paper':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':'minecraft:paper'}]}},'has_the_recipe':{'trigger':'minecraft:recipe_unlocked','conditions':{'recipes':[ID+':pergamino']}}},'requirements':[['has_the_recipe','has_paper']],'rewards':{'recipes':[ID+':pergamino']}})
js(R+ID+'.mixins.json',{'required':True,'package':'pergamino.mixin','compatibilityLevel':'JAVA_25','client':['ClicMixin','MundoMixin'],'injectors':{'defaultRequire':1}})
if __name__=='__main__':
    o=Image.new('RGBA',(1000,420),(70,40,100,255));o.paste(z,(0,0));o.alpha_composite(icono.resize((256,256),0),(270,0));o.alpha_composite(at.resize((512,256)),(480,0));o.alpha_composite(t.resize((128,150)),(0,265));o.save('/tmp/rec.png')
