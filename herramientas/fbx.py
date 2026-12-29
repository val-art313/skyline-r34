import struct,zlib,numpy as np
class N:
    def __init__(s,name,props,kids): s.name,s.p,s.k=name,props,kids
    def __getitem__(s,n):
        for c in s.k:
            if c.name==n: return c
    def all(s,n): return [c for c in s.k if c.name==n]
def load(path):
    b=open(path,'rb').read(); assert b[:18]==b'Kaydara FBX Binary'; ver=struct.unpack_from('<I',b,23)[0]
    big=ver>=7500; hs=25 if big else 13
    def prop(o):
        t=chr(b[o]);o+=1
        if t in 'YCIFDL':
            f={'Y':'<h','C':'<?','I':'<i','F':'<f','D':'<d','L':'<q'}[t]
            return struct.unpack_from(f,b,o)[0],o+struct.calcsize(f)
        if t in 'SR':
            l=struct.unpack_from('<I',b,o)[0];o+=4;d=b[o:o+l]
            return (d.decode('utf8','replace') if t=='S' else d),o+l
        n,e,c=struct.unpack_from('<III',b,o);o+=12
        dt={'f':'<f4','d':'<f8','l':'<i8','i':'<i4','b':'u1'}[t]
        raw=b[o:o+c] if e else b[o:o+n*np.dtype(dt).itemsize]
        return np.frombuffer(zlib.decompress(raw) if e else raw,dt),o+(c if e else len(raw))
    def node(o):
        if big: end,np_,pl=struct.unpack_from('<QQQ',b,o);nl=b[o+24];o+=25
        else: end,np_,pl=struct.unpack_from('<III',b,o);nl=b[o+12];o+=13
        if end==0: return None,o
        name=b[o:o+nl].decode();o+=nl;ps=[]
        for _ in range(np_): v,o=prop(o);ps.append(v)
        ks=[]
        while o<end:
            k,o=node(o)
            if k is None: break
            ks.append(k)
        return N(name,ps,ks),end
    o=27;top=[]
    while True:
        n,o=node(o)
        if n is None: break
        top.append(n)
    return N('root',[ver],top)
