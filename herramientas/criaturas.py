"""Pasa los tres modelos del usuario al formato del mod: menos triangulos, huesos y animaciones.  uso: criaturas.py carpeta_con_los_modelos"""
import sys,os,heapq,struct; import numpy as np; from PIL import Image; sys.path.insert(0,os.path.dirname(__file__)); import malla as M, esq
from scipy.sparse import coo_matrix; from scipy.sparse.csgraph import dijkstra
S=sys.argv[1]; A=os.path.join(os.path.dirname(__file__),'../common/src/main/resources/assets/agujero_negro/'); os.makedirs(A+'modelos',exist_ok=True)
def unir(V,T,UV,TU): # una esquina por cada par punto+imagen
    k={}; P=[];U=[];O=[];R=[]
    for t,u in zip(T,TU):
        q=[]
        for a,b in zip(t,u):
            c=(int(a),round(float(UV[b][0]),5),round(float(UV[b][1]),5))
            if c not in k: k[c]=len(P); P.append(V[a]); U.append(UV[b]); O.append(a)
            q.append(k[c])
        R.append(q)
    return np.array(P),np.array(U),np.array(O),np.array(R)
def achicar(P,U,O,T,meta):
    """Junta puntos de a uno, el que menos cambia la forma primero. No toca las costuras de la imagen."""
    n=len(P); cnt=np.bincount(O); fijo=cnt[O]>1; Q=np.zeros((n,4,4)); vec=[set() for _ in range(n)]; T=[list(t) for t in T]; vivo=[True]*len(T)
    for i,t in enumerate(T):
        a,b,c=P[t]; nn=np.cross(b-a,c-a); l=np.linalg.norm(nn)
        if l>1e-14: nn/=l; p=np.r_[nn,-nn@a]; K=np.outer(p,p)*l; 
        else: K=np.zeros((4,4))
        for v in t: Q[v]+=K; vec[v].add(i)
    from collections import Counter
    for (a,b),k in Counter(tuple(sorted((O[t[i]],O[t[(i+1)%3]]))) for t in T for i in range(3)).items():
        if k==1: fijo|=(O==a)|(O==b) # los bordes abiertos tampoco
    ver=[0]*n; h=[]
    def costo(u,v): x=np.r_[P[v],1]; return x@(Q[u]+Q[v])@x+1e-9*((P[u]-P[v])**2).sum()
    def meter(u):
        if fijo[u]: return
        w={x for i in vec[u] for x in T[i]}-{u}
        if w: c,v=min((costo(u,v),v) for v in w); heapq.heappush(h,(c,u,v,ver[u]))
    for u in range(n): meter(u)
    queda=len(T)
    while queda>meta and h:
        c,u,v,k=heapq.heappop(h)
        if k!=ver[u] or not vec[u]: continue
        mal=False
        for i in vec[u]:
            if v in T[i]: continue
            a=P[T[i]]; b=P[[v if x==u else x for x in T[i]]]; n0=np.cross(a[1]-a[0],a[2]-a[0]); n1=np.cross(b[1]-b[0],b[2]-b[0])
            if n0@n1<=.25*np.linalg.norm(n0)*np.linalg.norm(n1): mal=True; break
        if mal: ver[u]+=1; continue
        toca=set()
        for i in list(vec[u]):
            if v in T[i]:
                for x in T[i]: vec[x].discard(i)
                vivo[i]=False; queda-=1; toca|=set(T[i])
            else: T[i]=[v if x==u else x for x in T[i]]; vec[v].add(i); toca|=set(T[i])
        vec[u]=set(); Q[v]+=Q[u]; ver[u]+=1
        for x in toca-{u}: ver[x]+=1; meter(x)
    T=np.array([t for t,k in zip(T,vivo) if k]); us=np.unique(T); m=-np.ones(n,int); m[us]=np.arange(len(us)); return P[us],U[us],O[us],m[T]
def normales(P,O,T): # parejas a traves de las costuras
    N=np.zeros((O.max()+1,3)); c=np.cross(P[T[:,1]]-P[T[:,0]],P[T[:,2]]-P[T[:,0]])
    for j in range(3): np.add.at(N,O[T[:,j]],c)
    N=N[O]; return N/(np.linalg.norm(N,axis=1)[:,None]+1e-12)
def pesos(P,O,T,pad,piv,fin,grupo=None,pot=5,suave=6):
    """Cada punto sigue a los huesos que tiene mas cerca. grupo: para cada punto, que huesos puede seguir."""
    D=np.zeros((len(P),len(piv)))
    for b in range(len(piv)):
        a,c=piv[b],fin[b]; d=c-a; t=np.clip(((P-a)@d)/max(d@d,1e-12),0,1); D[:,b]=np.linalg.norm(P-a-t[:,None]*d,axis=1)
    if grupo is not None: D=np.where(grupo,D,1e3)
    W=1/(D+1e-3)**pot; W/=W.sum(1)[:,None]; n=O.max()+1; E=np.unique(np.sort(np.vstack([O[T[:,[0,1]]],O[T[:,[1,2]]],O[T[:,[2,0]]]]),1),axis=0); w=np.zeros((n,len(piv))); w[O]=W; g=np.bincount(E.ravel(),minlength=n)[:,None]
    for _ in range(suave): s=np.zeros_like(w); np.add.at(s,E[:,0],w[E[:,1]]); np.add.at(s,E[:,1],w[E[:,0]]); w=.5*w+.5*s/np.maximum(g,1)
    return w[O]
def guardar(n,P,U,N,W,T,pad,piv,clips):
    I=np.argsort(-W,1)[:,:3]; 
    if I.shape[1]<3: I=np.pad(I,((0,0),(0,3-I.shape[1])))
    w=np.take_along_axis(W,I,1); w/=w.sum(1)[:,None]; q=np.round(w*255).astype(int); q[:,0]+=255-q.sum(1)
    with open(A+f'modelos/{n}.bin','wb') as f:
        f.write(struct.pack('>i',len(piv)))
        for p,x in zip(pad,piv): f.write(struct.pack('>ifff',p,*x))
        f.write(struct.pack('>i',len(P)))
        for i in range(len(P)): f.write(struct.pack('>fffff3b3B3B',*P[i],U[i][0],1-U[i][1],*np.round(N[i]*127).astype(int),*I[i],*q[i]))
        f.write(struct.pack('>i',len(T))); f.write(T.astype('>u2').tobytes()); f.write(struct.pack('>i',len(clips)))
        for c in clips: f.write(struct.pack('>i',len(c))); f.write(np.asarray(c).astype('>f4').tobytes())
    print(n,len(P),'puntos',len(T),'triangulos',len(piv),'huesos',os.path.getsize(A+f'modelos/{n}.bin')//1024,'KB')
def imagen(n,base,ao=None,luz=1.,lado=512):
    b=np.array(Image.open(base).convert('RGB').resize((lado,lado),Image.LANCZOS),float)
    if ao: b*=.35+.65*np.array(Image.open(ao).convert('L').resize((lado,lado),Image.LANCZOS),float)[...,None]/255
    Image.fromarray(np.clip(255*(b/255*luz)**.82,0,255).astype('uint8')).save(A+f'textures/entity/{n}.png',optimize=True)

def cuchillas():
    d=S+'/blade-monster/'; r,V,T,UV,TU=M.malla(d+'source/BladeMonster.fbx'); P,U,O,T=unir(V,T,UV,TU); P,U,O,T=achicar(P,U,O,T,3600); P=P-[0,P[:,1].min(),0]; P*=2.35/P[:,1].max(); k=2.35/1.653; h=lambda x,y:(x*k,(y-.018)*k)
    def z(x,y,r=.09): m=(np.abs(P[:,0]-x)<r)&(np.abs(P[:,1]-y)<.06); return P[m,2].mean() if m.any() else 0
    pt=lambda x,y:(lambda a,b:np.array([a,b,z(a,b)]))(*h(x,y))
    # 0 cadera 1 panza 2 pecho 3 cabeza | brazo: hombro codo hoja | pierna: muslo canilla pie
    pad=[-1,0,1,2]; piv=[pt(0,1.0),pt(0,1.10),pt(0,1.2),pt(0,1.46)]; fin=[pt(0,1.05),pt(0,1.2),pt(0,1.42),pt(0,1.62)]
    for s in(1,-1): b=len(piv); J=[pt(s*.158,1.38),pt(s*.231,1.145),pt(s*.385,.737),pt(s*.53,.27)]; pad+=[2,b,b+1]; piv+=J[:3]; fin+=J[1:]
    for s in(1,-1): b=len(piv); J=[pt(s*.077,1.0),pt(s*.12,.557),pt(s*.103,.224),pt(s*.103,.03)]; pad+=[0,b,b+1]; piv+=J[:3]; fin+=J[1:]
    g=np.ones((len(P),len(piv)),bool); g[P[:,0]<-.03,4:7]=0; g[P[:,0]>.03,7:10]=0; g[P[:,0]<0,10:13]=0; g[P[:,0]>0,13:16]=0; g[P[:,1]<h(0,.9)[1],0:4]=0
    lim=h(.14,0)[0]; baja=P[:,1]<h(0,1.12)[1]; g[(np.abs(P[:,0])<h(.17,0)[0])&baja,4:10]=0
    W=pesos(P,O,T,pad,piv,fin,g); guardar('cuchillas',P,U,normales(P,O,T),W,T,pad,piv,[]); imagen('cuchillas',d+'textures/BladeMonster_Albedo.jpg',d+'textures/BladeMonster_AO.jpg',1.5); return P,U,T,W,pad,np.array(piv)
def tejedora():
    d=S+'/spider-monster/'; r,V,T,UV,TU=M.malla(d+'source/SpiderMonster.fbx'); P,U,O,T=unir(V,T,UV,TU); P,U,O,T=achicar(P,U,O,T,3800); P=P-[0,P[:,1].min(),0]; P*=1.9/P[:,1].max()
    n=O.max()+1; X=np.zeros((n,3)); X[O]=P; us=np.unique(O); E=np.vstack([O[T[:,[0,1]]],O[T[:,[1,2]]],O[T[:,[2,0]]]]); g=coo_matrix((np.linalg.norm(X[E[:,0]]-X[E[:,1]],axis=1)+1e-9,(E[:,0],E[:,1])),(n,n)).tocsr()
    baj=us[X[us,1]<.28]; c=[]
    for v in baj[np.argsort(X[baj,1])]:
        if all(np.hypot(*(X[v]-X[w])[[0,2]])>.4 for w in c): c.append(v)
    c.sort(key=lambda v:np.arctan2(X[v,2],X[v,0])); D=dijkstra(g,False,c); cual=D.argmin(0); dm=D.min(0); print('patas',len(c),np.round(X[c],2).tolist())
    alto=.46*P[:,1].max(); base=X[us][(np.hypot(X[us,0],X[us,2])<.35)&(X[us,1]<1.05)]; cy=base[:,1].mean(); pad=[-1,0,1]; yt=P[:,1].max(); cz=lambda y:P[np.abs(P[:,1]-y)<.05][:,2].mean(); piv=[np.array([0,cy,0.]),np.array([0,cy+.14,cz(cy+.2)]),np.array([0,cy+.6,cz(cy+.6)])]; fin=[piv[1],piv[2],np.array([0,yt-.1,cz(yt-.15)])]; gr=np.zeros((len(P),3+3*len(c)),bool); gr[:,:3]=1
    for j,v in enumerate(c):
        m=us[(cual[us]==j)&(X[us,1]<cy+.2)]; L=[]; 
        for q in np.arange(0,2.6,.06):
            s=m[np.abs(dm[m]-q)<.05]
            if len(s)>3 and np.hypot(*X[s].mean(0)[[0,2]])>.2: L.append(X[s].mean(0))
        L=np.array(L)[::-1]; # de la cadera a la punta; los codos donde mas se dobla
        best=min(((sum(np.linalg.norm(np.cross(L[a:b+1]-L[a],(L[b]-L[a])/np.linalg.norm(L[b]-L[a])),axis=1).sum() for a,b in((0,i),(i,k),(k,len(L)-1))),i,k) for i in range(3,len(L)-6) for k in range(i+3,len(L)-3))); J=[L[0],L[best[1]],L[best[2]],L[-1]]; b=len(piv); pad+=[0,b,b+1]; piv+=J[:3]; fin+=J[1:]; gr[:,b:b+3]=(cual[O]==j)[:,None]&(P[:,1]<cy+.2)[:,None]
    lejos=np.hypot(P[:,0],P[:,2])>.42; gr[lejos&(P[:,1]<cy+.2),:3]=0
    W=pesos(P,O,T,pad,piv,fin,gr); guardar('tejedora',P,U,normales(P,O,T),W,T,pad,piv,[]); imagen('tejedora',d+'textures/SM_Base.jpg',d+'textures/SM_AO.jpg',1.35); return P,U,T,W,pad,np.array(piv)
def aullador():
    d=S+'/air-screamer/'; r,V,T,UV,TU=M.malla(d+'source/REDBIRD.fbx'); e=esq.Esq(r); rai=[i for i,c in enumerate(e.clu) if e.nom[c[0]]=='bone01'][0]; W0=np.zeros((len(V),len(e.clu)))
    for i,(b,I,w,_,_) in enumerate(e.clu): W0[I,i]=w
    P,U,O,T=unir(V,T,UV,TU); W=W0[O]; c0=V[e.clu[rai][1]].mean(0); esc=3.6/72894.9; clips=[]
    def mats(t): m=np.array(e.piel(V,t))[:,:3,:]; o=m[rai]@np.r_[c0,1]; m[:,:,3]-=o; m*=esc; return m
    for ini,dur,lazo in((1.133,1.2,1),(8.1,.6,0),(6.95,.75,0),(9.0,.65,0)): # vuela, planea, chilla, muere
        n=int(round(dur*30)); ts=ini+np.arange(n+(0 if lazo else 1))/30; C=np.array([mats(t) for t in ts])
        if lazo: q=mats(ini+dur)-mats(ini); C-=q*(np.arange(n)/n)[:,None,None,None]
        clips.append(C)
    N=np.zeros_like(P); m=clips[0][0]; X=pos(P,W,m); N=normales(X,O,T); R=np.einsum('vb,bij->vij',W,m[:,:,:3]); N=np.einsum('vji,vj->vi',R,N); N/=np.linalg.norm(N,axis=1)[:,None]+1e-20
    guardar('aullador',P,U,N,W,T,[-1]*len(e.clu),np.zeros((len(e.clu),3)),clips); im=np.array(Image.open(d+'textures/REBIRD.png').convert('RGBA'),float); im[...,:3]=255*(im[...,:3]/255)**.52; im[im[...,3]==0]=0; Image.fromarray(im.clip(0,255).astype('uint8')).save(A+'textures/entity/aullador.png',optimize=True); return P,U,T,W,clips
def pos(P,W,m): H=np.c_[P,np.ones(len(P))]; return np.einsum('vb,bij,vj->vi',W,m,H)
if __name__=='__main__':
    from PIL import ImageDraw
    F=[]; B=(np.array([-1.5,-.1,-1.5]),np.array([1.5,2.6,1.5])); rot=lambda p,ax,g:(lambda R:np.c_[R,p-R@p])(esq.Ro.from_rotvec(np.radians(g)*np.array(ax,float)).as_matrix())
    def jer(pad,piv,L): # L: {hueso:(eje,grados)}
        G=[]
        for b in range(len(piv)): m=np.vstack([rot(piv[b],*L[b]),[0,0,0,1]]) if b in L else np.eye(4); G.append(G[pad[b]]@m if pad[b]>=0 else m)
        return np.array(G)[:,:3]
    P,U,T,W,pad,piv=cuchillas(); X=M.tex(A+'textures/entity/cuchillas.png'); print(np.round(piv,2).tolist()); uv=U
    for L in({},{4:((1,0,0),-70),5:((1,0,0),-40),7:((1,0,0),30),10:((1,0,0),-35),11:((1,0,0),30),13:((1,0,0),30),3:((0,1,0),40)}): F.append(M.dibuja(pos(P,W,jer(pad,piv,L)),T,uv,T,X,.6,caja=B,S=480))
    P,U,T,W,pad,piv=tejedora(); X=M.tex(A+'textures/entity/tejedora.png')
    for L in({},{1:((1,0,0),25),2:((1,0,0),30),3:((0,0,1),30),6:((0,1,0),30),9:((0,1,0),-30),12:((0,0,1),-35),13:((0,0,1),30)}): F.append(M.dibuja(pos(P,W,jer(pad,piv,L)),T,U,T,X,.6,caja=B,S=480))
    P,U,T,W,cl=aullador(); X=M.tex(A+'textures/entity/aullador.png'); B=(np.array([-1.9]*3),np.array([1.9]*3))
    for c,i in((0,0),(0,12),(0,24),(1,10),(2,11),(2,22),(3,19)): F.append(M.dibuja(pos(P,W,cl[c][i]),T,U,T,X,.6,caja=B,S=480))
    F.append(F[0]*0); Image.fromarray(np.vstack([np.hstack(F[i:i+4]) for i in range(0,12,4)])).save('/tmp/cria.png')
