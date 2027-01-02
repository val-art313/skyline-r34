"""Lee un modelo con varias pieles y varios huesos."""
import io
from lee import *
from girl import mat
from PIL import Image
def carga(p):
    j,b=abre(p); W={}
    def baja(i,M): W[i]=M@mat(j['nodes'][i]); [baja(k,W[i]) for k in j['nodes'][i].get('children',[])]
    for i in j['scenes'][0]['nodes']: baja(i,np.eye(4))
    im=[]
    for i in j['images']: v=j['bufferViews'][i['bufferView']]; o=v.get('byteOffset',0); im.append(Image.open(io.BytesIO(b[o:o+v['byteLength']])).convert('RGBA'))
    out=[]
    for i,n in enumerate(j['nodes']):
        if 'mesh' not in n: continue
        for p in j['meshes'][n['mesh']]['primitives']:
            A={k:acc(j,b,v) for k,v in p['attributes'].items()}; P=A['POSITION'].astype(float); N=A['NORMAL'].astype(float); J=None
            if 'skin' in n:
                sk=j['skins'][n['skin']]; I=acc(j,b,sk['inverseBindMatrices']).reshape(-1,4,4).transpose(0,2,1); JM=np.array([W[k]@I[q] for q,k in enumerate(sk['joints'])]); w=A['WEIGHTS_0']; M=(JM[A['JOINTS_0'].astype(int)]*w[...,None,None]).sum(1); P=np.einsum('nij,nj->ni',M[:,:3,:3],P)+M[:,:3,3]; N=np.einsum('nij,nj->ni',M[:,:3,:3],N); J=[j['nodes'][k]['name'] for k in sk['joints']]
            else: M=W[i]; P=P@M[:3,:3].T+M[:3,3]; N=N@M[:3,:3].T
            m=j['materials'][p['material']]; q=m.get('pbrMetallicRoughness',{}); t=q.get('baseColorTexture'); out.append(dict(nombre=n['name'],mat=m.get('name'),P=P,N=N/(np.linalg.norm(N,axis=1,keepdims=True)+1e-9),UV=A.get('TEXCOORD_0'),J=A.get('JOINTS_0'),W=A.get('WEIGHTS_0'),huesos=J,F=acc(j,b,p['indices']).reshape(-1,3).astype(int),img=im[j['textures'][t['index']]['source']] if t else None,col=q.get('baseColorFactor',[1,1,1,1]),targets=len(p.get('targets',[]))))
    return out,{n['name']:W[i][:3,3] for i,n in enumerate(j['nodes']) if i in W},j
