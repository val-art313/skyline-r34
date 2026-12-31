# Iconos del inventario (dibujados desde el modelo 3D), icono del mod, fogonazo y blanco.
import sys,numpy as np
from PIL import Image,ImageDraw,ImageFilter
sys.path.insert(0,'/root/trabajo')
from previa import leer,tri,TA,TR
from modelo import pinta
A=sys.argv[1]
def dibuja(f,tx,N,inclina=0,zoom=.96):
    P,B,C=leer(f); p=[];u=[]
    for n,q in P.items():
        if n=='cartucho2':continue
        a,b=tri(q);p.append(a);u.append(b)
    p=np.concatenate(p);u=np.concatenate(u); a,b=np.radians(45),np.radians(inclina) # la punta hacia arriba a la izquierda
    lado=np.array([[0,0,1.],[0,1,0],[-1,0,0]]);giro=np.array([[np.cos(-a),-np.sin(-a),0],[np.sin(-a),np.cos(-a),0],[0,0,1]]);in_=np.array([[1,0,0],[0,np.cos(b),-np.sin(b)],[0,np.sin(b),np.cos(b)]])
    q=p@(giro@in_@lado).T;c=(q.reshape(-1,3).min(0)+q.reshape(-1,3).max(0))/2;q=q-c;S=N*4;e=S*zoom/np.ptp(q.reshape(-1,3)[:,:2],axis=0).max()
    img,zb=pinta(q,u,np.eye(4),S,S,None,e,(0,0,0),tx=tx);al=(zb>-1e8)*255.;x=np.dstack([np.clip(img*1.25+8,0,255),al]);I=Image.fromarray(x.astype(np.uint8),'RGBA')
    return I
def chico(I,N,borde=True):
    x=np.array(I).astype(float);k=I.size[0]//N;x=x.reshape(N,k,N,k,4);w=x[...,3:]/255;s=w.sum((1,3));c=(x[...,:3]*w).sum((1,3))/np.maximum(s,1e-6);al=(s[...,0]/(k*k)>.32)*255.
    if borde:
        m=al>0;v=np.zeros_like(m)
        for dx,dy in((1,0),(-1,0),(0,1),(0,-1)):v|=np.roll(m,(dy,dx),(0,1))
        b=v&~m;c[b]=(24,22,26);al[b]=255
    return Image.fromarray(np.dstack([c,al]).astype(np.uint8),'RGBA')
ak=dibuja('/root/trabajo/ak12.bin',TA,64);es=dibuja('/root/trabajo/escopeta.bin',TR,64)
chico(ak,64).save(A+'/textures/item/ak12.png');chico(es,64).save(A+'/textures/item/escopeta.png')
# icono del mod
N=256;y,x=np.mgrid[0:N,0:N]/N-.5;r=np.hypot(x,y);f=np.dstack([np.clip(60+120*(1-r*1.5),0,255),np.clip(34+58*(1-r*1.5),0,255),np.clip(30+20*(1-r*1.5),0,255)]);I=Image.fromarray(f.astype(np.uint8)).convert('RGBA')
for im,(dx,dy) in((es,(12,20)),(ak,(-6,-14))):
    k=im.resize((226,226),Image.LANCZOS);s=Image.new('RGBA',k.size,(0,0,0,0));s.putalpha(k.getchannel('A').filter(ImageFilter.GaussianBlur(5)).point(lambda v:int(v*.7)));I.alpha_composite(s,(max(0,15+dx+4),max(0,15+dy+6)));I.alpha_composite(k,(max(0,15+dx),max(0,15+dy)))
I.convert('RGB').save(A+'/icon.png')
# fogonazo: a la izquierda la estrella de frente, a la derecha la llama de costado
rng=np.random.default_rng(4);S=64;o=np.zeros((S,S*2,4))
y,x=(np.mgrid[0:S,0:S]+.5)/S*2-1;r=np.hypot(x,y);a=np.arctan2(y,x);p=.42+.30*np.abs(np.cos(a*2.5+.4))**3+.16*np.abs(np.cos(a*4+1.3))**5;v=np.clip(1-r/p,0,1)**.8;nu=np.exp(-(r/.22)**2)
def color(v,n):return np.dstack([255*np.ones_like(v),255*np.clip(.50+v*.45+n*.5,0,1),255*np.clip(.08+v*.35+n*.75,0,1),255*np.clip(v*1.5+n,0,1)]) # claro en los bordes: lo que se apaga es la transparencia
o[:,:S]=color(v,nu)
X=(np.mgrid[0:S,0:S][1]+.5)/S*2-1;Y=(np.mgrid[0:S,0:S][0]+.5)/S # arriba = lejos del cano
w=.62*np.sin(np.clip((1-Y),0,1)**.65*np.pi*.92+.08)*(1+.18*np.sin(Y*21));v=np.clip(1-np.abs(X)/np.maximum(w,1e-3),0,1)*np.clip(Y*1.5,0,1)**.7*np.clip((1-Y)*9,0,1);o[:,S:]=color(v*.95,np.exp(-(X/.16)**2)*np.clip(Y-.35,0,1)*np.clip((1-Y)*9,0,1))
Image.fromarray(np.clip(o,0,255).astype(np.uint8),'RGBA').save(A+'/textures/arma/fuego.png');Image.new('RGBA',(4,4),(255,)*4).save(A+'/textures/arma/blanco.png')
G=Image.new('RGBA',(1040,280),(70,75,90,255));
for i,n in enumerate(('item/ak12','item/escopeta')):G.alpha_composite(Image.open(f'{A}/textures/{n}.png').resize((256,256),0),(i*260+10,12))
G.alpha_composite(Image.open(A+'/icon.png').convert('RGBA'),(530,12));G.alpha_composite(Image.open(A+'/textures/arma/fuego.png').resize((240,120),0),(794,60));G.save('/root/trabajo/iconos.png')
