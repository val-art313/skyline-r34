import json,base64,numpy as np,sys
sys.path.insert(0,'herramientas'); import leer_fbx as leer
F=np.diag([-1.,-1,1])
P=['Head','Body','Right Arm','Left Arm','Right Leg','Left Leg']; PIV=[(0,0,0),(0,0,0),(-5,2,0),(5,2,0),(-1.9,12,0),(1.9,12,0)]
def rot(e):
    x,y,z=np.radians(e);c,s=np.cos,np.sin
    return np.array([[c(z),-s(z),0],[s(z),c(z),0],[0,0,1]])@np.array([[c(y),0,s(y)],[0,1,0],[-s(y),0,c(y)]])@np.array([[1,0,0],[0,c(x),-s(x)],[0,s(x),c(x)]])
def euler(R): # ZYX
    y=np.arcsin(np.clip(-R[2,0],-1,1)); return np.degrees([np.arctan2(R[2,1],R[2,2]),y,np.arctan2(R[1,0],R[0,0])])
def qm(q):
    x,y,z,w=q/np.linalg.norm(q); return np.array([[1-2*(y*y+z*z),2*(x*y-w*z),2*(x*z+w*y)],[2*(x*y+w*z),1-2*(x*x+z*z),2*(y*z-w*x)],[2*(x*z-w*y),2*(y*z+w*x),1-2*(x*x+y*y)]])
def fbx():
    m,par,an=leer.fbx(); id={x['name']:i for i,x in m.items()}; out={}
    for l,c in an.items():
        dur=max(t[0][-1] for v in c.values() for t in v.values())
        def f(t,c=c):
            def loc(i):
                o=[]
                for k,q in(('T','Lcl Translation'),('R','Lcl Rotation')):
                    v=list(m[i][k]); a=c.get((i,q),{})
                    for j,x in enumerate('XYZ'):
                        if x in a: v[j]=np.interp(t,*a[x])
                    o.append(v)
                M=np.eye(4);M[:3,:3]=rot(o[1]);M[:3,3]=o[0];return M
            def W(i): return (W(par[i]) if i in par else np.eye(4))@loc(i)
            r=[]
            for k,n in enumerate(P):
                M=W(id[n])
                if 'Leg' in n: M=W(id['group' if n[0]=='R' else 'group2'])@np.array([[1,0,0,0],[0,1,0,75],[0,0,1,0],[0,0,0,1.]])
                r.append((F@M[:3,3]/6.25+[0,24,0],F@M[:3,:3]@F))
            return r
        out['s_'+l]=(dur,f)
    return out
def gltf(fn='/tmp/m1/source/model.gltf'):
    j=json.load(open(fn));b=base64.b64decode(j['buffers'][0]['uri'].split(',')[1])
    def acc(i):
        a=j['accessors'][i];v=j['bufferViews'][a['bufferView']];n={'SCALAR':1,'VEC3':3,'VEC4':4}[a['type']];return np.frombuffer(b,'<f4',a['count']*n,v.get('byteOffset',0)+a.get('byteOffset',0)).reshape(a['count'],n)
    nodes=[2,5,8,11,14,17];out={}
    for an in j['animations']:
        ch={(c['target']['node'],c['target']['path']):(acc(an['samplers'][c['sampler']]['input'])[:,0],acc(an['samplers'][c['sampler']]['output']),an['samplers'][c['sampler']].get('interpolation')) for c in an['channels']};dur=max(x[0][-1] for x in ch.values())
        def f(t,ch=ch):
            r=[]
            for n in nodes:
                T=np.array(j['nodes'][n].get('translation',[0,0,0]),float);q=np.array([0,0,0,1.])
                if (n,'translation') in ch: k,v,_=ch[n,'translation'];T=np.array([np.interp(t,k,v[:,i]) for i in range(3)])
                if (n,'rotation') in ch:
                    k,v,_=ch[n,'rotation'];v=v.copy()
                    for i in range(1,len(v)):
                        if v[i]@v[i-1]<0:v[i]*=-1
                    q=np.array([np.interp(t,k,v[:,i]) for i in range(4)])
                r.append((F@T*16+[0,24,0],F@qm(q)@F))
            return r
        out['g_'+an['name']]=(dur,f)
    return out
