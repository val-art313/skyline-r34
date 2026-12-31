# Pasa los dos modelos (glTF y FBX de Blockbench) a un formato simple para el mod.
# Todo queda con: derecha +x, arriba +y, punta del cano hacia -z. 1 unidad = 16 pixeles del modelo original.
import numpy as np,struct,sys,os
import modelo as A, rem as R
np.set_printoptions(precision=3,suppress=True,linewidth=160)
FPS=30
def m2q(m):
  m=m/np.linalg.norm(m,axis=0);t=np.trace(m)
  if t>0:s=np.sqrt(t+1)*2;q=[(m[2,1]-m[1,2])/s,(m[0,2]-m[2,0])/s,(m[1,0]-m[0,1])/s,s/4]
  else:
    i=int(np.argmax(np.diag(m)));j=(i+1)%3;k=(i+2)%3;s=np.sqrt(1+m[i,i]-m[j,j]-m[k,k])*2;q=[0]*4;q[i]=s/4;q[j]=(m[j,i]+m[i,j])/s;q[k]=(m[k,i]+m[i,k])/s;q[3]=(m[k,j]-m[j,k])/s
  return np.array(q)/np.linalg.norm(q)
def tr(M):
  s=np.linalg.norm(M[:3,:3],axis=0);e=float(np.median(s))
  if e<1e-3:return [*M[:3,3],0,0,0,1,0]
  return [*M[:3,3],*m2q(M[:3,:3]),e]
def quads(P,U):
  """junta de a dos triangulos"""
  o=[];i=0
  while i<len(P):
    a,u=P[i],U[i]
    if np.linalg.norm(np.cross(a[1]-a[0],a[2]-a[0]))<1e-7:i+=1;continue
    if i+1<len(P):
      b,v=P[i+1],U[i+1];ig=[(x,y) for x in range(3) for y in range(3) if np.allclose(a[x],b[y],atol=1e-5) and np.allclose(u[x],v[y],atol=1e-5)]
      na=np.cross(a[1]-a[0],a[2]-a[0]);nb=np.cross(b[1]-b[0],b[2]-b[0])
      if len(ig)==2 and np.linalg.norm(nb)>1e-7 and na@nb/np.linalg.norm(na)/np.linalg.norm(nb)>.9999:
        xs=[x for x,_ in ig];ys=[y for _,y in ig];x3=3-sum(xs);y3=3-sum(ys);# vertice suelto de b va entre los dos compartidos
        orden=[x3,(x3+1)%3,None,(x3+2)%3];o.append(([a[orden[0]],a[orden[1]],b[y3],a[orden[3]]],[u[orden[0]],u[orden[1]],v[y3],u[orden[3]]]));i+=2;continue
    o.append(([a[0],a[1],a[2],a[2]],[u[0],u[1],u[2],u[2]]));i+=1
  return o
def inv(M):return np.linalg.inv(M)
def arma(nombre,C,raiz,piezas,brazos,clips,glob,tris,esc=1):
  """glob(clip,t)->dict de matrices; raiz: cuerpo; piezas: nombre->hueso; brazos: nombre->(hueso, matriz local mano)"""
  K=np.eye(4);K[:3,:3]=C*esc;Ki=inv(K);G0=glob(None,0);cuerpo0=G0[raiz];b0i=inv(cuerpo0)
  out=open(nombre,'wb');w=lambda f,*a:out.write(struct.pack('>'+f,*a))
  def txt(s):e=s.encode();w('H',len(e));out.write(e)
  w('i',len(piezas));tot=0;info={}
  for n,hs in piezas.items():
    P,U=tris(hs);P=(P.reshape(-1,3)@(K@b0i)[:3,:3].T+(K@b0i)[:3,3]).reshape(-1,3,3);q=quads(P,U);txt(n);w('i',len(q));tot+=len(q);c=P.reshape(-1,3);info[n]=(c.min(0),c.max(0))
    for p,u in q:
      nn=np.cross(p[1]-p[0],p[2]-p[0]);nn=nn/np.linalg.norm(nn);w('3f',*nn)
      for a,b in zip(p,u):w('5f',*a,*b)
  nt=1+len(piezas)+len(brazos);w('i',len(brazos))
  for n in brazos:txt(n)
  w('i',len(clips));datos={}
  for n,(c,dur) in clips.items():
    N=max(1,int(round(dur*FPS)))+1;txt(n);w('f',dur);w('i',N);F=[]
    for k in range(N):
      G=glob(c,min(dur,k*dur/max(1,N-1)));B=G[raiz];Bi=inv(B);fila=[tr(K@B@Ki)]
      for pn,hs in piezas.items():h=hs[0];fila.append([0,0,0,0,0,0,1,1] if h==raiz else tr(K@Bi@G[h]@inv(G0[h])@cuerpo0@Ki))
      for bn,(h,L) in brazos.items():fila.append(tr(K@Bi@G[h]@L@Ki if esc==1 else K@Bi@G[h]@L@Ki))
      F.append(fila)
      for f in fila:w('8f',*f)
    datos[n]=np.array(F)
  out.close();print(nombre,'quads',tot,'bytes',os.path.getsize(nombre));[print('  ',k,*v) for k,v in info.items()]
  return datos,info
def rx(a):c,s=np.cos(a),np.sin(a);M=np.eye(4);M[1:3,1:3]=[[c,-s],[s,c]];return M
def ry(a):c,s=np.cos(a),np.sin(a);M=np.eye(4);M[0,0]=c;M[0,2]=s;M[2,0]=-s;M[2,2]=c;return M
def tl(*p):M=np.eye(4);M[:3,3]=p;return M
# --- AK-12: punta +z, arriba +y
def gA(c,t):
  return A.globales(A.locales(c,t))
G0A=gA(None,0)
def tA(hs):
  P,U,_=A.tris(G0A,lambda h:h in hs);return P,U
fin=lambda c:max(x[0][-1] for x in A.AN[c].values())
# el brazo de la plantilla sale del codo hacia +z; la mano queda en la otra punta. Ejes del brazo del mod: la mano mira a +z local de C
clA={'sacar':('pull_out',fin('pull_out')),'quieto':('idle',2),'recargar':('reload1',fin('reload1')),'recargar2':('reload',fin('reload')),'recargar3':('reload2',fin('reload2')),'mirar':('animation2',fin('animation2')),'correr':('animation',fin('animation'))}
CA=np.diag([-1,1,-1.])
largo={516:1.35,547:1.125}
dA,iA=arma('ak12.bin',CA,3,{'cuerpo':[3,131,460,501,504,550],'cerrojo':[114],'cargador':[520]},{'der':(547,tl(0,.0625,.75)),'izq':(516,tl(0,.0625,.75))},clA,gA,tA)
# --- Remington: punta -x, arriba +y
ID={R.mod[i]['name']:i for i in R.mod}
def gR(c,t):return {i:R.glob(i,c,t) for i in R.mod}
def tR(hs):
  hijos=lambda i:i in hs or (i in R.par and i not in PROPIOS and hijos(R.par[i]))
  P,U,_=R.tris(None,0,lambda i:hijos(i));return P,U
PROPIOS={ID[n] for n in('R','MR','bullet','bullet2','left','right')}
durR=lambda c:max(t[0][-1] for v in R.AN[c].values() for t in v.values())
print(list(R.AN))
clR={'sacar':('pull_out',durR('pull_out')),'quieto':('idle',4),'tiro':('shoot',durR('shoot')),'bomba':('load_out',durR('load_out')),'carga1':('start_reloading',durR('start_reloading')),'carga2':('reloading',durR('reloading')),'carga3':('keep_load',durR('keep_load')),'carga4':('finish_reloadding',durR('finish_reloadding')),'mirar':('show',durR('show')),'correr':('run',durR('run'))}
CR=np.array([[0,0,-1],[0,1,0],[1,0,0.]])
# mano: punta -x del cubo (local x=-106.25), centro y=-25
dR,iR=arma('escopeta.bin',CR,ID['Shotgun'],{'cuerpo':[ID['Shotgun']],'bomba':[ID['MR']],'compuerta':[ID['R']],'cartucho':[ID['bullet']],'cartucho2':[ID['bullet2']]},{'der':(ID['right'],tl(-106.25,0,0)),'izq':(ID['left'],tl(-106.25,0,0))},clR,gR,tR,.01)
for n,d in(('AK',dA),('REM',dR)):
  for c,f in d.items():print(n,c,f.shape,'cuerpo0',f[0,0].round(2),'fin',f[-1,0].round(2));
  q=d['quieto'][0];print('  manos',q[-2],q[-1])
