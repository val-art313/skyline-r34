"""La armadura de singularita en 3D: placas con filo, cuernos, puas y luces. Tambien sus iconos."""
import os,struct; import numpy as np; from PIL import Image,ImageFilter; from scipy.spatial.transform import Rotation as Ro
A='common/src/main/resources/assets/agujero_negro/'; rng=np.random.default_rng(313); CAB,CUE,BD,BI,PD,PI=range(6)
# ---- imagen: cuatro materiales de 64x64. 0 obsidiana, 1 filo gastado, 2 bronce, 3 luz
def nube(n,q): b=Image.fromarray((rng.random((q,q))*255).astype('uint8')).resize((n,n),Image.BICUBIC); return np.array(b,float)/255
def mat(a,b,vet=0.): k=.45*nube(64,8)+.3*nube(64,20)+.25*rng.random((64,64)); r=np.array(a)+(np.array(b)-np.array(a))*k[...,None]; return r
ob=mat((17,15,21),(52,46,60)); 
for _ in range(10): # rayones
    x,y=rng.integers(0,64,2); l=int(rng.integers(5,18)); d=rng.choice([-1,0,1])
    for i in range(l): ob[(y+i)%64,(x+d*i//2)%64]+=26
fi=mat((74,66,82),(134,122,142)); br=mat((104,58,22),(206,136,58)); br[rng.random((64,64))<.05]*=.6; lu=np.dstack([np.full((64,64),255.),150+80*nube(64,8),50+70*nube(64,8)]); at=np.vstack([np.hstack([ob,fi]),np.hstack([br,lu])]).clip(0,255)
os.makedirs(A+'textures/entity',exist_ok=True); Image.fromarray(at.astype('uint8')).save(A+'textures/entity/armadura.png',optimize=True)
Q=[] # (ranura, parte, luz, 4 puntos, 4 uv, normal)
def cara(ran,par,m,p,cen):
    p=np.array(p,float); n=np.cross(p[1]-p[0],p[2]-p[0]); 
    if np.linalg.norm(n)<1e-9: n=np.cross(p[2]-p[0],p[3]-p[0])
    l=np.linalg.norm(n)
    if l<1e-9: return
    n/=l
    if n@(p.mean(0)-cen)<0: p=p[::-1]; n=-n
    e=np.argsort(-np.abs(n)); a,b=sorted(e[1:]); uv=p[:,[a,b]]*4; o=(np.floor(uv.min(0)/64))*64; uv=np.clip((uv-o)*.94+2,1,63) if (uv.max(0)-uv.min(0)).max()<62 else np.clip(uv-uv.min(0),1,63); uv=uv+np.array([(m%2)*64,(m//2)*64]); Q.append((ran,par,m==3,p/16,uv/128,n))
def conv(ran,par,m,anillos,cen,bor=1,tapas=True,mt=None):
    """Une anillos de puntos. anillos: lista de (k,3). La primera y ultima franja llevan el material del filo."""
    R=[np.array(a,float) for a in anillos]; k=len(R[0])
    for i in range(len(R)-1):
        for j in range(k): mm=bor if (bor is not None and i in(0,len(R)-2) and len(R)>2) else m; cara(ran,par,mm,[R[i][j],R[i][(j+1)%k],R[i+1][(j+1)%k],R[i+1][j]],cen)
    if tapas:
        for r in(R[0],R[-1]):
            if k==4: cara(ran,par,m if mt is None else mt,r,cen)
            else:
                c=r.mean(0)
                for j in range(k): cara(ran,par,m if mt is None else mt,[r[j],r[(j+1)%k],c,c],cen)
def giro(p,r,c): return (np.array(p)-c)@Ro.from_euler('xyz',r,degrees=True).as_matrix().T+c
def placa(ran,par,m,x0,y0,z0,x1,y1,z1,b=.3,rot=None,eje='z',afina=(1,1),bor=1):
    """Caja con las esquinas matadas; eje: hacia donde mira el frente. afina: cuanto se angosta abajo y arriba."""
    lo=np.array([x0,y0,z0],float); hi=np.array([x1,y1,z1],float); cen=(lo+hi)/2; i='xyz'.index(eje); u,v=[q for q in range(3) if q!=i]; b=min(b,*((hi-lo)*.45)); an=[]
    def anillo(w,d):
        k=[]; e=b*1.3; U0,U1,V0,V1=lo[u]+d,hi[u]-d,lo[v]+d,hi[v]-d
        for a,c in((U0+e,V0),(U1-e,V0),(U1,V0+e),(U1,V1-e),(U1-e,V1),(U0+e,V1),(U0,V1-e),(U0,V0+e)): q=np.zeros(3); q[i]=w; t=(c-lo[v])/(hi[v]-lo[v]); f=afina[0]+(afina[1]-afina[0])*t; q[u]=cen[u]+(a-cen[u])*f; q[v]=c; k.append(q)
        return np.array(k)
    an=[anillo(lo[i],b),anillo(lo[i]+b,0),anillo(hi[i]-b,0),anillo(hi[i],b)]
    if rot is not None: an=[giro(a,rot,cen) for a in an]
    conv(ran,par,m,an,cen,bor)
def tubo(ran,par,m,pts,rad,k=6,mp=None):
    pts=np.array(pts,float); an=[]
    for i,p in enumerate(pts): d=pts[min(i+1,len(pts)-1)]-pts[max(i-1,0)]; d/=np.linalg.norm(d); s=np.cross(d,[0,0,1.] if abs(d[2])<.9 else [1.,0,0]); s/=np.linalg.norm(s); t=np.cross(d,s); an.append([p+rad[i]*(np.cos(a)*s+np.sin(a)*t) for a in np.arange(k)*2*np.pi/k])
    for i in range(len(an)-1): conv(ran,par,m if mp is None or i<len(an)-2 else mp,[an[i],an[i+1]],(pts[i]+pts[i+1])/2,None,i==0)
def hoja(ran,par,m,pol,eje,w0,w1,filo=.55,mf=1):
    """Un contorno con espesor y canto afilado. pol: puntos en los otros dos ejes."""
    i='xyz'.index(eje); u,v=[q for q in range(3) if q!=i]; pol=np.array(pol,float); c=pol.mean(0); mid=(w0+w1)/2
    def an(w,f): r=np.zeros((len(pol),3)); r[:,i]=w; q=c+(pol-c)*f; r[:,u]=q[:,0]; r[:,v]=q[:,1]; return r
    cen=an(mid,1).mean(0); conv(ran,par,m,[an(w0,1-filo*.35),an(mid,1),an(w1,1-filo*.35)],cen,mf)
def aro(ran,par,m,c,R,r,n=16,k=5,plano='xy'):
    c=np.array(c,float); u,v='xyz'.index(plano[0]),'xyz'.index(plano[1]); w=3-u-v; P=np.zeros((n,k,3))
    for a in range(n):
        for b in range(k): t,f=a*2*np.pi/n,b*2*np.pi/k; P[a,b]=c; P[a,b,u]+=(R+r*np.cos(f))*np.cos(t); P[a,b,v]+=(R+r*np.cos(f))*np.sin(t); P[a,b,w]+=r*np.sin(f)
    for a in range(n):
        o=c.copy(); t=(a+.5)*2*np.pi/n; o[u]+=R*np.cos(t); o[v]+=R*np.sin(t)
        for b in range(k): cara(ran,par,m,[P[a,b],P[(a+1)%n,b],P[(a+1)%n,(b+1)%k],P[a,(b+1)%k]],o)
def luz(ran,par,x0,y0,z0,x1,y1,z1,rot=None): placa(ran,par,3,x0,y0,z0,x1,y1,z1,.08,rot,bor=3)
def espejo(f,a,b): # hace la pieza izquierda (x positiva) y copia la otra
    i=len(Q); f(a)
    for r,p,l,P,uv,n in list(Q[i:]): P=P.copy()*[-1,1,1]; Q.append((r,b if p==a else p,l,P[::-1],uv[::-1],n*[-1,1,1]))
# ==== CASCO
H=0
placa(H,CAB,0,-4.9,-9.5,-4.9,4.9,-6.5,4.9,.9,eje='y'); placa(H,CAB,0,-4.7,-7,3.9,4.7,.5,5.3,.5); placa(H,CAB,0,-4.1,-6.6,-4.75,4.1,.2,-4.35,.1,bor=0)
placa(H,CAB,2,-.55,-7.6,-6.1,.55,-2.6,-4.8,.3,(6,0,0)); hoja(H,CAB,0,[(-9.2,-5.6),(-10.9,-3.2),(-12,1.5),(-12.3,6.5),(-10,5.6),(-7.5,5.9),(-5,5.3),(-9,3)],'x',-.55,.55); luz(H,CAB,-.62,-10.4,-2,.62,-10.1,4.6,(-6,0,0))
def _(p):
    placa(H,p,0,3.9,-7.1,-4.1,5.3,.9,4.8,.45,eje='x'); placa(H,p,2,.2,-7.35,-5.75,5.35,-5.95,-4.3,.35,(0,-9,13)); hoja(H,p,0,[(1.0,-3.7),(5.1,-4.2),(5.2,.2),(3.2,1.7),(1.1,.5)],'z',-5.7,-4.5); luz(H,p,1.0,-5.35,-5.0,4.1,-4.55,-4.7,(0,0,9))
    tubo(H,p,0,[(4.6,-6.6,-.6),(6.6,-7.4,-.4),(8.1,-9.4,.3),(8.4,-12,1.5),(7.4,-14.6,2.4)],[1.35,1.25,1.0,.62,.05],7,1); aro(H,p,2,(5.5,-6.9,-.5),1.25,.3,12,5,'yz'); luz(H,p,5.32,-4.8,-2.6,5.42,-4.4,3.6); luz(H,p,5.32,-2.6,-2.6,5.42,-2.2,3.6)
espejo(_,CAB,CAB)
# ==== PECHERA
C=1
aro(C,CUE,2,(0,3.7,-4.5),2.05,.42,20,6); aro(C,CUE,3,(0,3.7,-4.6),1.35,.2,18,5); placa(C,CUE,0,-1.7,2,-4.5,1.7,5.4,-3.6,.3,bor=0)
for y,w in((6.3,3.5),(8.1,3.1)): placa(C,CUE,0,-w,y,-4.0,w,y+1.65,-2.8,.35,afina=(1,.9)); luz(C,CUE,-w+.5,y-.22,-3.5,w-.5,y+.05,-3.2)
placa(C,CUE,0,-4.7,.1,2.7,4.7,7.6,4.1,.5,afina=(1,.72)); placa(C,CUE,2,-4.5,-1.0,2.3,4.5,.7,4.3,.35)
for y in(.9,2.6,4.3,6.0): placa(C,CUE,2,-.75,y,3.9,.75,y+1.3,5.1,.35,afina=(1,.6))
def _(p):
    hoja(C,CUE,0,[(.35,.3),(4.9,-.2),(5.1,3.6),(3.9,6.1),(2.2,6.2),(2.5,3.7),(2.0,1.9),(.35,1.3)],'z',-4.45,-2.8,.3); placa(C,CUE,2,.3,-1.1,-3.9,4.6,.35,-2.6,.3,(0,0,-6)); luz(C,CUE,1.3,1.5,4.0,3.6,1.8,4.2,(0,0,28)); luz(C,CUE,1.3,3.5,4.0,3.3,3.8,4.2,(0,0,28)); luz(C,CUE,3.3,1.0,-4.62,3.6,4.6,-4.3,(0,0,8))
espejo(_,CUE,CUE)
def _(p):
    placa(C,p,0,-1.9,-4.3,-3.7,5.2,-1.5,3.7,.9,(0,0,10),'y'); placa(C,p,2,-1.6,-1.95,-3.9,5.5,-1.25,3.9,.25,(0,0,10),'y'); placa(C,p,0,3.3,-1.4,-3.3,5.2,1.3,3.3,.5,(0,0,6),'x'); placa(C,p,0,3.1,1.0,-2.7,4.7,3.2,2.7,.45,(0,0,2),'x'); luz(C,p,5.1,-.5,-2.2,5.28,-.1,2.2,(0,0,6))
    for z,g in((-1.9,.8),(1.9,.8),(0,1.15)): tubo(C,p,1,[(2.9,-3.6,z),(4.4,-5.0,z*1.1),(5.3,-6.6-1.6*(g-.8),z*1.25),(5.5,-8.2-3*(g-.8),z*1.4)],[g,.75*g,.42*g,.04],6)
    placa(C,p,0,-2.3,5.0,-3.3,4.3,9.5,3.3,.5,None,'y',bor=1); placa(C,p,2,-2.5,4.7,-3.5,4.5,5.6,3.5,.25,None,'y'); hoja(C,p,0,[(4.6,-1.8),(3.2,2.0),(1.6,5.2),(5.0,3.6),(8.8,1.6),(8.8,-1.6)],'x',4.1,5.0); luz(C,p,4.9,5.6,-.4,5.1,8.2,.0); luz(C,p,-.6,6.3,-3.45,2.6,6.6,-3.25); luz(C,p,-.6,7.7,-3.45,2.6,8.0,-3.25)
espejo(_,BI,BD)
# ==== GREBAS
L=2
placa(L,CUE,0,-4.75,9.5,-2.95,4.75,11.9,2.95,.35,eje='y'); placa(L,CUE,2,-4.9,9.3,-3.1,4.9,10.0,3.1,.2,eje='y'); aro(L,CUE,2,(0,10.7,-3.3),1.15,.3,14,5); aro(L,CUE,3,(0,10.7,-3.35),.62,.16,12,4); hoja(L,CUE,0,[(-1.5,11.3),(1.5,11.3),(1.1,15.2),(0,16.6),(-1.1,15.2)],'z',-3.5,-2.9)
def _(p):
    hoja(L,p,0,[(-1.9,.2),(2.5,-.2),(2.7,3.4),(1.3,5.9),(-1.0,5.9),(-1.9,3.6)],'z',-3.6,-2.5,.3); hoja(L,p,0,[(-.8,-2.6),(-.8,2.6),(3.6,2.4),(5.6,0),(3.6,-2.4)],'x',2.5,3.6,.3); placa(L,p,0,-1.9,.4,2.5,2.1,5.6,3.3,.35); luz(L,p,-.2,1.2,-3.72,.1,4.6,-3.5); luz(L,p,3.5,.4,-.15,3.68,3.6,.15)
    placa(L,p,2,-1.75,5.4,-4.2,1.75,7.9,-2.6,.55,afina=(.75,1)); tubo(L,p,1,[(0,6.6,-3.9),(0,5.9,-5.2),(0,4.7,-6.0)],[.75,.45,.04],6)
espejo(_,PI,PD)
# ==== BOTAS
B=3
def _(p):
    placa(B,p,0,-3.15,10.0,-4.9,3.15,12.25,3.25,.55,None,'y'); hoja(B,p,2,[(-2.6,10.2),(2.6,10.2),(2.3,11.9),(-2.3,11.9)],'z',-5.9,-4.4); hoja(B,p,0,[(-1.9,7.0),(0,6.1),(1.9,7.0),(2.3,10.6),(-2.3,10.6)],'z',-4.1,-2.9,.3); placa(B,p,0,-2,7.4,2.8,2,11,3.8,.35); placa(B,p,2,-3.25,7.9,-3.25,3.25,8.6,3.25,.2,None,'y')
    hoja(B,p,0,[(10.8,-1.4),(8.6,-.6),(6.6,2.6),(5.2,6.2),(8.2,4.6),(9.4,5.2),(10.9,2.4)],'x',2.9,3.8); luz(B,p,3.75,8.1,.9,3.9,8.45,3.9,(40,0,0)); luz(B,p,3.75,9.5,.4,3.9,9.8,3.6,(20,0,0)); luz(B,p,-.15,7.3,-4.25,.15,10,-4.0); luz(B,p,-3.25,11.55,-4.2,3.25,11.85,2.9)
espejo(_,PI,PD)
with open(A+'modelos/armadura.bin','wb') as f:
    for s in range(4):
        q=[x for x in Q if x[0]==s]; f.write(struct.pack('>i',len(q))); print('pieza',s,len(q),'caras')
        for _,p,l,P,uv,n in q: f.write(struct.pack('>bb3f',p,l,*n)); f.write(np.hstack([P,uv]).astype('>f4').tobytes())
# ---- dibujo para mirar y para los iconos
OR={CAB:(0,0,0),CUE:(0,0,0),BD:(-5,2,0),BI:(5,2,0),PD:(-1.9,12,0),PI:(1.9,12,0)}
def dib(ran,yaw,pit,S,caja,ss=2,base=False):
    S*=ss; im=np.zeros((S,S,4)); zb=np.full((S,S),1e9); R=Ro.from_euler('xy',[pit,yaw],degrees=True).as_matrix(); c=np.array(caja[0],float); k=S/caja[1]; q=[(x[1],x[2],x[3]*16,x[4],x[5]) for x in Q if x[0] in ran]
    if base:
        for p,a,b in((CAB,(-4,-8,-4),(4,0,4)),(CUE,(-4,0,-2),(4,12,2)),(BD,(-3,-2,-2),(1,10,2)),(BI,(-1,-2,-2),(3,10,2)),(PD,(-2,0,-2),(2,12,2)),(PI,(-2,0,-2),(2,12,2))):
            i=len(Q); placa(9,p,0,*(np.array(a)-.9),*(np.array(b)+.9),.01,bor=0); q+=[(x[1],x[2],x[3]*16,x[4]*.5,x[5]) for x in Q[i:]]; del Q[i:]
    for p,l,P,uv,n in q:
        X=(P+OR[p]-c)@R.T; n=R@n; x,y=X[:,0]*-k+S/2,X[:,1]*k+S/2; z=X[:,2]
        for t in((0,1,2),(0,2,3)):
            t=list(t); a=(x[t[1]]-x[t[0]])*(y[t[2]]-y[t[0]])-(x[t[2]]-x[t[0]])*(y[t[1]]-y[t[0]])
            if abs(a)<1e-9: continue
            x0,x1,y0,y1=[int(v) for v in(max(0,x[t].min()),min(S-1,x[t].max()+1),max(0,y[t].min()),min(S-1,y[t].max()+1))]
            if x1<x0 or y1<y0: continue
            gx,gy=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5); w1=((gx-x[t[0]])*(y[t[2]]-y[t[0]])-(x[t[2]]-x[t[0]])*(gy-y[t[0]]))/a; w2=((x[t[1]]-x[t[0]])*(gy-y[t[0]])-(gx-x[t[0]])*(y[t[1]]-y[t[0]]))/a; w0=1-w1-w2; d=w0*z[t[0]]+w1*z[t[1]]+w2*z[t[2]]; M=(w0>=0)&(w1>=0)&(w2>=0)&(d<zb[y0:y1+1,x0:x1+1])
            if not M.any(): continue
            U=w0[M][:,None]*uv[t[0]]+w1[M][:,None]*uv[t[1]]+w2[M][:,None]*uv[t[2]]; co=at[(U[:,1]*128).astype(int).clip(0,127),(U[:,0]*128).astype(int).clip(0,127)]; s=1.05 if l else .55+.75*max(0,n@np.array([.35,-.62,-.7]))
            zb[y0:y1+1,x0:x1+1][M]=d[M]; im[y0:y1+1,x0:x1+1][M]=np.c_[np.minimum(255,co*s),np.full(len(co),255)]
    a=im[...,3:]/255; f=lambda v:v.reshape(S//ss,ss,S//ss,ss,-1).mean((1,3)); al=f(a); return np.dstack([f(im[...,:3]*a)/np.maximum(al,1e-6),al*255])
T=[np.array(Image.alpha_composite(Image.new('RGBA',(620,620),(120,135,150,255)),Image.fromarray(dib((0,1,2,3),y,8,620,((0,5.5,0),42),2,True).astype('uint8')))) for y in(0,35,140)]; Image.fromarray(np.hstack(T)).save('/tmp/arm.png')
for n,s,y,c in(('casco_singularita',0,28,((0,-5.5,0),21)),('pechera_singularita',1,20,((0,3.2,0),25)),('grebas_singularita',2,22,((0,14.2,0),18.5)),('botas_horizonte',3,38,((0,20.6,-.3),18))):
    i=dib((s,),y,12,32,c,8); i[...,3]=np.where(i[...,3]>110,255,0); i[...,:3]=np.clip((i[...,:3]/255)**.78*275,0,255); b=i[...,3]>0; o=np.zeros_like(b)
    for dx,dy in((1,0),(-1,0),(0,1),(0,-1)): o|=np.roll(b,(dy,dx),(0,1))
    i[o&~b]=(9,7,11,255); Image.fromarray(i.astype('uint8')).save(A+f'textures/item/{n}.png',optimize=True)
I=Image.new('RGB',(4*260,260),(139,139,139))
for j,n in enumerate(('casco_singularita','pechera_singularita','grebas_singularita','botas_horizonte')): q=Image.open(A+f'textures/item/{n}.png').convert('RGBA').resize((256,256),0); I.paste(q,(j*260,2),q)
a=Image.open('/tmp/arm.png').convert('RGB'); r=Image.new('RGB',(a.width,a.height+264)); r.paste(a,(0,0)); r.paste(I,(0,a.height+2)); r.save('/tmp/arm.png')
