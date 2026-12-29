"""Lee Clown.fbx: malla (triangulos, uv, normales por esquina) de cada objeto en espacio mundo, y los huesos."""
import sys;sys.path.insert(0,'/home/claude/tools')
import numpy as np
from fbx import load
def eul(r):
    a=np.radians(r);cx,cy,cz=np.cos(a);sx,sy,sz=np.sin(a)
    X=np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]]);Y=np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]]);Z=np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
    return Z@Y@X
def leer():
    r=load('/home/claude/src_rat/source/x/Clown/Clown.fbx');ob=r['Objects'];pa={}
    for c in r['Connections'].k:
        if c.p[0]=='OO': pa.setdefault(c.p[1],c.p[2])
    mods={};geo={}
    for o in ob.k:
        if o.name=='Model':
            d={'Lcl Translation':[0,0,0],'Lcl Rotation':[0,0,0],'Lcl Scaling':[1,1,1]}
            for p in o['Properties70'].k:
                if p.p[0] in d:d[p.p[0]]=p.p[4:7]
            M=np.eye(4);M[:3,:3]=eul(d['Lcl Rotation'])@np.diag(d['Lcl Scaling']);M[:3,3]=d['Lcl Translation'];mods[o.p[0]]=(o.p[1].split('\0')[0],o.p[2],M)
        if o.name=='Geometry' and o.p[2]=='Mesh':geo[pa[o.p[0]]]=o
    # el padre de cada modelo: solo si es otro modelo
    con={}
    for c in r['Connections'].k:
        if c.p[0]=='OO' and c.p[1] in mods and (c.p[2] in mods):con[c.p[1]]=c.p[2]
    def W(i):return (W(con[i]) if i in con else np.eye(4))@mods[i][2]
    huesos={mods[i][0]:(W(i),mods[con[i]][0] if i in con else None) for i in mods if mods[i][1]=='LimbNode'}
    mallas={}
    for i,g in geo.items():
        V=g['Vertices'].p[0].reshape(-1,3);I=g['PolygonVertexIndex'].p[0];M=W(i);V=V@M[:3,:3].T+M[:3,3]
        L=g['LayerElementUV'];U=L['UV'].p[0].reshape(-1,2);UI=L['UVIndex'].p[0]
        LN=g['LayerElementNormal'];NN=LN['Normals'].p[0].reshape(-1,3);tn=LN['MappingInformationType'].p[0];NI=LN['NormalsIndex'];Nm=np.linalg.inv(M[:3,:3])
        mat=g['LayerElementMaterial'];ps=[];cur=[]
        for k,q in enumerate(I):
            cur.append((q if q>=0 else ~q,k))
            if q<0:ps.append(cur);cur=[]
        def n(v,k):
            j=k if tn=='ByPolygonVertex' else v
            return NN[NI.p[0][j] if NI else j]@Nm
        mallas[mods[i][0]]=dict(V=V,polis=[[v for v,k in p] for p in ps],uv=[[U[UI[k]]*[1,-1]+[0,1] for v,k in p] for p in ps],n=[[n(v,k) for v,k in p] for p in ps],mat=mat['Materials'].p[0] if mat else None,g=g)
    return mallas,huesos
def tris(m):
    T=[];U=[];N=[]
    for p,u,n in zip(m['polis'],m['uv'],m['n']):
        for k in range(1,len(p)-1):
            T.append([m['V'][p[0]],m['V'][p[k]],m['V'][p[k+1]]]);U.append([u[0],u[k],u[k+1]]);N.append([n[0],n[k],n[k+1]])
    return np.array(T),np.array(U),np.array(N)
if __name__=='__main__':
    from ras import *
    ms,hs=leer()
    for k,m in ms.items():print(k,len(m['polis']),m['V'].min(0).round(3),m['V'].max(0).round(3),np.unique(m['mat']) if m['mat'] is not None else None, len(set(map(len,m['polis']))))
    for k,(M,p) in hs.items():
        if '_end' not in k:print(k,p,M[:3,3].round(3))
    tex=Image.open('/home/claude/src_rat/textures/Rat.png').convert('RGB').resize((2000,2000))
    neg=Image.new('RGB',(4,4),(15,12,18))
    T=[];U=[];N=[];I=[]
    for k,m in ms.items():
        if k=='Lineart':continue
        a=tris(m);T.append(a[0]);U.append(a[1]);N.append(a[2]);I+=[0]*len(a[0])
    T,U,N=map(np.concatenate,(T,U,N));c=(0,.42,0)
    ims=[ver(T,U,N,I,[tex],640,760,560,c,R) for R in(np.eye(3),rot('y',-60),rot('y',-90),rot('y',180),rot('y',90),rot('x',50))]
    hoja(ims,3).save('/home/claude/out/rat.png')
