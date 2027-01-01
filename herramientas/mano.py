import re,sys,numpy as np
from PIL import Image,ImageDraw
src=open('common/src/main/java/cuerpovivo/nucleo/Manos.java').read()
def nums(b): return [[float(x.strip().rstrip('F')) for x in r.split(',')] for r in re.findall(r'\{([^{}]+)\}',b)]
G={m[1]:nums(m[2]) for m in re.finditer(r'G\[(\w+)\] = new float\[\]\[\](\{.*?\}\});',src)}
T=[nums(l) for l in src[src.index('T = {null'):src.index('/** @param lado')].split('\n')[1:] if '{{' in l]
def curva(t,x,vuelta):
    n=len(t);a=np.array(t)
    if not vuelta:
        if x<=a[0,0]:return a[0,1:]
        if x>=a[-1,0]:return a[-1,1:]
    i=max(k for k in range(n) if a[k,0]<=x)
    def g(k): 
        if vuelta: q=a[k%n].copy();q[0]+=k//n;return q
        return a[min(max(k,0),n-1)]
    p0,p1,p2,p3=g(i-1),g(i),g(i+1),g(i+2);h=p2[0]-p1[0];u=(x-p1[0])/h
    m1=(p2-p0)/max(p2[0]-p0[0],1e-6)*h;m2=(p3-p1)/max(p3[0]-p1[0],1e-6)*h
    for c in range(1,10):
        if (p1[c]-p0[c])*(p2[c]-p1[c])<=0:m1[c]=0
        if (p2[c]-p1[c])*(p3[c]-p2[c])<=0:m2[c]=0
    return ((2*u**3-3*u*u+1)*p1+(u**3-2*u*u+u)*m1+(-2*u**3+3*u*u)*p2+(u**3-u*u)*m2)[1:]
def tr(x,y,z):M=np.eye(4);M[:3,3]=x,y,z;return M
def R(e,ax):
    c,s=np.cos(np.radians(e)),np.sin(np.radians(e));M=np.eye(4);i,j={'x':(1,2),'y':(2,0),'z':(0,1)}[ax];M[i,i]=M[j,j]=c;M[i,j]=-s;M[j,i]=s;return M
def mano(q): return tr(*q[:3])@tr(.5,-.8,.2)@R(q[4],'y')@R(q[3],'x')@R(q[5],'z')@tr(-.5,.8,-.2)@tr(.56,-.52,-.72)@R(q[7],'y')@R(q[6],'x')@R(q[8],'z')@tr(-.56,.52,.72)
def caja(a,b):
    v=np.array([[x,y,z,1] for x in(a[0],b[0]) for y in(a[1],b[1]) for z in(a[2],b[2])]);return v,[(0,1,3,2),(4,5,7,6),(0,1,5,4),(2,3,7,6),(0,2,6,4),(1,3,7,5)]
sw=Image.new('L',(1,1))
def objeto(que):
    if que=='mano':
        M=tr(.64,-.6,-.72)@R(45,'y')@tr(-1,3.6,3.5)@R(120,'z')@R(200,'x')@R(-135,'y')@tr(5.6,0,0)@tr(-5/16,2/16,0)
        o=[]
        for a,b,c in(((-3,-2,-2),(1,5,2),(190,40,30)),((-3,5,-2),(1,10,2),(215,130,95))):
            v,f=caja(np.array(a)/16,np.array(b)/16);o.append((v@M.T,f,c))
        return o
    M=tr(.56,-.52,-.72)@tr(1.13/16,3.2/16,1.13/16)@R(-90,'y')@R(25,'z')@np.diag([.68,.68,.68,1])@tr(-.5,-.5,-.5)
    D=R(-45,'z');o=[] # a lo largo de la diagonal
    def b(l0,l1,w,c,w0=None):
        v,f=caja((-(w if w0 is None else w0)/16,l0/16,7.5/16),(w/16,l1/16,8.5/16));o.append((v@D.T@M.T,f,c))
    if que=='espada': b(0,6,1,(120,80,40));b(6,7.5,4,(20,90,80));b(7.5,22,1.6,(60,200,180))
    else: b(0,20,1,(120,80,40));b(14,17,7,(150,150,150));
    return o
W,H=320,180
def dibuja(q,que,fondo=True):
    S=2;im=Image.new('RGB',(W*S,H*S),(125,165,110));d=ImageDraw.Draw(im);d.rectangle((0,0,W*S,H*S*.48),fill=(150,190,250));k=H*S/2/np.tan(np.radians(35));P=[]
    Q=mano(q)
    for v,f,c in objeto(que):
        u=v@Q.T
        for n,i in enumerate(f):
            p=u[list(i)][:,:3];r=[]
            for a in range(4):
                A,B=p[a],p[(a+1)%4]
                if A[2]<-.05:r.append(A)
                if (A[2]<-.05)!=(B[2]<-.05):r.append(A+(B-A)*((-.05-A[2])/(B[2]-A[2])))
            if len(r)>2:P.append((np.mean([x[2] for x in r]),[(W*S/2-x[0]/x[2]*k,H*S/2+x[1]/x[2]*k) for x in r],tuple(int(y*(.6+.13*(n//2+n%2))) for y in c)))
    for z,p,c in sorted(P,key=lambda x:x[0]):d.polygon(p,fill=c)
    d.line((W*S/2-8,H*S/2,W*S/2+8,H*S/2),fill=(255,255,255));d.rectangle((W*S*.285,H*S*.9,W*S*.715,H*S),outline=(40,40,40))
    return im.resize((W,H))
def hoja(out,filas,n=10):
    im=Image.new('RGB',(W*n//1,H*len(filas)))
    for j,(nom,que,vuelta) in enumerate(filas):
        t=T[nom] if isinstance(nom,int) else G[nom]
        for i in range(n):
            x=(i/n if vuelta else t[-1][0]*i/(n-1));c=dibuja(curva(t,x,vuelta),que);ImageDraw.Draw(c).text((4,4),f'{nom} {x:.1f}',fill=(0,0,0));im.paste(c,(i*W,j*H))
    im.save(out)
if __name__=='__main__':
    hoja(sys.argv[1],[('DIRECTO','mano',0),('CRUZADO','mano',0),('GANCHO','mano',0),('TAJO','espada',0),('REVES','espada',0),('HACHAZO','pico',0),('BARRIDO','espada',0),('ESTOCADA','espada',0),(0,'pico',1),(1,'pico',1),(3,'pico',1),(4,'mano',1)],10)
