"""Del modelo original al archivo del mod. No cambia forma, colores ni ropa: solo lo aligera y le pone huesos."""
import sys,subprocess,struct,numpy as np; sys.path.insert(0,'/home/claude'); from lee2 import *; from PIL import ImageDraw; from scipy.ndimage import distance_transform_edt
R='/home/claude/skyline-r34/common/src/main/resources/assets/amiga_bufona/'; V=V*126.1+[0,58.45,-5]
def ss(t,a,b): t=np.clip((t-a)/(b-a),0,1); return t*t*(3-2*t)
HU=['cadera','torso','pecho','cabeza','gorroD','gorroI','puntaD','puntaI','brazoD','antebrazoD','manoD','brazoI','antebrazoI','manoI','musloD','piernaD','pieD','musloI','piernaI','pieI','pelo']
PA=[-1,0,1,2,3,3,4,5,2,8,9,2,11,12,0,14,15,0,17,18,3]
PV=[(0,60,0),(0,66,1),(0,74.5,.5),(0,85.5,0),(-15,109,-11),(15,109,-11),(-25,101,-17),(25,103,-17),(-8.6,82,-2.2),(-19.5,82,-2.4),(-31,82,-2),(8.6,82,-2.2),(19.5,82,-2.4),(31,82,-2),(-7,58.5,0),(-6.4,32.5,1.2),(-7.6,5.5,-1),(7,58.5,0),(6.4,32.5,1.2),(7.6,5.5,-1),(0,100,0)]
H={n:k for k,n in enumerate(HU)}
def pesos(v):
  W=np.zeros((len(v),len(HU))); X,Y,Z=v.T; ax=np.abs(X)
  a=ss(Y,61,69); b=ss(Y,71,78); g=np.where(ax<8.2,ss(Y,83.8,87),(Y>85.35)*1.); g=np.maximum(g,(Y>85.35)&(ax>13)); W[:,0]=1-a; W[:,1]=a*(1-b); W[:,2]=a*b*(1-g)
  c1=ss(ax,15,20)*g; c2=ss(ax,22,27)*ss(-Y,-108,-102)*g; c2=np.maximum(c2,(ax>27)*g)
  br=ss(ax,7.2,11.5)*ss(Y,76,79.5)*(1-g); el=ss(ax,16.5,22.5); mu=ss(ax,29.5,32)
  for s,q in(('D',X<0),('I',X>=0)):
    W[q,H['gorro'+s]]=(c1*(1-c2))[q]; W[q,H['punta'+s]]=(np.maximum(c1,c2)*c2)[q]
    for k in range(3): W[q,k]*=(1-br)[q]
    W[q,H['brazo'+s]]=(br*(1-el))[q]; W[q,H['antebrazo'+s]]=(br*el*(1-mu))[q]; W[q,H['mano'+s]]=(br*mu)[q]
  W[:,3]=np.clip(g-W[:,4:8].sum(1),0,1)
  ce=58.5+.45*Z; pi=ss(-(Y-ce),-6,6)*(Y<76); iz=np.where(Y<53,(X>0)*1.,ss(X,-1.8,1.8)); kn=ss(-Y,-38,-27); an=ss(-Y,-11,-6.5)
  for k in range(3): W[:,k]*=1-pi
  for s,l in(('D',1-iz),('I',iz)): W[:,H['muslo'+s]]=pi*l*(1-kn); W[:,H['pierna'+s]]=pi*l*kn*(1-an); W[:,H['pie'+s]]=pi*l*kn*an
  return W/W.sum(1,keepdims=True)
def simple(v,u,f,meta):
  inp=f'{len(v)} {len(f)} {meta}\n'+''.join('%.5f %.5f %.5f %.6f %.6f\n'%t for t in zip(*v.T.tolist(),*u.T.tolist()))+''.join('%d %d %d\n'%tuple(t) for t in f.tolist())
  o=subprocess.run(['/home/claude/herr/qem'],input=inp,capture_output=True,text=True,check=True).stdout.split('\n'); a,b=map(int,o[0].split()); q=np.array([l.split() for l in o[1:1+a]],float); return q[:,:3],q[:,3:5],q[:,5].astype(int),np.array([l.split() for l in o[1+a:1+a+b]],int)
def escribe(nombre,v,n,u,F):
  F=F[np.linalg.norm(np.cross(v[F[:,1]]-v[F[:,0]],v[F[:,2]]-v[F[:,0]]),axis=1)>1e-7]; W=pesos(v); ix=np.argsort(-W,1)[:,:4]; w=np.take_along_axis(W,ix,1); w/=w.sum(1,keepdims=True)
  ar={}; us=np.zeros(len(F),bool); Q=[]; fn=np.cross(v[F[:,1]]-v[F[:,0]],v[F[:,2]]-v[F[:,0]]); fn/=np.linalg.norm(fn,axis=1,keepdims=True); L=F.tolist()
  for i,t in enumerate(L):
    for k in range(3): ar.setdefault((min(t[k],t[(k+1)%3]),max(t[k],t[(k+1)%3])),[]).append(i)
  for i,t in enumerate(L):
    if us[i]: continue
    us[i]=True; me=None
    for k in range(3):
      for o in ar[(min(t[k],t[(k+1)%3]),max(t[k],t[(k+1)%3]))]:
        if not us[o] and (me is None or fn[i]@fn[o]>me[0]): me=(fn[i]@fn[o],o,k)
    if me is None: Q.append((t[0],t[1],t[2],t[2]))
    else: _,o,k=me; us[o]=True; Q.append((t[(k+1)%3],t[(k+2)%3],t[k],[q for q in L[o] if q not in(t[k],t[(k+1)%3])][0]))
  print(nombre,'puntos',len(v),'triangulos',len(F),'cuadrados',len(Q)); assert len(v)<65536
  with open(R+'malla/'+nombre,'wb') as s:
    s.write(struct.pack('>i',len(HU))); [s.write(struct.pack('>b3f',a,*b)) for a,b in zip(PA,PV)]; s.write(struct.pack('>ii',len(v),len(Q)))
    for k in range(len(v)):
      pw=(w[k]*255).round().astype(int); pw[0]+=255-pw.sum(); s.write(struct.pack('>3h3b2H3B4B4B',*(v[k]*200).round().astype(int),*(n[k]*127).round().astype(int),*np.clip((u[k]*65535).round(),0,65535).astype(int),255,255,255,*ix[k],*pw))
    for q in Q: s.write(struct.pack('>4H',*q))
if __name__=='__main__':
  if 'textura' in sys.argv:
    S=4096; t=np.asarray(T.resize((S,S),Image.LANCZOS)).copy(); mm=Image.new('L',(S,S)); dr=ImageDraw.Draw(mm)
    for a,b_,c in (U[F]*S).tolist(): dr.polygon([tuple(a),tuple(b_),tuple(c)],fill=255)
    mm=np.asarray(mm)>0; d,ii=distance_transform_edt(~mm,return_indices=True); k=(d>1)&(d<12); lejos=d>=12; t[k]=t[ii[0][k],ii[1][k]]; t[lejos]=0  # lo que no se usa, afuera
    Image.fromarray(t).save(R+'textures/entity/companera.png',optimize=True); print('textura',mm.mean())
  if 'simplificar' in sys.argv:
    v,u,k,f=simple(V,U,F,52000); np.savez('/home/claude/s1.npz',v=v,u=u,n=N[k],f=f); v2,u2,k2,f2=simple(v,u,f,11000); np.savez('/home/claude/s2.npz',v=v2,u=u2,n=N[k][k2],f=f2)
  for a,b_ in(('s1','companera.bin'),('s2','companera_lejos.bin')): z=np.load(f'/home/claude/{a}.npz'); escribe(b_,z['v'],z['n'],z['u'],z['f'])
