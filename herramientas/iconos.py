import sys;sys.path.insert(0,'/home/claude/tools')
from anim import *
import os
def rend(q,W,H,esc,cen,R):
    M=leer();tx=[Image.open(T_+n+'.png') for n in('rata','caja','ojo','luz')];T=[];U=[];N=[];I=[]
    for s,p in cuadros([q])[0]:
        for g,ix in M[s].g.items():
            if g in('ojo','halo') and not q.startswith('somb'):continue
            if q.startswith('somb') and g not in('gorro','gorro_borde','ojo'):continue
            t=tris(ix)
            if g.endswith('_borde'):
                z=p[t][:,:,:3]@R.T;t=t[(z[:,1,0]-z[:,0,0])*(z[:,2,1]-z[:,0,1])-(z[:,1,1]-z[:,0,1])*(z[:,2,0]-z[:,0,0])>0]
            T.append(p[t][:,:,:3]);N.append(p[t][:,:,3:]);U.append(M[s].U[t]);I+=[2 if g=='ojo' else 1 if g.startswith('todo') else 0]*len(t)
    a=np.concatenate(T),np.concatenate(U),np.concatenate(N),I,tx,W,H,esc,cen,R
    x=np.array(ver(*a,fondo=(255,0,255))).astype(float);y=np.array(ver(*a,fondo=(0,255,0)));al=(x==y).all(-1);o=np.zeros((H,W,4));o[...,:3]=x;o[...,3]=al*255;o[~al]=0
    o[...,:3]=np.clip(o[...,:3]*1.18,0,255);return o
def chico(o,n):
    k=o.shape[0]//n;a=o[...,3:]/255;q=(o[...,:3]*a).reshape(n,k,n,k,3).sum((1,3));w=a.reshape(n,k,n,k,1).sum((1,3));r=np.zeros((n,n,4));r[...,:3]=q/np.maximum(w,1e-6);r[...,3]=(w[...,0]/k/k);return r
X2=X+'assets/clown_stand/';compila();os.makedirs(X2+'textures/item',exist_ok=True);os.makedirs(X2+'textures/gui/sprites',exist_ok=True)
R=rot('x',6)@rot('y',22)
o=chico(rend('q:4',1024,1024,690,(-.02,1.36,0),R),64);o[...,3]=o[...,3]>.45;o[...,3]*=255;Image.fromarray(o.astype('uint8')).save(X2+'textures/item/stand.png')
s=chico(rend('sombrero:0',1024,1024,800,(0,.16,-.2),np.eye(3)),16);m=s[...,3]>.45;g=np.zeros((16,16,4),np.uint8);l=s[...,:3].mean(-1);g[m]=(85,85,85,255);g[m&(l>120)]=(105,105,105,255);Image.fromarray(g).save(X2+'textures/gui/sprites/slot_stand.png')
from PIL import ImageDraw
f=Image.new('RGBA',(512,512),(70,58,92,255));d=ImageDraw.Draw(f)
for k in range(24):
    a=np.pi*2*k/24
    if k%2==0:d.polygon([(256,256),(256+500*np.cos(a),256+500*np.sin(a)),(256+500*np.cos(a+np.pi/12),256+500*np.sin(a+np.pi/12))],fill=(143,125,160,255))
q=Image.fromarray(rend('q:4',1024,1024,440,(0,1.0,0),R).astype('uint8')).resize((512,512),Image.LANCZOS);f.alpha_composite(q);f.convert('RGB').resize((256,256),Image.LANCZOS).save(X2+'icon.png')
v=Image.new('RGB',(900,300),(139,139,139));v.paste(Image.open(X2+'icon.png').resize((300,300)),(0,0));i=Image.open(X2+'textures/item/stand.png').resize((300,300),0);v.paste(i,(300,0),i);i=Image.open(X2+'textures/gui/sprites/slot_stand.png').resize((300,300),0);v.paste(i,(600,0),i);v.save('/home/claude/out/ic.png')
