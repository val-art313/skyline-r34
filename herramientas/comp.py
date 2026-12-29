import sys;sys.path.insert(0,'/home/claude/tools')
from rat import *;from ras import *
from scipy.sparse import coo_matrix;from scipy.sparse.csgraph import connected_components
ms,hs=leer()
def comps(m):
    n=len(m['V']);a=[];b=[]
    for p in m['polis']:
        for i in range(len(p)):a.append(p[i]);b.append(p[(i+1)%len(p)])
    # une tambien vertices repetidos
    k={}
    for i,v in enumerate(np.round(m['V'],6)):
        j=k.setdefault(tuple(v),i);a.append(i);b.append(j)
    return connected_components(coo_matrix((np.ones(len(a)),(a,b)),(n,n)),False)
if __name__=='__main__':
    for nm in('Rat','Sword'):
        m=ms[nm];nc,l=comps(m);print(nm,nc)
        for c in range(nc):
            V=m['V'][l==c];print(c,len(V),V.min(0).round(3),V.max(0).round(3))
    m=ms['Rat'];nc,l=comps(m);T,U,N=tris(m);tc=l[[p[0] for p in m['polis']]]
    import colorsys
    pal=[np.array(colorsys.hsv_to_rgb((i*.381)%1,.8 if i%2 else .5,1-.25*(i%3)))*255 for i in range(nc)]
    tx=[Image.new('RGB',(2,2),tuple(int(x) for x in p)) for p in pal]
    ims=[ver(T,U,N,tc,tx,700,800,900,(0,.38,0),R) for R in(np.eye(3),rot('y',-90),rot('y',180),rot('x',-50))]
    hoja(ims,4).save('/home/claude/out/comp.png')
