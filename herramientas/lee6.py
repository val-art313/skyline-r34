import json,struct,io,numpy as np; from PIL import Image
d=open('/home/claude/src6/source/isabelle_thicc.glb','rb').read(); n=struct.unpack('<I',d[12:16])[0]; j=json.loads(d[20:20+n]); b=d[28+n:]
def acc(i):
  a=j['accessors'][i]; v=j['bufferViews'][a['bufferView']]; c={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4,'MAT4':16}[a['type']]; t=np.dtype({5126:'<f4',5125:'<u4',5123:'<u2',5121:'u1'}[a['componentType']]); o=v.get('byteOffset',0)+a.get('byteOffset',0); s=v.get('byteStride',c*t.itemsize); k=a['count']
  r=np.frombuffer(b,'u1',s*(k-1)+c*t.itemsize,o); return np.lib.stride_tricks.as_strided(r,(k,c*t.itemsize),(s,1)).copy().view(t).reshape(k,c)
def mat(n):
  if 'matrix' in n: return np.array(n['matrix']).reshape(4,4).T
  M=np.eye(4); x,y,z,w=n.get('rotation',[0,0,0,1]); M[:3,:3]=np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],[2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],[2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]])*np.array(n.get('scale',[1,1,1])); M[:3,3]=n.get('translation',[0,0,0]); return M
G={}; PADRE={}
def rec(i,M,p):
  G[i]=M@mat(j['nodes'][i]); PADRE[i]=p
  for c in j['nodes'][i].get('children',[]): rec(c,G[i],i)
for i in j['scenes'][0]['nodes']: rec(i,np.eye(4),-1)
sk=j['skins'][0]; JN=sk['joints']; IB=acc(sk['inverseBindMatrices']).reshape(-1,4,4).transpose(0,2,1); SM=np.array([G[a]@m for a,m in zip(JN,IB)])
TX=[Image.open(io.BytesIO(b[(v:=j['bufferViews'][x['bufferView']]).get('byteOffset',0):v.get('byteOffset',0)+v['byteLength']])).convert('RGBA') for x in j['images']]
PZ=[]; NM={n['mesh']:i for i,n in enumerate(j['nodes']) if 'mesh' in n}
def texde(m):
  pb=j['materials'][m]['pbrMetallicRoughness']
  if 'baseColorTexture' in pb: return j['textures'][pb['baseColorTexture']['index']]['source']
  c=np.array(pb.get('baseColorFactor',[1]*4)); c=np.where(c<.0031308,c*12.92,1.055*c**(1/2.4)-.055); TX.append(Image.new('RGBA',(8,8),tuple((c*255).astype(int)))); return len(TX)-1
for mi,m in enumerate(j['meshes']):
  for p in m['primitives']:
    A=p['attributes']; v=acc(A['POSITION']); no=acc(A['NORMAL']); f=acc(p['indices']).reshape(-1,3).astype(int); q=dict(u=acc(A['TEXCOORD_0']).astype(float),f=f,mat=p['material'],tex=texde(p['material']),nombre=mi)
    if 'JOINTS_0' in A:
      J=acc(A['JOINTS_0']).astype(int); W=acc(A['WEIGHTS_0']).astype(float); W/=W.sum(1,keepdims=True); S=np.einsum('nk,nkij->nij',W,SM[J]); q.update(J=J,W=W)
    else: S=np.repeat(G[NM[mi]][None],len(v),0)
    n2=np.einsum('nij,nj->ni',S[:,:3,:3],no); q.update(v=np.einsum('nij,nj->ni',S[:,:3,:3],v)+S[:,:3,3],n=n2/(np.linalg.norm(n2,axis=1,keepdims=True)+1e-9)); print(mi,len(f),q['v'].min(0).round(2),q['v'].max(0).round(2)); PZ.append(q)
