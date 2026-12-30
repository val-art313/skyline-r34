"""isabelle_thicc_ (isaac13359, CC-BY 4.0) al archivo del mod: su cuerpo y su esqueleto sin cambios, vestida con camisa, chaleco, pollera y short."""
import sys,struct; sys.path[:0]=['/home/claude','/home/claude/herr']; import lee6; from lee6 import *; import malla2 as M2; from PIL import ImageDraw; from scipy.spatial import cKDTree,ConvexHull; from scipy.ndimage import gaussian_filter1d
R=M2.R; HU=M2.HU; H=M2.H; ss=M2.ss; nm=[j['nodes'][i]['name'] for i in JN]; y0=PZ[0]['v'][:,1].min(); K=126.1/(PZ[0]['v'][:,1].max()-y0); aj=lambda p:(p-[0,y0,0])*K-[0,4.6,-3.6]
M2.PA[H['pelo']]=0  # en este modelo ese hueso es la cola
def hueso(n):
  l='I' if ('_L_' in n or n.startswith('Left')) else 'D'; h=lambda k:{H[k]:1.}
  if n.startswith(('Left leg','Right leg')): return h('muslo'+l)
  if 'knee' in n: return h('pierna'+l)
  if 'ankle' in n or 'toe' in n: return h('pie'+l)
  if ' arm' in n: return h('brazo'+l)
  if 'elbow' in n: return h('antebrazo'+l)
  if 'wrist' in n or 'Fin' in n or 'Thumb' in n: return h('mano'+l)
  if n.startswith('Tail'): return h('pelo') if not n.startswith('TailBase') else {H['pelo']:.6,H['cadera']:.4}
  if n.startswith(('GLTF','Hips','Butt')): return h('cadera')
  if n.startswith(('Spine','Belly')): return h('torso')
  if n.startswith(('Chest','Neck','Shouler','Breast')): return h('pecho')
  if n.startswith('Ear') and 'Root' not in n: return {H['gorro'+l]:.4,H['cabeza']:.6}
  assert n.startswith(('Head','Hair','Eye','Ear','Bell')),n; return h('cabeza')
B=np.zeros((len(JN),len(HU)))
for i,n in enumerate(nm):
  for k,w in hueso(n).items(): B[i,k]=w
nodo=lambda q: next(aj(G[i][:3,3]) for i,n in zip(JN,nm) if n.startswith(q))
hp=dict(cadera='Hips',torso='Spine',pecho='Chest',cabeza='Head_',gorroD='EarRoot_R',gorroI='EarRoot_L',puntaD='EarRoot_R',puntaI='EarRoot_L',pelo='TailBase')
for s,l in(('D','Right'),('I','Left')): hp.update({'brazo'+s:l+' arm','antebrazo'+s:l+' elbow','mano'+s:l+' wrist','muslo'+s:l+' leg','pierna'+s:l+' knee','pie'+s:l+' ankle'})
M2.PV=[tuple(nodo(hp[h])) for h in HU]
# textura: la original sin tocar, una franja blanca y la tela a cuadros del chaleco
cu=TX[PZ[0]['tex']].convert('RGB'); S=cu.size[0]; assert cu.size[0]==cu.size[1]; at=Image.new('RGB',(S*3//2,S),(255,255,255)); at.paste(cu,(0,0)); C0=S//2; te=Image.new('RGB',(C0-8,C0-8),(122,170,84)); d=ImageDraw.Draw(te,'RGBA'); q=(C0-8)/14
for i in range(14):
  if i%2: d.rectangle((i*q,0,i*q+q,C0),fill=(247,226,120,120)); d.rectangle((0,i*q,C0,i*q+q),fill=(247,226,120,120))
  d.line((i*q+q/2,0,i*q+q/2,C0),fill=(255,250,225,150),width=3); d.line((0,i*q+q/2,C0,i*q+q/2),fill=(255,250,225,150),width=3)
at.paste(te,(S+4,4)); at.save(R+'textures/entity/companera.png',optimize=True); AN,AL=at.size; BL=np.array([(S+C0/2)/AN,(S*.8)/AL]); print('textura',at.size)
BLANCO=(250,248,242); AZUL=(48,62,116); OSC=(30,38,74)
Vs=[];Ns=[];Us=[];Ws=[];Fs=[];Cs=[];b0=0; CIN,RUE=65.6,31.0
def mete(v,n,u,w,c,f):
  global b0; Vs.append(v);Ns.append(n);Us.append(u);Ws.append(w);Cs.append(np.broadcast_to(np.array(c,float),(len(v),3)));Fs.append(f+b0); b0+=len(v)
q=PZ[0]; v=aj(q['v']); W=np.einsum('nk,nkb->nb',q['W'],B[q['J']]); cola=W[:,H['pelo']]; brz=W[:,8:14].sum(1); cad=(cola<.05)&(brz<.05); f=q['f']; c=np.full((len(v),3),255.); u=q['u'].copy(); u=np.clip(u,.0005,.9995)*[S/AN,1]
# short: bajo la pollera la piel se separa en triangulos lisos azules
sh=((v[:,1]>34)&(v[:,1]<CIN+6)&cad)[f].all(1); tap=((v[:,1]>CIN+.5)&(v[:,1]<78.5)&cad)[f].all(1); mete(v,q['n'],u,W,(255,)*3,f[~sh&~tap]); sh&=~tap;  # lo que el chaleco tapa entero no se dibuja, asi no asoma
us,iv=np.unique(f[sh],return_inverse=True); mete(v[us]+q['n'][us]*.15,q['n'][us],np.tile(BL,(len(us),1)),W[us],OSC,iv.reshape(-1,3)); cv,cw=v[cad],W[cad]
exec(open('/home/claude/herr/malla3.py').read().split('def corta(')[1].join(['def corta(','']).split('def agrega(')[0])
def parte(P,X,T,eje,val):  # corta derecho por un plano y se queda con los dos lados
  o=[1,0,2] if eje==0 else [0,1,2]; a=corta(P[:,o],X,T,val,True); b=corta(P[:,o],X,T,val,False); n=len(a[0]); return np.vstack([a[0],b[0]])[:,o],np.vstack([a[1],b[1]]),np.vstack([a[2],b[2]+n])
for q in PZ[1:3]:
  v=aj(q['v']); W=np.einsum('nk,nkb->nb',q['W'],B[q['J']]); n=len(v); X=np.hstack([W,q['n']]); P,X,T=corta(v,X,q['f'],CIN-.4,True); P,X,T=parte(P,X,T,0,-12.5); P,X,T=parte(P,X,T,0,12.5); P,X,T=parte(P,X,T,1,87.4); P,X,T=parte(P,X,T,1,CIN+2.4); P,X,T=parte(P,X,T,0,-7.); P,X,T=parte(P,X,T,0,7.)
  W,N_=X[:,:len(HU)],X[:,len(HU):]; W=np.clip(W,0,None); k_=(1-ss(P[:,1],66.5,74))[:,None]*(np.abs(P[:,0])<12.5)[:,None]; W=W*(1-k_)+k_*np.eye(len(HU))[H['torso']]
  man=np.abs(P[T].mean(1)[:,0])>12.5; cue=(P[T].mean(1)[:,1]>87.4)&(np.abs(P[T].mean(1)[:,0])<7); bl=man|cue; fa=P[T].mean(1)[:,1]<CIN+2.4  # la faja: del color de la pollera
  for k,cc in((bl,BLANCO),(fa,OSC),(~bl&~fa,(255,)*3)):
    us,iv=np.unique(T[k],return_inverse=True); p=P[us]; uv=np.tile(BL,(len(us),1)) if cc is BLANCO or cc is OSC else np.stack([(S+4+(np.clip(p[:,0],-19.5,19.5)/40+.5)*(C0-8))/AN,(4+(1-(p[:,1]-62)/34)*(C0-8))/AL],1); mete(p,N_[us]/(np.linalg.norm(N_[us],axis=1,keepdims=True)+1e-9),uv,W[us],cc,iv.reshape(-1,3))
# pollera: en cada altura, el contorno que abraza las dos piernas, y siempre mas ancha hacia abajo
M=84; an=np.arange(M)*2*np.pi/M; di=np.stack([np.sin(an),np.cos(an)],1); ys=np.r_[CIN,CIN-1.4,np.linspace(CIN-1.5,RUE+1.5,22),RUE+1.4,RUE]; cz=-1.5; tr=cKDTree(cv); rad=[]
for y in ys:
  s=cv[np.abs(cv[:,1]-y)<1.3][:,[0,2]]-[0,cz]; h=s[ConvexHull(s).vertices]; h=np.concatenate([h+.0,h[:1]]); r=np.zeros(M)
  for a,b in zip(h[:-1],h[1:]):
    e=b-a; D=di[:,0]*e[1]-di[:,1]*e[0]; t=(a[0]*e[1]-a[1]*e[0])/np.where(abs(D)<1e-9,1e-9,D); w=(a[0]*di[:,1]-a[1]*di[:,0])/np.where(abs(D)<1e-9,1e-9,D); r=np.where((t>0)&(w>=-1e-6)&(w<=1+1e-6),np.maximum(r,t),r)
  rad.append(r)
rad=np.array(rad)+.8+.5*np.clip((ys-CIN+5)/4,0,1)[:,None]; at_=np.maximum.accumulate(rad,0); fr=np.clip(np.cos(an),0,1)[None]**.5; rad=rad*fr+at_*(1-fr);  # adelante cae pegada a las piernas, a los costados y atras se abre
g=gaussian_filter1d(gaussian_filter1d(rad,2.5,axis=1,mode='wrap'),1.6,axis=0,mode='nearest'); rad=np.maximum(g,rad*.985)
tt=np.clip((ys-CIN)/(RUE-CIN),0,1)[:,None]; rad=rad+tt*1.2+.55*tt*np.cos(an*16)[None]  # caida y pliegues suaves
sk=np.stack([di[:,0]*rad,np.repeat(ys[:,None],M,1),di[:,1]*rad+cz],-1); dd,ix=tr.query(sk.reshape(-1,3),k=16); q_=1/(dd+1)**2; w=((cw[ix]*q_[...,None]).sum(1)/q_.sum(1)[:,None]).reshape(len(ys),M,-1); w=gaussian_filter1d(gaussian_filter1d(w,4,axis=1,mode='wrap'),2,axis=0,mode='nearest')
for a in('pierna','pie'):  # la tela no sigue a la pantorrilla
  for s in'DI': w[...,H['muslo'+s]]+=w[...,H[a+s]]; w[...,H[a+s]]=0
k_=ss(ys,57,63.5)[:,None,None]; w=w*(1-k_)+k_*np.eye(len(HU))[H['torso']]  # la cintura se mueve igual que el chaleco
i0=np.arange(len(ys)-1)[:,None]; k0=np.arange(M)[None]; a=i0*M+k0; b=i0*M+(k0+1)%M; T=np.concatenate([np.stack([a,a+M,b],-1).reshape(-1,3),np.stack([b,a+M,b+M],-1).reshape(-1,3)]); P=sk.reshape(-1,3); Nn=np.zeros_like(P); cr=np.cross(P[T[:,1]]-P[T[:,0]],P[T[:,2]]-P[T[:,0]]); [np.add.at(Nn,T[:,k],cr) for k in range(3)]; Nn/=np.linalg.norm(Nn,axis=1,keepdims=True)
if (Nn*(P-[0,0,cz]))[:,[0,2]].sum()<0: T=T[:,::-1]; Nn=-Nn
fila=T.min(1)//M; w=w.reshape(-1,len(HU))
for k,cc in(((fila<2)|(fila>=len(ys)-2),OSC),((fila>=2)&(fila<len(ys)-2),AZUL)):
  us,iv=np.unique(T[k],return_inverse=True); mete(P[us],Nn[us],np.tile(BL,(len(us),1)),w[us],cc,iv.reshape(-1,3))
mete(P-Nn*.12,-Nn,np.tile(BL,(len(P),1)),w,OSC,T[:,::-1])
V,N,U,W,C=[np.concatenate(x) for x in(Vs,Ns,Us,Ws,Cs)]; F=np.concatenate(Fs); us,iv=np.unique(F,return_inverse=True); V,N,U,W,C=[x[us] for x in(V,N,U,W,C)]; F=iv.reshape(-1,3); W/=W.sum(1,keepdims=True)
def escribe(nombre,v,n,u,c,Wt,F):
  M2.pesos=lambda _:Wt; M2.escribe(nombre,v,n,u,F); d=bytearray(open(R+'malla/'+nombre,'rb').read()); o=4+13*len(HU)+8
  for k in range(len(v)): d[o+k*24+13:o+k*24+16]=bytes(int(x) for x in c[k])
  open(R+'malla/'+nombre,'wb').write(d)
escribe('companera.bin',V,N,U,C,W,F); v2,u2,k2,f2=M2.simple(V,U,F,14000); escribe('companera_lejos.bin',v2,N[k2],u2,C[k2],W[k2],f2)
