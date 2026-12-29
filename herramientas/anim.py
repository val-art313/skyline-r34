import sys,struct,subprocess;sys.path.insert(0,'/home/claude/tools')
from leer import *;from ras import *
X='/home/claude/mod/common/src/main/resources/';T_=X+'assets/clown_stand/textures/stand/'
def compila():
    subprocess.run('cd /home/claude/mod && rm -rf /tmp/c && mkdir -p /tmp/c && javac -d /tmp/c common/src/main/java/clown/core/*.java herramientas/Volcar.java 2>&1 | grep -v Picked',shell=True)
def cuadros(q):
    subprocess.run(['java','-cp','/tmp/c:'+X,'Volcar','/tmp/p.bin']+q,check=True,stderr=subprocess.DEVNULL);b=open('/tmp/p.bin','rb').read();o=0;R=[];c=[]
    while o<len(b):
        n=struct.unpack_from('>H',b,o)[0];s=b[o+2:o+2+n].decode();o+=2+n
        if s=='fin':R.append(c);c=[];continue
        k=struct.unpack_from('>i',b,o)[0];c.append((s,np.frombuffer(b,'>f4',k,o+4).reshape(-1,6).astype(float)));o+=4+k*4
    return R
def dibuja(q,sal,cols,W=420,H=420,esc=150,cen=(0,1,0),R=None,solo=None,texto=True):
    M=leer();tx=[Image.open(T_+n+'.png') for n in('rata','caja','ojo','luz')];ims=[]
    for nom,c in zip(q,cuadros(q)):
        T=[];U=[];N=[];I=[]
        for s,p in c:
            for g,ix in M[s].g.items():
                if s=='rata' and ((g=='ojo')!=nom.startswith('sombrero') and not(nom.startswith('sombrero') and g.startswith('gorro'))):continue
                if g=='halo':continue
                t=tris(ix);RR=rot('x',14)@rot('y',28) if R is None else R
                if g.endswith('_borde'):
                    z=p[t][:,:,:3]@RR.T;t=t[(z[:,1,0]-z[:,0,0])*(z[:,2,1]-z[:,0,1])-(z[:,1,1]-z[:,0,1])*(z[:,2,0]-z[:,0,0])>0]
                T.append(p[t][:,:,:3]);N.append(p[t][:,:,3:]);U.append(M[s].U[t]);I+=[2 if g=='ojo' else 3 if s=='luz' else 1 if g.startswith('todo') else 0]*len(t)
        s=2.6;T.append(np.array([[[-s,0,-s],[-s,0,s],[s,0,s]],[[-s,0,-s],[s,0,s],[s,0,-s]]])-[0,.02,0]);N.append(np.tile([0,1.,0],(2,3,1)));U.append(np.zeros((2,3,2))+.02);I+=[4,4]
        im=ver(np.concatenate(T),np.concatenate(U),np.concatenate(N),I,tx+[Image.new('RGB',(2,2),(105,150,85))],W,H,esc,cen,rot('x',14)@rot('y',28) if R is None else R)
        if texto:ImageDraw_(im,nom)
        ims.append(im)
    hoja(ims,cols).save(sal)
from PIL import ImageDraw
def ImageDraw_(im,t):ImageDraw.Draw(im).text((6,4),t,fill=(255,255,255))
if __name__=='__main__':compila();a=sys.argv;dibuja(a[4:],a[1],int(a[2]),esc=float(a[3]))
