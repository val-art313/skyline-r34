import struct,zlib,sys,numpy as np
def leer(fn):
    d=open(fn,'rb').read(); ver=struct.unpack_from('<I',d,23)[0]; big=ver>=7500
    def prop(o):
        t=chr(d[o]);o+=1
        if t in 'YCIFDL':
            f={'Y':'<h','C':'<b','I':'<i','F':'<f','D':'<d','L':'<q'}[t];return struct.unpack_from(f,d,o)[0],o+struct.calcsize(f)
        if t in 'SR':
            n=struct.unpack_from('<I',d,o)[0];return d[o+4:o+4+n],o+4+n
        n,e,c=struct.unpack_from('<III',d,o);o+=12;b=d[o:o+c]
        if e:b=zlib.decompress(b)
        return np.frombuffer(b,{'f':'<f4','d':'<f8','l':'<i8','i':'<i4','b':'i1'}[t]),o+c
    def nodo(o):
        end,np_,pl=struct.unpack_from('<QQQ' if big else '<III',d,o);o+=24 if big else 12
        nl=d[o];o+=1
        if end==0:return None,o
        name=d[o:o+nl].decode();o+=nl;ps=[]
        for _ in range(np_):
            p,o=prop(o);ps.append(p)
        ch=[]
        while o<end:
            c,o=nodo(o)
            if c is None:break
            ch.append(c)
        return (name,ps,ch),end
    o=27;r=[]
    while True:
        n,o=nodo(o)
        if n is None:break
        r.append(n)
    return ver,r
