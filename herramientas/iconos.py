"""Dibuja el icono de la elytra, el de la elytra rota y el del mod a partir del modelo."""
import sys;sys.path[:0]=['herramientas','/home/claude/work']
import subprocess,os,numpy as np
from PIL import Image,ImageFilter,ImageDraw
from ras import raster,rot
A='common/src/main/resources/assets/'
subprocess.run('mkdir -p /tmp/c && javac -d /tmp/c common/src/main/java/alas/core/*.java herramientas/Volcar.java && java -cp /tmp/c:common/src/main/resources Volcar /tmp/i.bin 0 .30 .8',shell=True,check=True,stderr=subprocess.DEVNULL)
D=np.fromfile('/tmp/i.bin','>f4').reshape(2,-1,4,6).astype(float);T=np.array(Image.open(A+'alas_de_angel/textures/alas/alas.png')).astype(float)
def ala(d,tam,llena):
    p=d[:,:,:3]*[1,-1,-1];t=np.concatenate([p[:,[0,1,2]],p[:,[0,2,3]]]);uv=d[:,:,3:5].copy();uv[:,:,1]=1-uv[:,:,1];u=np.concatenate([uv[:,[0,1,2]],uv[:,[0,2,3]]])
    R=rot('y',180);q=t@R.T;a,b=q.min((0,1)),q.max((0,1));c=(a+b)/2;e=llena*tam*6/max(b[0]-a[0],b[1]-a[1])
    im=raster(q,u,np.zeros(len(t),int),[T],tam*6,tam*6,e,c,rgba=True,bg=(225,225,225),light=(0,.8,.7))
    return im.resize((tam,tam),Image.LANCZOS)
def contorno(im,col,umbral=70):
    a=np.array(im);m=a[...,3]>umbral;a[...,3]=m*255;b=np.array(Image.fromarray((m*255).astype('uint8')).filter(ImageFilter.MaxFilter(3)))>0;o=b&~m;a[o]=(*col,255);return Image.fromarray(a)
os.makedirs(A+'minecraft/textures/item',exist_ok=True)
i=ala(D[0],64,.94);x=np.array(i).astype(float);x[...,:3]=np.clip((x[...,:3]-120)*1.35+105,0,255);sana=contorno(Image.fromarray(x.astype('uint8')),(74,84,112));sana.save(A+'minecraft/textures/item/elytra.png')
r=np.array(sana).astype(float);r[...,:3]=r[...,:3]*[.62,.60,.58];rr=Image.fromarray(r.astype('uint8'));dr=ImageDraw.Draw(rr)
for l in([(12,26),(17,33),(14,40),(19,50)],[(50,22),(45,30),(49,38),(43,46)],[(26,30),(23,40),(27,52)]):dr.line(l,fill=(0,0,0,0),width=2)
contorno(rr,(48,46,50)).save(A+'minecraft/textures/item/elytra_broken.png')
f=Image.new('RGBA',(256,256));y,z=np.mgrid[0:256,0:256];k=np.clip(1-np.hypot(y-120,z-128)/175,0,1)[...,None];g=np.zeros((256,256,4));g[...,:3]=np.array([28,44,92])*(1-k)+np.array([150,190,245])*k;g[...,3]=255
f=Image.fromarray(g.astype('uint8'));f.alpha_composite(ala(D[1],256,.93));f.save(A+'alas_de_angel/icon.png',optimize=True)
h=Image.new('RGBA',(1100,400),(139,139,139,255));[h.alpha_composite(Image.open(q).convert('RGBA').resize((340,340),0),(20+n*360,30)) for n,q in enumerate([A+'minecraft/textures/item/elytra.png',A+'minecraft/textures/item/elytra_broken.png',A+'alas_de_angel/icon.png'])];h.convert('RGB').save('/home/claude/work/ic.png')
