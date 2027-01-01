"""La armadura de singularita: el disenio que paso val_313, pixel por pixel, con los colores del mod. Las llamas del casco son cubitos sueltos."""
import os,struct; import numpy as np; from PIL import Image; from scipy.spatial.transform import Rotation as Ro
A='common/src/main/resources/assets/agujero_negro/'; CAB,CUE,BD,BI,PD,PI=range(6)
hx=lambda s:tuple(int(s[i:i+2],16) for i in(0,2,4))+(255,)
# 1-6 placas (oscuro a claro)  q,Q tela de brasa  B bronce  N negro  G,g,Y gema  W ojo  w raya del ojo  k borde rojizo
P={'.':(0,)*4,'1':hx('1f1b23'),'2':hx('2d2832'),'3':hx('3d3743'),'4':hx('504956'),'5':hx('6b6271'),'6':hx('938896'),'r':hx('33201c'),'q':hx('4a1d12'),'Q':hx('8a3312'),'E':hx('b8480f'),'B':hx('5a3718'),'b':hx('3f2612'),'N':hx('08070a'),'n':hx('121015'),'G':hx('8f3a0e'),'g':hx('6e2a0b'),'Y':hx('c06a24'),'W':hx('b9a692'),'w':hx('6b5f58'),'k':hx('5a1c0c')}
LUZ={'G':(255,128,24,255),'g':(232,84,10,255),'Y':(255,206,110,255),'W':(255,252,238,255),'w':(255,190,110,150),'E':(255,110,20,120),'Q':(230,70,10,70),'k':(255,80,10,90)}
CARAS={
 # casco: frente, costado (el frente esta a la derecha), atras, arriba
 'cF':'4N5444N4 444gG444 445GY445 4N4444N4 4WWNNWW4 4NNNNNN4 54NNNN45 54NNNN45'.replace('444gG444','444GY444').replace('445GY445','445gG445'),
 'cL':'NNNNNN55 NNNNNN45 NNNNN445 NNNN4454 NNNNN444 NNNNNN44 NNNNNNN4 NNNN4445','cB':'NNNNNNNN NNNnNNNN NNNNNnNN NnNNNNNN NNNNNNNN NNNN4NNN NN4454NN N444444N','cT':'NNNNNNNN NNNNNNNN NNNNNNNN NNNNNNNN NNNNNNNN NNN55NNN N444444N 4N5444N4','cA':'NNNNNNNN '*7+'4kkkkkk4',
 'uF':'34444443 66333366 33243233 34355333 53533535 36522453 24533542 b354453b B235532B BB6666BB BB5335BB 3b4444b3','uB':'34444443 44333344 35333353 33455433 34533543 24344342 23533532 b344443b b235532b BBB44BBB BBb33bBB 34b33b43',
 'uL':'3443 4334 3443 3343 4334 3353 2332 b33b bB3b BBBB BbbB 3bb3','mF':'4554 5664 4443 3343 2222 qQEQ qEQE 6qEq 6535 5643 4563 5444'.replace('5664','5W64'.replace('W','6')),'mL':'4544 4645 4343 3433 2322 qqQq qQqq 5qq5 5465 4546 4654 4445','mB':'4454 4564 3443 3343 2222 qQqq qqQq 5qq5 4554 5445 4544 4454','mT':'4554 5665 5665 4554','mA':'1221 2332 2332 1221',
 'pF':'63rr 654r 6543 554r 645r 5r6r rr5r rrrr r56r r56r 4563 5434','pL':'5345 4534 3453 4345 3534 r43r rrrr rrrr r43r r34r 4354 3434','pB':'454r 5443 4534 3443 354r r43r rrrr rrrr r45r r54r 4453 3434','pA':'1221 2112 2112 1221',
 'eF':'........ '*8+'B235532B BB6666BB BB5335BB rb4444br','eB':'........ '*8+'b235532b BBB44BBB BBb33bBB rbb33bbr','eL':'.... '*8+'bB3b BBBB BbbB rbbr',
}
def arr(k,esp=False): L=[l for l in CARAS[k].split()]; assert len({len(l) for l in L})==1,(k,[len(l) for l in L]); return [l[::-1] for l in L] if esp else L
at=np.zeros((64,128,4)); lz=at.copy(); pos={}; cur=[0,0,0]; rng=np.random.default_rng(6)
def mete(k,esp=False,f=None):
    c=(k,esp,f)
    if c in pos: return pos[c]
    L=arr(k,esp); h,w=len(L),len(L[0])
    if cur[0]+w>128: cur[0]=0; cur[1]+=cur[2]; cur[2]=0
    x,y=cur[0],cur[1]; cur[0]+=w; cur[2]=max(cur[2],h)
    for j in range(h):
        for i in range(w):
            p=np.array(P[L[j][i]],float); p[:3]*=1+(rng.random()-.5)*.07; at[y+j,x+i]=p; lz[y+j,x+i]=LUZ.get(L[j][i],(0,0,0,0))
    pos[c]=(x,y,w,h); return pos[c]
Q=[] # (ranura, parte, llama, 4 puntos en pixeles, 4 uv, normal)
def caja(ran,par,x0,y0,z0,x1,y1,z1,inf,F,L,B,T=None,D=None,r0=0,r1=None,llama=0,esp=False):
    """Caja del cuerpo. r0,r1: que filas se ven. Mira hacia -z y la y crece para abajo."""
    h=y1-y0; r1=h if r1 is None else r1; X0,X1,Z0,Z1=x0-inf,x1+inf,z0-inf,z1+inf; e=(h+2*inf)/h; Y0,Y1=y0-inf+r0*e,y0-inf+r1*e
    def cara(k,es,p,n,fil=True):
        x,y,w,hh=mete(k,es); v0,v1=(y+r0,y+r1) if fil else (y,y+hh); Q.append((ran,par,llama,np.array(p,float),np.array([(x,v0),(x+w,v0),(x+w,v1),(x,v1)],float)/[128,64],np.array(n,float)))
    cara(F,esp,[(X0,Y0,Z0),(X1,Y0,Z0),(X1,Y1,Z0),(X0,Y1,Z0)],(0,0,-1)); cara(B,not esp,[(X0,Y0,Z1),(X1,Y0,Z1),(X1,Y1,Z1),(X0,Y1,Z1)],(0,0,1))
    cara(L,True,[(X1,Y0,Z0),(X1,Y0,Z1),(X1,Y1,Z1),(X1,Y1,Z0)],(1,0,0)); cara(L,True,[(X0,Y0,Z0),(X0,Y0,Z1),(X0,Y1,Z1),(X0,Y1,Z0)],(-1,0,0))
    if T: cara(T,False,[(X0,Y0,Z1),(X1,Y0,Z1),(X1,Y0,Z0),(X0,Y0,Z0)],(0,-1,0),False)
    if D: cara(D,False,[(X0,Y1,Z1),(X1,Y1,Z1),(X1,Y1,Z0),(X0,Y1,Z0)],(0,1,0),False)
def cubo(ran,par,x,y,z,dx,dy,dz,col,llama=0):
    CARAS['_'+col]=col; u,v,_,_=mete('_'+col); uv=np.array([(u+.2,v+.2),(u+.8,v+.2),(u+.8,v+.8),(u+.2,v+.8)])/[128,64]; a,b=np.array([x,y,z],float),np.array([x+dx,y+dy,z+dz],float)
    for e in range(3):
        o=[i for i in range(3) if i!=e]
        for s,c in((-1,a),(1,b)):
            p=[]
            for i,j in((0,0),(1,0),(1,1),(0,1)): q=np.zeros(3); q[e]=c[e]; q[o[0]]=(a,b)[i][o[0]]; q[o[1]]=(a,b)[j][o[1]]; p.append(q)
            n=np.zeros(3); n[e]=s; Q.append((ran,par,llama,np.array(p),uv,n))
# ==== casco
g=.6; caja(0,CAB,-4,-8,-4,4,0,4,g,'cF','cL','cB','cT','cA'); e=9.2/8
for s in(-1,1): x=-4-g if s<0 else 4+g-e; cubo(0,CAB,x,-8-g-1.5,-4-g-.02,e,1.5+e,e,'5'); cubo(0,CAB,x,-8-g-1.5-.01,-4-g-.03,e,.35,e+.02,'6')
for x in(-3.1,1.2): cubo(0,CAB,x,-2.72,-4-g-.03,1.95,.28,.1,'w')
# las llamas, tal como estan en la imagen: filas de arriba a abajo, 16 de ancho
FUE=['......NN........','.......NNN......','....N..NNNN.....','...NN...NNN..N..','..NN...NNNNN.NN.','..NN...NNNNN..NN','...NNNNNNNNNN.NN','N..........NNN..','N..........NNN.N','.N.........NN.NN','.N............N.']
LAD=['....N...','...NN...','...NNN.N','.N.NNNNN','NN..NNNN','.NNNNNN.','..NNNNNN','....NNNN','....NNN.','.....NNN','......N.'] # de costado: adelante a la izquierda
def llama(G,f):
    for j,l in enumerate(G):
        for i,c in enumerate(l):
            if c!='.':
                punta=j==0 or G[j-1][i]=='.'; f(i,-14.6+j,'E' if punta and j<9 and (i*7+j*3)%3==0 else 'N')
CARAS['_f']='N'
llama(FUE,lambda i,y,c:cubo(0,CAB,i-8+(0 if 0 else 0),y,1.2,1,1,1,'N' if c=='N' else 'n',1)); llama(LAD,lambda i,y,c:cubo(0,CAB,-.5,y,i-1.2,1,1,1,'N' if c=='N' else 'n',1)); llama([l[::-1] for l in FUE[2:9]],lambda i,y,c:cubo(0,CAB,(i-8)*.82,y+3.2,4.5,.82,1,.8,'N',1))
# ==== pechera
caja(1,CUE,-4,0,-2,4,12,2,.42,'uF','uL','uB','mT','mA')
caja(1,BD,-3,-2,-2,1,10,2,.44,'mF','mL','mB','mT','mA'); caja(1,BI,-1,-2,-2,3,10,2,.44,'mF','mL','mB','mT','mA',esp=True)
# ==== grebas
caja(2,CUE,-4,0,-2,4,12,2,.34,'eF','eL','eB',None,'pA',8,12)
for p,es in((PD,False),(PI,True)): caja(2,p,-2,0,-2,2,12,2,.32,'pF','pL','pB','pA','pA',0,12,esp=es)
# ==== botas
for p,es in((PD,False),(PI,True)): caja(3,p,-2,0,-2,2,12,2,.46,'pF','pL','pB','pA','pA',7,12,esp=es)
os.makedirs(A+'textures/entity',exist_ok=True); im8=lambda a:Image.fromarray(a.clip(0,255).astype('uint8'))
# las puntas de las llamas, cuando esta prendida, tienen una brasa
x,y,_,_=pos[('_n',False,None)]; lz[y,x]=(255,104,18,215)
im8(at).save(A+'textures/entity/armadura.png',optimize=True); im8(lz).save(A+'textures/entity/armadura_luz.png',optimize=True)
with open(A+'modelos/armadura.bin','wb') as f:
    for s in range(4):
        q=[x for x in Q if x[0]==s]; f.write(struct.pack('>i',len(q))); print('pieza',s,len(q),'caras')
        for _,p,l,Pt,uv,n in q:
            if np.cross(Pt[1]-Pt[0],Pt[2]-Pt[0])@n<0: Pt,uv=Pt[::-1],uv[::-1] # siempre en el mismo sentido visto de afuera, si no la luz no se ve
            f.write(struct.pack('>bb3f',p,l,*n)); f.write(np.hstack([Pt/16,uv]).astype('>f4').tobytes())
# ---- dibujo para mirar y para los iconos
OR={CAB:(0,0,0),CUE:(0,0,0),BD:(-5,2,0),BI:(5,2,0),PD:(-1.9,12,0),PI:(1.9,12,0)}
def dib(ran,yaw,pit,S,caja,ss=2,on=True):
    S*=ss; im=np.zeros((S,S,4)); zb=np.full((S,S),1e9); R=Ro.from_euler('xy',[pit,yaw],degrees=True).as_matrix(); c=np.array(caja[0],float); k=S/caja[1]
    for s,p,l,Pt,uv,n in Q:
        if s not in ran: continue
        X=(Pt+OR[p]-c)@R.T; n=R@n; x,y=X[:,0]*-k+S/2,X[:,1]*k+S/2; z=X[:,2]-s*.001
        for t in((0,1,2),(0,2,3)):
            t=list(t); a=(x[t[1]]-x[t[0]])*(y[t[2]]-y[t[0]])-(x[t[2]]-x[t[0]])*(y[t[1]]-y[t[0]])
            if abs(a)<1e-9: continue
            x0,x1,y0,y1=[int(v) for v in(max(0,x[t].min()),min(S-1,x[t].max()+1),max(0,y[t].min()),min(S-1,y[t].max()+1))]
            if x1<x0 or y1<y0: continue
            gx,gy=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5); w1=((gx-x[t[0]])*(y[t[2]]-y[t[0]])-(x[t[2]]-x[t[0]])*(gy-y[t[0]]))/a; w2=((x[t[1]]-x[t[0]])*(gy-y[t[0]])-(gx-x[t[0]])*(y[t[1]]-y[t[0]]))/a; w0=1-w1-w2; d=w0*z[t[0]]+w1*z[t[1]]+w2*z[t[2]]; M=(w0>=0)&(w1>=0)&(w2>=0)&(d<zb[y0:y1+1,x0:x1+1])
            if not M.any(): continue
            U=w0[M][:,None]*uv[t[0]]+w1[M][:,None]*uv[t[1]]+w2[M][:,None]*uv[t[2]]; iy,ix=(U[:,1]*64).astype(int).clip(0,63),(U[:,0]*128).astype(int).clip(0,127); co=at[iy,ix]; v=co[:,3]>10; lu=.72+.36*max(0,n@np.array([.35,-.7,-.62])); cc=co[:,:3]*lu
            if on: a2=lz[iy,ix,3:]/255; cc=cc*(1-a2)+lz[iy,ix,:3]*a2
            q=np.zeros_like(M); q[M]=v; zb[y0:y1+1,x0:x1+1][q]=d[q]; im[y0:y1+1,x0:x1+1][q]=np.c_[cc[v],np.full(v.sum(),255)]
    a=im[...,3:]/255; f=lambda v:v.reshape(S//ss,ss,S//ss,ss,-1).mean((1,3)); al=f(a); return np.dstack([f(im[...,:3]*a)/np.maximum(al,1e-6),al*255])
if __name__=='__main__':
    T=[np.array(Image.alpha_composite(Image.new('RGBA',(560,620),(120,135,150,255)),im8(dib((0,1,2,3),y,8,620,((0,5,0),41),2,o)[:,30:590]))) for y,o in((-28,True),(90,True),(160,True),(-28,False))]; Image.fromarray(np.hstack(T)).convert('RGB').save('/tmp/arm.png')
    for n,s,y,p,c in(('casco_singularita',0,-28,10,((0,-7.2,0),19)),('pechera_singularita',1,-20,10,((0,5,0),19)),('grebas_singularita',2,-22,10,((0,16.2,0),18)),('botas_horizonte',3,-35,16,((0,21.5,0),12.5))):
        i=dib((s,),y,p,32,c,8); i[...,3]=np.where(i[...,3]>110,255,0); i[...,:3]=np.clip((i[...,:3]/255)**.85*262,0,255); im8(i).save(A+f'textures/item/{n}.png',optimize=True)
    a=Image.open('/tmp/arm.png'); r=Image.new('RGB',(a.width,a.height+264),(139,139,139)); r.paste(a,(0,0))
    for j,n in enumerate(('casco_singularita','pechera_singularita','grebas_singularita','botas_horizonte')): q=Image.open(A+f'textures/item/{n}.png').convert('RGBA').resize((256,256),0); r.paste(q,(j*264,a.height+4),q)
    r.save('/tmp/arm.png')
