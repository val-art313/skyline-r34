import sys;sys.path.insert(0,'/home/claude/scr')
import re,base64,json,io,numpy as np,subprocess; from PIL import Image; from r3d import *
s=open('b/hotel.html',encoding='utf8').read(); i=s.find('const META='); M,_=json.JSONDecoder().raw_decode(s[i+11:]); TX={k:base64.b64decode(v) for k,v in re.findall(r'"(\w+)": "data:image/jpeg;base64,([^"]+)"',s[s.find('const TEX='):s.find('const LMAP')])}
VB=base64.b64decode(re.search('const VB="([^"]+)"',s).group(1));IB=np.frombuffer(base64.b64decode(re.search('const IB="([^"]+)"',s).group(1)),'<u4').astype(int)
LM=np.asarray(Image.open(io.BytesIO(base64.b64decode(re.search('const LMAP="data:image/png;base64,([^"]+)"',s).group(1)))).convert('L')).reshape(7,M['AH'],M['AW'])/255.
d=np.frombuffer(VB,np.dtype([('p','<u2',3),('_','<u2'),('n','i1',4),('u','<i2',2),('a','u1',4),('b','u1',4)])); lo=np.array(M['lo']);hi=np.array(M['hi']); P=lo+(hi-lo)*(d['p']/65535.);N=d['n'][:,:3]/127.;F4=d['n'][:,3];U=d['u']/32767.*(32767/2048.); A=np.concatenate([d['a'],d['b']],1)/255.; lmuv=np.frombuffer(VB,np.dtype([('x','V16'),('l','<u2',2),('y','V4')]))['l']/65535.
print(len(P),len(IB)//3,'F',np.unique(F4),{k:Image.open(io.BytesIO(v)).size for k,v in TX.items()})
usa=F4!=0; print('con mapa de luz',usa.sum()); 
sc=np.array(M['sc']); peso=np.array([.9,0,1.2,1.2,1.0,.8,0]) # sin sol
def luz(a): return sum(peso[k]*sc[k]*np.power(a[...,k]+1e-6,.86) for k in range(6))
q=np.stack([LM[k][np.clip((lmuv[:,1]*M['AH']).astype(int),0,M['AH']-1),np.clip((lmuv[:,0]*M['AW']).astype(int),0,M['AW']-1)] for k in range(7)],1)
cual=0

ESC=1.1565; O=np.array([-6.483,0,1.031])
TINT={'piso':('piso',(1,.9,.76)),'pared':('pared',(1,.93,.8)),'techo':('pared',(1.15,1.13,1.08)),'negro':(0,(.018,.018,.02)),'cuero':('sillon',(.035,.034,.034)),'puerta':('puerta',(.62,.47,.35)),'agua':('agua',(.8,.8,.8)),'espejo':(0,(.10,.12,.13)),'metal':(0,(.32,.31,.3)),'cortina':('sillon',(.47,.4,.31)),'base':('cama',(1,.97,.92)),'blanco':('cobija',(1.05,1.03,.99)),'cobija':('cobija',(1.12,1.07,.98)),'foco':(0,(.9,.85,.75)),'pantalla':('lamp',(1.1,1.05,1)),'madera':('madera',(.98,.94,.88)),'deco':('deco',(1,1,1)),'sillon':('sillon',(1,.98,.95)),'hoja':(0,(.3,.3,.3)),'ventana':(0,(.3,.3,.3)),'zocalo':(0,(.8,.76,.68)),'hojavidrio':(0,(.004,.005,.008)),'alm0':('sillon',(.066,.082,.078)),'alm1':('sillon',(.105,.062,.036)),'alm2':('cobija',(1.05,1.03,.99)),'alm3':('sillon',(.066,.082,.078)),'alm4':('sillon',(.105,.062,.036)),'alm5':('cobija',(1.05,1.03,.99))}
ORDEN=['blanca','piso','pared','sillon','puerta','agua','cama','cobija','lamp','madera','deco']
def qem(v,u,f,meta):
  inp=f'{len(v)} {len(f)} {meta}\n'+''.join('%.5f %.5f %.5f %.6f %.6f\n'%t for t in zip(*v.T.tolist(),*u.T.tolist()))+''.join('%d %d %d\n'%tuple(t) for t in f.tolist())
  o=subprocess.run(['/home/claude/scr/qem'],input=inp,capture_output=True,text=True,check=True).stdout.split('\n');a,b=map(int,o[0].split());q=np.array([l.split() for l in o[1:1+a]],float);return q[:,:3],q[:,3:5],q[:,5].astype(int),np.array([l.split() for l in o[1+a:1+a+b]],int)
Lv=luz(A); sal={k:[] for k in ORDEN}
for k,(a,n) in M['rng'].items():
  if k=='vidrio': continue
  ix=IB[a:a+n]; un,f=np.unique(ix,return_inverse=True); f=f.reshape(-1,3); t,c=TINT[k]
  if k in('piso','techo') or k=='pared':
    big=F4[un][f].min(1)!=0; q=f[big]; vs=P[un];us=U[un];lm=lmuv[un];ns=N[un]; T=[(vs[i],us[i],lm[i],ns[i]) for i in q]
    while True:
      nn=[];ch=False
      for v,u,l,nr in T:
        e=[np.linalg.norm(v[(j+1)%3]-v[j]) for j in range(3)]; j=int(np.argmax(e))
        if e[j]<.55: nn.append((v,u,l,nr)); continue
        ch=True; a1,b1,c1=j,(j+1)%3,(j+2)%3; md=lambda z:(z[a1]+z[b1])/2
        for (p0,p1) in((a1,None),(None,b1)):
          g=lambda z:np.stack([z[a1] if p0 is not None else md(z), md(z) if p0 is not None else z[b1], z[c1]]); nn.append((g(v),g(u),g(l),g(nr)))
      T=nn
      if not ch: break
    v=np.concatenate([x[0] for x in T]);u=np.concatenate([x[1] for x in T]);l=np.concatenate([x[2] for x in T]);nr=np.concatenate([x[3] for x in T]); cen=np.repeat(np.array([x[2].mean(0) for x in T]),3,0); l=l*.94+cen*.06
    px=np.clip((l*[M['AW'],M['AH']]).astype(int),0,[M['AW']-1,M['AH']-1]); q8=np.stack([LM[j][px[:,1],px[:,0]] for j in range(7)],1); sal[t].append((v,u,nr,luz(q8),c,np.arange(len(v)).reshape(-1,3))); print(k,len(v)//3,luz(q8).mean())
    f=f[~big]
    if not len(f): continue
  meta=max(12,int(len(f)*(.10 if len(f)>9000 else .16))); 
  if k in('agua',): meta=700
  v,u,kk,g=qem(P[un],U[un],f,meta) if len(f)>60 else (P[un],U[un],np.arange(len(un)),f)
  sal[t or 'blanca'].append((v,u*(.5 if k=='agua' else 1),N[un][kk],Lv[un][kk],c,g)); print(k,len(f),'->',len(g))
import struct
o=open('hotel/cuarto.bin','wb'); o.write(struct.pack('>i',len(ORDEN))); R=[];tot=0
for ti,t in enumerate(ORDEN):
  V=[];UU=[];NN=[];CC=[];G=[];b=0
  for v,u,n,l,c,g in sal[t]:
    c=np.clip(np.array(c),0,1.2)**(1/2.2); L=np.clip(l/1.15,0,1.5); L=np.clip(.30+.75*(L/(1+.35*L)),0,1); V.append(v);UU.append(u);NN.append(n);CC.append(np.clip(L[:,None]*c,0,1)*255);G.append(g+b);b+=len(v)
  V=(np.concatenate(V)-O)*ESC;UU=np.concatenate(UU);NN=np.concatenate(NN);CC=np.concatenate(CC);G=np.concatenate(G); NN/=np.maximum(np.linalg.norm(NN,axis=1,keepdims=True),1e-6)
  # pares de triangulos a cuadrilateros
  E={};us=np.zeros(len(G),bool);Q=[];fn=np.cross(V[G[:,1]]-V[G[:,0]],V[G[:,2]]-V[G[:,0]]);fn/=np.maximum(np.linalg.norm(fn,axis=1,keepdims=True),1e-9)
  for i,x in enumerate(G.tolist()):
    for j in range(3): E.setdefault((x[j],x[(j+1)%3]),i)
  for i,x in enumerate(G.tolist()):
    if us[i]: continue
    us[i]=True;hecho=False
    for j in range(3):
      h=E.get((x[(j+1)%3],x[j]))
      if h is not None and not us[h] and fn[h]@fn[i]>.995:
        d=[z for z in G[h].tolist() if z not in(x[j],x[(j+1)%3])]
        if len(d)==1: us[h]=True;Q.append([x[j],d[0],x[(j+1)%3],x[(j+2)%3]]);hecho=True;break
    if not hecho: Q.append(x+[x[2]])
  Q=np.array(Q);tot+=len(Q); assert len(V)<65536
  o.write(struct.pack('>ii',len(V),len(Q))); dt=np.zeros(len(V),np.dtype([('p','>i2',3),('n','i1',3),('u','>f4',2),('c','u1',3)])); dt['p']=np.round(V*2000);dt['n']=np.round(NN*127);dt['u']=UU;dt['c']=CC; o.write(dt.tobytes());o.write(Q.astype('>u2').tobytes()); R.append((V,NN,UU,CC,G,ti))
  im=Image.new('RGB',(16,16),(255,255,255)) if t=='blanca' else Image.open(io.BytesIO(TX[t])).convert('RGB').resize((512,512),Image.LANCZOS); im.save('hotel/%s.png'%t)
o.close(); print('cuadrilateros',tot)
T=np.stack([np.asarray(Image.open('hotel/%s.png'%t).convert('RGBA').resize((512,512))) for t in ORDEN]); 
import r3d
def ver(eye,at,W=900,H=560,fov=70):
  im=None
  bV=np.concatenate([r[0] for r in R]);bU=np.concatenate([r[2] for r in R]);off=np.cumsum([0]+[len(r[0]) for r in R]);F=np.concatenate([r[4]+off[i] for i,r in enumerate(R)]);TI=np.concatenate([np.full(len(r[4]),r[5]) for r in R]);C=np.concatenate([r[3] for r in R])/255.
  e=np.array(eye,float);f=np.array(at,float)-e;f/=np.linalg.norm(f);r=np.cross(f,[0,1,0]);r/=np.linalg.norm(r);u=np.cross(r,f);q=bV-e;s=H/2/np.tan(np.radians(fov/2));Z=q@f;z=np.where(np.abs(Z)<1e-6,1e-6,Z);PP=np.stack([W/2+q@r/z*s,H/2-q@u/z*s,Z],1); ch=[ras(PP,bU.astype(float),C[:,k],F.astype(np.int64),TI.astype(np.int64),T,W,H,np.zeros(3))[0][...,k] for k in range(3)]; return np.stack(ch,-1)
Image.fromarray(np.hstack([ver((.6,1.75,3.1),(12,1.1,3.2)),ver((12.6,1.75,5.2),(2,1.0,1.5))]).astype('u1')).save('v_hotel.png')
# que celdas ocupan los muebles: se miran las caras de arriba
occ=np.zeros((13,6,2)); al=np.zeros((13,6))
for V,NN,UU,CC,G,ti in R:
  if ORDEN[ti] in('piso','pared','agua','puerta'): continue
  t=V[G]; ar=np.linalg.norm(np.cross(t[:,1]-t[:,0],t[:,2]-t[:,0]),axis=1)
  for k in range(len(G)):
    m=max(1,int(ar[k]/.004)); w=np.random.default_rng(k).dirichlet((1,1,1),min(m,400)); q=w@t[k]
    for x,y,z in q:
      a,c=int(x),int(z)
      if 0<=a<13 and 0<=c<6 and .25<y<1.9: occ[a,c,0]+= .1<=x-a<=.9 and .1<=z-c<=.9; al[a,c]=max(al[a,c],y)
print('z ->'); 
for x in range(13): print(x,' '.join('%5d/%.1f'%(occ[x,z,0],al[x,z]) for z in range(6)))
