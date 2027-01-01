"""Los objetos y bloques del mod, en 32 px, animados y con relieve. Correr desde la raiz, despues de recursos.py y armadura.py."""
import json,os,sys; import numpy as np; from PIL import Image; sys.path.insert(0,os.path.dirname(__file__))
A='common/src/main/resources/assets/agujero_negro/'; I='agujero_negro:'; N=12; r=np.random.default_rng(313); S2=2**.5
hx=lambda s:np.array([int(s[i:i+2],16) for i in(0,2,4)],float)
ACE=np.array([hx(c) for c in'0b090d 1a161d 2a2430 403749 5c5067 84768f b3a5bb ded2e2'.split()]); FUE=np.array([hx(c) for c in'3a0d06 741c08 ad380b e2600f ff8c22 ffb84c ffe08c fff8dc'.split()]); CUE=np.array([hx(c) for c in'1c100d 33201a 4d3022 6e4630'.split()])
def js(p,o): os.makedirs(os.path.dirname(p),exist_ok=True); open(p,'w').write(json.dumps(o,separators=(',',':'))+'\n')
def png(p,fr): Image.fromarray(np.vstack(fr).clip(0,255).astype('uint8')).save(A+'textures/'+p+'.png',optimize=True); q=A+'textures/'+p+'.png.mcmeta'; js(q,{'animation':{'frametime':2,'interpolate':True}}) if len(fr)>1 else os.path.exists(q) and os.remove(q)
ton=lambda R,v:R[np.clip((np.asarray(v)*len(R)).astype(int),0,len(R)-1)]
yy,xx=np.mgrid[:32,:32]; X,Y=xx+.5,yy+.5; AA,BB=(X+32-Y)/S2,(X-32+Y)/S2; RU=r.random((32,32))
class Hoja: # una figura: color por cuadro, cuanto sobresale y que brilla
    def __init__(s): s.c=np.zeros((N,32,32,4)); s.h=np.zeros((32,32)); s.g=np.zeros((32,32),bool)
    def pon(s,m,f,h,g=False):
        for k in range(N): s.c[k][m]=np.dstack([np.broadcast_to(f(k/N) if callable(f) else f,(32,32,3)),np.full((32,32),255.)])[m]
        s.h[m]=h; s.g[m]=g
    def borde(s,h=.8):
        o=s.h>0; p=np.pad(o,1); v=(p[:-2,1:-1]|p[2:,1:-1]|p[1:-1,:-2]|p[1:-1,2:])&~o; s.pon(v,np.broadcast_to(ACE[0],(32,32,3)),h)
    def guarda(s,n,padre):
        png('item/'+n,list(s.c)); el=[]; hecho=s.h==0
        for y in range(32):
            for x in range(32):
                if hecho[y,x]: continue
                ig=lambda a:(s.h[a]==s.h[y,x])&(s.g[a]==s.g[y,x])&~hecho[a]; w=1
                while x+w<32 and ig((y,x+w)): w+=1
                t=1
                while y+t<32 and ig((y+t,slice(x,x+w))).all(): t+=1
                hecho[y:y+t,x:x+w]=True; d=s.h[y,x]/2; x0,x1,y0,y1=x/2,(x+w)/2,y/2,(y+t)/2; T={'texture':'#layer0'}; F={'south':{'uv':[x0,y0,x1,y1],**T},'north':{'uv':[x1,y0,x0,y1],**T}}
                bajo=lambda a:a.size==0 or (a<s.h[y,x]).any()
                if bajo(s.h[y:y+t,x-1] if x else s.h[:0]): F['west']={'uv':[x0,y0,x0+.5,y1],**T}
                if bajo(s.h[y:y+t,x+w] if x+w<32 else s.h[:0]): F['east']={'uv':[x1-.5,y0,x1,y1],**T}
                if bajo(s.h[y-1,x:x+w] if y else s.h[:0]): F['up']={'uv':[x0,y0,x1,y0+.5],**T}
                if bajo(s.h[y+t,x:x+w] if y+t<32 else s.h[:0]): F['down']={'uv':[x0,y1-.5,x1,y1],**T}
                el.append({'from':[x0,16-y1,8-d],'to':[x1,16-y0,8+d],**({'shade':False,'light_emission':15} if s.g[y,x] else {}),'faces':F})
        js(A+f'models/item/{n}.json',{'parent':'minecraft:item/'+padre,'textures':{'layer0':I+'item/'+n,'particle':I+'item/'+n},'elements':el}); js(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':I+'item/'+n}}); print(n,len(el),'cubos'); MUE[n]=s.c
MUE={}; ola=lambda q,t,v=1:.5+.5*np.sin(2*np.pi*(q-t*v))
def hoyo(H,cx,cy,R,h,giro=1): # agujero negro chiquito: negro, aro fino blanco y fuego que gira
    d=np.hypot(X-cx,Y-cy); an=np.arctan2(Y-cy,X-cx)/(2*np.pi)
    H.pon(d<R,lambda t:ton(FUE,.28+.34*ola(an*2+d*.12,t*giro)+.12*(d<R-1)),h,True); H.pon(d<R-1.5,lambda t:ton(FUE,.86+.13*ola(an,t*giro)),h,True); H.pon(d<R-2.5,np.broadcast_to(ACE[0],(32,32,3)),h-.5)
# ======== espada
H=Hoja(); a,b=AA,BB; m=np.abs(b)
H.pon((a>5)&(a<14.5)&(m<1.55),ton(CUE,.3+.5*((a*.62+b*.25)%1)+.2*(b<0)),1.2)
H.pon(np.abs(a-3.9)+m<2.9,ton(ACE,.55-.1*b),1.8); H.pon(np.abs(a-3.9)+m<1.3,lambda t:ton(FUE,.5+.4*ola(a*0,t)),2.1,True)
w=np.where(a<27,3.1+.17*(a-19),4.5-.085*(a-27)); w=np.where(a>35.5,np.minimum(w,(43.2-a)*.5),w); die=np.zeros_like(a)
for p,s in((31.5,1),(26.5,-1)): die=np.maximum(die,np.where(b*s>0,np.clip(1.3-np.abs(a-p)*.9,0,1.3),0))
hoja=(a>18)&(a<43.2)&(m<w-die); fil=hoja&(m>w-die-1.25)
H.pon(hoja,ton(ACE,np.where(b<0,.43,.27)+.09*(RU-.5)),1.5); H.pon(fil,ton(ACE,np.where(b<0,.93,.62)-.1*(RU>.8)),.9)
alma=(a>19)&(a<38.5)&(m<np.where(a<34,1.1,.75)); H.pon((a>19)&(a<39.5)&(m<1.9)&hoja&~fil,ton(ACE,.14+.05*RU),1.2); H.pon(alma,lambda t:ton(FUE,np.clip(1.02-(a-19)*.029,0,1)*.72+.3*ola(a/11,t)),1.7,True)
for p,s in((27,-1),(32.5,1)): H.pon(hoja&~fil&(b*s>0)&(np.abs(a-p-m*.9)<.62),lambda t:ton(FUE,.35+.3*ola(a/11,t)),1.6,True)
al=16.2+np.clip(m-3,0,9)**1.45*.34; gr=np.clip(2.7-(m-3)*.24,.75,3); ala=(m>2.5)&(m<10)&(np.abs(a-al)<gr); H.pon(ala,ton(ACE,np.where(a>al,.72,.36)+.06*(RU-.5)),1.9); H.pon(ala&(m>8.1),lambda t:ton(FUE,.45+.3*ola(a*0,t)),1.9,True)
q=(17/S2); hoyo(H,q,32-q,4.7,2.6); H.borde(); H.guarda('espada_singularita','handheld')
# ======== pico
H=Hoja(); H.pon((a>3)&(a<31)&(m<1.5),ton(CUE,.28+.3*(b<0)+.35*(RU>.72)),1.2)
for p in(7.5,11.5,22.5): H.pon((np.abs(a-p)<1.05)&(m<1.95),ton(ACE,.5-.12*b),1.6)
H.pon((a>1.7)&(a<4.6)&(m<1.9),ton(ACE,.45-.1*b),1.7)
c=34.6-m**2*.041; g=np.clip(3.7-m*.175,.75,4); cab=(np.abs(a-c)<g)&(m<16.6); H.pon(cab,ton(ACE,.4+.07*(RU-.5)-.07*(b>0)),1.8); H.pon(cab&(a-c>g-1.25),ton(ACE,np.where(b<3,.92,.68)),1.1); H.pon(cab&(a-c<-g+1.1),ton(ACE,.2),1.3)
H.pon(cab&(np.abs(a-c+.25)<.72)&(m>4.6)&(m<13.6),lambda t:ton(FUE,np.clip(1.1-m*.05,0,1)*.68+.3*ola(m/9,t)),2,True)
H.pon(cab&(m>14.3),lambda t:ton(FUE,.5+.25*ola(m/9,t)),1.5,True)
H.pon((a>36)&(a<41.6)&(m<(41.6-a)*.55),ton(ACE,np.where(b<0,.85,.5)),1.5)
q=32.6/S2; hoyo(H,q,32-q,4.6,2.7); H.borde(); H.guarda('pico_singularita','handheld')
# ======== singularita: esfera negra con el disco inclinado, entre dos puntas de roca
H=Hoja(); cx,cy=16,16; x,y=X-cx,Y-cy; co,se=np.cos(-.38),np.sin(-.38); u,v=x*co-y*se,x*se+y*co; d=np.hypot(x,y)
for sx,sy,L,an in((-1,-1,12.6,.72),(1,1,12.6,.72),(1,-1,12.2,1.02),(-1,1,12.2,1.02)):
    k=(x*sx*np.cos(an)+y*sy*np.sin(an)); l=(-x*sx*np.sin(an)+y*sy*np.cos(an)); H.pon((k>7)&(k<L+1.4)&(np.abs(l)<(L+1.4-k)*.62),ton(ACE,np.where(l*sx<0,.74,.38)+.1*(RU-.5)),1.2)
el=np.hypot(u,v*3.1); ang=np.arctan2(v*3.1,u)/(2*np.pi); disco=(el<14.9)&(el>7.2); col=lambda t:ton(FUE,np.clip(1.28-el*.068,0,1)+.24*(ola(ang*2+el*.09,t)-.5)+.1*(u<0))
H.pon(disco&(v<0),col,1.1,True); H.pon(d<8.1,lambda t:ton(FUE,.45+.25*ola(np.arctan2(y,x)/(2*np.pi)*2,t)),1.9,True); H.pon(d<7,lambda t:ton(FUE,.9+.1*ola(np.arctan2(y,x)/(2*np.pi),t)),2.1,True); H.pon(d<5.9,np.broadcast_to(ACE[0],(32,32,3)),1.8); H.pon((d<5.9)&(d>4.6)&(x+y<-4),ton(ACE,np.full((32,32),.18)),1.8)
H.pon(disco&(v>=0),col,2.7,True); H.borde(.6); H.guarda('singularita','generated')
# ======== plantilla: losa tallada con el agujero en relieve
H=Hoja(); x,y=np.abs(X-16),Y-16; cor=(x<11.5)&(np.abs(y)<14.5)&(x+np.abs(y)<22)&~((x<2.6)&(y<-12.6))&~((x>10)&(np.abs(y-1)<2.1)); dentro=(x<9.2)&(np.abs(y)<12.2)&(x+np.abs(y)<18.6)
H.pon(cor,ton(ACE,np.where((X-16)+y<0,.64,.36)+.1*(RU-.5)),1.9); H.pon(dentro,ton(ACE,.2+.1*(RU>.7)),1.3); H.pon(dentro&~((x<8.2)&(np.abs(y)<11.2)&(x+np.abs(y)<17.2)),ton(ACE,np.full((32,32),.1)),1.3)
for s in(-1,1): H.pon(dentro&(np.abs(x+np.abs(y-s*10.6)-1.6)<.75)&(y*s>7.4),lambda t:ton(FUE,.5+.3*ola(y*0,t)),1.6,True)
for s in(-1,1): H.pon(dentro&(np.abs(x-6.7)<.6)&(np.abs(y-s*7.1)<1.7),lambda t:ton(FUE,.42+.3*ola(y*0+.5,t)),1.6,True)
H.pon((np.abs(y)<1.1)&(x>5)&(x<9.3),lambda t:ton(FUE,np.clip(1.3-x*.1,0,1)*.9+.2*(ola(x/6,t)-.5)),2.1,True); hoyo(H,16,16,6.4,2.5)
H.borde(.9); H.guarda('plantilla_singularita','generated')
# ======== bloques: placas de roca que se repiten sin corte
def vor(n,sem):
    q=np.random.default_rng(sem).random((n,2))*32; dx=np.abs(X[...,None]-q[:,0]); dx=np.minimum(dx,32-dx); dy=np.abs(Y[...,None]-q[:,1]); dy=np.minimum(dy,32-dy); D=np.hypot(dx,dy); o=np.argsort(D,-1); return o[...,0],np.take_along_axis(D,o[...,1:2],-1)[...,0]-np.take_along_axis(D,o[...,:1],-1)[...,0],q
ce,bo,pu=vor(13,5); sh=np.random.default_rng(8).random(13); rx=(X-pu[ce][...,0]+16)%32-16; ry=(Y-pu[ce][...,1]+16)%32-16
va=.24+.14*sh[ce]-.011*(rx+ry)+.07*(RU-.5)
piedra=ton(ACE,va); piedra[(bo<2.2)&(rx+ry<0)]=ton(ACE,va+.13)[(bo<2.2)&(rx+ry<0)]; piedra[bo<1.05]=ACE[0]*1.1
for px,py,R in((8,9,2.6),(23,21,3.2),(25,6,1.8),(7,25,2)):
    dx=(X-px+16)%32-16; dy=(Y-py+16)%32-16; d=np.hypot(dx,dy); piedra[d<R]=ACE[1]; piedra[d<R-1.1]=ACE[0]; z=(d>=R)&(d<R+1); piedra[z]=ton(ACE,np.where(dx+dy>0,.52,.22))[z]
op=lambda a:np.dstack([a,np.full((32,32),255.)]); png('block/piedra_meteorito',[op(piedra)])
# cristales: puntas facetadas
luzm=np.zeros((N,32,32,4)); bm=piedra.copy()
for i,(px,py,L,an) in enumerate(((7,7,6.2,-1.1),(12,9,4.4,-.3),(24,5,5,-2.1),(21,16,6.6,-1.5),(26,19,4.4,-.6),(6,21,5.6,-2.2),(11,26,6.2,-1.2),(25,28,5,-1.8),(16,30,3.4,-.5))):
    dx=(X-px+16)%32-16; dy=(Y-py+16)%32-16; k=dx*np.cos(an)+dy*np.sin(an); l=-dx*np.sin(an)+dy*np.cos(an); an2=np.where(k<L*.25,2.1,(L-k)/(L*.75)*2.1); M=(k>-L*.45)&(k<L)&(np.abs(l)<an2); z=(k>-L*.45-1.3)&(k<L+1)&(np.abs(l)<an2+1.3); bm[z]=ACE[0]
    for f in range(N): luzm[f][M]=op(ton(FUE,np.where(l<0,.78,.48)+.12*(k/L)+.14*(ola(k*0+i*.37,f/N)-.5)+.25*(np.abs(l+.2)<.45)))[M]
mena=[np.where(luzm[f][...,3:]>0,luzm[f],op(bm)) for f in range(N)]; png('block/mena_singularita',mena); png('block/mena_singularita_luz',list(luzm))
# nucleo: lava entre las placas y el agujero en el medio
luzn=np.zeros((N,32,32,4)); d=np.hypot(X-16,Y-16); an=np.arctan2(Y-16,X-16)/(2*np.pi); bn=piedra.copy(); z=d<11.6; bn[z]=ton(ACE,np.where((X-16)+(Y-16)<0,.5,.24))[z]; bn[(d>=11.6)&(d<12.6)]=ACE[0]
for f in range(N):
    t=f/N; M=(bo<.95)&(d>12.4); luzn[f][M]=op(ton(FUE,.3+.4*ola(d/14,-t)+.22*(bo<.4)))[M]; M=(d<10.2)&(d>=4.6); luzn[f][M]=op(ton(FUE,np.clip(1.24-d*.085,0,1)+.3*(ola(an*3+d*.13,t)-.5)))[M]; M=(d<5.6)&(d>=4.6); luzn[f][M]=op(ton(FUE,np.full((32,32),.97)))[M]; M=(np.abs(np.abs(an*8+.5)%2-1)<.16)&(d>10.2)&(d<11.6); luzn[f][M]=op(ton(FUE,np.full((32,32),.6)))[M]
bn[d<4.6]=0,0,0; nuc=[np.where(luzn[f][...,3:]>0,luzn[f],op(bn)) for f in range(N)]; png('block/nucleo_meteorito',nuc); png('block/nucleo_meteorito_luz',list(luzn))
CA=['up','down','north','south','east','west']; cub=lambda t,luz=False:{'from':[0,0,0],'to':[16,16,16],**({'shade':False,'light_emission':15} if luz else {}),'faces':{c:{'uv':[0,0,16,16],'texture':t,'cullface':c} for c in CA}}
for n in('mena_singularita','nucleo_meteorito'): js(A+f'models/block/{n}.json',{'parent':'minecraft:block/block','textures':{'all':I+'block/'+n,'luz':I+'block/'+n+'_luz','particle':I+'block/'+n},'elements':[cub('#all'),cub('#luz',True)]})
# ======== cofre
def cofre(cara):
    a=ton(ACE,.3+.1*np.sin(Y*.0+X*1.1)*0+.09*(RU-.5)); pl=(yy%8 if cara!='tapa' else xx%8); a[pl==0]=ACE[1]; a[pl==1]=ACE[4]
    E=lambda v:ton(ACE,np.full((32,32),v)); mn=np.minimum(np.minimum(xx,31-xx),np.minimum(yy,31-yy)); L=np.where((xx<=yy)&(xx<=31-yy)|(yy<=xx)&(yy<=31-xx),.7,.38); z=mn<4; a[z]=ton(ACE,L+.07*(RU-.5))[z]; a[mn==0]=ACE[1]; a[mn==4]=ACE[0]
    ex=np.minimum(xx,31-xx)+np.minimum(yy,31-yy); z=(ex<8)&(mn<6); a[z]=ton(ACE,.62-.03*ex)[z]; z=(ex>=8)&(ex<9)&(mn<6); a[z]=ACE[0]
    rx,ry=np.minimum(xx,31-xx),np.minimum(yy,31-yy); a[(rx>=2)&(rx<4)&(ry>=2)&(ry<4)]=FUE[5]
    if cara=='tapa':
        d=np.hypot(X-16,Y-16); an=np.arctan2(Y-16,X-16)/(2*np.pi); z=d<10.6; a[z]=ton(ACE,np.where(X+Y<32,.7,.35))[z]; a[(d>=10.6)&(d<11.6)]=ACE[0]; z=d<8.8; a[z]=ton(FUE,np.clip(1.25-d*.1,0,1)+.28*(ola(an*3+d*.14,0)-.5))[z]; a[d<4.4]=FUE[7]; a[d<3.5]=ACE[0]
    else:
        a[10:15]=ton(ACE,np.full((5,32),.06)); a[12]=ton(FUE,.42+.3*ola(X[12]/8,0)); a[11]=ton(FUE,np.full(32,.18)); a[13]=ton(FUE,np.full(32,.18))
        for c0 in(8,21): a[2:30,c0:c0+3]=ton(ACE,np.tile([.72,.5,.3],(28,1))); a[2:30,c0-1]=ACE[0]; a[2:30,c0+3]=ACE[0]; a[5:28:7,c0+1]=FUE[4]
        if cara=='frente':
            z=(np.abs(X-16)<4.5)&(Y>7)&(Y<20)&(np.abs(X-16)+np.abs(Y-13.5)<8.6); a[z]=ton(ACE,np.where(X+Y<29.5,.8,.58))[z]; d=np.hypot(X-16,Y-13.5); a[d<3.3]=FUE[4]; a[d<2.4]=FUE[7]; a[d<1.5]=ACE[0]
    return op(a)
K={c:cofre(c) for c in('tapa','lado','frente')}; [png('block/cofre_'+c,[a]) for c,a in K.items()]
# cuerpo de 1 a 15 y 14 de alto: lo que sobresale toma su pedazo de la misma textura
def pieza(x0,y0,z0,x1,y1,z1,luz=False):
    U=lambda v:round((v-1)*16/14,3); W=lambda v:round((14-v)*16/14,3); cl=lambda l:[min(16,max(0,q)) for q in l]; F={'up':('#t',[U(x0),U(z0),U(x1),U(z1)]),'down':('#t',[U(x0),U(z0),U(x1),U(z1)]),'north':('#f',[U(16-x1),W(y1),U(16-x0),W(y0)]),'south':('#l',[U(x0),W(y1),U(x1),W(y0)]),'east':('#l',[U(16-z1),W(y1),U(16-z0),W(y0)]),'west':('#l',[U(z0),W(y1),U(z1),W(y0)])}
    return {'from':[x0,y0,z0],'to':[x1,y1,z1],**({'shade':False,'light_emission':15} if luz else {}),'faces':{k:{'uv':cl(u),'texture':t} for k,(t,u) in F.items()}}
E=[pieza(1,0,1,15,14,15)]; o=.5
for x0 in(1-o,12.4):
    for z0 in(1-o,12.4):
        for y0,y1 in((0,2.6),(11.4,14.4)): E.append(pieza(x0,y0,z0,x0+3.1,y1,z0+3.1))
for c0 in(8,21): x0=1+(c0)*14/32; x1=1+(c0+3)*14/32; E.append(pieza(x0,.1,1-.3,x1,14.25,15.3)); E.append(pieza(1-.3,.1,x0,15.3,14.25,x1))
E.append(pieza(5.2,13.5,5.2,10.8,14.35,10.8)); E.append(pieza(6.1,5.4,.2,9.9,10.8,1.5)); b=pieza(1.02,8.1,1.02,14.98,8.95,14.98,True)
b['from']=[.9,8.35,.9]; b['to']=[15.1,8.8,15.1]; b['faces']={k:f for k,f in b['faces'].items() if k not in('up','down')}; E.append(b)
js(A+'models/block/cofre_estelar.json',{'parent':'minecraft:block/block','textures':{'t':I+'block/cofre_tapa','l':I+'block/cofre_lado','f':I+'block/cofre_frente','particle':I+'block/cofre_lado'},'elements':E})
# ======== iconos de la armadura: las mismas caras del disenio, de frente
import armadura as M
def celda(k,esp=False,f0=0,f1=99): return M.arr(k,esp)[f0:f1]
def pega(H,F,px,py,e,h=1.5):
    for j,l in enumerate(F):
        for i,c in enumerate(l):
            if c=='.' : continue
            p=np.array(M.P[c][:3],float); q=M.LUZ.get(c,(0,0,0,0)); g=q[3]/255; p=p*1.28*(1-g)+np.array(q[:3],float)*g
            for a in range(e):
                for b in range(e):
                    y,x=py+j*e+a,px+i*e+b
                    if 0<=y<32 and 0<=x<32: s=1 if g>.6 else 1.14 if a+b==0 else .84 if a+b==2*e-2 else 1; H.c[:,y,x]=np.r_[p*s,255]; H.h[y,x]=h; H.g[y,x]=g>.6
def icono(n,fn): H=Hoja(); fn(H); H.borde(.8); H.c=H.c[:1]; global N; H.guarda(n,'generated')
def casco(H):
    F=[''.join('E' if c!='.' and j<8 and (j==0 or M.FUE[j-1][i]=='.') and (i*7+j*3)%3==0 else c for i,c in enumerate(l)) for j,l in enumerate(M.FUE)]; pega(H,F,0,1,2,1)
    for s in(7,23): pega(H,['6','5'],s,11,2,1.9)
    pega(H,celda('cF'),8,14,2,1.7); H.c[:,24:26,9:15]=H.c[:,24:26,17:23]=np.r_[M.P['w'][:3],255]; H.c[:,25,8:24]=H.c[:,26,8:9]; H.c[:,25,11:21]=np.r_[M.P['N'][:3],255]; H.c[:,24,8:24]=np.r_[M.P['4'][:3],255]; H.c[:,24,9:15]=H.c[:,24,17:23]=np.r_[M.P['w'][:3],255]; H.c[:,24,15:17]=np.r_[M.P['N'][:3],255]
def pechera(H): F=celda('uF'); F[0]=F[0][:2]+'....'+F[0][6:]; F[1]=F[1][:3]+'..'+F[1][5:]; pega(H,F,8,3,2,1.5); pega(H,[l[1:] for l in celda('mF')],1,4,2,1.8); pega(H,[l[:-1] for l in celda('mF',True)],25,4,2,1.8)
def grebas(H): pega(H,celda('pF',False,1),7,7,2,1.5); pega(H,celda('pF',True,1),17,7,2,1.5); pega(H,[l[0]+l+l[-1] for l in celda('eF',False,8)],6,2,2,1.8)
def botas(H):
    for es,x in((False,2),(True,18)): pega(H,celda('pF',es,7),x,8,3,1.5); pega(H,celda('pF',es,10),x-(0 if es else 1)+0,23,3,1.9) if 0 else pega(H,['5444','3222'],x,24,3,2)
for n,f in(('casco_singularita',casco),('pechera_singularita',pechera),('grebas_singularita',grebas),('botas_horizonte',botas)): icono(n,f)
# ---- hoja para mirar
MUE.update(piedra=[op(piedra)],mena=mena,nucleo=nuc,**{'cofre_'+c:[a] for c,a in K.items()}); W=7; L=Image.new('RGBA',(W*232,((len(MUE)+W-1)//W)*232),(139,139,139,255))
for i,(n,f) in enumerate(MUE.items()): q=Image.fromarray(np.array(f[3%len(f)]).clip(0,255).astype('uint8')).resize((224,224),0); L.alpha_composite(q,(i%W*232,i//W*232))
L.save('/tmp/items.png')
