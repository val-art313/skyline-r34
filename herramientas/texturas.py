# Brillo de las piezas (marmol, obsidiana, oro), marcas del tablero y madera
import numpy as np; from PIL import Image,ImageDraw,ImageFont,ImageFilter
RES='/home/claude/mod/common/src/main/resources/assets/ajedrez_pelusa/textures/ajedrez/'
N=256; yy,xx=np.mgrid[0:N,0:N]; X=(xx+.5-N/2)/(N*.47); Y=-(yy+.5-N/2)/(N*.47); r=np.minimum(np.hypot(X,Y),.999); k=np.where(np.hypot(X,Y)>.999,.999/np.maximum(1e-9,np.hypot(X,Y)),1); X=X*k;Y=Y*k; Z=np.sqrt(np.maximum(0,1-X*X-Y*Y)); n=np.stack([X,Y,Z],-1); s=lambda a,b,x:(lambda t:t*t*(3-2*t))(np.clip((x-a)/(b-a),0,1))
R=2*n[...,2:3]*n-np.array([0,0,1.]) # reflejo mirando de frente
def entorno(R):
    x,y,z=R[...,0],R[...,1],R[...,2]; c=np.zeros(R.shape); cielo=np.array([.80,.88,1.])*.62; hor=np.array([1.,.97,.92])*.95; piso=np.array([.42,.36,.30])*.5
    c[:]=piso; c+=(hor-piso)*s(-.12,.06,y)[...,None]; c+=(cielo-hor)*s(.05,.7,y)[...,None]
    v=s(.30,.36,y)*s(.86,.80,y)*s(-.72,-.66,x)*s(.02,-.04,x)*(1-.8*(s(.035,.02,np.abs(x+.35))))*(1-.8*s(.03,.018,np.abs(y-.58))); c+=v[...,None]*np.array([1.,.98,.93])*2.6
    v=s(.2,.5,y)*s(.55,.62,x)*s(.86,.8,x); return c+v[...,None]*np.array([1.,.93,.82])*.8
L=np.array([-.45,.75,.55]); L/=np.linalg.norm(L); dif=np.clip(n@L,0,1); cie=.5+.5*Y; F=lambda f:f+(1-f)*(1-Z)**5; E=entorno(R)
def cap(base,f0,amb,kd,ke,tint=None): f=F(f0)[...,None]; return np.array(base)*(amb*(.55+.45*cie)+kd*dif)[...,None]*(1-f)+E*f*ke*(1 if tint is None else np.array(tint))
bl=cap([.93,.895,.83],.045,.62,.52,.95); ne=cap([.040,.040,.046],.06,.8,.6,.85); ne+=np.array([.035,.037,.045])*(.4+.6*s(.55,1,1-Z))[...,None]
oro=E*np.array([1.0,.74,.30])*(.55+.45*(1-Z)[...,None])*1.0+np.array([.55,.36,.10])*(.35+.65*dif)[...,None]; cb=cap([.86,.82,.74],.05,.66,.42,.6); cn=cap([.175,.125,.095],.05,.75,.5,.55)
A=np.ones((512,1024,4)); 
for i,c in enumerate((bl,ne,oro,cb,cn)): a,b=divmod(i,4); A[a*256:a*256+256,b*256:b*256+256,:3]=np.clip(c,0,1)
Image.fromarray((A*255).astype(np.uint8)).save(RES+'brillo.png',optimize=True)
# marcas, 8 x 4 casilleros de 128
S=128; at=np.zeros((S*4,S*8,4),np.uint8); y,x=np.mgrid[0:S,0:S]; u=(x+.5)/S*2-1; v=(y+.5)/S*2-1; d=np.hypot(u,v); q=np.maximum(np.abs(u),np.abs(v)); 
def pon(i,a,rgb=(1,1,1)): j,k=divmod(i,8); at[j*S:j*S+S,k*S:k*S+S,:3]=np.array(rgb)*255; at[j*S:j*S+S,k*S:k*S+S,3]=np.clip(a,0,1)*255
pon(0,s(1.,.94,q)); pon(1,s(.36,.30,d)); pon(2,s(.98,.92,d)*s(.74,.80,d)); pon(3,np.clip(1-d,0,1)**1.3); pon(4,.25+.75*np.clip(1.15-d,0,1)); pon(5,s(1.,.96,q)*s(.80,.86,q)); 
def letra(i,t,tam=104):
    im=Image.new('L',(S,S),0); f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf',tam); ImageDraw.Draw(im).text((64,64),t,font=f,fill=255,anchor='mm' if t.isdigit() else 'mm'); pon(i,np.array(im)/255.)
for i,t in enumerate('abcdefgh12345678'): letra(8+i,t)
# globo de texto: 9 partes
im=Image.new('L',(S*4,S*4),0); ImageDraw.Draw(im).rounded_rectangle((8,8,S*4-8,S*4-8),radius=150,fill=255); pon(24,np.array(im.resize((S,S),Image.LANCZOS))/255.); im=Image.new('L',(S*4,S*4),0); ImageDraw.Draw(im).polygon([(60,0),(450,0),(256,500)],fill=255); pon(25,np.array(im.resize((S,S),Image.LANCZOS))/255.); pon(26,np.ones((S,S)))
Image.fromarray(at).save(RES+'marcas.png',optimize=True)
w=Image.open('/home/claude/in_zip/textures/WoodFineDark004_COL_2K.jpeg').convert('RGB').resize((1024,1024),Image.LANCZOS); a=np.array(w).astype(float); m=a.mean((0,1)); a=(a-m)*1.35+m*np.array([1.32,1.22,1.12]); Image.fromarray(np.clip(a,0,255).astype(np.uint8)).save(RES+'madera.png',optimize=True)
for f in('brillo','marcas','madera','pelusa'): open(RES+f+'.png.mcmeta','w').write('{ "texture": { "blur": true, "clamp": true } }\n' if f!='pelusa' else '{ "texture": { "clamp": true } }\n')
