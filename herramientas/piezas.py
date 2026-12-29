# Pasa el tablero y las piezas del .blend del usuario a la malla del mod
import pickle,subprocess,struct,sys,numpy as np
M=pickle.load(open('/home/claude/tools/modelo.pkl','rb')); S=3/.5365; CX,CY=(-.241+.211)/2,(-.2235+.2285)/2; ZT=.7735; TAPA=(ZT-.7035)*S
G=lambda W:np.stack([(W[:,0]-CX),W[:,2]-ZT,-(W[:,1]-CY)],1)*S
def tri(m):
    T=[];Q=[]
    for a,n,k in m['P']:
        l=m['L'][a:a+n]
        for i in range(1,n-1): T.append((l[0],l[i],l[i+1]));Q.append(k)
    return np.array(T),np.array(Q)
def normales(V,T):
    n=np.cross(V[T[:,1]]-V[T[:,0]],V[T[:,2]]-V[T[:,0]]); N=np.zeros_like(V)
    for c in range(3): np.add.at(N,T[:,c],n)
    return N/np.maximum(1e-12,np.linalg.norm(N,axis=1,keepdims=True))
def qem(V,T,meta,esc):
    s=f"{len(V)} {len(T)} {meta}\n"+'\n'.join('%.7f %.7f %.7f 0 0'%tuple(v*esc) for v in V)+'\n'+'\n'.join('%d %d %d'%tuple(t) for t in T)
    o=subprocess.run(['/tmp/m/qem'],input=s,capture_output=True,text=True).stdout.split('\n'); a,b=map(int,o[0].split()); P=np.array([x.split() for x in o[1:1+a]],float); F=np.array([x.split() for x in o[1+a:1+a+b]],int); return P[:,:3]/esc,P[:,5].astype(int),F
def ao(V,N,T,L,piso):
    s=f"{len(V)} {len(T)} {L} {piso}\n"+'\n'.join('%.6f %.6f %.6f %.5f %.5f %.5f'%(*v,*n) for v,n in zip(V,N))+'\n'+'\n'.join('%d %d %d'%tuple(t) for t in T); return np.array(subprocess.run(['/tmp/m/ao'],input=s,capture_output=True,text=True).stdout.split(),float)
def cuadros(V,T,clave):
    # junta triangulos vecinos casi planos en cuadrados
    ed={}
    for i,t in enumerate(T):
        for c in range(3): ed.setdefault((min(t[c],t[(c+1)%3]),max(t[c],t[(c+1)%3])),[]).append(i)
    n=np.cross(V[T[:,1]]-V[T[:,0]],V[T[:,2]]-V[T[:,0]]); n/=np.maximum(1e-12,np.linalg.norm(n,axis=1,keepdims=True)); par=[]
    for (a,b),l in ed.items():
        if len(l)!=2 or clave[l[0]]!=clave[l[1]]: continue
        i,j=l; d=n[i]@n[j]
        if d<.8: continue
        c=[x for x in T[i] if x!=a and x!=b][0]; e=[x for x in T[j] if x!=a and x!=b][0]; k=list(T[i]).index(c); q=[c,T[i][(k+1)%3],e,T[i][(k+2)%3]]; p=V[q]; ok=all(np.cross(p[(r+1)%4]-p[r],p[(r+2)%4]-p[(r+1)%4])@(n[i]+n[j])>0 for r in range(4))
        if ok: par.append((-d-.3*0+.2*abs(np.linalg.norm(p[0]-p[2])-np.linalg.norm(p[1]-p[3]))/np.linalg.norm(p[0]-p[2]),i,j,q))
    par.sort(key=lambda x:x[0]); us=set(); Q=[]
    for _,i,j,q in par:
        if i in us or j in us: continue
        us|={i,j}; Q.append(q)
    for i,t in enumerate(T):
        if i not in us: Q.append([t[0],t[1],t[2],t[2]])
    return np.array(Q)
def pieza(nm,meta,giro=0):
    m=M[nm]; V=G(m['W']); lo,hi=V.min(0),V.max(0); base=V[V[:,1]<lo[1]+.02]; V=V-[(base[:,0].min()+base[:,0].max())/2,lo[1],(base[:,2].min()+base[:,2].max())/2]; c,s=np.cos(giro),np.sin(giro); V=np.stack([V[:,0]*c+V[:,2]*s,V[:,1],-V[:,0]*s+V[:,2]*c],1)
    T,K=tri(m); N=normales(V,T); 
    if np.sum(np.einsum('ij,ij->i',V[T[:,0]],np.cross(V[T[:,1]],V[T[:,2]])))<0: T=T[:,::-1]; N=-N
    mat=np.zeros(len(V),int); mat[np.unique(T[K==1])]=1; return V,N,T,K,meta
def reducir(V,N,T,K,meta):
    # el dorado y el cuerpo se reducen por separado para conservar el borde
    PV=[];PN=[];PM=[];F=[];C=[];b=0; tot=len(T)
    for k in (0,1):
        t=T[K==k]
        if len(t)==0: continue
        u,inv=np.unique(t,return_inverse=True); P,o,f=qem(V[u],inv.reshape(-1,3),max(40,int(meta*len(t)/tot*(1 if k==0 else 1.15))),10); PV.append(P);PN.append(N[u][o]);PM.append(np.full(len(P),k));F.append(f+b);C.append(np.full(len(f),k));b+=len(P)
    return np.vstack(PV),np.vstack(PN),np.concatenate(PM),np.vstack(F),np.concatenate(C)
out=[]
def guardar(nm,V,N,A,Mt,UV,Q): out.append((nm,V,N,A,Mt,UV,Q)); print(nm,len(V),'puntos',len(Q),'cuadros','min',V.min(0).round(3),'max',V.max(0).round(3))
P={'peon':('peon_blanco',560),'caballo':('caballo_blanco',1300),'alfil':('alfil_blanco',900),'torre':('torre_blanco',900),'dama':('reina_negro',1100),'rey':('rey_blanco',1300)}
for lod in (1,.34):
    for nm,(o,meta) in P.items():
        V,N,T,K,_=pieza(o,meta,float(sys.argv[1]) if nm=='caballo' and len(sys.argv)>1 else 0); W,n,mt,F,C=reducir(V,N,T,K,int(meta*lod)); a=ao(W,n,F,.25,-.001); guardar(nm+('' if lod==1 else '_lejos'),W,n,a,mt,np.zeros((len(W),2)),cuadros(W,F,C))
# el mueble: tapa, cajones y manijas
PV=[];F=[];K=[];b=0;ya=set()
for nm,meta in (('mesa',900),('cajon_2',420),('cajon_2',420),('aro_2',220),('aro_2',220)):
    m=M[nm]; V=G(m['W']); T,_=tri(m); 
    if np.sum(np.einsum('ij,ij->i',V[T[:,0]]-V.mean(0),np.cross(V[T[:,1]]-V.mean(0),V[T[:,2]]-V.mean(0))))<0: T=T[:,::-1]
    if nm in ya: V=V*[-1,1,-1] # el cajon abierto del modelo se cierra: es el otro dado vuelta
    ya.add(nm); N=normales(V,T); P_,o,f=qem(V,T,meta,3); PV.append((P_,N[o])); F.append(f+b); K.append(np.full(len(f),1 if 'aro' in nm else 0)); b+=len(P_); print(nm,len(f),P_.min(0).round(3),P_.max(0).round(3))
V=np.vstack([p[0] for p in PV]); N=np.vstack([p[1] for p in PV]); F=np.vstack(F); K=np.concatenate(K); a=ao(V,N,F,.35,V[:,1].min()-.002); Q=cuadros(V,F,K); qk=np.array([1 if False else 0]*len(Q)); aro=set(np.unique(F[K==1]))
# veta de la madera: se proyecta segun hacia donde mira cada cara
nv={};VV=[];NN=[];AA=[];MM=[];UU=[];QQ=[]
for q in Q:
    p=V[q[:3]]; fn=np.cross(p[1]-p[0],p[2]-p[0]); e=int(np.argmax(np.abs(fn))); r=[]
    for i in q:
        g=i in aro; k=(i,-1 if g else e)
        if k not in nv:
            nv[k]=len(VV); x,y,z=V[i]; uv=(z/3.1+.5,x/3.1+.5) if e==1 else (z/3.1+.5,y/3.1+.8) if e==0 else (x/3.1+.5,y/3.1+.3); VV.append(V[i]);NN.append(N[i]);AA.append(a[i]);MM.append(1 if g else 2);UU.append(uv)
        r.append(nv[k])
    QQ.append(r)
guardar('mesa',*map(np.array,(VV,NN,AA,MM,UU,QQ)))
with open('/home/claude/mod/common/src/main/resources/assets/ajedrez_pelusa/malla/ajedrez.bin','wb') as f:
    f.write(struct.pack('>i',len(out)))
    for nm,V,N,A,Mt,UV,Q in out:
        b=nm.encode(); f.write(struct.pack('>b',len(b))+b+struct.pack('>ii',len(V),len(Q))); 
        for i in range(len(V)): n=np.clip(np.round(N[i]*127),-127,127).astype(int); f.write(struct.pack('>3f2f3bBB',*V[i],*UV[i],*n,int(np.clip(A[i]*255,0,255)),int(Mt[i])))
        f.write(np.array(Q).astype('>u2').tobytes())
pickle.dump(out,open('/tmp/m/out.pkl','wb')); print('cuadros en total',sum(len(o[6])*(1 if o[0]=='mesa' else {'peon':16,'dama':2,'rey':2}.get(o[0],4)) for o in out if 'lejos' not in o[0]))
