import numpy as np
from PIL import Image
def render(P,N,UV,tex,R,size=512,ss=2,zoom=None,centro=None,luz=(.4,.8,.6),fondo=(0,0,0,0),amb=.55):
    S=size*ss;T=np.asarray(tex.convert('RGBA')).astype(float)/255;H,W=T.shape[:2]
    p=P@R.T;n=N@R.T
    c=(p.min(0)+p.max(0))/2 if centro is None else centro
    k=S*.92/max(np.ptp(p[:,0]),np.ptp(p[:,1])) if zoom is None else zoom*ss
    x=(p[:,0]-c[0])*k+S/2;y=S/2-(p[:,1]-c[1])*k;z=p[:,2]
    img=np.zeros((S,S,4));img[:]=fondo;zb=np.full((S,S),-1e9);l=np.array(luz)/np.linalg.norm(luz)
    for i in range(0,len(P),3):
        X=x[i:i+3];Y=y[i:i+3];Z=z[i:i+3]
        x0,x1=int(max(0,np.floor(X.min()))),int(min(S-1,np.ceil(X.max())));y0,y1=int(max(0,np.floor(Y.min()))),int(min(S-1,np.ceil(Y.max())))
        if x1<x0 or y1<y0:continue
        gx,gy=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5)
        d=(Y[1]-Y[2])*(X[0]-X[2])+(X[2]-X[1])*(Y[0]-Y[2])
        if abs(d)<1e-9:continue
        a=((Y[1]-Y[2])*(gx-X[2])+(X[2]-X[1])*(gy-Y[2]))/d;b=((Y[2]-Y[0])*(gx-X[2])+(X[0]-X[2])*(gy-Y[2]))/d;e=1-a-b
        m=(a>=0)&(b>=0)&(e>=0);zz=a*Z[0]+b*Z[1]+e*Z[2];s=zb[y0:y1+1,x0:x1+1];m&=zz>s
        if not m.any():continue
        uv=a[...,None]*UV[i]+b[...,None]*UV[i+1]+e[...,None]*UV[i+2]
        t=T[np.clip(((1-uv[...,1])%1*H).astype(int),0,H-1),np.clip((uv[...,0]%1*W).astype(int),0,W-1)]
        nn=a[...,None]*n[i]+b[...,None]*n[i+1]+e[...,None]*n[i+2];nn/=np.linalg.norm(nn,axis=-1,keepdims=True)+1e-9
        nn=np.where(nn[...,2:]<0,-nn,nn)
        sh=amb+(1-amb)*np.clip(nn@l,0,1);col=t.copy();col[...,:3]*=sh[...,None]
        s[m]=zz[m];img[y0:y1+1,x0:x1+1][m]=col[m]
    im=Image.fromarray((np.clip(img,0,1)*255).astype('uint8'));return im.resize((size,size),Image.LANCZOS)
def rot(rx,ry,rz=0):
    a,b,c=np.radians([rx,ry,rz]);ca,sa,cb,sb,cc,sc=np.cos(a),np.sin(a),np.cos(b),np.sin(b),np.cos(c),np.sin(c)
    return np.array([[cc,-sc,0],[sc,cc,0],[0,0,1]])@np.array([[1,0,0],[0,ca,-sa],[0,sa,ca]])@np.array([[cb,0,sb],[0,1,0],[-sb,0,cb]])
