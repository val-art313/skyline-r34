"""Del .glb al archivo del mod: saca lo tapado, aligera, arma la textura unica y le pone huesos."""
import sys,subprocess,struct,numpy as np; from PIL import Image,ImageDraw; from scipy.ndimage import distance_transform_edt,binary_erosion; from scipy.spatial import cKDTree
sys.argv=['x']; exec(open('/home/claude/ren.py').read().split("if __name__")[0])
for i in j['scenes'][0]['nodes']: walk(i,np.eye(4))
SAL=sys.path[0]; OUT='/home/claude/sal'; import os; os.makedirs(OUT,exist_ok=True)
def srgb(c): c=np.clip(c,0,1); return np.where(c<.0031308,c*12.92,1.055*c**(1/2.4)-.055)
def ss(t,a,b): t=np.clip((t-a)/(b-a),0,1); return t*t*(3-2*t)
def normales(v,f):
  _,w=np.unique((v*2000).round().astype(int),axis=0,return_inverse=True); w=w.ravel(); n=np.zeros((w.max()+1,3)); c=np.cross(v[f[:,1]]-v[f[:,0]],v[f[:,2]]-v[f[:,0]])
  for k in range(3): np.add.at(n,w[f[:,k]],c)
  n=n[w]; return n/(np.linalg.norm(n,axis=1,keepdims=True)+1e-12)
META={'Spd':1300,'Mouth':200,'Body':5200,'ears':260,'Eye P1':200,'Eye':240,'Eyelashes':420,'Tube 6':500,'Hair':2700,'Muscles':100,'Rr':620,'Br':620,'Clown Hat':1000,'Spc':240,'Bsuit':2200,'Sphere 1':120,'Sphere 2':120,'Spu':340,'SPt':150,'Spuu':340,'SPtt':150,'Ts':150,'T':150,'B':900,'Rh':900}
par={p[0]:p for p in P}; suit=par['Bsuit']
# --- cuerpo: fuera lo que el traje tapa
nm,v,uv,f,c,m=par['Body']; n=normales(v,f); sv,sf=suit[1],suit[3]; pts=np.concatenate([sv,sv[sf].mean(1)]); d,i=cKDTree(pts).query(v,k=1); fuera=((pts[i]-v)*n).sum(1)>-.15
e=np.sort(np.concatenate([sf[:,[0,1]],sf[:,[1,2]],sf[:,[2,0]]]),1); _,w=np.unique((sv*2000).round().astype(int),axis=0,return_inverse=True); w=w.ravel(); ew=np.sort(w[e],1); u,ix,ct=np.unique(ew,axis=0,return_index=True,return_counts=True); bor=e[ix[ct==1]]; bp=sv[bor].mean(1); db,_=cKDTree(bp).query(v)
tap=(d<1.3)&fuera&(db>1.6); q=~tap[f].all(1); print('cuerpo',len(f),'->',q.sum()); par['Body']=(nm,v,uv,f[q],c,m)
# --- textura unica
N=2048; at=Image.new('RGBA',(N,N),(255,255,255,255)); x=y=alto=4; at.paste((255,255,255,255),(0,0,8,8)); 
TAM={2:1000,25:440,15:640,27:560,21:400,22:400,29:300,30:220,31:220,0:260,10:200,14:220,17:64}
LUG={}; 
def shorts(im,T):  # pinta cada punto de la piel segun donde queda en el cuerpo
  h,w0=im.shape[:2]; pos=np.full((h,w0,3),np.nan); _,V,U,F,_,_=par['Body']
  for t in F:
    a=U[t]*[w0,h]; x0,y0=np.floor(a.min(0)).astype(int)-2; x1,y1=np.ceil(a.max(0)).astype(int)+2; x0,y0=max(x0,0),max(y0,0); x1,y1=min(x1,w0-1),min(y1,h-1); gx,gy=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5); D=(a[1,0]-a[0,0])*(a[2,1]-a[0,1])-(a[2,0]-a[0,0])*(a[1,1]-a[0,1])
    if abs(D)<1e-9: continue
    b=((gx-a[0,0])*(a[2,1]-a[0,1])-(a[2,0]-a[0,0])*(gy-a[0,1]))/D; g=((a[1,0]-a[0,0])*(gy-a[0,1])-(gx-a[0,0])*(a[1,1]-a[0,1]))/D; tol=2.0*max(np.ptp(a[:,0]),np.ptp(a[:,1]),1)/abs(D); k=(b>=-tol)&(g>=-tol)&(b+g<=1+tol)
    est=(b>=0)&(g>=0)&(b+g<=1); pp=V[t[0]]+b[...,None]*(V[t[1]]-V[t[0]])+g[...,None]*(V[t[2]]-V[t[0]]); s=pos[y0:y1+1,x0:x1+1]; k&=est|np.isnan(s[...,0]); s[k]=pp[k]
  X,Y,Z=pos[...,0],pos[...,1],pos[...,2]; ANCHO=np.abs(X)<16; top=(Y<74.5)&ANCHO; bajo=42.0
  luz=im[...,:3].mean(-1,keepdims=True)/255; luz=.62+.42*np.clip((luz-.70)/.28,0,1)
  azul=np.array([92,110,226.]); rojo=np.array([212,62,82.]); oro=np.array([226,184,98.]); tinta=np.array([38,30,48.])
  col=np.where(((X<0)^(Z<1.0))[...,None],azul,rojo); esp=np.clip(1-np.abs(np.abs(X)-7)/5,0,1)*np.clip((Z-3)/5,0,1)*np.clip(1-np.abs(Y-56)/9,0,1); col=col*luz*(1+.10*esp[...,None])
  with np.errstate(invalid='ignore'):
    k=top&(Y>bajo); im[k,:3]=np.clip(col[k],0,255); k=top&(Y>bajo-.2)&(Y<bajo+2.2); im[k,:3]=np.clip((oro*luz)[k],0,255)
    for a in (bajo-.35,bajo+2.2): k=top&(np.abs(Y-a)<.22); im[k,:3]=tinta
    k=top&(Y>bajo+2.2)&((np.abs(X)<.18)|((np.abs(Z-1.0)<.16)&(np.abs(X)>5))); im[k,:3]=tinta
  return im
for t in sorted(TAM,key=lambda t:-TAM[t]):
  im=j['textures'][t]['source']; b0=j['bufferViews'][j['images'][im]['bufferView']]; o=b0.get('byteOffset',0); im=Image.open(io.BytesIO(b[o:o+b0['byteLength']])).convert('RGBA'); s=TAM[t]
  if t==14: im=im.crop([int(k*im.size[0]) for k in (.29,.30,.713,.722)])
  if t in(30,31): W,H=im.size; im=im.crop([int(k) for k in (.5685*W,.6721*H,(.5685+.2489)*W,(.6721+.2489)*H)])
  if t==2: im=Image.fromarray(shorts(np.asarray(im.resize((2048,2048),3)).astype(float).copy(),t).round().astype('u1'),'RGBA')
  a=np.asarray(im.resize((s,s),3)).copy()
  if t!=14:  # todo lo que ninguna cara usa toma el color de al lado: sin costuras blancas
    mm=Image.new('L',(s*2,s*2)); dr=ImageDraw.Draw(mm)
    for q in par.values():
      tb=q[5]['pbrMetallicRoughness'].get('baseColorTexture')
      if tb and tb['index']==t and q[0] in META:
        for tr in q[2][q[3]]*s*2: dr.polygon([tuple(z) for z in tr],fill=255)
    mm=(np.asarray(mm.resize((s,s),4))>250)&(a[...,3]>200); mm=binary_erosion(mm); ii=distance_transform_edt(~mm,return_distances=False,return_indices=True); a[...,:3]=a[...,:3][ii[0],ii[1]]; a[...,3]=255
  im=Image.fromarray(a)
  if t==14: pass
  if x+s+4>N: x=4; y+=alto+4; alto=0
  at.paste(im,(x,y)); LUG[t]=(x/N,y/N,s/N); x+=s+4; alto=max(alto,s)
  assert y+s<=N,(t,y)
at.save(OUT+'/piel.png',optimize=True)
# --- simplificar y juntar
HU=['cadera','torso','pecho','cabeza','gorroD','gorroI','puntaD','puntaI','brazoD','antebrazoD','manoD','brazoI','antebrazoI','manoI','musloD','piernaD','pieD','musloI','piernaI','pieI','pelo']
PA=[-1,0,1,2,3,3,4,5,2,8,9,2,11,12,0,14,15,0,17,18,3]
PV=[(0,62,1),(0,69,1),(0,81,0),(0,95.5,-1.2),(-11,113,-7),(11,113,-7),(-20,108,-17),(20,108,-17),(-9.5,91,-2),(-26,90.3,-2.2),(-39.5,90.5,-1.7),(9.5,91,-2),(26,90.3,-2.2),(39.5,90.5,-1.7),(-6,60.5,1.2),(-5,37,1.2),(-5,10.5,-2.8),(6,60.5,1.2),(5,37,1.2),(5,10.5,-2.8),(0,103,-2)]
H={n:k for k,n in enumerate(HU)}
CAB={'Spd','Mouth','ears','Eye P1','Eye','Eyelashes','Tube 6','Muscles','Hair','Clown Hat'}
def pesos(nm,v):
  W=np.zeros((len(v),len(HU))); X,Y,Z=v.T; ax=np.abs(X); L='I'
  if nm in CAB:
    W[:,3]=1
    if nm=='Clown Hat':
      a=ss(ax,9,17); b=ss(ax,17,23)
      for s,q in(('D',X<0),('I',X>=0)): W[q,H['gorro'+s]]=(a*(1-b))[q]; W[q,H['punta'+s]]=(a*b)[q]; W[q,3]=(1-a)[q]
    if nm=='Hair': a=ss(-Y,-103,-93)*.9; W[:,H['pelo']]=a; W[:,3]=1-a
    return W
  if nm in('Rr','Br','B','Rh','T','Ts'):
    pass
  a=ss(Y,65,74); b=ss(Y,77,86); g=ss(Y,94,97.2); W[:,0]=1-a; W[:,1]=a*(1-b); W[:,2]=a*b*(1-g); W[:,3]=g
  # brazos
  br=(ss(ax,6.5,12.5))*(Y>80); el=ss(ax,22.5,29.5); mu=ss(ax,38.4,40.8)
  for s,q in(('D',X<0),('I',X>=0)):
    for k in range(4): W[q,k]*=(1-br)[q]
    W[q,H['brazo'+s]]=(br*(1-el))[q]; W[q,H['antebrazo'+s]]=(br*el*(1-mu))[q]; W[q,H['mano'+s]]=(br*mu)[q]
  # piernas
  ce=60.5+.42*(Z-1.2); pi=ss(-(Y-ce),-5.5,5.5)*(Y<80); iz=ss(X,-1.6,1.6); iz=np.where(Y<57,(X>0)*1.,iz); kn=ss(-Y,-42,-32); an=ss(-Y,-13.5,-8.5)
  for k in range(3): W[:,k]*=1-pi
  for s,lado in(('D',1-iz),('I',iz)): W[:,H['muslo'+s]]=pi*lado*(1-kn); W[:,H['pierna'+s]]=pi*lado*kn*(1-an); W[:,H['pie'+s]]=pi*lado*kn*an
  if nm in('T','Ts','SPt','SPtt','Sphere 1','Sphere 2'): W[:]=W.mean(0)
  return W
VV=[];FF=[];base=0
for nm in META:
  nm,v,uv,f,c,m=par[nm]; n=normales(v,f)
  if nm=='Bsuit': v=v+n*.28
  if nm=='Eye P1' and (n[:,2].mean()<0): f=f[:,::-1]; n=-n
  inp=f'{len(v)} {len(f)} {META[nm]}\n'+''.join('%f %f %f %f %f\n'%(*a,*b) for a,b in zip(v,uv))+''.join('%d %d %d\n'%tuple(t) for t in f)
  o=subprocess.run(['/home/claude/herr/qem'],input=inp,capture_output=True,text=True).stdout.split('\n'); a,bn=map(int,o[0].split()); R=np.array([l.split() for l in o[1:1+a]],float); T=np.array([l.split() for l in o[1+a:1+a+bn]],int); k=R[:,5].astype(int); V=R[:,:3]; U=R[:,3:5]
  pb=m['pbrMetallicRoughness']; col=srgb(c[k]*np.array(pb.get('baseColorFactor',[1]*4))[:3])
  if 'baseColorTexture' in pb: t=pb['baseColorTexture']['index']; lx,ly,ls=LUG[t]; U=np.clip(U,.002,.998)*ls+[lx,ly]; col=np.maximum(col,.45) if t in(27,30,31) else col
  else: U=np.full_like(U,4/N)
  if nm=='Hair': col=np.ones_like(col)*[.62,.55,.62]
  print(nm,len(f),'->',bn); VV.append((V,n[k],U,col,pesos(nm,V))); FF.append(T+base); base+=a
V,Nn,U,C,W=[np.concatenate([q[k] for q in VV]) for k in range(5)]; F=np.concatenate(FF)
F=F[np.linalg.norm(np.cross(V[F[:,1]]-V[F[:,0]],V[F[:,2]]-V[F[:,0]]),axis=1)>1e-6]
ix=np.argsort(-W,1)[:,:4]; w=np.take_along_axis(W,ix,1); w/=w.sum(1,keepdims=True)
# de a dos triangulos por cuadrado
ar={}; usado=np.zeros(len(F),bool); Qs=[]; fn=np.cross(V[F[:,1]]-V[F[:,0]],V[F[:,2]]-V[F[:,0]]); fn/=np.linalg.norm(fn,axis=1,keepdims=True)
for i,t in enumerate(F):
  for k in range(3): ar.setdefault((min(t[k],t[(k+1)%3]),max(t[k],t[(k+1)%3])),[]).append(i)
for i,t in enumerate(F):
  if usado[i]: continue
  usado[i]=True; me=None
  for k in range(3):
    a,b_=t[k],t[(k+1)%3]
    for o in ar[(min(a,b_),max(a,b_))]:
      if not usado[o]:
        z=fn[i]@fn[o]
        if me is None or z>me[0]: me=(z,o,k)
  if me is None: Qs.append((t[0],t[1],t[2],t[2]))
  else:
    _,o,k=me; usado[o]=True; ot=[q for q in F[o] if q not in(t[k],t[(k+1)%3])][0]; Qs.append((t[(k+1)%3],t[(k+2)%3],t[k],ot))
print('puntos',len(V),'triangulos',len(F),'cuadrados',len(Qs))
with open(OUT+'/companera.bin','wb') as s:
  s.write(struct.pack('>i',len(HU)))
  for p_,v_ in zip(PA,PV): s.write(struct.pack('>b3f',p_,*v_))
  s.write(struct.pack('>ii',len(V),len(Qs)))
  for k in range(len(V)):
    s.write(struct.pack('>3h',*(V[k]*200).round().astype(int))); s.write(struct.pack('>3b',*(Nn[k]*127).round().astype(int))); s.write(struct.pack('>2H',*np.clip((U[k]*65535).round(),0,65535).astype(int))); s.write(struct.pack('>3B',*np.clip((C[k]*255).round(),0,255).astype(int)))
    pw=(w[k]*255).round().astype(int); pw[0]+=255-pw.sum(); s.write(struct.pack('>4B4B',*ix[k],*pw))
  for q in Qs: s.write(struct.pack('>4H',*q))
