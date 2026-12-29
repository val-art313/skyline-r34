"""Nami (modelo del usuario) al archivo del mod: misma forma, colores y ropa. Solo se aligera y se le ponen huesos."""
import sys; sys.path[:0]=['/home/claude','/home/claude/herr']; import lee5; from lee5 import *; import malla2 as M2; ss=M2.ss; R=M2.R; HU=M2.HU; H=M2.H
gira=lambda q: np.stack([-q[:,2],q[:,1],q[:,0]],1)
V=gira(V)*63.05+[0,58.45,0]; N=gira(N)
PV=dict(cadera=(0,69,2),torso=(0,78,2),pecho=(0,90,1.5),cabeza=(0,105.5,.8),gorroD=(-5,115,0),gorroI=(5,115,0),puntaD=(-6,110,0),puntaI=(6,110,0),pelo=(0,108,-2))
for s,l in(('D',-1),('I',1)): PV.update({'brazo'+s:(8.7*l,99.3,-1.5),'antebrazo'+s:(26.5*l,99,-1.8),'mano'+s:(38.5*l,99,-1.5),'muslo'+s:(6.2*l,67.5,2),'pierna'+s:(9*l,39.5,2.4),'pie'+s:(14*l,5,-.8)})
t=np.asarray(T).astype(float); c=t[(U[:,1]%1*(t.shape[0]-1)).astype(int),(U[:,0]%1*(t.shape[1]-1)).astype(int)]; sat=(c.max(1)-c.min(1))/(c.max(1)+1)
def pesos(v,naranja):
  W=np.zeros((len(v),len(HU))); X,Y,Z=v.T; ax=np.abs(X); pelo=(naranja&(Y>77)&((Z<1.2)|(Y>105)))|((Y>77)&(Z<-6.5)&(ax<16))
  pelo&=(ax<14.5)&~((ax>6.5)&(Y>92)&(Y<105)&(Z>-3.8)&(ax>7.5))
  a=ss(Y,73,82); b=ss(Y,85,95); g=np.where(pelo,ss(Y,86,106),np.where(Z>4,ss(Y,103.6,105.6),ss(Y,102.6,107)))
  W[:,0]=1-a; W[:,1]=a*(1-b); W[:,2]=a*b*(1-g); W[:,3]=np.where(pelo,g,a*b*g)
  W[pelo,0]=0; W[pelo,1]=((1-g)*(1-ss(Y,80,92))*.5)[pelo]; W[pelo,2]=(1-g-W[:,1])[pelo]
  br=ss(ax,7.3,12)*ss(Y,88,94)*~pelo; el=ss(ax,23.5,29.5); mu=ss(ax,37,40)
  for s,q in(('D',X<0),('I',X>=0)):
    for k in range(4): W[q,k]*=(1-br)[q]
    W[q,H['brazo'+s]]=(br*(1-el))[q]; W[q,H['antebrazo'+s]]=(br*el*(1-mu))[q]; W[q,H['mano'+s]]=(br*mu)[q]
  ce=67.5+.45*(Z-2); pi=ss(-(Y-ce),-5.5,5.5)*(Y<82)*~pelo; iz=np.where(Y<63,(X>0)*1.,ss(X,-1.7,1.7)); kn=ss(-Y,-45,-34); an=ss(-Y,-6.5,-3.5)
  for k in range(3): W[:,k]*=1-pi
  for s,l in(('D',1-iz),('I',iz)): W[:,H['muslo'+s]]=pi*l*(1-kn); W[:,H['pierna'+s]]=pi*l*kn*(1-an); W[:,H['pie'+s]]=pi*l*kn*an
  return W/W.sum(1,keepdims=True)
def junta(v,n,W,G_=5.0):  # las piernas vienen abiertas: se cierran girandolas en la cadera, los pies quedan planos
  o=v.copy(); on=n.copy(); piv=dict(PV)
  for s,l in(('D',-1),('I',1)):
    a=np.radians(-G_*l); M=np.array([[np.cos(a),-np.sin(a),0],[np.sin(a),np.cos(a),0],[0,0,1]]); c0=np.array(PV['muslo'+s]); w=W[:,[H[k+s] for k in('muslo','pierna')]].sum(1)[:,None]; wp=W[:,[H['pie'+s]]]
    pie=np.array(PV['pie'+s]); np2=M@(pie-c0)+c0; o+=w*((v-c0)@M.T+c0-v)+wp*(np2-pie); on+=w*(n@M.T-n); piv['pierna'+s]=tuple(M@(np.array(PV['pierna'+s])-c0)+c0); piv['pie'+s]=tuple(np2)
  return o,on/np.linalg.norm(on,axis=1,keepdims=True),piv
T.save(R+'textures/entity/companera.png',optimize=True); nar=(c[:,0]>120)&(sat>.62)&(c[:,1]<c[:,0]*.72)
import os
if 'simplificar' in sys.argv or not os.path.exists('/home/claude/n1.npz'):
  v,u,k,f=M2.simple(V,U,F,52000); np.savez('/home/claude/n1.npz',v=v,u=u,k=k,f=f); v2,u2,k2,f2=M2.simple(v,u,f,12000); np.savez('/home/claude/n2.npz',v=v2,u=u2,k=k[k2],f=f2)
suelo=None
for a,nom in(('n1','companera.bin'),('n2','companera_lejos.bin')):
  z=np.load(f'/home/claude/{a}.npz'); W=pesos(z['v'],nar[z['k']]); o,n,piv=junta(z['v'],N[z['k']],W); d=o[:,1].min()+4.6 if suelo is None else suelo; esc=126.1/(o[:,1].max()-o[:,1].min()) if suelo is None else esc; suelo=d
  aj=lambda q:(np.asarray(q)+[0,4.6-d,0])*esc-[0,4.6,0]
  M2.PV=[tuple(aj(piv[h])) for h in HU]; M2.pesos=lambda _,W=W:W; M2.escribe(nom,aj(o),n,z['u'],z['f'])
print({h:np.round(p,1).tolist() for h,p in zip(HU,M2.PV) if h in('musloI','piernaI','pieI','cabeza')},'escala',esc)
