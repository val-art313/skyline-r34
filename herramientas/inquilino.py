"""El Inquilino: la mascota de la compania de luz. Todo por codigo: tubos con pliegues, cabeza de lamparita pintada."""
import sys;sys.path.insert(0,'/home/claude/scr')
from util import *; from PIL import Image,ImageDraw,ImageFilter; import struct
S=2048; AT=np.zeros((S,S,3)); 
REG=dict(cabeza=(0,0,1024,1024),tela=(1024,0,1024,1024),pecho=(0,1024,1024,512),guante=(1024,1024,512,512),bota=(1536,1024,512,512),metal=(0,1536,512,512),cable=(512,1536,256,256),brillo=(768,1536,256,256),dentro=(1024,1536,512,512))
# ------------------------------------------------ texturas
def tela(h,w,seed,base=(44,60,74)):
  y,x=np.mgrid[0:h,0:w]; n=fbm(h,w,3,7,seed); m=fbm(h,w,6,5,seed+90); f=fbm(h,w,24,4,seed+40)
  tr=.5+.5*np.sin((x+y)*np.pi/2.0)*np.where((x//2+y//2)%2,1,.6); c=np.ones((h,w,3))*base; c*=(.78+.5*n)[...,None]; c*=(.9+.13*tr)[...,None]
  c=mez(c,(120,128,126),ss(.56,.75,m)*.45); c=mez(c,(38,30,20),ss(.52,.72,fbm(h,w,4,6,seed+7))*.72); c=mez(c,(14,12,11),ss(.62,.72,fbm(h,w,5,7,seed+17))*.85)
  return c*(.85+.3*f)[...,None]
AT[0:1024,1024:]=tela(1024,1024,3)
def costura(A,y,paso=26,c=(150,120,60)):
  h,w=A.shape[:2]; A[y-3:y+4]*=.55
  for x in range(0,w,paso): A[y-9:y-6,x+4:x+paso-6]=np.array(c)*(.6+.3*rng.random()); A[y+7:y+10,x+4:x+paso-6]=np.array(c)*(.6+.3*rng.random())
for y in (60,520,960): costura(AT[0:1024,1024:],y)
# pecho: pechera con el rayo y un parche cosido
P=tela(512,1024,60); im=Image.fromarray(np.clip(P,0,255).astype('u1')); d=ImageDraw.Draw(im); 
cx=512; d.ellipse((cx-118,120,cx+118,356),fill=(148,140,118)); d.ellipse((cx-104,134,cx+104,342),fill=(120,34,26)); d.polygon([(cx+18,146),(cx-58,254),(cx-8,254),(cx-26,332),(cx+60,216),(cx+8,216)],fill=(196,184,140))
for i in range(-1,2,2): d.rectangle((cx+i*190-13,0,cx+i*190+13,420),fill=(30,46,62)); d.ellipse((cx+i*190-16,60,cx+i*190+16,92),fill=(120,108,80)); d.ellipse((cx+i*190-7,69,cx+i*190+7,83),fill=(60,52,38))
d.rectangle((cx-150,392,cx+150,506),outline=(22,34,46),width=7)
P2=np.asarray(im).astype(float); g=fbm(512,1024,5,7,81); P2*=(.62+.7*fbm(512,1024,8,5,82))[...,None]; P2=mez(P2,(30,23,16),ss(.5,.68,g)*.8); P2=mez(P2,(20,9,8),ss(.6,.68,fbm(512,1024,4,7,85))*.85); e=ss(0,.1,np.minimum(np.arange(1024),1023-np.arange(1024))/1024); P2=P2*e[None,:,None]+(P2*.5+P2[:,::-1]*.5)*(1-e)[None,:,None]; AT[1024:1536,0:1024]=P2
# guantes de goma naranja sucia, botas negras, metal, cable
n=fbm(512,512,5,6,20); G=np.ones((512,512,3))*(150,72,26)*(.62+.72*n)[...,None]; G=mez(G,(36,26,20),ss(.5,.72,fbm(512,512,4,7,24))*.88); G=mez(G,(196,120,64),ss(.66,.8,fbm(512,512,12,4,29))*.4); AT[1024:1536,1024:1536]=G
n=fbm(512,512,6,6,31); B=np.ones((512,512,3))*(34,33,33)*(.6+.9*n)[...,None]; B=mez(B,(84,70,52),ss(.54,.74,fbm(512,512,5,6,35))*.65); AT[1024:1536,1536:]=B
n=fbm(512,512,5,6,41); M=np.ones((512,512,3))*(120,112,98)*(.55+.8*n)[...,None]; y=np.arange(512)[:,None]*np.ones((1,512)); M*=(.72+.36*np.sin(y/512*2*np.pi*7))[...,None]; M=mez(M,(92,46,20),ss(.5,.66,fbm(512,512,6,6,44))*.8); AT[1536:2048,0:512]=M
n=fbm(256,256,6,5,51); AT[1536:1792,512:768]=np.ones((256,256,3))*(28,27,27)*(.6+.8*n)[...,None]
AT[1536:1792,768:1024]=(255,214,140)
n=fbm(512,512,4,6,61); AT[1536:2048,1024:1536]=np.ones((512,512,3))*(16,11,9)*(.5+n)[...,None]
# cabeza: vidrio lechoso ahumado. u da la vuelta (0.5 = frente), v de arriba (0) a abajo (1)
H=1024; v,u=np.mgrid[0:H,0:H]/H; n=fbm(H,H,4,7,70); f=fbm(H,H,16,5,71); C=mez((176,170,150),(206,200,178),n); C*=(.86+.22*f)[...,None]
C=mez(C,(92,74,48),ss(.5,.8,fbm(H,H,5,6,72))*.55); hollin=ss(.62,.05,v+.35*(fbm(H,H,5,6,73)-.5)); C=mez(C,(14,12,11),hollin*.93)
C=mez(C,(26,20,16),ss(.84,1.0,v+.12*(n-.5))*.9)
# chorreaduras de los ojos y la cara
K=4; im=Image.new('L',(H*2,H*2),0); d=ImageDraw.Draw(im); T=lambda a,b:(a*2*H,b*2*H)
boca=Image.new('L',(H*2,H*2),0); db=ImageDraw.Draw(boca); 
# coordenadas de cara: x en [-1,1] alrededor del frente
def cara(x,y): return (.5+x*.235)*2*H,(.56+y*.30)*2*H
xs=np.linspace(-.86,.86,60); arr=[cara(x,.62-.62*(abs(x)**2.1)+.02*np.sin(x*9)) for x in xs]; aba=[cara(x,.86-.86*(abs(x)**2.4)) for x in xs[::-1]]
db.polygon(arr+aba,fill=255); BO=np.asarray(boca.resize((H,H),Image.LANCZOS))/255.
di=Image.new('L',(H*2,H*2),0); dd=ImageDraw.Draw(di)
for i,x in enumerate(np.linspace(-.78,.78,15)):
  a=.62-.62*(abs(x)**2.1); b=.86-.86*(abs(x)**2.4); m=(a+b)/2; w=.043
  if i not in(4,10): dd.polygon([cara(x-w,a),cara(x+w,a),cara(x+w*.75,m-.012),cara(x-w*.75,m-.012)],fill=255)
  if i not in(2,7,11): dd.polygon([cara(x-w*.8,m+.012),cara(x+w*.8,m+.012),cara(x+w,b),cara(x-w,b)],fill=255)
DI=np.asarray(di.resize((H,H),Image.LANCZOS))/255.
borde=cv2.GaussianBlur(BO,(0,0),9); gas=ss(.36,.52,fbm(H,H,14,5,75)); C=mez(C,(92,16,14),np.clip(borde*1.7,0,1)*(1-BO)*(.4+.6*gas)); C=mez(C,(10,6,6),BO*.97); C=mez(C,(178,164,118),DI*BO*(.6+.4*gas)*.96)
ojo=Image.new('L',(H*2,H*2),0); do=ImageDraw.Draw(ojo)
for s,r in((-1,1.0),(1,.88)):
  X,Y=cara(s*.42,-.10); w=.098*2*H*r; h=.112*2*H*r; do.ellipse((X-w,Y-h,X+w,Y+h),fill=255)
OJ=np.asarray(ojo.resize((H,H),Image.LANCZOS))/255.; ha=cv2.GaussianBlur(OJ,(0,0),22); C=mez(C,(22,15,12),np.clip(ha*1.5,0,1)*.9); C=mez(C,(4,3,3),OJ)
llora=np.zeros((H,H))
for s in(-1,1):
  for k in range(7):
    X,Y=cara(s*.42+(k-3)*.07+rng.normal(0,.02),.12); X/=2;Y/=2; L=int(rng.uniform(70,250)); w=rng.uniform(2,6)
    for t in range(L): yy=int(Y+t); xx=X+5*np.sin(t/23+k); 
    for t in range(L):
      yy=int(Y+t); xx=X+5*np.sin(t/23+k); q=np.arange(H); 
      if yy<H: llora[yy]=np.maximum(llora[yy],np.exp(-((q-xx)/w)**2)*(1-t/L))
C=mez(C,(12,9,8),llora*.85)
# rajaduras
ra=Image.new('L',(H*2,H*2),0); dr=ImageDraw.Draw(ra); r2=np.random.default_rng(5)
def raja(x,y,a,L,w):
  while L>0 and w>=1:
    q=r2.uniform(18,60); a+=r2.normal(0,.42); X=x+np.cos(a)*q; Y=y+np.sin(a)*q; dr.line((x,y,X,Y),fill=255,width=int(w)); 
    if r2.random()<.38: raja(X,Y,a+r2.choice([-1,1])*r2.uniform(.5,1.2),L*.5,w*.6)
    x,y=X,Y; L-=q; w*=.94
X,Y=cara(.55,-.52)
for a in np.linspace(0,2*np.pi,9)[:-1]: raja(X,Y,a+r2.normal(0,.2),r2.uniform(260,560),6)
RA=np.asarray(ra.resize((H,H),Image.LANCZOS))/255.; C=mez(C,(230,226,206),np.clip(np.roll(RA,(2,2),(0,1)),0,1)*.5); C=mez(C,(6,5,5),RA)
AT[0:1024,0:1024]=C
AT=np.clip(AT,0,255).astype('u1'); Image.fromarray(AT).save('inquilino.png')
# ------------------------------------------------ malla (unidades: bloques, mira a +z, x+ es su izquierda)
HU=['cadera','pecho','cabeza','brazoI','anteI','manoI','brazoD','anteD','manoD','musloI','piernaI','pieI','musloD','piernaD','pieD']
PA=[-1,0,1,1,3,4,1,6,7,0,9,10,0,12,13]
PV=dict(cadera=(0,1.12,0),pecho=(0,1.36,0),cabeza=(0,1.93,.02),brazoI=(.235,1.73,0),anteI=(.50,1.36,-.02),manoI=(.68,.93,.04),musloI=(.14,1.08,0),piernaI=(.17,.58,.01),pieI=(.18,.12,0))
for k in list(PV):
  if k.endswith('I'): x,y,z=PV[k]; PV[k[:-1]+'D']=(-x,y,z)
VV=[];NN=[];UU=[];WW=[];QQ=[];GG=[]; nv=0
def uv(reg,u,v): x,y,w,h=REG[reg]; m=3; return np.stack([(x+m+np.clip(u,0,1)*(w-2*m))/S,(y+m+np.clip(v,0,1)*(h-2*m))/S],-1)
def malla(P,U,W,reg,brillo=0,cierra=False,vuelta=False):
  """P: anillos x segmentos+1 x 3."""
  global nv; a,b=P.shape[:2]; du=np.zeros_like(P);dv=np.gradient(P,axis=0); du[:,1:-1]=P[:,2:]-P[:,:-2]; du[:,0]=du[:,-1]=P[:,1]-P[:,-2]; N=np.cross(du,dv); L=np.linalg.norm(N,axis=-1,keepdims=True); N=np.where(L>1e-9,N/np.maximum(L,1e-9),0)
  for e,o in((0,1),(-1,-2)):
    if np.ptp(P[e],axis=0).max()<1e-4: q=P[e].mean(0)-P[o].mean(0); N[e]=q/np.linalg.norm(q)
  c=P.mean(1,keepdims=True); 
  if np.sum((P-c)*N)<0: N=-N; fl=True
  else: fl=False
  if vuelta: N=-N; fl=not fl
  i=np.arange(a*b).reshape(a,b)+nv; q=np.stack([i[:-1,:-1],i[:-1,1:],i[1:,1:],i[1:,:-1]],-1).reshape(-1,4); q=q[:,::-1] if fl else q
  VV.append(P.reshape(-1,3));NN.append(N.reshape(-1,3));UU.append(uv(reg,U[...,0],U[...,1]).reshape(-1,2));WW.append(W.reshape(-1,len(HU)));QQ.append(q);GG.append(np.full(a*b,brillo)); nv+=a*b
def suave(h,w,seed):
  n=fbm(256,256,4,4,seed); y=(np.linspace(0,1,h)*255).astype(int);x=(np.linspace(0,1,w)*256).astype(int)%256; return n[np.ix_(y,x)]-.5
def W1(n,h,k): W=np.zeros((n,h,len(HU)));W[...,HU.index(k)]=1;return W
def tubo(pts,rad,reg,seg=24,pli=.0,seed=0,vr=(0,1),ur=(0,1),W=None,brillo=0,frente=(0,0,1),aro=0,tapa=True):
  """Tubo por una curva; rad: lista de (t, rx, rz). El 0.5 de u queda adelante."""
  pts=np.array(pts,float); n=len(pts); T=np.gradient(pts,axis=0);T/=np.linalg.norm(T,axis=1,keepdims=True); fr=np.array(frente,float); F=fr-T*(T@fr)[:,None];F/=np.linalg.norm(F,axis=1,keepdims=True); R=np.cross(T,F)
  rad=np.array(rad,float); t=np.linspace(0,1,n); rx=np.interp(t,rad[:,0],rad[:,1]);rz=np.interp(t,rad[:,0],rad[:,2]); a=np.linspace(0,2*np.pi,seg+1)-np.pi; k=1+pli*2*suave(n,seg+1,seed)*1.6
  if aro: k=k*(1+aro*np.sin(t*np.pi*2*9)[:,None])
  P=pts[:,None]+R[:,None]*(np.sin(a)[None]*rx[:,None]*k)[...,None]+F[:,None]*(np.cos(a)[None]*rz[:,None]*k)[...,None]
  esp=np.linspace(0,1,seg+1);esp=1-np.abs(2*esp-1) if reg in('tela','guante','bota') else esp
  U=np.stack([np.broadcast_to(ur[0]+(ur[1]-ur[0])*esp,(n,seg+1)),np.broadcast_to((vr[0]+(vr[1]-vr[0])*t)[:,None],(n,seg+1))],-1); malla(P,U,W,reg,brillo)
def curva(ps,n):
  ps=np.array(ps,float); from_=np.concatenate([[2*ps[0]-ps[1]],ps,[2*ps[-1]-ps[-2]]]); o=[]
  for s in np.linspace(0,len(ps)-1,n):
    i=min(int(s),len(ps)-2);f=s-i;a,b,c,d=from_[i:i+4]; o.append(.5*((2*b)+(-a+c)*f+(2*a-5*b+4*c-d)*f*f+(-a+3*b-3*c+d)*f**3))
  return np.array(o)
I=HU.index
# torso
n=34;ys=np.linspace(.98,1.93,n); r=[(0,.10,.09),(.05,.21,.17),(.16,.265,.205),(.32,.25,.2),(.5,.255,.195),(.68,.29,.2),(.80,.275,.185),(.89,.20,.15),(.96,.115,.11),(1,.10,.10)]
W=np.zeros((n,41,15)); t=ss(1.16,1.5,ys); h=ss(1.88,1.94,ys)*.3; W[...,0]=(1-t)[:,None]; W[...,1]=(t*(1-h))[:,None]; W[...,2]=(t*h)[:,None]
tubo([(0,y,.012*np.sin((y-1)*4)) for y in ys],r,'pecho',40,.055,11,vr=(1,0),W=W)
# cuello: rosca de metal de la lamparita
n=22;W=W1(n,33,'cabeza'); tubo([(0,y,.02) for y in np.linspace(1.86,2.10,n)],[(0,.098,.098),(.08,.125,.125),(.9,.13,.13),(1,.128,.128)],'metal',32,0,0,vr=(1,0),W=W,aro=.055)
# cabeza: perfil de lamparita girado
n=56;s=np.linspace(0,1,n); py=2.06+.80*s; pr=np.interp(s,[0,.06,.16,.28,.42,.56,.70,.82,.91,.97,1],[.120,.128,.170,.245,.318,.352,.345,.292,.212,.12,.0]); pr=np.array(cv2.GaussianBlur(pr[:,None],(1,7),0))[:,0]; pr[-1]=0; pr[0]=.12
a=np.linspace(0,2*np.pi,73)-np.pi; ab=1-.0*s
P=np.stack([np.sin(a)[None]*pr[:,None],np.broadcast_to(py[:,None],(n,73)),.02+np.cos(a)[None]*pr[:,None]],-1); U=np.stack([np.broadcast_to(np.linspace(0,1,73),(n,73)),np.broadcast_to(1-s[:,None],(n,73))],-1)
# ojos hundidos
for sx,rr in((-1,1.),(1,.88)):
  ux=.5+sx*.42*.235; vy=.56-.10*.30; dd=np.sqrt(((U[...,0]-ux)/(.098*rr))**2+((U[...,1]-vy)/(.112*rr))**2); k=ss(1.0,.55,dd)*.085; P[...,0]*=1-k/.34; P[...,2]=.02+(P[...,2]-.02)*(1-k/.34)
malla(P,U,W1(n,73,'cabeza'),'cabeza')
# filamento: dos puntitos que brillan en el fondo de los ojos
for sx,rr in((-1,1.),(1,.88)):
  aa=sx*.42*.235*2*np.pi; y0=2.06+.80*(1-(.56-.03)); c=np.array([np.sin(aa)*.292,y0,.02+np.cos(aa)*.292]); q=8;m=7; th=np.linspace(0,np.pi,m);ph=np.linspace(0,2*np.pi,q+1); R=.02*rr
  P=np.stack([c[0]+R*np.sin(th)[:,None]*np.cos(ph),c[1]+R*np.cos(th)[:,None]*np.ones(q+1),c[2]+R*np.sin(th)[:,None]*np.sin(ph)],-1); malla(P,np.full((m,q+1,2),.5),W1(m,q+1,'cabeza'),'brillo',1)
# brazos largos, guantes con dedos, piernas y botas
for L,sg in(('I',1),('D',-1)):
  b,e,h=[np.array(PV[k+L]) for k in('brazo','ante','mano')]; n=44; c=curva([b+(-.13*sg,.05,0),b,(b+e)/2+(0.01*sg,0,0),e,(e+h)/2,h-(h-e)*.06],n); W=np.zeros((n,25,15)); d=np.linspace(0,1,n); s1=ss(.12,.26,d); s2=ss(.50,.66,d); s3=ss(.90,1.0,d)*.7
  W[...,1]=(1-s1)[:,None];W[...,I('brazo'+L)]=(s1*(1-s2))[:,None];W[...,I('ante'+L)]=(s1*s2*(1-s3))[:,None];W[...,I('mano'+L)]=(s1*s2*s3)[:,None]
  tubo(c,[(0,.09,.10),(.13,.118,.128),(.3,.105,.11),(.52,.088,.092),(.6,.094,.096),(.8,.08,.083),(.93,.10,.10),(1,.092,.092)],'tela',24,.10,20+sg,vr=(0,.98),ur=(0,.5) if sg>0 else (.5,1),W=W)
  dr=(h-e)/np.linalg.norm(h-e); lat=np.array([sg*.0,0,1.]); lat-=dr*(lat@dr);lat/=np.linalg.norm(lat); pal=np.cross(dr,lat) # lat: hacia adelante; pal: grosor
  n=20;W=np.zeros((n,25,15)); d=np.linspace(0,1,n); W[...,I('mano'+L)]=1; c=[h+dr*x for x in np.linspace(-.07,.21,n)]; tubo(c,[(0,.125,.125),(.12,.13,.13),(.2,.098,.098),(.32,.08,.095),(.6,.066,.125),(.88,.06,.128),(1,.0,.0)],'guante',24,.05,40+sg,vr=(0,.62),W=W,frente=lat)
  for k,(o,l,rr) in enumerate([(.090,.235,.0285),(.032,.27,.030),(-.028,.26,.0295),(-.086,.215,.027)]):
    p0=h+dr*.165+lat*o; cu=-pal*sg; c=curva([p0,p0+dr*l*.5+lat*o*.22+cu*.0,p0+dr*l*.9+lat*o*.25+cu*.045,p0+dr*l+lat*o*.25+cu*.085],15); tubo(c,[(0,rr*.9,rr*.9),(.3,rr,rr),(.48,rr*.93,rr*.93),(.55,rr*1.06,rr*1.06),(.85,rr*.9,rr*.9),(.95,rr*.6,rr*.6),(1,0,0)],'guante',12,.03,50+k,vr=(.62,1),W=W1(15,13,'mano'+L))
  p0=h+dr*.05+lat*.07; c=curva([p0,p0+lat*.09+dr*.06,p0+lat*.115+dr*.14],12); tubo(c,[(0,.036,.036),(.5,.034,.034),(.9,.024,.024),(1,0,0)],'guante',12,.03,60,vr=(.62,1),W=W1(12,13,'mano'+L),frente=dr)
  m,p,q=[np.array(PV[k+L]) for k in('muslo','pierna','pie')]; n=40; c=curva([m+(-.03*sg,.10,0),m,(m+p)/2,p,(p+q)/2,q+(0,.05,0)],n); W=np.zeros((n,25,15)); d=np.linspace(0,1,n); s1=ss(.0,.2,d); s2=ss(.50,.66,d); W[...,0]=(1-s1)[:,None];W[...,I('muslo'+L)]=(s1*(1-s2))[:,None];W[...,I('pierna'+L)]=(s1*s2)[:,None]
  tubo(c,[(0,.12,.13),(.15,.138,.145),(.35,.118,.125),(.56,.10,.105),(.63,.107,.11),(.85,.10,.105),(.92,.10,.105),(1,.085,.085)],'tela',24,.10,30+sg,vr=(0,.98),ur=(.5,1) if sg>0 else (0,.5),W=W)
  n=14; tubo([(q[0],y,q[2]) for y in np.linspace(.36,.06,n)],[(0,.0,.0),(.02,.115,.115),(.12,.118,.12),(.6,.098,.105),(1,.105,.13)],'bota',24,.03,70,vr=(0,.5),W=W1(n,25,'pierna'+L)*.35+W1(n,25,'pie'+L)*.65)
  n=26; c=[(q[0],.075+.0*z,q[2]+z) for z in np.linspace(-.13,.34,n)]; tubo(c,[(0,0,0),(.05,.075,.06),(.25,.10,.075),(.55,.115,.08),(.8,.128,.088),(.94,.095,.066),(1,0,0)],'bota',24,.02,71,vr=(.5,1),W=W1(n,25,'pie'+L),frente=(0,1,0))
# cable enrollado en la cintura y colgando, con el enchufe
t=np.linspace(0,1,120); a=t*2*np.pi*2.2+.6; r=.275; c=np.stack([np.sin(a)*(r+.012),1.19-.05*t+.012*np.sin(a*3),np.cos(a)*(r*.8+.012)],1); f=c[-1]; c=np.concatenate([c,curva([f,f+(.03,-.16,.02),f+(.05,-.42,.01),f+(.04,-.60,.03)],22)[1:]]); tubo(c,[(0,.016,.016),(1,.016,.016)],'cable',8,0,0,W=W1(len(c),9,'cadera'))
f=c[-1]; tubo([f+(0,-y,0) for y in np.linspace(0,.09,8)],[(0,.018,.018),(.3,.036,.026),(.9,.036,.026),(1,0,0)],'bota',12,0,0,W=W1(8,13,'cadera'))
for o in(-.014,.014): tubo([f+(o,-.085-y,0) for y in np.linspace(0,.05,4)],[(0,.005,.005),(.95,.005,.005),(1,0,0)],'metal',6,0,0,W=W1(4,7,'cadera'))
V=np.concatenate(VV);N=np.concatenate(NN);U=np.concatenate(UU);W=np.concatenate(WW);Q=np.concatenate(QQ);G=np.concatenate(GG); V[:,1]-=V[:,1].min(); 
for k in PV: pass
print('puntos',len(V),'caras',len(Q),'alto',V[:,1].max())
def escribe(nom):
  with open(nom,'wb') as o:
    o.write(struct.pack('>i',len(HU))); dy=0
    for k,p in zip(HU,PA): o.write(struct.pack('>b3f',p,*PV[k]))
    o.write(struct.pack('>ii',len(V),len(Q))); ix=np.argsort(-W,1)[:,:4]; w=np.take_along_axis(W,ix,1); w/=w.sum(1,keepdims=True); wi=np.round(w*255).astype(int); wi[:,0]+=255-wi.sum(1)
    d=np.zeros(len(V),np.dtype([('p','>i2',3),('n','i1',3),('u','>u2',2),('g','u1'),('h','i1',4),('w','u1',4)])); d['p']=np.round(V*8000);d['n']=np.round(N*127);d['u']=np.round(U*65535);d['g']=G;d['h']=ix;d['w']=wi; o.write(d.tobytes()); o.write(Q.astype('>u2').tobytes())
assert len(V)<65535; escribe('inquilino.bin'); np.savez('inq.npz',V=V,N=N,U=U,W=W,Q=Q,G=G)
