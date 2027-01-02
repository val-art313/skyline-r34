import sys
from lee import *; from PIL import Image; import io
def mat(n):
    t=np.array(n.get('translation',[0,0,0.])); x,y,z,w=n.get('rotation',[0,0,0,1]); s=np.array(n.get('scale',[1,1,1.]))
    R=np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],[2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],[2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]]); M=np.eye(4); M[:3,:3]=R*s; M[:3,3]=t; return M
def carga(p):
    j,b=abre(p); W={}
    def baja(i,M): W[i]=M@mat(j['nodes'][i]); [baja(k,W[i]) for k in j['nodes'][i].get('children',[])]
    for i in j['scenes'][0]['nodes']: baja(i,np.eye(4))
    sk=j['skins'][0]; I=acc(j,b,sk['inverseBindMatrices']).reshape(-1,4,4).transpose(0,2,1); JM=np.array([W[k]@I[n] for n,k in enumerate(sk['joints'])]); im=[]
    for i in j['images']: v=j['bufferViews'][i['bufferView']]; o=v.get('byteOffset',0); im.append(Image.open(io.BytesIO(b[o:o+v['byteLength']])).convert('RGBA'))
    out=[]
    for i,n in enumerate(j['nodes']):
        if 'mesh' not in n: continue
        for p in j['meshes'][n['mesh']]['primitives']:
            A={k:acc(j,b,v) for k,v in p['attributes'].items()}; P=A['POSITION'].astype(float); N=A['NORMAL'].astype(float)
            if 'skin' in n: w=A['WEIGHTS_0']; M=(JM[A['JOINTS_0'].astype(int)]*w[...,None,None]).sum(1); P=np.einsum('nij,nj->ni',M[:,:3,:3],P)+M[:,:3,3]; N=np.einsum('nij,nj->ni',M[:,:3,:3],N)
            else: M=W[i]; P=P@M[:3,:3].T+M[:3,3]; N=N@M[:3,:3].T
            m=j['materials'][p['material']]['pbrMetallicRoughness']; t=m.get('baseColorTexture'); out.append(dict(nombre=n['name'],mat=p['material'],P=P,N=N/(np.linalg.norm(N,axis=1,keepdims=True)+1e-9),UV=A.get('TEXCOORD_0'),J=A.get('JOINTS_0'),W=A.get('WEIGHTS_0'),F=acc(j,b,p['indices']).reshape(-1,3).astype(int),img=im[j['textures'][t['index']]['source']] if t else None,col=m.get('baseColorFactor',[1,1,1,1])))
    H={j['nodes'][k]['name']:W[k][:3,3] for k in sk['joints']}; return out,H,[j['nodes'][k]['name'] for k in sk['joints']]
def dibuja(ps,angs,out,H=900,W0=700,esc=200,cy=2.2,cen=None):
    o=[]; r=np.random.default_rng(0)
    Q=[];M=[];C=[]
    for p in ps:
        F=p['F']; P=p['P']; ar=np.linalg.norm(np.cross(P[F[:,1]]-P[F[:,0]],P[F[:,2]]-P[F[:,0]]),axis=1)/2; n=np.maximum(3,(ar*esc*esc*5).astype(int)); t=np.repeat(F,n,0); w=r.dirichlet([1,1,1],len(t)); Q.append((P[t]*w[...,None]).sum(1)); M.append((p['N'][t]*w[...,None]).sum(1))
        if p['img'] is not None and p['UV'] is not None: a=np.asarray(p['img']); uv=(p['UV'][t]*w[...,None]).sum(1)%1; C.append(a[(uv[:,1]*(a.shape[0]-1)).astype(int),(uv[:,0]*(a.shape[1]-1)).astype(int),:3].astype(float))
        else: C.append(np.tile(np.array(p['col'][:3])*255+12,(len(t),1)))
    Q=np.vstack(Q);M=np.vstack(M);C=np.vstack(C)
    for a in angs:
        a=np.radians(a); X=Q[:,0]*np.cos(a)-Q[:,2]*np.sin(a); Z=Q[:,0]*np.sin(a)+Q[:,2]*np.cos(a); nx=M[:,0]*np.cos(a)-M[:,2]*np.sin(a); nz=M[:,0]*np.sin(a)+M[:,2]*np.cos(a); im=np.full((H,W0,3),90.); x=(W0/2+X*esc).astype(int); y=(H/2-(Q[:,1]-cy)*esc).astype(int); k=(x>=0)&(x<W0)&(y>=0)&(y<H); s=np.argsort(Z[k]); l=.5+.5*np.clip(.6*np.abs(nz)+.4*M[:,1]+.1,0,1); im[y[k][s],x[k][s]]=np.clip(C*l[:,None],0,255)[k][s]; o.append(im)
    Image.fromarray(np.hstack(o).astype('u1')).save(out)
