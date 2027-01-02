import json,struct,sys,numpy as np
def abre(p):
    b=open(p,'rb').read(); n=struct.unpack('<I',b[12:16])[0]; j=json.loads(b[20:20+n]); o=20+n; bi=b[o+8:]; return j,bi
T={5120:'i1',5121:'u1',5122:'<i2',5123:'<u2',5125:'<u4',5126:'<f4'}; C={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4,'MAT4':16}
def acc(j,b,i):
    a=j['accessors'][i]; v=j['bufferViews'][a['bufferView']]; d=np.dtype(T[a['componentType']]); c=C[a['type']]; o=v.get('byteOffset',0)+a.get('byteOffset',0); s=v.get('byteStride',0) or d.itemsize*c
    r=np.ndarray((a['count'],c),d,b,o,(s,d.itemsize)).copy()
    if a.get('normalized'): r=r.astype('f4')/np.iinfo(d).max
    return r
if __name__=='__main__':
    j,b=abre(sys.argv[1]); print({k:len(v) for k,v in j.items() if isinstance(v,list)}); print(j['asset'])
    for i,n in enumerate(j['nodes']): print(i,n.get('name'),{k:(v if k!='children' else v) for k,v in n.items() if k not in('name','matrix','extras')})
    for i,m in enumerate(j['meshes']):
        for p in m['primitives']: a=j['accessors'][p['attributes']['POSITION']]; print('malla',i,m.get('name'),'mat',p.get('material'),list(p['attributes']),a['count'],a['min'],a['max'],'tri',j['accessors'][p['indices']]['count']//3,'targets',len(p.get('targets',[])))
    for i,m in enumerate(j.get('materials',[])): print(i,json.dumps(m)[:400])
    for i,m in enumerate(j.get('images',[])): print(i,m)
    print([ (s.get('name'),len(s['joints'])) for s in j.get('skins',[])],[a.get('name') for a in j.get('animations',[])])
