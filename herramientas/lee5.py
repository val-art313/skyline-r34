import json,struct,io,numpy as np; from PIL import Image
Image.MAX_IMAGE_PIXELS=None
d=open('/home/claude/src5/source/ip-one-piece__nami__concept__tpose.glb','rb').read(); n=struct.unpack('<I',d[12:16])[0]; j=json.loads(d[20:20+n]); b=d[28+n:]
def acc(i):
  a=j['accessors'][i]; v=j['bufferViews'][a['bufferView']]; c={'SCALAR':1,'VEC2':2,'VEC3':3}[a['type']]; t=np.dtype({5126:'<f4',5125:'<u4',5123:'<u2',5122:'<i2',5121:'u1',5120:'i1'}[a['componentType']]); o=v.get('byteOffset',0)+a.get('byteOffset',0); s=v.get('byteStride',c*t.itemsize); k=a['count']
  r=np.lib.stride_tricks.as_strided(np.frombuffer(b,'u1',s*(k-1)+c*t.itemsize,o),(k,c*t.itemsize),(s,1)).copy().view(t).reshape(k,c)
  return r/np.iinfo(t).max if a.get('normalized') else r
p=j['meshes'][0]['primitives'][0]; V=acc(p['attributes']['POSITION']).astype(float); U=acc(p['attributes']['TEXCOORD_0']).astype(float); N=acc(p['attributes']['NORMAL']).astype(float); F=acc(p['indices']).reshape(-1,3).astype(int) if 'indices' in p else np.arange(len(V)).reshape(-1,3)
im=j['bufferViews'][j['images'][j['textures'][0]['source']]['bufferView']]; T=Image.open(io.BytesIO(b[im.get('byteOffset',0):im.get('byteOffset',0)+im['byteLength']])).convert('RGB')
