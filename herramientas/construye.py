"""Arma modelos.bin y las texturas del mod a partir de los dos modelos del usuario."""
import sys;sys.path.insert(0,'/home/claude/tools')
import struct,numpy as np
from PIL import Image,ImageDraw,ImageFilter
from scipy import ndimage as nd
from comp import ms,comps
import jackie
RES=sys.argv[1] if len(sys.argv)>1 else '/home/claude/mod/common/src/main/resources/assets/clown_stand'
import os;os.makedirs(RES+'/textures/stand',exist_ok=True);os.makedirs(RES+'/malla',exist_ok=True)
S=lambda a,b,x:(lambda t:t*t*(3-2*t))(np.clip((np.asarray(x,float)-a)/(b-a),0,1))
# ------------------------------------------------------------------ util de mallas
def cuadros(tr,V):
    """junta pares de triangulos vecinos en cuadrados. tr: (n,3) indices de vertices ya unidos."""
    ar={}
    for i,t in enumerate(tr):
        for k in range(3):ar[(t[k],t[(k+1)%3])]=(i,k)
    N=np.cross(V[tr[:,1]]-V[tr[:,0]],V[tr[:,2]]-V[tr[:,0]]);N/=np.linalg.norm(N,axis=1,keepdims=True)+1e-12
    us=np.zeros(len(tr),bool);out=[]
    for i,t in enumerate(tr):
        if us[i]:continue
        us[i]=True;mejor=None
        for k in range(3):
            o=ar.get((t[(k+1)%3],t[k]))
            if o is None or us[o[0]]:continue
            c=N[i]@N[o[0]]
            if c<.85:continue
            q=[t[k],tr[o[0]][(o[1]+2)%3],t[(k+1)%3],t[(k+2)%3]]
            P=V[q];cr=[np.cross(P[(e+1)%4]-P[e],P[(e+2)%4]-P[(e+1)%4])@N[i] for e in range(4)]
            if min(cr)<=0:continue
            l=np.linalg.norm(V[t[k]]-V[t[(k+1)%3]])
            if mejor is None or l>mejor[0]:mejor=(l,o[0],q)
        if mejor:us[mejor[1]]=True;out.append(mejor[2])
        else:out.append([t[0],t[1],t[2],t[2]])
    return np.array(out)
class Malla:
    def __init__(s,nombre,huesos):s.n=nombre;s.h=huesos;s.v=[];s.g=[];s.c=0  # huesos: (nombre,padre,pivote)
    def grupo(s,nombre,P,N,U,A,B,W,tr,borde=0,negro=(.002,.002),unir=True):
        """P,N,U,A,B,W por vertice; tr triangulos. borde: grosor del contorno negro."""
        k={};r=np.empty(len(P),int);L=[]
        for i in range(len(P)):
            q=(*np.round(P[i],5),*np.round(U[i],4),*np.round(N[i],1),A[i],B[i]);
            if q not in k:k[q]=len(L);L.append(i)
            r[i]=k[q]
        L=np.array(L);P,N,U,A,B,W=(np.asarray(x)[L] for x in(P,N,U,A,B,W));tr=r[tr];tr=tr[(tr[:,0]!=tr[:,1])&(tr[:,1]!=tr[:,2])&(tr[:,0]!=tr[:,2])]
        ar=np.linalg.norm(np.cross(P[tr[:,1]]-P[tr[:,0]],P[tr[:,2]]-P[tr[:,0]]),axis=1);tr=tr[ar>1e-9]
        # el frente mira para el lado de la normal
        n=np.cross(P[tr[:,1]]-P[tr[:,0]],P[tr[:,2]]-P[tr[:,0]]);mal=(n*N[tr].sum(1)).sum(1)<0;tr[mal]=tr[mal][:,::-1]
        q=cuadros(tr,P)+s.c;s.g.append((nombre,q));s.v.append((P,N,U,A,B,W));s.c+=len(P)
        if borde:
            k={};r=np.array([k.setdefault((*np.round(p,4),A[i],B[i]),i) for i,p in enumerate(P)]);t=r[tr];t=t[(t[:,0]!=t[:,1])&(t[:,1]!=t[:,2])&(t[:,0]!=t[:,2])]
            k={};c=np.array([k.setdefault(tuple(np.round(p,4)),i) for i,p in enumerate(P)]);f=np.cross(P[t[:,1]]-P[t[:,0]],P[t[:,2]]-P[t[:,0]]);M=np.zeros((len(P),3))
            for e in range(3):np.add.at(M,c[t[:,e]],f/(np.linalg.norm(f,axis=1,keepdims=True)+1e-12))
            M=M[c];M/=np.linalg.norm(M,axis=1,keepdims=True)+1e-9;us=np.unique(t);ix=np.full(len(P),-1);ix[us]=np.arange(len(us))
            Q=P[us]+M[us]*borde;q=cuadros(ix[t][:,::-1],Q)+s.c;s.g.append((nombre+'_borde',q));s.v.append((Q,M[us],np.tile(negro,(len(us),1)),A[us],B[us],W[us]));s.c+=len(us)
    def escribir(s,o):
        ut=lambda t:o.write(struct.pack('>H',len(t.encode()))+t.encode())
        ut(s.n);o.write(struct.pack('>i',len(s.h)))
        for n,p,c in s.h:ut(n);o.write(struct.pack('>i3f',p,*c))
        P,N,U,A,B,W=(np.concatenate([v[k] for v in s.v]) for k in range(6));o.write(struct.pack('>i',len(P)))
        assert len(P)<65536
        N=N/(np.linalg.norm(N,axis=1,keepdims=True)+1e-9)
        o.write(P.astype('>f4').tobytes());o.write(np.clip(N*127,-127,127).round().astype('i1').tobytes());o.write(U.astype('>f4').tobytes());o.write(A.astype('u1').tobytes());o.write(B.astype('u1').tobytes());o.write((np.clip(W,0,1)*255).round().astype('u1').tobytes())
        o.write(struct.pack('>i',len(s.g)))
        for n,q in s.g:ut(n);o.write(struct.pack('>i',len(q)));o.write(q.astype('>u2').tobytes())
        print(s.n,'huesos',len(s.h),'vertices',len(P),{n:len(q) for n,q in s.g})
# ------------------------------------------------------------------ rata
H=[('raiz',-1,(0,0,0)),('cadera',0,(0,.24,0)),('torso',1,(0,.275,0)),('cabeza',2,(0,.375,0)),('orejaI',3,(.052,.475,-.01)),('orejaD',3,(-.052,.475,-.01)),
('gorro',3,(0,.46,-.05)),('gorroM',6,(0,.585,-.07)),('gorroP',7,(0,.70,-.20)),('gorroI1',6,(.11,.47,-.12)),('gorroI2',9,(.172,.385,-.17)),('gorroD1',6,(-.11,.47,-.12)),('gorroD2',11,(-.172,.385,-.17)),
('brazoI',2,(.044,.335,-.018)),('codoI',13,(.095,.330,-.018)),('manoI',14,(.174,.306,-.014)),('brazoD',2,(-.044,.335,-.018)),('codoD',16,(-.095,.330,-.018)),('manoD',17,(-.174,.306,-.014)),
('piernaI',1,(.045,.215,0)),('rodillaI',19,(.065,.115,0)),('pieI',20,(.045,.035,0)),('piernaD',1,(-.045,.215,0)),('rodillaD',22,(-.065,.115,0)),('pieD',23,(-.045,.035,0))]
for k in range(6):H.append(('cola%d'%k,1 if k==0 else 24+k,(0,.262,-.055-k*.075)))
H.append(('espada',15,(.196,.300,.004)));B={h[0]:i for i,h in enumerate(H)}
m=ms['Rat'];nc,l=comps(m);V=m['V']
def cadena(v,pasos,x):
    """pasos: [(hueso,desde,hasta)...]; devuelve a,b,w (w = cuanto de b)"""
    a=np.full(len(x),B[v]);b=a.copy();w=np.zeros(len(x));ant=B[v]
    for h,d,t in pasos:
        s=S(d,t,x);q=s>0;b[q]=B[h];a[q]=ant;w[q]=s[q];ant=B[h]
    return a,b,w
A=np.zeros(len(V),int);Bb=A.copy();W=np.zeros(len(V))
def pon(q,t):A[q],Bb[q],W[q]=t
q=l==5;x,y,z=V[q].T;a,b,w=cadena('cadera',[('torso',.235,.285),('cabeza',.35,.385)],y)
for s,L in((1,'I'),(-1,'D')):
    br=((x*s>.036)&(y>.262)&(y<.362))|((x*s>.075)&(y>.255)&(y<.385));t=cadena('torso',[('brazo'+L,.026,.056),('codo'+L,.066,.125),('mano'+L,.160,.178)],x[br]*s);a[br],b[br],w[br]=t
    pi=(x*s>.0)&(y<.215);t=cadena('cadera',[('pierna'+L,-.215,-.165),('rodilla'+L,-.16,-.065),('pie'+L,-.04,-.026)],-y[pi]);k=S(0,.02,x[pi]*s)
    k=np.where(y[pi]<.15,1,k);t[2][:]*=np.where(t[0]==B['cadera'],k,1);a[pi],b[pi],w[pi]=t
pon(q,(a,b,w))
for c,h in((0,'cabeza'),(2,'cabeza'),(3,'cabeza'),(7,'cabeza'),(10,'cabeza'),(6,'orejaI'),(9,'orejaD'),(1,'torso'),(8,'torso'),(11,'torso'),(14,'gorroI2'),(15,'gorroP'),(16,'gorroD2')):q=l==c;pon(q,(B[h],B[h],0))
q=l==4;pon(q,(B['cadera'],B['torso'],.3));q=l==12;pon(q,(B['torso'],B['cabeza'],.45))
q=l==13;x,y,z=V[q].T;a,b,w=cadena('gorro',[('gorroM',.54,.62),('gorroP',.665,.72)],np.where(np.abs(x)<.09,y+np.clip(-z-.19,0,.1)*1.6,0))
for s,L in((1,'I'),(-1,'D')):
    k=(x*s>.095)&(y<.53);t=cadena('gorro',[('gorro'+L+'1',.095,.135),('gorro'+L+'2',.158,.186)],x[k]*s);a[k],b[k],w[k]=t
pon(q,(a,b,w))
q=l==17;pon(q,cadena('cadera',[('cola0',.05,.058)]+[('cola%d'%k,.055+k*.075-.03,.055+k*.075+.03) for k in range(1,6)],-V[q][:,2]));q=l==18;pon(q,(B['cola2'],B['cola3'],.5))
def esquinas(m,cs,l,f=lambda V:V):
    P=[];N=[];U=[];I=[];T=[]
    for p,u,n in zip(m['polis'],m['uv'],m['n']):
        if cs is not None and l[p[0]] not in cs:continue
        k=len(P)
        for a,b,c in zip(p,u,n):P.append(m['V'][a]);U.append(b);N.append(c);I.append(a)
        for e in range(1,len(p)-1):T.append([k,k+e,k+e+1])
    return np.array(P),np.array(N),np.array(U),np.array(I),np.array(T)
rata=Malla('rata',H);NEG=(.004,.004)
for n,cs in(('cuerpo',[0,1,2,3,4,5,6,7,8,9,10,11,12]),('cola',[17,18]),('gorro',[13,14,15,16])):
    P,N,U,I,T=esquinas(m,cs,l)
    if n=='cuerpo': # los ojos vienen dados vuelta: se ven de los dos lados
        P2,N2,U2,I2,T2=esquinas(m,[7,10],l);rata.grupo('ojos',P2+[0,0,.0012],-N2,U2,A[I2],Bb[I2],W[I2],T2)
    rata.grupo(n,P,N,U,A[I],Bb[I],W[I],T,.0042 if n!='cola' else .0028,NEG)
# espada de juguete: se endereza para que la hoja apunte hacia adelante (+z) desde la mano
e=ms['Sword'];ne,le=comps(e);c0=e['V'][le==0];ct=c0.mean(0);d=np.linalg.svd(c0-ct)[2][0];mano=np.array([.196,.300,.004]);
if (e['V'][le!=0].mean(0)-ct)@d>0:d=-d
g=e['V'][le==1].mean(0)-e['V'][le==2].mean(0);g-=d*(g@d);g/=np.linalg.norm(g);R=np.stack([np.cross(g,d),g,d]);  # guarda vertical
Pp=(e['V']-ct)@R.T*1.35;t0=Pp[:,2].min();print('largo espada',np.ptp(Pp[:,2]),'guardas z',Pp[le==1][:,2].mean(),Pp[le==2][:,2].mean(),t0)
P,N,U,I,T=esquinas(e,None,le);P=Pp[I]+mano-[0,0,t0+.028];N=N@R.T;h=np.full(len(P),B['espada']);rata.grupo('espada',P,N,U,h,h,np.zeros(len(P)),T,.0042,NEG)
# ojo del sombrero: del mismo tamanio que el hueco
hu=np.array([0,.4825,-.040]);rx,ry,rz=.108,.0715,.085;P=[];N=[];U=[];T=[];nu,nv=40,24
for i in range(nv+1):
    for k in range(nu+1):
        a,b=np.pi*i/nv,2*np.pi*k/nu;n=np.array([np.sin(a)*np.cos(b),np.sin(a)*np.sin(b),np.cos(a)]);P.append(hu+n*[rx,ry,rz]);N.append(n/[rx,ry,rz]);e=max(np.hypot(n[0],n[1]),1e-6);f=1 if n[2]>=-1e-6 else 1/e;f=1 if e<1e-5 else f;U.append([.5+.49*n[0]*f,.5-.49*n[1]*f])
for i in range(nv):
    for k in range(nu):a=i*(nu+1)+k;T+=[[a,a+1,a+nu+2],[a,a+nu+2,a+nu+1]]
P,N,U=map(np.array,(P,N,U));N/=np.linalg.norm(N,axis=1,keepdims=True);h=np.full(len(P),B['cabeza']);rata.grupo('ojo',P,N,U,h,h,np.zeros(len(P)),np.array(T))
# ------------------------------------------------------------------ caja
def caja():
    PP=[];NN=[];UU=[];TT=[];part=[];k0=0;fino=[]
    for k,mm in enumerate((5,6)):
        V,N,U,I,_=jackie.malla(mm);a=jackie.j['meshes'][mm]['primitives'][0]['attributes'];J=jackie.acc(a['JOINTS_0']);w=jackie.acc(a['WEIGHTS_0']);jo=J[np.arange(len(J)),w.argmax(1)]
        P=(V-[-150,0,0])*[3/207.42,1,3/199.65];y=V[:,1]+.83;ky=3/(166.9+.83);P[:,1]=np.where(y<164.4,y*ky,164.4*ky+(y-164.4)*.0145);N=N/[3/207.42,ky,3/199.65];N/=np.linalg.norm(N,axis=1,keepdims=True)
        PP.append(P);NN.append(N);UU.append(U*[.5,1]+[.5*k,0]);TT.append(I+k0)
        c=P[I].mean(1);ny=np.cross(P[I[:,1]]-P[I[:,0]],P[I[:,2]]-P[I[:,0]]);ny=np.abs(ny[:,1])/(np.linalg.norm(ny,axis=1)+1e-12);suelo=(ny>.9)&(P[I][:,:,1].max(1)<1.2)
        if k==0:part+=[0 if e or q[1]<.06 or (q[1]<.17 and min(abs(q[0]),abs(q[2]))>1.24) else (1 if q[0]<0 else 2) if abs(q[0])>=abs(q[2]) else (3 if q[2]<0 else 4) for q,e in zip(c,suelo)]
        else:
            nm={i:n for i,n in enumerate(jackie.j['nodes'][s].get('name') for s in jackie.j['skins'][0]['joints'])};part+=[5 if '_r_' in nm[jo[i[0]]] else 6 for i in I]
        k0+=len(P)
    P,N,U,T=map(np.concatenate,(PP,NN,UU,TT));return P,N,U,T,np.array(part)
P,N,U,T,part=caja();print('caja',P.min(0),P.max(0),np.bincount(part))
HC=[('piso',-1,(0,0,0)),('paredXm',0,(-1.42,.03,0)),('paredXp',0,(1.42,.03,0)),('paredZm',0,(0,.03,-1.42)),('paredZp',0,(0,.03,1.42)),('tapaXm',1,(-1.45,2.88,0)),('tapaXp',2,(1.45,2.88,0))]
def recorta(D,pl):
    """corta el poligono D (k,8) por el plano pl=(n,d): devuelve lado<0 y lado>=0"""
    s=D[:,:3]@pl[0]-pl[1];a=[];b=[]
    for i in range(len(D)):
        j=(i+1)%len(D);(a if s[i]<0 else b).append(D[i])
        if (s[i]<0)!=(s[j]<0):t=s[i]/(s[i]-s[j]);q=D[i]+(D[j]-D[i])*t;a.append(q);b.append(q)
    return a,b
# las paredes se cortan en las diagonales para que cada una sea una tapa separada
D=np.concatenate([P,N,U],1);pol=[(D[t],k) for t,k in zip(T,part)];r2=2**-.5;sal=[]
for d,k in pol:
    if 1<=k<=4:
        t=[d]
        for pl in(((r2,0,r2),0),((r2,0,-r2),0)):
            t=[np.array(z) for x in t for z in recorta(x,(np.array(pl[0]),pl[1])) if len(z)>2]
        for x in t:c=x[:,:3].mean(0);sal.append((x,(1 if c[0]<0 else 2) if abs(c[0])>=abs(c[2]) else (3 if c[2]<0 else 4)))
    else:sal.append((d,k))
def tri(sal):
    Q=[];TT=[];K=[]
    for d,k in sal:
        o=len(Q);Q+=list(d);K+=[k]*len(d);TT+=[[o,o+e,o+e+1] for e in range(1,len(d)-1)]
    return np.array(Q),np.array(TT),np.array(K)
cj=Malla('caja',HC);NC=(.001,.002);Q,TT,K=tri(sal);cj.grupo('todo',Q[:,:3],Q[:,3:6],Q[:,6:],K,K,np.zeros(len(Q)),TT,.02,NC)
# pompones en las cuatro esquinas de la tapa, los del gorro
px,nx,ux,ix,tx=esquinas(m,[14],l);cx=(px.min(0)+px.max(0))/2
def pompon(M,dest=None):
    r=[]
    for sx in(-1,1):
        for sz in(-1,1):c=np.array([sx*1.47,3.02,sz*1.47]);r.append(((px-cx)/.032*.15+c,sx,sz))
    return r
pd=np.array([0,0]);
for p,sx,sz in pompon(0):h=np.full(len(p),5 if sx<0 else 6);cj.grupo('pompon%d%d'%(sx>0,sz>0),p,nx,ux,h,h,np.zeros(len(p)),tx,.018,NEG)
# ---- la misma caja en pedazos
rng=np.random.default_rng(11);ped=[]
def parte(ps,n):
    if n<=1 or len(ps)==0:ped.append(ps);return
    c=np.concatenate([d[:,:3] for d in ps]);lo,hi=c.min(0),c.max(0);t=hi-lo;e=t/ (t.max()+1e-9)
    n0=rng.normal(size=3)*.45*e+np.eye(3)[int(t.argmax())]*rng.choice([-1,1]);n0/=np.linalg.norm(n0);c0=(lo+hi)/2+rng.uniform(-.15,.15,3)*t;a=[];b=[]
    for d in ps:
        u,v=recorta(d,(n0,c0@n0))
        if len(u)>2:a.append(np.array(u))
        if len(v)>2:b.append(np.array(v))
    parte(a,n//2);parte(b,n-n//2)
for k in range(7):parte([d for d,q in sal if q==k],8 if k<5 else 7)
ped=[p for p in ped if p];HP=[];cp=Malla('pedazos',HP);sal2=[]
for i,ps in enumerate(ped):
    c=np.concatenate([d[:,:3] for d in ps]);HP.append(('p%d'%i,-1,tuple((c.min(0)+c.max(0))/2)));sal2+=[(d,i) for d in ps]
Q,TT,K=tri(sal2);n0=len(HP)
for p,sx,sz in pompon(0):HP.append(('p',-1,tuple(p.mean(0))))
cp.grupo('todo',Q[:,:3],Q[:,3:6],Q[:,6:],K,K,np.zeros(len(Q)),TT,.02,NC)
for i,(p,sx,sz) in enumerate(pompon(0)):h=np.full(len(p),n0+i);cp.grupo('pompon%d'%i,p,nx,ux,h,h,np.zeros(len(p)),tx,.018,NEG)
# ------------------------------------------------------------------ espada de luz: la punta mira a +z, la guarda en z=0. largo 1
def lofter(sec):
    P=[];T=[];k=len(sec[0])
    for s in sec:P+=s
    for i in range(len(sec)-1):
        for e in range(k):a=i*k+e;b=i*k+(e+1)%k;T+=[[a,b,b+k],[a,b+k,a+k]]
    return np.array(P,float),np.array(T)
rombo=lambda z,a,b:[[a,0,z],[0,b,z],[-a,0,z],[0,-b,z]]
hoja=lofter([rombo(0,.040,.013),rombo(.05,.042,.014),rombo(.8,.032,.011),rombo(1,.001,.001)]);mango=lofter([rombo(-.30,.001,.001),rombo(-.29,.022,.022),rombo(-.255,.022,.022),rombo(-.25,.011,.011),rombo(-.02,.013,.013)])
gd=lofter([[[x,.015*f,-.016*f],[x,.015*f,.016*f],[x,-.015*f,.016*f],[x,-.015*f,-.016*f]] for x,f in((-.17,.01),(-.165,1.2),(-.13,1),(0,1.3),(.13,1),(.165,1.2),(.17,.01))]);halo=lofter([rombo(-.02,.10,.07),rombo(.1,.13,.09),rombo(.8,.11,.075),rombo(1.1,.001,.001)])
es=Malla('luz',[('luz',-1,(0,0,0))])
for n,(P,T),v in(('hoja',hoja,.25),('mango',mango,.75),('guarda',gd,.75),):
    f=np.cross(P[T[:,1]]-P[T[:,0]],P[T[:,2]]-P[T[:,0]]);NN=np.zeros_like(P)
    for e in range(3):np.add.at(NN,T[:,e],f)
    c=P*[1,1,0] if n!='guarda' else P*[0,1,1];NN=c/(np.linalg.norm(c,axis=1,keepdims=True)+1e-9);z=np.zeros(len(P),int)
    u=np.stack([np.where(np.abs(P[:,0])>.02,.9,.5),np.full(len(P),v)],1);u[:,0]=np.where(n=='halo',np.clip(P[:,2]*.8+.05,0,1),u[:,0]);es.grupo(n,P,NN,u,z,z,z.astype(float),T)
# resplandor: tres laminas cruzadas que se apagan hacia los bordes
P=[];U=[];TT=[];NN=[]
for a in(0,np.pi/3,2*np.pi/3):
    k=len(P);d=np.array([np.cos(a)*.17,np.sin(a)*.17,0]);P+=[-d+[0,0,-.12],d+[0,0,-.12],d+[0,0,1.14],-d+[0,0,1.14]];U+=[[0,0],[1,0],[1,1],[0,1]];NN+=[[-np.sin(a),np.cos(a),0]]*4;TT+=[[k,k+1,k+2],[k,k+2,k+3]]
z=np.zeros(len(P),int);es.grupo('halo',np.array(P,float),np.array(NN,float),np.array(U,float),z,z,z.astype(float),np.array(TT))
with open(RES+'/malla/modelos.bin','wb') as o:
    todos=[rata,cj,cp,es];o.write(struct.pack('>i',len(todos)))
    for t in todos:t.escribir(o)
