import numpy as np
from numba import njit
from PIL import Image
@njit(cache=True)
def _r(P,UV,N,TI,texs,off,dim,W,H,zb,img,cull):
    for t in range(len(P)):
        a,b,c=P[t,0],P[t,1],P[t,2]
        ar=(b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0])
        if abs(ar)<1e-9: continue
        if cull and ar>0: continue
        x0=max(0,int(min(a[0],b[0],c[0])));x1=min(W-1,int(max(a[0],b[0],c[0]))+1)
        y0=max(0,int(min(a[1],b[1],c[1])));y1=min(H-1,int(max(a[1],b[1],c[1]))+1)
        ti=TI[t];o=off[ti];tw=dim[ti,0];th=dim[ti,1]
        for y in range(y0,y1+1):
            for x in range(x0,x1+1):
                px=x+.5;py=y+.5
                w0=((b[0]-px)*(c[1]-py)-(b[1]-py)*(c[0]-px))/ar
                w1=((c[0]-px)*(a[1]-py)-(c[1]-py)*(a[0]-px))/ar
                w2=1-w0-w1
                if w0<0 or w1<0 or w2<0: continue
                z=w0*a[2]+w1*b[2]+w2*c[2]
                if z>=zb[y,x]: continue
                u=(w0*UV[t,0,0]+w1*UV[t,1,0]+w2*UV[t,2,0])%1.;v=(w0*UV[t,0,1]+w1*UV[t,1,1]+w2*UV[t,2,1])%1.
                k=o+(min(th-1,int(v*th))*tw+min(tw-1,int(u*tw)))*4
                if texs[k+3]<30: continue
                zb[y,x]=z
                n=w0*N[t,0]+w1*N[t,1]+w2*N[t,2]
                l=np.sqrt(n[0]**2+n[1]**2+n[2]**2)+1e-9
                d=abs(n[0]*-.35+n[1]*.6+n[2]*.72)/l if False else max(0.,(n[0]*-.35+n[1]*.6+n[2]*.72)/l)
                s=.5+.5*d
                for q in range(3): img[y,x,q]=texs[k+q]*s
def rot(e,g):
    a=np.radians(g);c,s=np.cos(a),np.sin(a)
    return np.array({'x':[[1,0,0],[0,c,-s],[0,s,c]],'y':[[c,0,s],[0,1,0],[-s,0,c]],'z':[[c,-s,0],[s,c,0],[0,0,1]]}[e])
def ver(tri,uv,nor,ti,tex,W=600,H=600,esc=200,centro=(0,1,0),R=None,fondo=(120,135,150),cull=False):
    """tri (T,3,3) y arriba, camara mira a -z (el frente mira a +z). uv con v hacia abajo."""
    R=np.eye(3) if R is None else R
    p=(tri-np.array(centro))@R.T;n=nor@R.T
    P=np.stack([W/2+p[...,0]*esc,H/2-p[...,1]*esc,-p[...,2]],-1)
    off=[];dim=[];buf=[];o=0
    for t in tex:
        t=np.asarray(t.convert('RGBA') if isinstance(t,Image.Image) else t).astype(np.float32);off.append(o);dim.append((t.shape[1],t.shape[0]));buf.append(t.ravel());o+=t.size
    zb=np.full((H,W),1e9);img=np.zeros((H,W,3));img[:]=fondo
    _r(P.astype(float),uv.astype(float),n.astype(float),np.asarray(ti,np.int64),np.concatenate(buf),np.array(off),np.array(dim),W,H,zb,img,cull)
    return Image.fromarray(np.clip(img,0,255).astype('uint8'))
def hoja(ims,cols):
    w,h=ims[0].size;f=(len(ims)+cols-1)//cols;o=Image.new('RGB',(w*cols,h*f))
    for i,m in enumerate(ims):o.paste(m,(i%cols*w,i//cols*h))
    return o
