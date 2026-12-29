"""Caja de Jackie: mallas con piel (skin) en la pose del glb."""
import json,struct,glob,io,numpy as np,sys
sys.path.insert(0,'/home/claude/tools')
from PIL import Image;Image.MAX_IMAGE_PIXELS=None
f=open(glob.glob('/home/claude/src_jackie/source/*.glb')[0],'rb').read();l=struct.unpack('<I',f[12:16])[0];j=json.loads(f[20:20+l]);b=f[20+l+8:]
def acc(i):
    a=j['accessors'][i];v=j['bufferViews'][a['bufferView']];n={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4,'MAT4':16}[a['type']];d=np.dtype({5121:'u1',5123:'<u2',5125:'<u4',5126:'<f4'}[a['componentType']]);o=v.get('byteOffset',0)+a.get('byteOffset',0);st=v.get('byteStride',0) or d.itemsize*n
    r=np.frombuffer(b,np.uint8)[o:o+st*(a['count']-1)+d.itemsize*n];return np.lib.stride_tricks.as_strided(r,(a['count'],d.itemsize*n),(st,1)).copy().view(d).reshape(-1,n)
def loc(n):
    if 'matrix' in n:return np.array(n['matrix']).reshape(4,4).T
    x,y,z,w=n.get('rotation',[0,0,0,1]);R=np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],[2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],[2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]]);M=np.eye(4);M[:3,:3]=R@np.diag(n.get('scale',[1,1,1]));M[:3,3]=n.get('translation',[0,0,0]);return M
pa={c:i for i,n in enumerate(j['nodes']) for c in n.get('children',[])};_w={}
def W(i):
    if i not in _w:_w[i]=(W(pa[i]) if i in pa else np.eye(4))@loc(j['nodes'][i])
    return _w[i]
def malla(m,piel=None):
    p=j['meshes'][m]['primitives'][0];a=p['attributes'];V=acc(a['POSITION']).astype(float);N=acc(a['NORMAL']).astype(float);U=acc(a['TEXCOORD_0']).astype(float);I=acc(p['indices'])[:,0].reshape(-1,3)
    if piel is not None:
        s=j['skins'][piel];ib=acc(s['inverseBindMatrices']).reshape(-1,4,4).transpose(0,2,1);M=np.array([W(n)@ib[k] for k,n in enumerate(s['joints'])]);J=acc(a['JOINTS_0']);w=acc(a['WEIGHTS_0']).astype(float);w/=w.sum(1,keepdims=True)
        A=np.einsum('vk,vkij->vij',w,M[J]);V=np.einsum('vij,vj->vi',A[:,:3,:3],V)+A[:,:3,3];N=np.einsum('vij,vj->vi',A[:,:3,:3],N)
    return V,N,U,I,p['material']
def tex(m,q='baseColorTexture'):
    M=j['materials'][m];t=M['pbrMetallicRoughness'][q] if q in M['pbrMetallicRoughness'] else M[q];im=j['images'][j['textures'][t['index']]['source']];v=j['bufferViews'][im['bufferView']];o=v.get('byteOffset',0);return Image.open(io.BytesIO(b[o:o+v['byteLength']]))
if __name__=='__main__':
    from ras import *
    ims=[]
    for pi in(None,0):
        T=[];U=[];N=[];I=[]
        for k,m in enumerate((5,6)):
            V,n,u,i,mt=malla(m,pi);print(pi,m,V.min(0).round(2),V.max(0).round(2));T.append(V[i]);N.append(n[i]);U.append(u[i]);I+=[k]*len(i)
        T,U,N=map(np.concatenate,(T,U,N));mi,ma=T.reshape(-1,3).min(0),T.reshape(-1,3).max(0);T=(T-(mi+ma)/2)/(ma-mi).max()
        tx=[tex(5).convert('RGB').resize((1024,1024)),tex(6).convert('RGB').resize((1024,1024))]
        ims+=[ver(T,U,N,I,tx,600,600,420,(0,0,0),R) for R in(np.eye(3),rot('x',25)@rot('y',35),rot('x',60)@rot('y',200))]
    hoja(ims,3).save('/home/claude/out/caja.png');hoja(tx,2).save('/home/claude/out/cajatex.png')
