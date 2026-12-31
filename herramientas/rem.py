import re,numpy as np
from PIL import Image
F='/root/escopeta_in/dentro/a/rifle.fbx';s=open(F,encoding='latin1').read();K=46186158000.
def arr(b,k):
  m=re.search(r'\b'+k+r': \*\d+ {\s*a: ([^}]*)}',b);return np.array([float(x) for x in m[1].split(',')]) if m else None
mod={};geo={};mat={}
for m in re.finditer(r'\n\tModel: (\d+), "Model::([^"]*)".*?\n\t}',s,re.S):
  b=m[0];g=lambda k,d:[float(x) for x in (re.search(r'"%s",[^\n]*"A",([-\d.e,]+)'%k,b) or [0,d])[1].split(',')]
  mod[m[1]]=dict(name=m[2],T=g('Lcl Translation','0,0,0'),R=g('Lcl Rotation','0,0,0'),S=g('Lcl Scaling','1,1,1'),ord=(re.search(r'"RotationOrder"[^\n]*,(\d)',b) or [0,0])[1])
for m in re.finditer(r'\n\tGeometry: (\d+), "Geometry::([^"]*)".*?\n\t}',s,re.S):
  b=m[0];v=arr(b,'Vertices').reshape(-1,3);ix=arr(b,'PolygonVertexIndex').astype(int);uv=arr(b,'UV').reshape(-1,2);uvi=arr(b,'UVIndex')
  pol=[];c=[]
  for k,i in enumerate(ix):
    c.append((i if i>=0 else -i-1,k))
    if i<0:pol.append(c);c=[]
  geo[m[1]]=dict(name=m[2],v=v,pol=pol,uv=uv if uvi is None else uv[uvi.astype(int)],mats=arr(b,'Materials'),nm=re.search(r'LayerElementMaterial.*?MappingInformationType: "([^"]*)"',b,re.S)[1])
for m in re.finditer(r'\n\tMaterial: (\d+), "Material::([^"]*)"',s):mat[m[1]]=m[2]
par={};gde={};mde={};lay=dict(re.findall(r'\n\tAnimationLayer: (\d+), "AnimLayer::([^"]*)"',s));cur={};nl={};nm={};cc={}
for m in re.finditer(r'\n\tAnimationCurve: (\d+),.*?KeyTime: \*\d+ {\s*a: ([-\d,]+)\s*}.*?KeyValueFloat: \*\d+ {\s*a: ([-\d.e,]+)\s*}',s,re.S):cur[m[1]]=(np.array([float(x)/K for x in m[2].split(',')]),np.array([float(x) for x in m[3].split(',')]))
for t,a,b,_,p in re.findall(r'C: "(O[OP])",(\d+),(\d+)(, "([^"]*)")?',s):
  if t=='OO':
    if a in mod and b in mod:par[a]=b
    if a in geo:gde[b]=a
    if a in mat:mde.setdefault(b,[]).append(mat[a])
    if b in lay:nl[a]=lay[b]
  elif b in mod:nm[a]=(b,p)
  elif a in cur:cc.setdefault(b,{})[p[-1]]=cur[a]
AN={}
for n,l in nl.items():
  if n in nm:AN.setdefault(l,{})[nm[n]]=cc.get(n,{})
def rot(r):
  x,y,z=np.radians(r);X=np.array([[1,0,0],[0,np.cos(x),-np.sin(x)],[0,np.sin(x),np.cos(x)]]);Y=np.array([[np.cos(y),0,np.sin(y)],[0,1,0],[-np.sin(y),0,np.cos(y)]]);Z=np.array([[np.cos(z),-np.sin(z),0],[np.sin(z),np.cos(z),0],[0,0,1]]);return X,Y,Z
def local(i,an=None,t=0):
  m=mod[i];T,R,S=list(m['T']),list(m['R']),list(m['S'])
  if an:
    for (b,q),c in AN[an].items():
      if b==i:
        d=T if 'Trans' in q else R if 'Rot' in q else S
        for k,(tt,vv) in c.items():d['XYZ'.index(k)]=np.interp(t,tt,vv)
  X,Y,Z=rot(R);o=int(m['ord']);r={0:Z@Y@X,5:X@Y@Z}[o];M=np.eye(4);M[:3,:3]=r*np.array(S);M[:3,3]=T;return M
def glob(i,an=None,t=0):
  M=local(i,an,t);return glob(par[i],an,t)@M if i in par else M
def ruta(i):return (ruta(par[i])+'/' if i in par else '')+mod[i]['name']
TX=np.array(Image.open('/root/escopeta_in/textures/texture.png').convert('RGBA'))
def tris(an=None,t=0,filtro=None):
  P=[];U=[];H=[]
  for i in mod:
    if i in gde and (filtro is None or filtro(i)):
      G=geo[gde[i]];M=glob(i,an,t);v=G['v']@M[:3,:3].T+M[:3,3]
      for p in G['pol']:
        for k in range(1,len(p)-1):
          q=[p[0],p[k],p[k+1]];P.append([v[a] for a,_ in q]);U.append([(G['uv'][b][0],1-G['uv'][b][1]) for _,b in q]);H.append(i)
  return np.array(P),np.array(U),np.array(H)
if __name__=='__main__':
  np.set_printoptions(precision=2,suppress=True,linewidth=170)
  P,U,H=tris()
  for i in mod:
    q=P[H==i].reshape(-1,3) if (H==i).any() else None
    print(ruta(i),mod[i]['T'],mod[i]['R'],mod[i]['S'],mod[i]['ord'],mde.get(i),len(q)//3 if q is not None else '',q.min(0) if q is not None else '',q.max(0) if q is not None else '',geo[gde[i]]['nm'] if i in gde else '')
  for l,c in AN.items():
    print('==',l)
    for (b,q),v in c.items():print('  ',mod[b]['name'],q,{k:(np.round(t[0],2).tolist(),np.round(t[1],1).tolist()) for k,t in v.items()})
  from modelo import pinta,guarda
  a=np.array(Image.open('/root/escopeta_in/dentro/a/texture.png').convert('RGBA'));print('dif px',np.any(a!=TX,axis=2).sum())
  k=(P.reshape(-1,3).min(0)+P.reshape(-1,3).max(0))/2;Vs=[np.eye(4),np.diag([-1,1,-1,1.]),np.array([[1,0,0,0],[0,0,-1,0],[0,1,0,0],[0,0,0,1.]]),np.array([[0,0,-1,0],[0,1,0,0],[1,0,0,0],[0,0,0,1.]])];e=600/np.ptp(P.reshape(-1,3),axis=0).max()
  o=[pinta(P-k,U,V,700,420,None,e,tx=TX)[0] for V in Vs];guarda(np.vstack([np.hstack(o[:2]),np.hstack(o[2:])]),'v_rem.png')
