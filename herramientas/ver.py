import sys,subprocess,numpy as np;sys.path.insert(0,'/home/claude/work')
from ras import raster,rot;from PIL import Image
def main(sal,niv,poses,tam=520,esc=170,vuelo=False):
    subprocess.run('mkdir -p /tmp/c && javac -d /tmp/c common/src/main/java/alas/core/*.java herramientas/Volcar.java && java -cp /tmp/c:common/src/main/resources Volcar /tmp/p.bin %s %s'%(niv,' '.join(poses)),shell=True,check=True,stderr=subprocess.DEVNULL)
    D=np.fromfile('/tmp/p.bin','>f4').reshape(len(poses),-1,4,6).astype(float);T=np.array(Image.open('common/src/main/resources/assets/alas_de_angel/textures/alas/alas.png')).astype(float);piel=np.full((4,4,4),255.);piel[...,:3]=(70,100,150)
    cajas=[(-4,-8,-4,8,8,8),(-4,0,-2,8,12,4),(-8,0,-2,4,12,4),(4,0,-2,4,12,4),(-4,12,-2,4,12,4),(0,12,-2,4,12,4)];B=[]
    for x,y,z,w,h,d in cajas:
        c=np.array([[x+w*i,y+h*j,z+d*k] for i in(0,1) for j in(0,1) for k in(0,1)])/16
        for q in([0,1,3,2],[4,5,7,6],[0,1,5,4],[2,3,7,6],[0,2,6,4],[1,3,7,5]):B+=[c[[q[0],q[1],q[2]]],c[[q[0],q[2],q[3]]]]
    B=np.array(B)
    R=[rot('y',180),rot('y',180-38)@np.eye(3),rot('y',90)] if not vuelo else [rot('x',90),rot('x',25)@rot('y',180),rot('x',55)@rot('y',140)]
    o=Image.new('RGB',(tam*3,tam*len(poses)))
    for i,d in enumerate(D):
        p=d[:,:,:3].copy();p[:,:,1]+=.1875;p[:,:,2]+=.125+.02
        t=np.concatenate([p[:,[0,1,2]],p[:,[0,2,3]]]);uv=d[:,:,3:5].copy();uv[:,:,1]=1-uv[:,:,1];u=np.concatenate([uv[:,[0,1,2]],uv[:,[0,2,3]]])
        t=np.concatenate([t,B])*[1,-1,-1];u=np.concatenate([u,np.zeros((len(B),3,2))]);ti=np.r_[np.zeros(len(t)-len(B),int),np.ones(len(B),int)]
        for j,r in enumerate(R):o.paste(raster(t,u,ti,[T,piel],tam,tam,esc,np.array([0,-.55,-.2]),r).convert('RGB'),(j*tam,i*tam))
    o.save(sal)
if __name__=='__main__':
    a=sys.argv;main(a[1],a[2],a[4:],vuelo=a[3]=='v')
