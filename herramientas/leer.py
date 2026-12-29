import json,struct,sys,io,numpy as np
from PIL import Image
d=open('src_model/source/Pomni C2.glb','rb').read()
n=struct.unpack('<I',d[12:16])[0]; j=json.loads(d[20:20+n]); b=d[28+n:]
CT={5120:'i1',5121:'u1',5122:'<i2',5123:'<u2',5125:'<u4',5126:'<f4'}; NC={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4}
def acc(i):
  a=j['accessors'][i]; v=j['bufferViews'][a['bufferView']]; o=v.get('byteOffset',0)+a.get('byteOffset',0); c=NC[a['type']]; t=np.dtype(CT[a['componentType']]); s=v.get('byteStride',c*t.itemsize)
  r=np.lib.stride_tricks.as_strided(np.frombuffer(b,t,offset=o,count=1) if 0 else np.frombuffer(b,'u1',offset=o,count=s*(a['count']-1)+c*t.itemsize),(a['count'],c*t.itemsize),(s,1)).copy()
  return r.view(t).reshape(-1,c)
def mat(n):
  if 'matrix' in n: return np.array(n['matrix']).reshape(4,4).T
  M=np.eye(4)
  if 'rotation' in n:
    x,y,z,w=n['rotation']; M[:3,:3]=[[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],[2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],[2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]]
  M[:3,:3]=M[:3,:3]*np.array(n.get('scale',[1,1,1])); M[:3,3]=n.get('translation',[0,0,0]); return M
img={}
def tex(t):
  ii=j['textures'][t]['source']
  if ii not in img:
    v=j['bufferViews'][j['images'][ii]['bufferView']]; o=v.get('byteOffset',0); im=Image.open(io.BytesIO(b[o:o+v['byteLength']])).convert('RGBA'); im.thumbnail((1024,1024)); img[ii]=np.asarray(im)/255.
  return img[ii]
P=[]
def walk(i,M):
  n=j['nodes'][i]; M=M@mat(n)
  if 'mesh' in n:
    for p in j['meshes'][n['mesh']]['primitives']:
      v=acc(p['attributes']['POSITION']); v=v@M[:3,:3].T+M[:3,3]; uv=acc(p['attributes']['TEXCOORD_0']); f=acc(p['indices']).reshape(-1,3).astype(int); f=f[:,::-1] if np.linalg.det(M[:3,:3])<0 else f
      col=acc(p['attributes']['COLOR_0']).astype(float); ct=j['accessors'][p['attributes']['COLOR_0']]['componentType']; col/= {5121:255,5123:65535,5126:1}[ct]
      P.append((n.get('name'),v,uv,f,col[:,:3],j['materials'][p['material']]))
  for c in n.get('children',[]): walk(c,M)
if __name__=='__main__':
  for i in j['scenes'][0]['nodes']: walk(i,np.eye(4))
  for p in P: print(p[0],p[1].min(0).round(2),p[1].max(0).round(2),len(p[3]))
  allv=np.concatenate([p[1] for p in P]); lo,hi=allv.min(0),allv.max(0); H=900; s=(H-20)/(hi[1]-lo[1]); W=int((hi[0]-lo[0])*s)+20; W=min(W,900); cx=(lo+hi)/2
  outs=[]
  for ang in map(float,sys.argv[1:] or ['0','90','180']):
    a=np.radians(ang); R=np.array([[np.cos(a),0,-np.sin(a)],[0,1,0],[np.sin(a),0,np.cos(a)]])
    z=np.full((H,W),-1e9); I=np.full((H,W,3),.5)
    for nm,v,uv,f,col,m in P:
      if m.get('alphaMode')=='BLEND': continue
      q=(v-cx)@R.T; X=q[:,0]*s+W/2; Y=H/2-q[:,1]*s; Z=q[:,2]
      pb=m['pbrMetallicRoughness']; T=None; off=[0,0]; sc=[1,1]
      if 'baseColorTexture' in pb:
        T=tex(pb['baseColorTexture']['index']); e=pb['baseColorTexture'].get('extensions',{}).get('KHR_texture_transform',{}); off=e.get('offset',off); sc=e.get('scale',sc)
      for t in f:
        x,y=X[t],Y[t]; x0,x1=max(int(x.min()),0),min(int(x.max())+1,W-1); y0,y1=max(int(y.min()),0),min(int(y.max())+1,H-1)
        if x1<x0 or y1<y0: continue
        ar=(x[1]-x[0])*(y[2]-y[0])-(x[2]-x[0])*(y[1]-y[0])
        if abs(ar)<1e-9: continue
        gx,gy=np.meshgrid(np.arange(x0,x1+1),np.arange(y0,y1+1))
        w1=((gx-x[0])*(y[2]-y[0])-(x[2]-x[0])*(gy-y[0]))/ar; w2=((x[1]-x[0])*(gy-y[0])-(gx-x[0])*(y[1]-y[0]))/ar; w0=1-w1-w2
        k=(w0>=0)&(w1>=0)&(w2>=0)
        if not k.any(): continue
        zz=w0*Z[t[0]]+w1*Z[t[1]]+w2*Z[t[2]]; k&=zz>z[y0:y1+1,x0:x1+1]
        if not k.any(): continue
        w=np.stack([w0[k],w1[k],w2[k]],1); c=w@col[t]; 
        if T is not None:
          u=w@uv[t]*sc+off; px=T[(u[:,1]%1*T.shape[0]).astype(int)%T.shape[0],(u[:,0]%1*T.shape[1]).astype(int)%T.shape[1]]
          al=px[:,3]>.3; c=px[:,:3]*pb.get('baseColorFactor',[1]*4)[:3]
        else: al=np.ones(len(c),bool)
        nn=np.cross(q[t[1]]-q[t[0]],q[t[2]]-q[t[0]]); nn/=np.linalg.norm(nn)+1e-12; c=c*(.6+.4*abs(nn@[.3,.5,.81]))
        r,cc=np.nonzero(k); r=r[al]+y0; cc=cc[al]+x0; z[r,cc]=zz[k][al]; I[r,cc]=c[al]
    outs.append(I)
  Image.fromarray((np.concatenate(outs,1).clip(0,1)*255).astype('u1')).save('ren.png')
