import sys; import os;sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import struct,numpy as np
from fbxbin import leer
from PIL import Image
v,r=leer(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','modelo','pergamino.fbx'))
def g(n,k):return [c for c in n[2] if c[0]==k][0]
ob=[n for n in r if n[0]=='Objects'][0]
geo={c[1][0]:c for c in ob[2] if c[0]=='Geometry'}
def malla(i,R,T):
    c=geo[i];V=g(c,'Vertices')[1][0].reshape(-1,3)@R.T+T
    N=g(g(c,'LayerElementNormal'),'Normals')[1][0].reshape(-1,3)@R.T
    ix=g(c,'PolygonVertexIndex')[1][0].copy();ix[ix<0]=~ix[ix<0]
    L=g(c,'LayerElementUV');UV=g(L,'UV')[1][0].reshape(-1,2)[g(L,'UVIndex')[1][0]]
    return V[ix],N[ix],UV
a=np.radians(-87.65681272315476);Rx=np.array([[1,0,0],[0,np.cos(a),-np.sin(a)],[0,np.sin(a),np.cos(a)]])
papel=malla(2790923189360,Rx,np.array([0,0,2.3678324921023153]))
rollo=malla(2790923184752,np.eye(3),np.zeros(3))
P=np.concatenate([papel[0],rollo[0]]);N=np.concatenate([papel[1],rollo[1]]);UV=np.concatenate([papel[2],rollo[2]])
UV=UV-np.floor(UV.min(0)) if UV.min()<-1e-3 or UV.max()>1.001 else UV
if __name__=='__main__':
    print('papel',papel[0].min(0),papel[0].max(0));print('rollo',rollo[0].min(0),rollo[0].max(0));print('uv',UV.min(0),UV.max(0),papel[2].min(0),papel[2].max(0),rollo[2].min(0),rollo[2].max(0))
