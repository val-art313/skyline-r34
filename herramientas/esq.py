import numpy as np, fbx
from scipy.spatial.transform import Rotation as Ro
TK=46186158000
def props(m): p=m.g('Properties70'); return {} if p is None else {x.p[0]:np.array(x.p[4:7],float) for x in p.h if x.p[0].startswith('Lcl') or x.p[0] in('PreRotation','PostRotation')}
def M(t,r,s,pre=None):
    A=np.eye(4); R=Ro.from_euler('xyz',r,degrees=True).as_matrix()
    if pre is not None: R=Ro.from_euler('xyz',pre,degrees=True).as_matrix()@R
    A[:3,:3]=R*s; A[:3,3]=t; return A
class Esq:
    def __init__(s,r):
        O=r.g('Objects'); C=r.g('Connections').all('C'); s.mod={x.p[0]:x for x in O.all('Model')}; s.nom={k:v.p[1].split('\0')[0] for k,v in s.mod.items()}; s.pro={k:props(v) for k,v in s.mod.items()}; s.pad={}; s.cur={}
        cn={x.p[0]:x for x in O.all('AnimationCurveNode')}; cu={x.p[0]:x for x in O.all('AnimationCurve')}; cl={x.p[0]:x for x in O.all('Deformer') if x.p[2]=='Cluster'}; s.clu=[]; cm={}; de={}
        for c in C:
            a,b=c.p[1],c.p[2]
            if a in s.mod and b in s.mod: s.pad[a]=b
            if a in s.mod and b in cl: cm[b]=a
            if c.p[0]=='OP' and a in cn and b in s.mod: de[a]=(b,c.p[3])
        for c in C:
            if c.p[0]=='OP' and c.p[1] in cu and c.p[2] in de: k=cu[c.p[1]]; s.cur[de[c.p[2]]+('XYZ'.index(c.p[3][-1]),)]=(k.g('KeyTime').p[0]/TK,np.array(k.g('KeyValueFloat').p[0]))
        for k,x in cl.items():
            if x.g('Indexes') is not None: s.clu.append((cm[k],x.g('Indexes').p[0],x.g('Weights').p[0],x.g('Transform').p[0].reshape(4,4).T,x.g('TransformLink').p[0].reshape(4,4).T))
    def loc(s,k,t):
        p=s.pro[k]; v=[p.get('Lcl '+n,np.full(3,d)).copy() for n,d in(('Translation',0.),('Rotation',0.),('Scaling',1.))]
        for j,n in enumerate(('Lcl Translation','Lcl Rotation','Lcl Scaling')):
            for a in range(3):
                q=s.cur.get((k,n,a)); 
                if q is not None and t is not None: v[j][a]=np.interp(t,*q)
        return M(*v,p.get('PreRotation'))
    def glo(s,k,t): A=s.loc(k,t); return s.glo(s.pad[k],t)@A if k in s.pad else A
    def piel(s,V,t): # matrices por cluster
        return [s.glo(b,t)@T for b,_,_,T,L in s.clu]
