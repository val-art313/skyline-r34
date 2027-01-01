import numpy as np, fbx
from PIL import Image
def malla(f):
    r,_=fbx.leer(f); g=r.g('Objects').all('Geometry')[0]; V=g.g('Vertices').p[0].reshape(-1,3); I=g.g('PolygonVertexIndex').p[0]; u=g.g('LayerElementUV'); UV=u.g('UV').p[0].reshape(-1,2); ui=u.g('UVIndex'); ui=ui.p[0] if ui else None; modo=u.g('MappingInformationType').p[0]
    T,TU=[],[]; pol=[]
    for k,i in enumerate(I):
        fin=i<0; i=~i if fin else i; pol.append((i, (ui[k] if ui is not None else k) if modo=='ByPolygonVertex' else (ui[i] if ui is not None else i)))
        if fin:
            for j in range(1,len(pol)-1): T.append([pol[0][0],pol[j][0],pol[j+1][0]]); TU.append([pol[0][1],pol[j][1],pol[j+1][1]])
            pol=[]
    return r,V,np.array(T),UV,np.array(TU)
def dibuja(V,T,UV,TU,tex,yaw,pit=0.15,S=420,caja=None):
    c,s=np.cos(yaw),np.sin(yaw); P=V@np.array([[c,0,s],[0,1,0],[-s,0,c]]).T; c,s=np.cos(pit),np.sin(pit); P=P@np.array([[1,0,0],[0,c,-s],[0,s,c]]).T
    lo,hi=(P.min(0),P.max(0)) if caja is None else caja; k=S*.92/max((hi-lo)[:2]); m=(lo+hi)/2; X=(P[:,0]-m[0])*k+S/2; Y=S/2-(P[:,1]-m[1])*k; Z=P[:,2]; zb=np.full((S,S),-1e9); im=np.full((S,S,3),90.); h,w=tex.shape[:2]
    for t,tu in zip(T,TU):
        x,y,z=X[t],Y[t],Z[t]; a=(x[1]-x[0])*(y[2]-y[0])-(x[2]-x[0])*(y[1]-y[0])
        if abs(a)<1e-9: continue
        x0,x1=int(max(0,x.min())),int(min(S-1,x.max()+1)); y0,y1=int(max(0,y.min())),int(min(S-1,y.max()+1))
        if x1<x0 or y1<y0: continue
        gx,gy=np.meshgrid(np.arange(x0,x1+1),np.arange(y0,y1+1)); w1=((gx-x[0])*(y[2]-y[0])-(x[2]-x[0])*(gy-y[0]))/a; w2=((x[1]-x[0])*(gy-y[0])-(gx-x[0])*(y[1]-y[0]))/a; w0=1-w1-w2; q=w0*z[0]+w1*z[1]+w2*z[2]; M=(w0>=-.01)&(w1>=-.01)&(w2>=-.01)&(q>zb[y0:y1+1,x0:x1+1])
        if not M.any(): continue
        uv=w0[M][:,None]*UV[tu[0]]+w1[M][:,None]*UV[tu[1]]+w2[M][:,None]*UV[tu[2]]; C=tex[((1-uv[:,1])%1*h).astype(int)%h,(uv[:,0]%1*w).astype(int)%w]; n=np.cross(P[t[1]]-P[t[0]],P[t[2]]-P[t[0]]); n/=np.linalg.norm(n)+1e-9; l=.45+.6*abs(n@np.array([.3,.6,.74])); zb[y0:y1+1,x0:x1+1][M]=q[M]; im[y0:y1+1,x0:x1+1][M]=C[:,:3]*l
    return im.clip(0,255).astype('uint8')
def tex(f): return np.array(Image.open(f).convert('RGB'),float)
