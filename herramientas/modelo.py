import json,numpy as np
from PIL import Image
D='/root/modelo_in/src2/'
g=json.load(open(D+'scene.gltf'));N=g['nodes'];B=open(D+'scene.bin','rb').read()
CT={5126:np.float32,5123:np.uint16,5125:np.uint32,5121:np.uint8};NC={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4}
def acc(i):
  a=g['accessors'][i];v=g['bufferViews'][a['bufferView']];o=v.get('byteOffset',0)+a.get('byteOffset',0);n=NC[a['type']];t=np.dtype(CT[a['componentType']])
  st=v.get('byteStride',0) or n*t.itemsize
  return np.array([np.frombuffer(B,t,n,o+k*st) for k in range(a['count'])],dtype=float)
par={c:i for i,n in enumerate(N) for c in n.get('children',[])}
tex=Image.open(D+'textures/material_0_baseColor.png').convert('RGBA');T=np.array(tex)
def q2m(q):
  x,y,z,w=q;return np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],[2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],[2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]])
def trs(t,r,s):
  m=np.eye(4);m[:3,:3]=q2m(r)*np.array(s);m[:3,3]=t;return m
def base(i):
  n=N[i]
  if 'matrix' in n:
    M=np.array(n['matrix']).reshape(4,4).T;t=M[:3,3];s=np.linalg.norm(M[:3,:3],axis=0);R=M[:3,:3]/s
    w=np.sqrt(max(0,1+R[0,0]+R[1,1]+R[2,2]))/2
    if w>1e-3:q=[(R[2,1]-R[1,2])/(4*w),(R[0,2]-R[2,0])/(4*w),(R[1,0]-R[0,1])/(4*w),w]
    else:q=[1,0,0,0]
    return M,[list(t),q,list(s)]
  t=n.get('translation',[0,0,0]);r=n.get('rotation',[0,0,0,1]);s=n.get('scale',[1,1,1]);return trs(t,r,s),[t,r,s]
AN={}
for a in g['animations']:
  d={}
  for c in a['channels']:
    s=a['samplers'][c['sampler']];d[(c['target']['node'],c['target']['path'])]=(acc(s['input'])[:,0],acc(s['output']),s.get('interpolation','LINEAR'))
  AN[a['name']]=d
def muestra(tt,vv,t,rot,interp='LINEAR'):
  if t<=tt[0]:return vv[0]
  if t>=tt[-1]:return vv[-1]
  k=np.searchsorted(tt,t,side='right')-1;f=(t-tt[k])/(tt[k+1]-tt[k])
  if interp=='STEP':return vv[k]
  a,b=vv[k],vv[k+1]
  if rot and a@b<0:b=-b
  o=a+(b-a)*f
  return o/np.linalg.norm(o) if rot else o
def locales(an=None,t=0):
  L={}
  for i in range(len(N)):
    M,p=base(i)
    if an:
      p=list(p);cam=False
      for j,k in enumerate(('translation','rotation','scale')):
        c=AN[an].get((i,k))
        if c:p[j]=muestra(c[0],c[1],t,k=='rotation',c[2]);cam=True
      if cam:M=trs(*p)
    L[i]=M
  return L
def globales(L):
  G={}
  def f(i):
    if i not in G:G[i]=(f(par[i])@L[i]) if i in par else L[i]
    return G[i]
  for i in range(len(N)):f(i)
  return G
MESH={}
def malla(m):
  if m not in MESH:
    p=g['meshes'][m]['primitives'][0];MESH[m]=(acc(p['attributes']['POSITION']),acc(p['attributes']['TEXCOORD_0']),acc(p['indices'])[:,0].astype(int),acc(p['attributes']['NORMAL']))
  return MESH[m]
BONES=[i for i,n in enumerate(N) if not n.get('name','').startswith(('cube_','Object_')) and i>2]
def hueso(i):
  i=par[i]
  while i not in BONES:i=par[i]
  return i
def tris(G,filtro=None,rel=None):
  P=[];U=[];H=[]
  R=np.linalg.inv(rel) if rel is not None else np.eye(4)
  for i,n in enumerate(N):
    if 'mesh' in n:
      h=hueso(i)
      if filtro and not filtro(h):continue
      p,u,ix,_=malla(n['mesh']);M=R@G[i];q=p@M[:3,:3].T+M[:3,3];P.append(q[ix].reshape(-1,3,3));U.append(u[ix].reshape(-1,3,2));H+= [h]*(len(ix)//3)
  return np.concatenate(P),np.concatenate(U),np.array(H)
def pinta(P,U,V,W=900,Hh=600,proj=None,escala=None,fondo=(110,130,150),img=None,zb=None,tx=None):
  """V 4x4 vista (camara mira -z). proj: fov vertical en grados o None=orto con escala px/u"""
  tx=T if tx is None else tx
  if img is None:img=np.zeros((Hh,W,3),float)+fondo;zb=np.full((Hh,W),-1e9)
  Q=P@V[:3,:3].T+V[:3,3]
  for t,u in zip(Q,U):
    if proj:
      if (t[:,2]>-.03).any():continue
      f=Hh/2/np.tan(np.radians(proj)/2);x=W/2+f*t[:,0]/-t[:,2];y=Hh/2-f*t[:,1]/-t[:,2];iz=-1/t[:,2]
    else:x=W/2+t[:,0]*escala;y=Hh/2-t[:,1]*escala;iz=np.ones(3)
    x0,x1=int(max(0,np.floor(x.min()))),int(min(W-1,np.ceil(x.max())));y0,y1=int(max(0,np.floor(y.min()))),int(min(Hh-1,np.ceil(y.max())))
    if x0>x1 or y0>y1:continue
    d=(x[1]-x[0])*(y[2]-y[0])-(x[2]-x[0])*(y[1]-y[0])
    if abs(d)<1e-9:continue
    X,Y=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5)
    b=((X-x[0])*(y[2]-y[0])-(x[2]-x[0])*(Y-y[0]))/d;c=((x[1]-x[0])*(Y-y[0])-(X-x[0])*(y[1]-y[0]))/d;a=1-b-c
    m=(a>=-1e-6)&(b>=-1e-6)&(c>=-1e-6)
    if not m.any():continue
    w=a*iz[0]+b*iz[1]+c*iz[2];z=(w if proj else a*t[0,2]+b*t[1,2]+c*t[2,2])
    s=zb[y0:y1+1,x0:x1+1];m&=z>s
    uu=(a*iz[0]*u[0,0]+b*iz[1]*u[1,0]+c*iz[2]*u[2,0])/w;vv=(a*iz[0]*u[0,1]+b*iz[1]*u[1,1]+c*iz[2]*u[2,1])/w
    col=tx[np.clip((vv*tx.shape[0]).astype(int),0,tx.shape[0]-1),np.clip((uu*tx.shape[1]).astype(int),0,tx.shape[1]-1)];m&=col[...,3]>12
    n=np.cross(t[1]-t[0],t[2]-t[0]);l=np.linalg.norm(n);n=n/l if l>0 else n;sh=.62+.38*abs(n@np.array([.25,.85,.45]))
    I=img[y0:y1+1,x0:x1+1];I[m]=col[m][:,:3]*sh;s[m]=z[m]
  return img,zb
def guarda(img,f):Image.fromarray(np.clip(img,0,255).astype(np.uint8)).save(f)
