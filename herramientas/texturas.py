import sys;sys.path.insert(0,'/home/claude/tools')
import numpy as np,os
from PIL import Image,ImageDraw,ImageFilter
from scipy import ndimage as nd
from comp import ms
import jackie
RES='/home/claude/mod/common/src/main/resources/assets/clown_stand/textures';os.makedirs(RES+'/stand',exist_ok=True)
def llenar(im,mask):
    i=nd.distance_transform_edt(~mask,return_distances=False,return_indices=True);return im[i[0],i[1]]
def islas(uvs,n):
    m=Image.new('L',(n,n));d=ImageDraw.Draw(m)
    for u in uvs:d.polygon([(a*n,b*n) for a,b in u],fill=255)
    return np.array(m)>0
# rata: se rellena el fondo negro para que no aparezcan bordes oscuros
R=np.array(Image.open('/home/claude/src_rat/textures/Rat.png').convert('RGB').resize((2048,2048),Image.LANCZOS))
mk=nd.binary_erosion(islas([np.array(u) for m in (ms['Rat'],ms['Sword']) for u in m['uv']],2048),iterations=2)
R=llenar(R,mk);R[:18,:18]=(20,15,24);Image.fromarray(R).resize((1024,1024),Image.LANCZOS).save(RES+'/stand/rata.png')
# ---- caja con los colores del Clown Rat
LILA=np.array([143,131,153.]);AMBAR=np.array([227,175,126.]);CREMA=np.array([238,214,201.]);ROJO=np.array([190,97,93.]);OSC=np.array([104,92,118.])
base=np.array(jackie.tex(5).convert('RGB').resize((2048,2048),Image.LANCZOS)).astype(float);tapa=np.array(jackie.tex(6).convert('RGB').resize((2048,2048),Image.LANCZOS)).astype(float)
def hsv(a):
    mx=a.max(-1);mn=a.min(-1);d=mx-mn+1e-6;r,g,b=np.moveaxis(a,-1,0);h=np.where(mx==r,((g-b)/d)%6,np.where(mx==g,(b-r)/d+2,(r-g)/d+4))/6;return h,d/(mx+1e-6),mx/255
# manchas de acuarela, sacadas del pantalon de la rata
rng=np.random.default_rng(3)
def manchas(n):
    o=np.zeros((n,n))
    for s,k in((90,1),(45,.7),(22,.4)):
        q=nd.gaussian_filter(rng.normal(size=(n,n)),s,mode='wrap');q/=q.std();o+=k*np.tanh(q*3)
    return o/1.6
def estrella(d,c,r,g,fill,ap):
    p=[]
    for k in range(10):
        a=g+k*np.pi/5;q=r*(1 if k%2==0 else .47)*rng.uniform(.93,1.07);p.append((c[0]+q*np.sin(a),c[1]-q*np.cos(a)*ap))
    d.polygon(p,fill=fill)
def pinta(t,ap,rs,minimo):
    h,s,v=hsv(t);azul=(h>.52)&(h<.74)&(s>.35);flor=azul&(h>.605)&(t[...,0]>38);rojo=((h<.04)|(h>.94))&(s>.55)&(v>.22);neg=v<.16;M=manchas(len(t))[...,None]
    flor=nd.median_filter(flor.astype(np.uint8),9)>0;flor&=azul;campo=azul&~flor;campo=nd.binary_closing(campo,iterations=2)
    lum=lambda q:(lambda f:np.clip(f/np.median(f[q]) if q.any() else f,.35,1.25))(nd.median_filter(t.max(-1),7))[...,None]
    o=np.zeros_like(t);cre=~azul&~rojo&~neg;lc=np.clip(t.max(-1)/255,.0,1)[...,None]
    o=np.where(cre[...,None],CREMA*(.25+.75*lc)*(1+.03*M),OSC*.42)
    o=np.where(rojo[...,None],ROJO*np.clip(t[...,0:1]/185,.45,1.12)*(1+.05*M),o)
    st=Image.new('L',(len(t)*1,)*2);d=ImageDraw.Draw(st);dist=nd.distance_transform_edt(campo);pts=[]
    for _ in range(60000):
        y,x=rng.integers(0,len(t),2)
        if dist[y,x]<minimo:continue
        r=rng.choice(rs)
        if all((x-a)**2+((y-b)/ap)**2>(1.18*(r+c))**2 for a,b,c in pts):pts.append((x,y,r))
    for x,y,r in pts:estrella(d,(x,y),r,rng.uniform(-.5,.5),255,ap)
    st=st.filter(ImageFilter.GaussianBlur(2.6)).point(lambda q:255 if q>127 else 0).filter(ImageFilter.GaussianBlur(.8));st=np.array(st)[...,None]/255.
    lil=LILA*(1+.085*M)*np.clip(.25+.75*lum(campo),.55,1.1);amb=AMBAR*(1+.06*M);c=lil*(1-st)+amb*st;o=np.where(campo[...,None],c,o);o=np.where(flor[...,None],AMBAR*(1+.06*M)*np.clip(.35+.65*lum(flor),.6,1.1),o)
    return np.clip(o,0,255)
b=pinta(base,.79,(44,60,80),12);t=pinta(tapa,1,(44,60,78),12)
# adentro de la caja: violeta oscuro en lugar de negro
z=base[:420,:1668].max(-1)<75;b[:420,:1668][z]=OSC*.62
at=np.concatenate([b,t],1).astype(np.uint8);at[:12,:12]=(20,15,24);im=Image.fromarray(at);im.save('/home/claude/out/atlas.png');im.resize((2048,1024),Image.LANCZOS).save(RES+'/stand/caja.png')
# ojo del sombrero: mapa por (x,y) de frente; el globo mide .108 x .0715, el iris es redondo de verdad
n=768;y,x=np.mgrid[0:n,0:n];X=(x+.5)/n*2-1;Y=(y+.5)/n*2-1;px=X*.108/.98;py=Y*.0715/.98;r=np.hypot(px,py);an=np.arctan2(py,px)
o=np.ones((n,n,3))*np.array([244,232,224.]);e=np.hypot(X,Y);o*=(1-.30*np.clip((e-.45)/.55,0,1)**2)[...,None];o=o*[1,.985,.975]
for k in range(26): # venitas
    a=rng.uniform(0,2*np.pi);c=.97;pts=[]
    for q in range(26):pts.append((c*np.cos(a),c*np.sin(a)));c-=.017;a+=rng.normal()*.035
    v=Image.new('L',(n,n));ImageDraw.Draw(v).line([((p+1)*n/2,(q+1)*n/2) for p,q in pts],fill=46,width=3);v=np.array(v.filter(ImageFilter.GaussianBlur(1)))[...,None]/255.;o=o*(1-v)+np.array([196,92,90])*v
RI=.050;f=.5+.5*np.sin(an*46+3*np.sin(an*7));g=np.clip(r/RI,0,1);iris=LILA*[.95,.86,1.12]*(.72+.38*f*g[...,None].squeeze())[...,None];iris=iris*(1-(g>.55)[...,None]*.0)
an5=(an+np.pi/2)%(2*np.pi/5);an5=np.minimum(an5,2*np.pi/5-an5);re=.034*(np.cos(np.pi/5*2)/np.cos(np.pi/5))/ (np.cos(an5)*(np.cos(np.pi/5*2)/np.cos(np.pi/5))+np.sin(an5)*(1-(np.cos(np.pi*2/5)/np.cos(np.pi/5))*np.cos(np.pi/5))/np.sin(np.pi/5)+1e-9)
sm=lambda q,a:np.clip(q/a+.5,0,1)[...,None]
est=sm(re-r,.0012);iris=iris*(1-est)+AMBAR*(1.05)*est;iris=iris*(1-.45*np.clip((g-.8)/.2,0,1))[...,None]
k=sm(RI-r,.0012);o=o*(1-k)+iris*k;k=sm(RI-r,.0012)*sm(r-RI+.0042,.0012);o=o*(1-k)+np.array([40,30,48])*k;k=sm(.0155-r,.001);o=o*(1-k)+np.array([18,14,22])*k
for cx,cy,q,a in((-.017,-.019,.0095,.95),(.018,.017,.005,.6)):k=sm(q-np.hypot(px-cx,py-cy),.0015)*a;o=o*(1-k)+255*k
Image.fromarray(np.clip(o,0,255).astype('uint8')).resize((384,384),Image.LANCZOS).save(RES+'/stand/ojo.png')
# espada de luz: arriba (v 0-.5) la hoja, abajo mango y guarda; y el halo aparte
L=np.zeros((64,64,4),np.uint8);L[...,3]=255;x=np.abs(np.linspace(-1,1,64));L[:32,:,:3]=np.clip(np.array([255,250,225])*(1-.25*x[None,:,None])+0,0,255);L[:32,44:,:3]=(255,232,170);L[32:,:,:3]=(222,150,84);L[32:,44:,:3]=(248,196,120);Image.fromarray(L).save(RES+'/stand/luz.png')
g=np.linspace(-1,1,64);Hh=np.zeros((64,64,4),np.uint8);Hh[...,:3]=(255,214,130);Hh[...,3]=170*np.exp(-(g[None,:]/.32)**2)*np.clip(1-np.abs(g[:,None])**4,0,1);Image.fromarray(Hh).save(RES+'/stand/halo.png')
for q in('rata','caja','ojo','halo'):open(RES+'/stand/%s.png.mcmeta'%q,'w').write('{"texture":{"blur":true,"clamp":false}}\n')
