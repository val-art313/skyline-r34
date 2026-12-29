"""Fredbear_FNIA (enterprisecode041, CC-BY 4.0) al archivo del mod: su malla y su esqueleto, mas un short."""
import sys; sys.path[:0]=['/home/claude','/home/claude/herr']; import lee3; from lee3 import *; import malla2 as M2; from scipy.sparse import coo_matrix
K=126.1/109.95; R=M2.R; HU=M2.HU; H=M2.H
def hueso(n):
  n=n.replace('_Fredina_Armature',''); l='D' if '.R' in n else 'I'; b=n.split('_')[0].split('.')[0].rstrip('0123456789')
  if b in('Root','Butt','Tail','GLTF','Fredina Armature'): return H['cadera']
  if b in('Thigh','ThighJig'): return H['muslo'+l]
  if b=='Calf': return H['pierna'+l]
  if b in('Foot','Toe'): return H['pie'+l]
  if b=='Spine': return H['pecho'] if n.startswith('Spine_1') else H['torso']
  if b in('Breast','Shoulder','Tie','TieBottom','Neck'): return H['pecho']
  if b=='Upperarm': return H['brazo'+l]
  if b=='Forearm': return H['antebrazo'+l]
  if b in('Hand','Thumb','Pointer','Middle','Ring','Pinky'): return H['mano'+l]
  if b=='HairBack': return H['pelo']
  assert b in('Head','Eye','Bang','Ear','Hair','Hat','HairSide'),n; return H['cabeza']
mapa=np.array([hueso(j['nodes'][i]['name']) for i in JN]); cola=np.array(['Tail' in j['nodes'][i]['name'] for i in JN])
g=lambda n: next(G[i][:3,3] for i in JN if j['nodes'][i]['name'].startswith(n+'_Fred'))*K-[0,4.6,0]
hp={'cadera':'Root','torso':'Spine','pecho':'Spine_1','cabeza':'Head','gorroD':'Ear.R','gorroI':'Ear.L','puntaD':'Ear1.R','puntaI':'Ear1.L','pelo':'Head'}
for s,l in(('D','R'),('I','L')): hp.update({'brazo'+s:'Upperarm.'+l,'antebrazo'+s:'Forearm.'+l,'mano'+s:'Hand.'+l,'muslo'+s:'Thigh.'+l,'pierna'+s:'Calf.'+l,'pie'+s:'Foot.'+l})
def nodo(n): return next(G[i][:3,3] for i in JN if j['nodes'][i]['name'].replace('_Fredina_Armature','').rsplit('_',1)[0]==n)*K-[0,4.6,0]
M2.PV=[tuple(nodo(hp[h])) for h in HU]; print({h:np.round(p,1).tolist() for h,p in zip(HU,M2.PV)})
# --- textura: las dos originales, una al lado de la otra, sin tocar, y una franja blanca para el short
at=Image.new('RGB',(2048,1088),(255,255,255)); [at.paste(t.convert('RGB'),(i*1024,0)) for i,t in enumerate(TX)]; at.save(R+'textures/entity/companera.png',optimize=True); BL=np.array([1024/2048,1060/1088])
Vs=[];Ns=[];Us=[];Ws=[];Fs=[];Cs=[];CO=[];b0=0
for q in PZ:
  n=len(q['v']); W=np.zeros((n,len(HU))); [np.add.at(W,(np.arange(n),mapa[q['J'][:,k]]),q['W'][:,k]) for k in range(4)]
  t=np.asarray(TX[q['tex']].convert('RGB')); uc=q['u'][q['f']].mean(1); px=t[(uc[:,1]*1023).astype(int),(uc[:,0]*1023).astype(int)]; CO.append((px.max(1)<6)&(uc[:,0]>.9)&(uc[:,1]>.93))
  Vs.append(q['v']*K-[0,4.6,0]); Ns.append(q['n']); Us.append((np.clip(q['u'],.0005,.9995)+[q['tex'],0])*[.5,1024/1088]); Ws.append(W); Fs.append(q['f']+b0); Cs.append((cola[q['J']]*q['W']).sum(1)); b0+=n
V,N,U,W=[np.concatenate(x) for x in(Vs,Ns,Us,Ws)]; F=np.concatenate(Fs); hull=np.concatenate(CO); tail=np.concatenate(Cs)>.3; print('contorno',hull.sum(),'de',len(F))
C=np.full((len(V),3),255)
# --- el short: la superficie de la cadera, un poco mas afuera, cortada derecha en la cintura y en los muslos
BAJO,ALTO=34.5,63.5; BANDA=2.0; col={'tela':(82,10,138),'borde':(46,4,82),'linea':(10,2,18)}
br=W[:,[H[h] for h in('brazoD','antebrazoD','manoD','brazoI','antebrazoI','manoI')]].sum(1)
def normal(p,f):
  c=np.cross(p[f[:,1]]-p[f[:,0]],p[f[:,2]]-p[f[:,0]]); n=np.zeros_like(p); [np.add.at(n,f[:,i],c) for i in range(3)]; return n/(np.linalg.norm(n,axis=1,keepdims=True)+1e-9)
# una tela alrededor de la cadera y los muslos: la superficie que queda a 1,5 del cuerpo, suavizada
from scipy.spatial import cKDTree; from scipy.ndimage import gaussian_filter,label; from skimage.measure import marching_cubes
zona=(V[:,1]>BAJO-7)&(V[:,1]<ALTO+6)&~tail&(br<.1); sf=F[zona[F].all(1)&~hull]; a,b_,c_=V[sf[:,0]],V[sf[:,1]],V[sf[:,2]]; rg=np.random.default_rng(1); mu=[]
for _ in range(12): r=rg.dirichlet([1,1,1],len(sf)); mu.append(a*r[:,:1]+b_*r[:,1:2]+c_*r[:,2:])
nube=np.concatenate([a,b_,c_]+mu); pv=V[zona]; pw=W[zona]; tr=cKDTree(nube); tv=cKDTree(pv); h=.5; lo=nube.min(0)-4; hi=nube.max(0)+4; ej=[np.arange(l,u,h) for l,u in zip(lo,hi)]; gx=np.stack(np.meshgrid(*ej,indexing='ij'),-1); D=tr.query(gx.reshape(-1,3))[0].reshape(gx.shape[:3])
lib=D>1.5
afuera=np.zeros_like(lib)
for iy in range(lib.shape[1]):  # por rodajas: lo de adentro de las piernas no se conecta con lo de afuera
  l,_=label(lib[:,iy]); afuera[:,iy]=l==l[0,0]
campo=np.where(afuera,D-1.5,-np.abs(D-1.5)-.0); campo=np.clip(np.where(afuera,campo,np.minimum(campo,-.2)),-2.5,2.5); campo=gaussian_filter(campo,1.3)
s,sf,_,_=marching_cubes(campo,0,spacing=(h,)*3); s=s+lo; sf=sf.astype(int); n0=normal(s,sf)
fu=((campo.shape[0]>0)); pr=s+n0; ii=np.clip(((pr-lo)/h).round().astype(int),0,np.array(campo.shape)-1)
if campo[tuple(ii.T)].mean()<0: sf=sf[:,::-1]
_,l=np.unique(sf,return_inverse=True)
d,ix=tv.query(s,k=12); q_=1/(d+.5)**2; w=(pw[ix]*q_[...,None]).sum(1)/q_.sum(1)[:,None]
ns=sf.shape[0]; s,_,kk,sf=M2.simple(s,np.zeros((len(s),2)),sf,5200); w=w[kk]; print('short',ns,'->',len(sf))
def corta(P,Wt,T,y,arriba):
  P=P.tolist(); Wt=Wt.tolist(); hecho={}; out=[]
  def medio(a,b):
    if (a,b) in hecho: return hecho[a,b]
    t=(y-P[a][1])/(P[b][1]-P[a][1]); P.append([u+(v-u)*t for u,v in zip(P[a],P[b])]); Wt.append([u+(v-u)*t for u,v in zip(Wt[a],Wt[b])]); hecho[a,b]=hecho[b,a]=len(P)-1; return len(P)-1
  for t in T:
    pol=[]
    for i in range(3):
      a,b=int(t[i]),int(t[(i+1)%3]); ia=(P[a][1]>=y)==arriba; ib=(P[b][1]>=y)==arriba
      if ia: pol.append(a)
      if ia!=ib: pol.append(medio(a,b))
    for i in range(1,len(pol)-1): out.append((pol[0],pol[i],pol[i+1]))
  return np.array(P),np.array(Wt),np.array(out,int).reshape(-1,3)
def agrega(P,Nn,Wt,T,c):
  global V,N,U,W,F,C; us,iv=np.unique(T,return_inverse=True); b=len(V); V=np.vstack([V,P[us]]); N=np.vstack([N,Nn[us]]); W=np.vstack([W,Wt[us]]); U=np.vstack([U,np.tile(BL,(len(us),1))]); C=np.vstack([C,np.tile(c,(len(us),1))]); return iv.reshape(-1,3)+b
quita=((V[:,1]>BAJO+3)&(V[:,1]<ALTO-.8)&~tail&(br<.1))[F].all(1); F=F[~quita]; nuevas=[]
for a,b_,c,af in((BAJO,BAJO+BANDA,'borde',.25),(BAJO+BANDA,ALTO-BANDA-.6,'tela',0),(ALTO-BANDA-.6,ALTO,'borde',.25)):
  P,Wt,T=corta(s,w,sf,a,True); P,Wt,T=corta(P,Wt,T,b_,False); Nn=normal(P,T); Nn2=normal(s,sf); Nn[:len(s)]=Nn2; nuevas.append(agrega(P+Nn*af,Nn,Wt,T,col[c]))
P,Wt,T=corta(s,w,sf,BAJO-.15,True); P,Wt,T=corta(P,Wt,T,ALTO+.15,False); Nn=normal(P,T); nuevas.append(agrega(P+Nn*.5,-Nn,Wt,T[:,::-1],col['linea']))  # el mismo contorno negro que trae el modelo
F=np.vstack([F]+nuevas); print('total',len(V),len(F))
# --- guardar
import struct
def escribe(nombre,v,n,u,c,Wt,F):
  M2.pesos=lambda _:Wt; M2.escribe(nombre,v,n,u,F)
  d=bytearray(open(R+'malla/'+nombre,'rb').read()); o=4+13*len(HU)+8
  for k in range(len(v)): d[o+k*24+13-0:o+k*24+16]=bytes(int(x) for x in c[k])
  open(R+'malla/'+nombre,'wb').write(d)
us,iv=np.unique(F,return_inverse=True); V,N,U,W,C=[x[us] for x in(V,N,U,W,C)]; F=iv.reshape(-1,3); W/=W.sum(1,keepdims=True)
escribe('companera.bin',V,N,U,C,W,F); v2,u2,k2,f2=M2.simple(V,U,F,14000); escribe('companera_lejos.bin',v2,N[k2],u2,C[k2],W[k2],f2)
