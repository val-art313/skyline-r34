"""Convierte Wings.lwo (ya leido en m.pkl) en alas.bin y arma la textura. Una sola ala: la otra es el espejo.
Espacio del cuerpo en Minecraft, en bloques: x hacia afuera, y hacia abajo, z hacia la espalda, con el origen en el hombro."""
import pickle,struct,sys,numpy as np
from PIL import Image
from collections import defaultdict
from scipy.interpolate import PchipInterpolator
src,tex,out,png=sys.argv[1:5]
P,F,UV,S,comp=pickle.load(open(src,'rb'));ESC=.92;R=np.array([.062,.69,-.02])
Q=(P-R)*[ESC,-ESC,ESC];rng=np.random.default_rng(7)
EX,EY=.20*ESC,-.03*ESC
# al abrirse, el antebrazo baja hacia afuera (-1) y las plumas largas suben hacia afuera (+1)
CURVA=PchipInterpolator([-11,-10,62,112,172,231],[0,0,1,.1,-1,-1])
def abanico(p):
    f=np.degrees(np.arctan2(p[0]-EX,p[1]-EY));f+=360 if f<-135 else 0
    return float(CURVA(np.clip(f,-10,230)))
def dobla(p):
    k=np.clip((p[0]-EX)/(.75*ESC),0,1);return k*k*(3-2*k)*.6+k*.4
# atlas 1024x1024: arriba la pluma (1024x~504 util), abajo la piel repetida 2x1
UVP=lambda u,v:(.004+u*.992,.004+(1-v)*.484)
UVK=lambda u,v:(u*.5,.5+(1-v)*.5*.5+.0)
g=defaultdict(list)
for i,c in enumerate(comp):g[c].append(i)
def normales(fs):
    N=defaultdict(lambda:np.zeros(3))
    for i in fs:
        f=F[i];n=np.cross(Q[f[1]]-Q[f[0]],Q[f[2]]-Q[f[0]])+(np.cross(Q[f[2]]-Q[f[0]],Q[f[3]]-Q[f[0]]) if len(f)>3 else 0)
        for k in f:N[k]+=n
    return {k:v/(np.linalg.norm(v)+1e-12) for k,v in N.items()}
RAIZ=np.array([.95,.9]);PUNTA=np.array([.03,.6]);EJE=PUNTA-RAIZ
flex=lambda uv:float(np.clip((np.array(uv)-RAIZ)@EJE/(EJE@EJE),0,1))
det=[];leve=[] # piezas: (abanico, dobla, fase, vuelo, vertices, caras)
def pieza_pluma(fs):
    N=normales(fs);v=[];ix={};car=[]
    datos=[(k,tuple(np.round(UV[i][j],5)),Q[k]) for i in fs for j,k in enumerate(F[i])]
    raiz=datos[int(np.argmin([np.sum((np.array(d[1])-RAIZ)**2) for d in datos]))][2];punta=datos[int(np.argmin([np.sum((np.array(d[1])-PUNTA)**2) for d in datos]))][2]
    largo=np.linalg.norm(punta-raiz);tono=rng.uniform(.95,1.0);fase=rng.uniform(0,6.283);w,b=abanico(raiz),dobla(raiz)
    if raiz[0]<-.2:return # una pluma suelta del original, sin base: quedaba flotando
    if punta[1]>.45 and punta[0]<.10:w,b=.75,.1;print('pluma del centro',raiz.round(2),punta.round(2)) # las de mas adentro se cruzarian por delante de la espalda
    nm=np.mean([N[k] for k in N],0);nm/=np.linalg.norm(nm)+1e-9
    if nm[2]<0:nm=-nm
    def vert(p,uv,n):
        n=n if n[2]*nm[2]+n[0]*nm[0]+n[1]*nm[1]>0 else -n;f=flex(uv);som=tono*(.80+.20*min(1,f*2.2));n=n*.55+np.array([0,0,.45]);n/=np.linalg.norm(n)+1e-9;return (*p,*UVP(*uv),*n,f*largo,som)
    for i in fs:
        q=[]
        for j,k in enumerate(F[i]):
            key=(k,tuple(np.round(UV[i][j],5)))
            if key not in ix:ix[key]=len(v);v.append(vert(Q[k],UV[i][j],N[k]))
            q.append(ix[key])
        car.append(q if len(q)==4 else q+[q[2]])
    det.append((w,b,fase,nm,v,car))
    # version liviana: la misma pluma con dos cuadrados, ajustada a la curva de la original
    U=np.array([d[1] for d in datos]);X=np.array([d[2] for d in datos]);t=U@np.array([1,0]);s=U[:,1]
    A=np.stack([np.ones_like(t),t,s,t*t,t*s,s*s],1);co,*_=np.linalg.lstsq(A,X,rcond=1e-6);u0,u1,v0,v1=t.min(),t.max(),s.min(),s.max();vv=[]
    for a in(u1,(u0+u1)/2,u0):
        for c in(v0,v1):vv.append(vert(np.array([1,a,c,a*a,a*c,c*c])@co,(a,c),nm))
    leve.append((w,b,fase,nm,vv,[[0,1,3,2],[2,3,5,4]]))
def piel(fs,dest,paso=1):
    N=normales(fs);vs={}
    for i in fs:
        f=F[i];u=np.array(UV[i]);u=u-np.floor(u.min(0)+1e-6);u=np.clip(u,0,2);q=[]
        for j,k in enumerate(f):
            key=(k,round(u[j][0],4),round(u[j][1],4))
            if key not in vs:
                vs[key]=len(vs);p=Q[k];dest.append((abanico(p),dobla(p),0.,np.zeros(3),[(*p,(u[j][0]%2)*.5*.999,.5+.25*(2-u[j][1])*.999,*N[k],0,.93)],[]))
            q.append(vs[key])
        cp.append(q if len(q)==4 else q+[q[2]])
for c,fs in g.items():
    if P[F[fs[0]][0]][0]<0:continue
    if S[fs[0]]==0:pieza_pluma(fs)
np_=len(det);cp=[]
for c,fs in g.items():
    if P[F[fs[0]][0]][0]>0 and S[fs[0]]==1:
        n0=len(det);cp=[];piel(fs,det);cd=cp;n1=len(leve);cp=[];piel(fs,leve);cl=cp
def escribir(o,ps,caras_piel):
    base=0;caras=[];nv=sum(len(p[4]) for p in ps);bases=[]
    for p in ps:bases.append(base);caras+=[[base+k for k in q] for q in p[5]];base+=len(p[4])
    n=next(i for i,p in enumerate(ps) if not p[5]);caras+=[[bases[n]+k for k in q] for q in caras_piel]
    o.write(struct.pack('>iii',len(ps),nv,len(caras)))
    for w,b,f,nm,v,_ in ps:o.write(struct.pack('>6fi',w,b,f,*nm,len(v)))
    for p in ps:
        for v in p[4]:o.write(struct.pack('>10f',*v))
    todos=[v for p in ps for v in p[4]]
    for q in caras:
        a,b2,c=(np.array(todos[k][:3]) for k in q[:3]);d=np.array(todos[q[3]][:3]);n=np.cross(b2-a,c-a)+np.cross(c-a,d-a)
        if n@np.array(todos[q[0]][5:8])<0:q=q[::-1] # el frente de cada cara mira para el lado de su normal
        o.write(struct.pack('>4H',*q))
    print('piezas',len(ps),'vertices',nv,'caras',len(caras))
with open(out,'wb') as o:o.write(struct.pack('>2f',EX,EY));escribir(o,det,cd);escribir(o,leve,cl)
# ---- textura
f=Image.open(tex+'/Feather.jpg').convert('RGB').resize((1016,496),Image.LANCZOS);a=Image.open(tex+'/Feather A.jpg').convert('L').resize((1016,496),Image.LANCZOS)
fa=np.asarray(f).astype(float);al=np.asarray(a).astype(float)/255
# el color de afuera de la pluma es blanco: se corre el de adentro hacia el borde para que no quede un contorno
from scipy.ndimage import gaussian_filter as gf
m=np.clip((al-.35)/.4,0,1);res=fa.copy();peso=m.copy()[...,None]
for r in(3,8,24):
    c=gf(fa*m[...,None],(r,r,0));k=gf(m,r)[...,None];res=np.where(peso>.98,res,res*peso+(1-peso)*c/(k+1e-6));peso=np.maximum(peso,np.clip(k*8,0,1))
res=np.where(peso<.02,225,res)
lum=res.mean(-1,keepdims=True);res=res*.55+lum*.45;res=255*(np.clip(res/250,0,1)**.62);res*= [1.0,.992,.972]
al2=np.clip((al-.16)/.5,0,1)
T=np.zeros((1024,1024,4));T[...,:3]=res.mean((0,1));T[4:500,4:1020,:3]=res;T[4:500,4:1020,3]=al2*255
w=np.asarray(Image.open(tex+'/Wing.jpg').convert('RGB').resize((512,256),Image.LANCZOS)).astype(float)
w=w*.7+235*.3
for y in(512,768):
    for x in(0,512):T[y:y+256,x:x+512,:3]=w;T[y:y+256,x:x+512,3]=255
Image.fromarray(np.clip(T,0,255).astype('uint8'),'RGBA').save(png,optimize=True)
