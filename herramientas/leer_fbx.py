import re,json,numpy as np
K=46186158000.
def fbx(fn='/tmp/m2/source/Steve.fbx'):
    s=open(fn,encoding='latin1').read(); model={};order=[]
    for m in re.finditer(r'\n\tModel: (\d+), "Model::([^"]*)".*?\n\t}',s,re.S):
        b=m.group(0); g=lambda k,d:[float(x) for x in (re.search(r'"%s",[^\n]*"A",([-\d.e,]+)'%k,b) or [0,d])[1].split(',')]
        model[m[1]]=dict(name=m[2],T=g('Lcl Translation','0,0,0'),R=g('Lcl Rotation','0,0,0'),S=g('Lcl Scaling','1,1,1'),order=re.search(r'"RotationOrder"[^\n]*,(\d)',b))
    cur={}
    for m in re.finditer(r'\n\tAnimationCurve: (\d+),.*?KeyTime: \*\d+ {\s*a: ([-\d,]+)\s*}.*?KeyValueFloat: \*\d+ {\s*a: ([-\d.e,]+)\s*}',s,re.S): cur[m[1]]=(np.array([float(x)/K for x in m[2].split(',')]),np.array([float(x) for x in m[3].split(',')]))
    lay=dict(re.findall(r'\n\tAnimationLayer: (\d+), "AnimLayer::([^"]*)"',s))
    par={};cc={};nl={};nm={}
    for t,a,b,_,p in re.findall(r'C: "(O[OP])",(\d+),(\d+)(, "([^"]*)")?',s):
        if t=='OO' and a in model and b in model: par[a]=b
        if t=='OO' and b in lay: nl[a]=lay[b]
        if t=='OP' and b in model: nm[a]=(b,p)
        if t=='OP' and a in cur: cc.setdefault(b,{})[p[-1]]=cur[a]
    an={}
    for n,l in nl.items():
        if n in nm: an.setdefault(l,{})[nm[n]]=cc.get(n,{})
    return model,par,an
if __name__=='__main__':
    m,p,a=fbx()
    for i,x in m.items(): print(x['name'],'<-',m[p[i]]['name'] if i in p else '-',x['T'],x['R'],x['S'],x['order'] and x['order'][1])
    for l,c in a.items():
        print('==',l,'dur',max(t[0][-1] for v in c.values() for t in v.values()))
        for (b,q),v in c.items(): print('  ',m[b]['name'],q,{k:(len(t[1]),round(t[1].min(),1),round(t[1].max(),1)) for k,t in v.items()})
