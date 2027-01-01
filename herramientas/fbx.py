"""Lector chico de FBX binario."""
import struct,zlib,numpy as np
class N:
    def __init__(s,n,p,h): s.n,s.p,s.h=n,p,h
    def g(s,*c):
        x=s
        for k in c:
            x=next((q for q in x.h if q.n==k),None)
            if x is None: return None
        return x
    def all(s,k): return [q for q in s.h if q.n==k]
def leer(f):
    b=open(f,'rb').read(); assert b[:18]==b'Kaydara FBX Binary',b[:40]; v=struct.unpack_from('<I',b,23)[0]; big=v>=7500; H='<QQQB' if big else '<IIIB'; hs=struct.calcsize(H)
    def prop(o):
        t=chr(b[o]); o+=1
        if t in 'YCIFDL': F={'Y':'h','C':'b','I':'i','F':'f','D':'d','L':'q'}[t]; return struct.unpack_from('<'+F,b,o)[0],o+struct.calcsize(F)
        if t in 'SR': n=struct.unpack_from('<I',b,o)[0]; d=b[o+4:o+4+n]; return (d.decode('utf8','replace') if t=='S' else d),o+4+n
        n,e,c=struct.unpack_from('<III',b,o); d=b[o+12:o+12+c]; d=zlib.decompress(d) if e else d; return np.frombuffer(d,{'f':'<f4','d':'<f8','l':'<i8','i':'<i4','b':'i1'}[t],n),o+12+c
    def nodo(o):
        end,np_,pl,nl=struct.unpack_from(H,b,o)
        if end==0: return None,o+hs
        n=b[o+hs:o+hs+nl].decode(); o+=hs+nl; P=[]
        for _ in range(np_): x,o=prop(o); P.append(x)
        h=[]
        while o<end:
            x,o=nodo(o)
            if x is None: break
            h.append(x)
        return N(n,P,h),end
    o=27; h=[]
    while o<len(b)-200:
        x,o=nodo(o)
        if x is None: break
        h.append(x)
    return N('',[],h),v
