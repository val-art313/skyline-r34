# Escultura de Pelusa: gatita gris atigrada, pecho y patas blancas, orejas grandes. Hecha a mano mirando fotos.
import numpy as np,struct,sys; from PIL import Image,ImageDraw,ImageFilter
rng=np.random.default_rng(313); RES='/home/claude/mod/common/src/main/resources/assets/ajedrez_pelusa/'
A=lambda *x:np.array(x,float); K=1.15 # cabeza grande de gatito
def elip(p,c,r):
    q=(p-c)/r; k=np.linalg.norm(q,axis=-1); g=np.linalg.norm(q/r,axis=-1); return k*(k-1)/np.maximum(g,1e-9)
def cap(p,a,b,ra,rb):
    d=b-a; h=np.clip(((p-a)@d)/(d@d),0,1); return np.linalg.norm(p-(a+h[...,None]*d),axis=-1)-(ra+(rb-ra)*h)
def smin(a,b,k): h=np.clip(.5+.5*(b-a)/k,0,1); return b+(a-b)*h-k*h*(1-h)
def tubo(p,P,R):
    d=1e9*np.ones(p.shape[:-1])
    for i in range(len(P)-1): d=smin(d,cap(p,P[i],P[i+1],R[i],R[i+1]),.02) if i else cap(p,P[i],P[i+1],R[i],R[i+1])
    return d
def curva(P,n):
    P=np.array(P,float); Q=np.vstack([2*P[0]-P[1],P,2*P[-1]-P[-2]]); r=[]
    for i in range(len(P)-1):
        for t in np.linspace(0,1,n,endpoint=False): a,b,c,d=Q[i:i+4]; r.append(.5*(2*b+(c-a)*t+(2*a-5*b+4*c-d)*t*t+(3*b-a-3*c+d)*t**3))
    return np.array(r+[P[-1]])
class Gata:
    def __init__(s,echada):
        s.e=echada; s.H=A(0,.93,.15) if not echada else A(-.06,.60,.33); s.cola=curva([(.0,.13,-.42),(.17,.075,-.50),(.36,.06,-.36),(.43,.06,-.08),(.37,.06,.16)] if not echada else [(.66,.13,-.20),(.80,.08,-.10),(.80,.06,.12),(.68,.06,.30)],4)
    def cabeza(s,p):
        q=(p-s.H)/K; ax=np.abs(q[...,0:1]); sy=np.concatenate([ax,q[...,1:]],-1)
        d=elip(q,A(0,.004,0),A(.178,.146,.160)); d=smin(d,elip(sy,A(.084,-.058,.050),A(.094,.085,.088)),.06); d=smin(d,elip(q,A(0,-.076,.112),A(.086,.070,.080)),.05)
        d=smin(d,elip(sy,A(.026,-.099,.162),A(.034,.032,.034)),.02); d=smin(d,elip(q,A(0,-.134,.126),A(.046,.031,.042)),.03); d=smin(d,elip(q,A(0,-.062,.188),A(.0225,.0165,.018)),.014)
        d=smin(d,elip(q,A(0,-.004,.132),A(.044,.082,.044)),.05); d=-smin(-d,elip(sy,A(.0775,.010,.176),A(.0345,.033,.036)),.013)
        return d*K
    def partes(s,p):
        x=p[...,0:1]; sy=np.concatenate([np.abs(x),p[...,1:]],-1); r={}
        if not s.e:
            c=elip(p,A(0,.29,-.22),A(.225,.275,.25)); c=smin(c,cap(p,A(0,.36,-.16),A(0,.63,.04),.205,.15),.1); c=smin(c,elip(p,A(0,.55,.09),A(.14,.19,.12)),.08); c=smin(c,cap(p,A(0,.62,.05),A(0,.80,.1),.13,.115),.08)
            c=smin(c,elip(sy,A(.165,.21,-.12),A(.1,.185,.2)),.06); c=smin(c,elip(sy,A(.185,.045,.09),A(.055,.045,.12)),.035); hombro=elip(sy,A(.1,.5,.07),A(.075,.13,.09)); c=smin(c,hombro,.05)
            def pata(q): 
                d=tubo(q,[A(.092,.5,.09),A(.094,.27,.125),A(.09,.075,.15)],[.066,.052,.045]); d=smin(d,elip(q,A(.09,.043,.185),A(.056,.044,.078)),.03)
                for k in (-1.5,-.5,.5,1.5): d=smin(d,elip(q,A(.09+k*.025,.034,.242-.006*abs(k)),A(.0165,.026,.028)),.008)
                return d
            r['pd']=pata(p*A(-1,1,1)); r['pi']=pata(p)
        else:
            c=cap(p,A(.08,.25,.12),A(.5,.225,-.12),.19,.20); c=smin(c,elip(p,A(.55,.2,-.14),A(.21,.2,.2)),.08); c=smin(c,elip(p,A(0,.29,.2),A(.16,.17,.13)),.08); c=smin(c,cap(p,A(.02,.32,.17),A(-.05,.5,.28),.14,.115),.08)
            c=smin(c,elip(p,A(.5,.13,.06),A(.16,.12,.1)),.05); c=smin(c,elip(p,A(.36,.045,.2),A(.12,.043,.055)),.03)
            def pata(q,k,z): 
                d=tubo(q,[A(k,.17,.2),A(k*1.15,.07,.3),A(k*1.15-.02,.05,.40)],[.066,.05,.045]); d=smin(d,elip(q,A(k*1.15-.03,.043,.44+z),A(.056,.043,.075)),.03)
                for u in (-1.5,-.5,.5,1.5): d=smin(d,elip(q,A(k*1.15-.03+u*.025,.034,.497+z),A(.0165,.026,.027)),.008)
                return d
            r['pd']=pata(p,-.12,.0); r['pi']=pata(p,.1,.03)
        r['cuerpo']=c; r['cabeza']=s.cabeza(p); n=len(s.cola); r['cola']=tubo(p,s.cola,[.066-.03*(i/(n-1))**2 for i in range(n)]); return r
    def sdf(s,p):
        r=s.partes(p); d=smin(r['cuerpo'],r['cabeza'],.045); d=smin(d,r['pd'],.03); d=smin(d,r['pi'],.03); d=smin(d,r['cola'],.04); return np.maximum(d,-p[...,1]+.002)
    def grad(s,p,e=.004):
        g=np.stack([s.sdf(p+e*u)-s.sdf(p-e*u) for u in np.eye(3)],-1); return g/np.maximum(1e-9,np.linalg.norm(g,axis=-1,keepdims=True))
def red(g,cel):
    lo=A(-.36,-.05,-.72) if not g.e else A(-.36,-.05,-.48); hi=A(.56,1.2,.46) if not g.e else A(.94,.86,.64); n=np.ceil((hi-lo)/cel).astype(int)+1; ax=[lo[i]+cel*np.arange(n[i]) for i in range(3)]; P=np.stack(np.meshgrid(*ax,indexing='ij'),-1); D=g.sdf(P); S=D<0
    cr=np.zeros(n-1); suma=np.zeros((*(n-1),3)); C=[(a,b,c) for a in(0,1) for b in(0,1) for c in(0,1)]; sl=lambda o:tuple(slice(o[i],n[i]-1+o[i]) for i in range(3))
    for i,a in enumerate(C):
        for b in C[i+1:]:
            if sum(abs(a[k]-b[k]) for k in range(3))!=1: continue
            da,db=D[sl(a)],D[sl(b)]; m=(da<0)!=(db<0); t=np.where(m,da/np.where(m,da-db,1),0); suma+=np.where(m[...,None],np.array(a)+t[...,None]*(np.array(b)-np.array(a)),0); cr+=m
    act=cr>0; idx=-np.ones(n-1,int); idx[act]=np.arange(act.sum()); ce=np.argwhere(act); V=lo+cel*(ce+suma[act]/cr[act][:,None]); Q=[]
    for k in range(3):
        u,v=(k+1)%3,(k+2)%3; a=[slice(None)]*3; b=[slice(None)]*3; a[k]=slice(0,-1); b[k]=slice(1,None); m=S[tuple(a)]!=S[tuple(b)]
        for c in np.argwhere(m):
            if c[u]==0 or c[v]==0 or c[u]>=n[u]-1 or c[v]>=n[v]-1: continue
            q=[]
            for du,dv in((-1,-1),(0,-1),(0,0),(-1,0)): z=c.copy(); z[u]+=du; z[v]+=dv; q.append(idx[tuple(z)])
            Q.append(q if S[tuple(c)] else q[::-1])
    for _ in range(3): V-=g.sdf(V)[:,None]*g.grad(V)*.8
    return V,np.array(Q)
# ---- ruido y colores
_t=rng.random((64,64,64))
def ruido(p):
    i=np.floor(p).astype(int); f=p-i; f=f*f*(3-2*f); r=0
    for a in(0,1):
        for b in(0,1):
            for c in(0,1): r=r+_t[(i[...,0]+a)&63,(i[...,1]+b)&63,(i[...,2]+c)&63]*(f[...,0] if a else 1-f[...,0])*(f[...,1] if b else 1-f[...,1])*(f[...,2] if c else 1-f[...,2])
    return r
paso=lambda a,b,x:(lambda t:t*t*(3-2*t))(np.clip((x-a)/(b-a),0,1)); mez=lambda a,b,t:a+(b-a)*t[...,None]
GRIS=A(122,115,113); OSC=A(62,57,58); BLA=A(243,238,230); CLARO=A(160,152,147)
def color(g,p,n,pelo=None):
    """pelo: numero al azar por mechon"""
    q=(p-g.H)/K; x,y,z=q[...,0],q[...,1],q[...,2]; ax=np.abs(x); r=g.partes(p); cab=r['cabeza']; cu=r['cuerpo']; r2=ruido(p*A(26,26,26)); r3=ruido(p*60); fino=ruido(p*A(150,60,150))
    c=mez(GRIS,CLARO,.35*r2)
    # rayas del cuerpo: bandas que bajan por los costados
    if not g.e: t=(p[...,1]*.55-p[...,2]*1.0)*34; lomo=np.abs(p[...,0])
    else: t=p[...,0]*40-p[...,2]*8; lomo=np.abs(p[...,2]+.02)
    ray=paso(.15,.75,np.sin(t+3.0*ruido(p*7)+2*np.sin(lomo*9)))*.62; c=mez(c,OSC,ray*(cab>.03)*(r['cola']>.02)); 
    # cola anillada
    Tc=g.cola; dc=np.min(np.stack([np.linalg.norm(p-Tc[i],axis=-1)+0*i for i in range(len(Tc))],-1),-1); ic=np.argmin(np.stack([np.linalg.norm(p-Tc[i],axis=-1) for i in range(len(Tc))],-1),-1); ec=r['cola']<.02; c=np.where(ec[...,None],mez(mez(GRIS,CLARO,.3*r2),OSC,.6*paso(.2,.8,np.sin(ic*1.75+ruido(p*18)*1.4))+.35*paso(len(Tc)-4,len(Tc)-1,ic.astype(float))),c)
    for k,s in(('pd',1),('pi',1)):
        pt=r[k]; e=(pt<cu)&(pt<.03); c=np.where(e[...,None],mez(mez(GRIS,CLARO,.3*r2),OSC,.55*paso(.3,.85,np.sin(p[...,1]*52+ruido(p*14)*2))),c)
    # blanco: pecho, panza, patas
    if not g.e: b=paso(.02,.12,n[...,2]*.16+(p[...,2]-.02)*.55-np.abs(p[...,0])*1.15+.05*(ruido(p*20)-.5)+.085)*paso(.10,.2,p[...,1])*(cab>-.02); med=paso(.055,.02,np.abs(p[...,0]))*paso(.03,.0,p[...,2]-.24)*0
    else: b=paso(.0,.1,n[...,2]*.14+(p[...,2]-.2)*.7-np.abs(p[...,0]+.03)*.55+.05*(ruido(p*20)-.5)+.11)*(cab>-.02)*(p[...,0]<.25)
    patas=np.minimum(r['pd'],r['pi'])<cu
    b=np.where(patas,paso(.0,.35,-n[...,0]*np.sign(p[...,0])*1.0-.15)*.8*paso(.15,.3,p[...,1])+0,b); media=paso(.135,.085,p[...,1]+.03*(ruido(p*22)-.5))*(patas|(p[...,2]>(-.02 if not g.e else .1)))*(~ec) if not g.e else paso(.115,.08,p[...,1]+.03*(ruido(p*22)-.5))*(patas|(p[...,2]>.12))*(~ec)
    b=np.maximum(b,media); b=np.maximum(b,paso(-.2,-.75,n[...,1])*(cab>.02)*(~ec)*.8); c=mez(c,BLA,np.clip(b,0,1))
    # cara
    k=cab<.035; f=mez(GRIS*.95,CLARO,.35*r2); yy=y+.0*z; sg=np.sign(x)
    # frente: franja oscura al medio, dos lineas claras que suben desde el lagrimal y rayas finas hacia las orejas
    alto=paso(.03,.075,yy)*paso(-.12,.02,z); em=np.abs(np.sin(ax*70+y*6+.35)); f=mez(f,OSC,.80*paso(.60,.92,em)*alto); f=mez(f,OSC*1.05,.55*paso(.030,.012,ax)*paso(-.02,.03,yy)*(z>.02))
    cl=np.abs(ax-(.034+.10*np.clip(yy-.01,0,.2))); f=mez(f,CLARO*1.18,.70*paso(.011,.003,cl)*paso(-.012,.015,yy)*paso(.105,.06,yy)*(z>.06))
    # ojeras: sombra oscura alrededor, media luna clara abajo, y rayas oscuras del rabillo al cachete
    oj=np.sqrt(((ax-.0775)/1.10)**2+(y-.010)**2+((z-.15)*.5)**2); f=mez(f,OSC*1.05,.75*paso(.085,.045,oj)*(z>.05)); f=mez(f,BLA*.80,.62*paso(.056,.047,oj)*(z>.05)*paso(.030,-.012,y-.4*(ax-.0775))); f=mez(f,OSC*.55,paso(.0415,.0350,oj)*(z>.08))
    f=mez(f,OSC*.85,.75*paso(.012,.003,np.abs(y+.016+(ax-.115)*.55))*paso(.105,.120,ax)*paso(.0,.05,z)); f=mez(f,OSC*.95,.65*paso(.011,.003,np.abs(y+.058+(ax-.11)*.30))*paso(.085,.105,ax)*paso(-.04,.03,z)); f=mez(f,OSC,.5*paso(.010,.003,np.abs(y+.090+(ax-.11)*.15))*paso(.09,.11,ax)*paso(-.05,.02,z))
    # lomo de la nariz, marron oscuro
    f=mez(f,A(104,84,78),.80*paso(.030,.014,ax-.10*np.clip(-y-.02,0,.05))*paso(.035,-.01,y)*(z>.12))
    # hocico: claro a los lados de la nariz, blanco en los labios y el menton
    lin=y+.050+ax*.46+.020*(ruido(p*24)-.5); f=mez(f,BLA*.95,paso(.012,-.022,lin)*paso(.170,.105,ax)*paso(-.02,.05,z)); f=mez(f,BLA,paso(-.100,-.130,y+.02*(ruido(p*20)-.5))*paso(-.05,.03,z))
    # nariz en triangulo, rosa oscuro
    tr=np.maximum(ax*1.0-(.0215+(y+.053)*.75),np.maximum(y+.0505-ax*.12,-(y+.079))); f=mez(f,A(112,72,70),paso(.0030,-.0015,tr)*(z>.165)); f=mez(f,A(140,96,92),.5*paso(.012,.004,np.hypot(x,y+.059))*(z>.17)); f=mez(f,A(46,28,28),.85*paso(.0058,.0026,np.hypot(ax-.0115,(y+.0665)*1.25))*(z>.165))
    # boca seria: baja desde la nariz y las comisuras caen
    f=mez(f,A(140,104,98),.6*paso(.0022,.0006,ax)*(y<-.078)*(y>-.101)*(z>.14)); bo=np.abs(y+.1010+ax*.34+1.5*ax*ax); f=mez(f,A(204,150,142),.45*paso(.009,.002,bo)*paso(.032,.012,ax)*(z>.10)); f=mez(f,A(136,98,93),.70*paso(.0030,.0006,bo)*paso(.034,.014,ax)*(z>.10))
    w=paso(.035,.015,cab-np.minimum(cu,.2)*0)*k; ck=paso(.05,.0,cab-np.maximum(-.03,cu*.4)); c=mez(c,f,np.clip(np.where(k,ck,0),0,1))
    c=c*(.90+.2*fino)[...,None]*(.94+.12*r3)[...,None]; return np.clip(c,0,255)
def pesos(g,p):
    r=g.partes(p); T=g.cola; n=len(T); dt=np.stack([np.linalg.norm(p-t,axis=-1) for t in T],-1); u=np.argmin(dt,-1)/(n-1); k=26.
    w=np.zeros((len(p),8)); w[:,0]=np.exp(-k*np.maximum(-.05,r['cuerpo'])); cu=paso(0,1,((p-(g.H-A(0,.22,.05)))@A(0,.92,.38))/.16); w[:,1]=np.exp(-k*np.maximum(-.05,r['cabeza']))*1.6+0; w[:,0]*=1; w[:,1]=np.maximum(w[:,1],w[:,0]*cu*1.0); w[:,0]*=1-cu
    fl=paso(.52,.36,p[:,1]) if not g.e else paso(.17,.1,p[:,1]); w[:,2]=np.exp(-k*np.maximum(-.05,r['pd']))*2*fl; w[:,3]=np.exp(-k*np.maximum(-.05,r['pi']))*2*fl; ct=np.exp(-k*np.maximum(-.05,r['cola']))*2.5*paso(.0,.18,u)
    for i in range(3): w[:,4+i]=ct*np.maximum(0,1-np.abs(u*3-.5-i)) if 0<i<2 else ct*(np.clip(1.5-u*3,0,1) if i==0 else np.clip(u*3-1.5,0,1))
    w[np.arange(len(p))]/=w.sum(1,keepdims=True); o=np.argsort(-w,1)[:,:2]; a=np.take_along_axis(w,o,1); a/=a.sum(1,keepdims=True); return o,a
def sombra(g,V,N):
    s=np.zeros(len(V))
    for h in(.03,.07,.13,.2): s+=np.clip((h-g.sdf(V+N*h))/h,0,1)*.25
    return np.clip(1-.62*s-.25*np.clip(.12-V[:,1],0,.12)/.12*(N[:,1]<.2),.3,1)
W=2048; TI=14; FI=W//TI; tex=np.zeros((1400,W,4),np.uint8)
usado=[0]
def salida(g,cel):
    V,Q=red(g,cel); N=g.grad(V,.008); so=sombra(g,V,N); hu,pe=pesos(g,V); P=[];uv=[];L=[]
    # lo que tapan los ojos o queda contra el piso no hace falta
    m=~((V[Q][:,:,1].max(1)<.008)); Q=Q[m]; nq=len(Q); t0=usado[0]; usado[0]+=nq; print('cuadros de piel',nq,'puntos',len(V)); a=(np.arange(TI)-.5)/(TI-2)-.0; ii,jj=np.meshgrid(a,a,indexing='xy'); ii=np.clip(ii,-.08,1.08); jj=np.clip(jj,-.08,1.08)
    for b in range(0,nq,1500):
        q=Q[b:b+1500]; v=V[q]; p=(v[:,0,None,None]*((1-ii)*(1-jj))[None,...,None]+v[:,1,None,None]*(ii*(1-jj))[None,...,None]+v[:,2,None,None]*(ii*jj)[None,...,None]+v[:,3,None,None]*((1-ii)*jj)[None,...,None]); n=N[q].mean(1)[:,None,None]*np.ones_like(p); p=p-g.sdf(p)[...,None]*n; c=color(g,p,n)
        for k in range(len(q)): t=t0+b+k; y,x=t//FI*TI,t%FI*TI; tex[y:y+TI,x:x+TI,:3]=c[k]; tex[y:y+TI,x:x+TI,3]=255
    S=[]
    for k,q in enumerate(Q):
        t=t0+k; y,x=t//FI*TI,t%FI*TI
        for c,(a_,b_) in enumerate(((0,0),(1,0),(1,1),(0,1))): i=q[c]; S.append((V[i],((x+1+a_*(TI-2)),(y+1+b_*(TI-2))),N[i],so[i],hu[i],pe[i],A(1,1,1)))
    mech(g,V,Q,N,S); orejas(g,S); ojos(g,S); bigotes(g,S); return S
def suma(S,pts,uvs,n,s,h,w,c,cc=None):
    m=np.asarray(n if np.ndim(n)==1 else n[0],float)
    if np.dot(np.cross(np.asarray(pts[1])-pts[0],np.asarray(pts[2])-pts[0]),m)<0: pts,uvs=pts[::-1],uvs[::-1]; cc=None if cc is None else cc[::-1]; n=n if np.ndim(n)==1 else n[::-1]
    for i in range(4): S.append((pts[i],uvs[i],n if np.ndim(n)==1 else n[i],s,h,w,c if cc is None else cc[i]))
PY=1144 # arriba de esto, piel; abajo, mechones y ojos
def flujo(g,p,n):
    r=g.partes(p); q=(p-g.H)/K; f=np.zeros_like(p); cab=(r['cabeza']<r['cuerpo'])&(r['cabeza']<.02)
    f[:]=A(0,-.8,-.45) if not g.e else A(.8,-.45,-.1); 
    c=q-A(0,-.06,.20); c=c+A(0,-.25,0)*(np.abs(q[:,0:1])>.09); f[cab]=c[cab]; lj=(np.minimum(r['pd'],r['pi'])<r['cuerpo'])&~cab; f[lj]=A(0,-1,-.1)
    T=g.cola; i=np.argmin(np.stack([np.linalg.norm(p-t,axis=-1) for t in T],-1),-1); d=np.gradient(T,axis=0)[i]; ec=r['cola']<.012; f[ec]=d[ec]+A(0,-.02,0); f+=rng.normal(0,.12,f.shape)*np.linalg.norm(f,axis=1,keepdims=True); f-=np.sum(f*n,1,keepdims=True)*n; f/=np.maximum(1e-9,np.linalg.norm(f,axis=1,keepdims=True)); return f,cab,lj,ec,r
def mech(g,V,Q,N,S):
    v=V[Q]; ar=.5*np.linalg.norm(np.cross(v[:,1]-v[:,0],v[:,2]-v[:,0]),axis=1)+.5*np.linalg.norm(np.cross(v[:,2]-v[:,0],v[:,3]-v[:,0]),axis=1); M=5200; k=rng.choice(len(Q),M*4,p=ar/ar.sum()); a,b=rng.random((2,M*4,1)); p=v[k,0]*(1-a)*(1-b)+v[k,1]*a*(1-b)+v[k,2]*a*b+v[k,3]*(1-a)*b
    keep=[];cel={}; R=.021
    for i,x in enumerate(p):
        c=tuple((x/R).astype(int)); ok=True
        for d in np.ndindex(3,3,3):
            for j in cel.get((c[0]+d[0]-1,c[1]+d[1]-1,c[2]+d[2]-1),()):
                if np.sum((p[j]-x)**2)<R*R: ok=False;break
            if not ok:break
        if ok: cel.setdefault(c,[]).append(i); keep.append(i)
        if len(keep)>=M: break
    p=p[keep]; n=g.grad(p,.02); f,cab,lj,ec,r=flujo(g,p,n); q=(p-g.H)/K; ax=np.abs(q[:,0]); L=np.full(len(p),.105)
    L[cab]=.03+.035*paso(.07,.14,ax[cab])+.03*paso(.03,-.1,q[cab,2])+.02*paso(.05,.12,q[cab,1]); L[lj]=.042; L[ec]=.085
    if not g.e: L+=.05*paso(.05,.14,p[:,2])*paso(.38,.5,p[:,1])*paso(.8,.7,p[:,1])*(~lj)*(~cab); L*=np.where((p[:,1]<.12)&~ec,.45,1)
    else: L+=.04*paso(.16,.26,p[:,2])*(p[:,0]<.15)*(p[:,1]>.2)*(~lj)*(~cab); L*=np.where((p[:,1]<.1)&~ec,.5,1)
    ojo=np.sqrt((ax-.078)**2+(q[:,1]-.012)**2+(q[:,2]-.16)**2); hoc=np.sqrt(q[:,0]**2+(q[:,1]+.088)**2+(q[:,2]-.17)**2); vale=~((ojo<.057)|((hoc<.075)&(q[:,2]>.1))|((ax<.026)&(q[:,1]>-.09)&(q[:,1]<.03)&(q[:,2]>.12))|((p[:,1]<.02))); 
    lev=np.where(cab,.32,np.where(lj,.3,.5))*rng.uniform(.65,1.35,len(p)); L*=rng.uniform(.75,1.3,len(p)); dr=f+n*lev[:,None]; dr/=np.linalg.norm(dr,axis=1,keepdims=True); la=np.cross(dr,n); la/=np.linalg.norm(la,axis=1,keepdims=True); wd=np.minimum(.066,L*.72)*rng.uniform(.85,1.2,len(p)); co=color(g,p,n); so=sombra(g,p,n); hu,pe=pesos(g,p); print('mechones',vale.sum())
    for i in np.where(vale)[0]:
        t=rng.integers(8); u,w=t%8*128,PY; a=p[i]-n[i]*.006; b=a+dr[i]*L[i]; e=la[i]*wd[i]/2; c=co[i]/255*1.1; caida=A(0,-.12,0)*L[i]; suma(S,[a-e,a+e,b+e*1.15+caida,b-e*1.15+caida],[(u+2,w+126),(u+126,w+126),(u+126,w+2),(u+2,w+2)],n[i],so[i],hu[i],pe[i],c,[c*.93,c*.93,np.minimum(1,c*1.1),np.minimum(1,c*1.1)])
def orejas(g,S):
    for sg in(-1,1):
        base=g.H+K*A(sg*.108,.105,-.012); up=A(sg*.26,.95,-.10); up/=np.linalg.norm(up); fr=A(sg*.30,.12,.95); fr-=up*(fr@up); fr/=np.linalg.norm(fr); la=np.cross(up,fr); H=.272; NV,NU=9,8; hh=np.array([7 if sg<0 else 8,1]) ; hw=A(1,0); G=[]
        def pt(u,v,d):
            v=float(np.clip(v,0,1)); w=.100*(1-v**3.4)*(1+.10*np.sin(v*np.pi)); th=u*1.12; q=base+up*(v*H-.045)+la*(np.sin(th)/np.sin(1.12)*w)+fr*((1-np.cos(th))*w*.95-.02+.012*(1-v)) ; q=q-fr*(.013*(1-v)*d*(1-u*u)+.0015*d); return q+A(sg*.02*v*v,0,0)
        for cara in(0,1):
            for j in range(NV):
                for i in range(NU):
                    ps=[];cs=[];ns=[]
                    for a,b in((0,0),(1,0),(1,1),(0,1)):
                        u=-1+2*(i+a)/NU; v=(j+b)/NV; p=pt(u,v,cara); e=1e-3; du=pt(u+e,min(v,.98),cara)-pt(u-e,min(v,.98),cara); dv=pt(u,min(v,.98)+e,cara)-pt(u,min(v,.98)-e,cara); n=np.cross(du,dv); n/=max(1e-12,np.linalg.norm(n)); n=n if (n@fr>0)==(cara==0) else -n
                        bo=abs(u)**3; r=ruido((p*50)[None])[0]
                        c=(mez(A(228,162,148),A(192,104,94),np.array(.75*(1-v)**1.6*(1-bo)))*(.95+.1*r)*(1-.35*bo)+GRIS*.35*bo*1.0+(1-bo)*A(0,0,0)) if cara==0 else (GRIS*(.78+.3*r)*(1-.25*v))
                        ps.append(p);cs.append(np.clip(c,0,255)/255);ns.append(n)
                    if np.cross(ps[1]-ps[0],ps[2]-ps[0])@ns[0]<0: ps,cs,ns=ps[::-1],cs[::-1],ns[::-1]
                    suma(S,ps,[(1100,PY+20)]*4,np.array(ns),.96 if j>1 else .82,hh,hw,None,cs)
        # pelitos: borde, adentro y el mechon de la punta
        for k in range(150):
            tipo=k%5; v=rng.uniform(.02,.96) if tipo<3 else rng.uniform(.0,.35); u=(1 if rng.random()<.5 else -1)*rng.uniform(.88,1) if tipo<3 else rng.uniform(-.95,.2)*sg*-1*0+rng.uniform(-.95,.95); p=pt(u,v,.5 if tipo<3 else 0)
            if tipo<3: d=up*.75+la*u*.75+fr*.1; L=rng.uniform(.03,.055)*(1.1-.3*v); c=GRIS*rng.uniform(.9,1.3) if rng.random()<.35 else BLA*.95
            else: d=up*1.0+fr*.75+la*(-u*.35); L=rng.uniform(.07,.125); c=BLA*rng.uniform(.92,1)
            if k>=140: p=pt(0,.97,.5); d=up+A(sg*.35,0,0)+la*rng.uniform(-.2,.2)+fr*rng.uniform(-.1,.2); L=rng.uniform(.06,.12); c=BLA*rng.uniform(.80,.98)
            d=d+rng.normal(0,.12,3); d/=np.linalg.norm(d); e=np.cross(d,fr+rng.normal(0,.3,3)); e/=np.linalg.norm(e); e*=.02 if tipo<3 else .015; t=rng.integers(8,12); uu=t%8*128; vv=PY+128; suma(S,[p-e,p+e,p+d*L+e,p+d*L-e],[(uu+2,vv+126),(uu+126,vv+126),(uu+126,vv+2),(uu+2,vv+2)],fr,.98,hh,hw,np.clip(c/255,0,1))
def ojos(g,S):
    R=.0350*K
    for sg in(-1,1):
        c=g.H+K*A(sg*.0770,.010,.1375); f=A(sg*.20,.0,1.); f/=np.linalg.norm(f); la=np.cross(A(0,1,0),f); la/=np.linalg.norm(la); up=np.cross(f,la); n=8; u0=1152 
        for j in range(n):
            for i in range(n):
                ps=[];us=[];ns=[]
                for a,b in((0,0),(1,0),(1,1),(0,1)):
                    x,y=(i+a)/n*2-1,(j+b)/n*2-1; X,Y=x*np.sqrt(1-y*y/2),y*np.sqrt(1-x*x/2); th=np.hypot(X,Y)*1.12; k=np.sin(th)/max(1e-9,np.hypot(X,Y)); d=la*X*k+up*Y*k+f*np.cos(th); ps.append(c+d*R*A(1,1,1)); ns.append(d); us.append((u0+128+X*124,PY+128-Y*124))
                suma(S,ps,us,np.array(ns)*.4+A(0,.6,.1),1,A(9,1),A(1,0),A(1,1,1))
def bigotes(g,S):
    for sg in(-1,1):
        for k in range(9):
            p=g.H+K*A(sg*(.036+.004*(k%3)),-.090-.010*(k//3),.180); d=A(sg*1,.18-.17*(k//3)+.05*(k%3-1),.18-.22*(k%3)); d/=np.linalg.norm(d); L=.235-.02*(k%3); pr=p; e0=.0016
            for j in range(4):
                a=pr; pr=p+d*L*(j+1)/4+A(0,-.045*((j+1)/4)**2,-.03*((j+1)/4)**2); w=lambda t:A(0,.0012*(1-t)+.0004,0); suma(S,[a-w(j/4),pr-w((j+1)/4),pr+w((j+1)/4),a+w(j/4)],[(1100,PY+20)]*4,A(0,.8,.6),1,A(1,0),A(1,0),A(.97,.96,.94))
        for k in range(3): p=g.H+K*A(sg*(.07+.01*k),.075,.135); q=p+A(sg*(.03+.03*k),.11,.03); suma(S,[p,q,q+A(.0006,0,0),p+A(.0014,0,0)],[(1100,PY+20)]*4,A(0,.8,.6),1,A(1,0),A(1,0),A(.95,.94,.92))
# ---- dibujos de los mechones y los ojos
def dibujos():
    im=Image.new('RGBA',(W,1400),(0,0,0,0)); 
    for t in range(12):
        s=4; m=Image.new('LA',(128*s,128*s),(255,0)); d=ImageDraw.Draw(m); n=16 if t<8 else 9
        for h in sorted(range(n),key=lambda _:rng.random()):
            x=(h+.5+rng.normal(0,.3))/n*108+10; to=rng.uniform(.03,.38)*128 if abs(x-64)<40 else rng.uniform(.25,.55)*128; dx=(x-64)*.10+rng.normal(0,7); l=int(np.clip(rng.normal(225,22),165,255)); w0=(5.6 if t<8 else 3.4)*rng.uniform(.8,1.25); L=[];R=[]
            ba=127-abs(rng.normal(0,7))
            for j in range(13): k=j/12; y=ba-(ba-to)*k; xx=np.clip(x+dx*k*k,4,124); w=w0*(1-k**1.7)*min(1,.3+k*5)+.75; L.append(((xx-w/2)*s,y*s));R.append(((xx+w/2)*s,y*s))
            d.polygon(L+R[::-1],fill=(l,255))
        m=m.resize((128,128),Image.LANCZOS); a=np.array(m).astype(float); al=np.where(a[...,1]>105,255,0); o=np.zeros((128,128,4),np.uint8); o[...,:3]=np.clip(a[...,0]/np.maximum(.01,a[...,1]/255)*0+np.array(m.split()[0]),150,255)[...,None]; o[...,3]=al; im.paste(Image.fromarray(o),(t%8*128,PY+t//8*128 if t>=8 else PY))
    d=ImageDraw.Draw(im); d.rectangle((1024,PY,1151,PY+127),fill=(255,255,255,255))
    yy,xx=np.mgrid[0:256,0:256]; X=(xx-128)/124; Y=(128-yy)/124; r=np.hypot(X,Y); th=np.arctan2(Y,X); fib=np.array([[np.interp(t,np.linspace(-np.pi,np.pi,181),F) for t in row] for row,F in((th[i],None) for i in range(0))]) if False else None
    F=rng.random(181); F[-1]=F[0]; fi=np.interp(th,np.linspace(-np.pi,np.pi,181),np.convolve(np.r_[F,F,F],[.25,.5,.25],'same')[181:362]); 
    for est in range(3): # abierto, entrecerrado, cerrado
        iris=mez(np.broadcast_to(A(106,114,101),(256,256,3)),A(54,63,58),paso(.45,.95,r)); iris=mez(iris,A(128,136,116),.55*paso(.8,.6,r)); iris=iris*(.78+.4*fi)[...,None]; c=mez(iris,A(8,9,11),paso(.65,.61,r)); c=mez(c,A(20,20,20),paso(.93,1.,r)); c=c*(1-.42*paso(.1,.9,Y))[...,None]
        h1=paso(.125,.07,np.hypot(X+.10,Y-.26)); h2=paso(.07,.03,np.hypot(X-.30,Y-.10)); c=mez(c,A(255,255,255),h1*.97); c=mez(c,A(215,228,235),h2*.6); c=mez(c,A(170,190,205),.20*paso(.5,.0,np.abs(Y+.55))*paso(.9,.5,r)); 
        # parpados almendrados con el borde oscuro
        arr=(.86-.42*X*X) if est==0 else (.36-.30*X*X) if est==1 else (-.20+.30*X*X); aba=(-.88+.42*X*X) if est<2 else (-.20+.30*X*X); fu=(OSC*1.12)*(.88+.24*np.array(Image.fromarray((rng.random((64,20))*255).astype(np.uint8)).resize((256,256),Image.BICUBIC))/255.)[...,None]
        c=c*(1-.55*paso(arr-.42,arr-.02,Y))[...,None]; g=.085 if est<2 else .055; lad=paso(.90,.97,np.abs(X)); c=mez(c,A(26,22,22),np.maximum(paso(arr-g*.6,arr-g*.2,Y),paso(aba+g*.6,aba+g*.2,Y))); piel=np.maximum(np.maximum(paso(arr+g*.5,arr+g*1.2,Y),paso(aba-g*.35,aba-g*1.,Y)),lad); c=mez(c,fu,piel)
        o=np.zeros((256,256,4),np.uint8); o[...,:3]=np.clip(c,0,255); o[...,3]=255; im.paste(Image.fromarray(o),(1152+256*est,PY))
    return im
def escribir(S,f):
    n=len(S); f.write(struct.pack('>i',n))
    for p,uv,no,s,h,w,c in S: no=np.asarray(no,float)+A(0,.65,0); no=no/max(1e-9,np.linalg.norm(no)); k=np.clip(np.asarray(c)*s*255,0,255).astype(int); f.write(struct.pack('>5f3b3B2BB',*p,uv[0]/W,uv[1]/1400,*np.round(no*127).astype(int),*k,int(h[0]),int(h[1]),int(np.clip(round(w[0]*255),0,255))))
if __name__=='__main__':
    cel=.0265; L=[salida(Gata(e),cel) for e in(False,True)]; im=dibujos(); assert usado[0]<=PY//TI*FI,(usado[0],PY//TI*FI); base=Image.fromarray(tex); im.paste(base.crop((0,0,W,PY)),(0,0)); im.save(RES+'textures/ajedrez/pelusa.png',optimize=True)
    with open(RES+'malla/pelusa.bin','wb') as f:
        for S in L: escribir(S,f); print('puntos de la malla',len(S))
