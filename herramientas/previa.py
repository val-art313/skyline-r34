import struct,numpy as np,sys
from modelo import pinta,guarda,q2m,T as TA
from PIL import Image
TR=np.array(Image.open('/root/escopeta_in/textures/texture.png').convert('RGBA'))
def leer(f):
  b=open(f,'rb').read();p=[0]
  def r(fm):
    v=struct.unpack_from('>'+fm,b,p[0]);p[0]+=struct.calcsize('>'+fm);return v if len(v)>1 else v[0]
  def t():n=r('H');s=b[p[0]:p[0]+n].decode();p[0]+=n;return s
  P={}
  for _ in range(r('i')):
    n=t();c=r('i');a=np.array(struct.unpack_from('>%df'%(c*23),b,p[0])).reshape(c,23);p[0]+=c*92;P[n]=a
  B=[t() for _ in range(r('i'))];C={}
  for _ in range(r('i')):
    n=t();d=r('f');k=r('i');m=1+len(P)+len(B);a=np.array(struct.unpack_from('>%df'%(k*m*8),b,p[0])).reshape(k,m,8);p[0]+=k*m*32;C[n]=(d,a)
  return P,B,C
def M(t):
  m=np.eye(4);m[:3,:3]=q2m(t[3:7])*t[7];m[:3,3]=t[:3];return m
def tri(a):
  v=a[:,3:].reshape(-1,4,5);return np.concatenate([v[:,[0,1,2],:3],v[:,[0,2,3],:3]]),np.concatenate([v[:,[0,1,2],3:],v[:,[0,2,3],3:]])
CARA=[(0,1,3,2),(4,6,7,5),(0,4,5,1),(2,3,7,6),(0,2,6,4),(1,5,7,3)]
def caja(x0,x1,y0,y1,z0,z1):
  v=np.array([[x,y,z] for x in(x0,x1) for y in(y0,y1) for z in(z0,z1)]);P=[]
  for c in CARA:P+= [v[[c[0],c[1],c[2]]],v[[c[0],c[2],c[3]]]]
  return np.array(P)
PIEL=np.full((4,4,4),255,np.uint8);PIEL[:,:,:3]=(196,150,120)
def cuadro(arma,clip,t,lugar,esc,giro=None,W=800,H=450,fov=70,ancho=.3,largo=2.2,fondo=(125,160,190)):
  P,B,C=arma;d,a=C[clip];f=a[min(len(a)-1,int(round(t/d*(len(a)-1))))];r0=C['quieto'][1][0][0][:3]
  V=np.eye(4);V[:3,3]=lugar;S=np.diag([esc]*3+[1.]);b=f[0].copy();b[:3]-=r0;G=V@(giro if giro is not None else np.eye(4))@S@M(b)
  img=zb=None;tx=TA if 'cerrojo' in P else TR
  for i,(n,q) in enumerate(P.items()):
    if n=='cartucho2' and clip not in('carga2',):continue
    p,u=tri(q);img,zb=pinta(p,u,G@M(f[1+i]),W,H,fov,None,fondo,img,zb,tx)
  for i,n in enumerate(B):
    c=caja(-ancho/2,ancho/2,-ancho/2,ancho/2,0,largo);img,zb=pinta(c,np.zeros((len(c),3,2)),G@M(f[1+len(P)+i]),W,H,fov,None,fondo,img,zb,PIEL)
  return img
if __name__=='__main__':
  ak=leer('ak12.bin');re=leer('escopeta.bin')
  # AK: mira en x=0; altura de mira .61*... 
  o=[]
  for e,l in((.55,(.34,-.42,-.75)),(.45,(.28,-.36,-.6))):o.append(cuadro(ak,'quieto',0,l,e))
  o.append(cuadro(ak,'quieto',0,(0,-.57*.888*.5,-.62),.5))
  for e,l in((.36,(.30,-.27,-.75)),(.30,(.26,-.25,-.65))):o.append(cuadro(re,'quieto',0,l,e))
  o.append(cuadro(re,'quieto',0,(-.031*.34,-.35*.34,-.75),.34))
  guarda(np.vstack([np.hstack(o[:3]),np.hstack(o[3:])]),'fp1.png')
