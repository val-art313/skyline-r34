import struct,numpy as np
class M:pass
def leer(p='/home/claude/mod/common/src/main/resources/assets/clown_stand/malla/modelos.bin'):
    b=open(p,'rb').read();o=0
    def g(f):
        nonlocal o;r=struct.unpack_from('>'+f,b,o);o+=struct.calcsize('>'+f);return r
    def s():
        nonlocal o;n,=g('H');r=b[o:o+n].decode();o+=n;return r
    def arr(dt,n,c=1):
        nonlocal o;r=np.frombuffer(b,dt,n*c,o);o+=r.nbytes;return r.reshape(n,c) if c>1 else r
    R={}
    for _ in range(g('i')[0]):
        m=M();n=s();m.h=[(s(),*g('i3f')) for _ in range(g('i')[0])];k,=g('i');m.P=arr('>f4',k,3).astype(float);m.N=arr('i1',k,3)/127.;m.U=arr('>f4',k,2).astype(float);m.A=arr('u1',k);m.B=arr('u1',k);m.W=arr('u1',k)/255.;m.g={}
        for _ in range(g('i')[0]):
            q=s();c,=g('i');m.g[q]=arr('>u2',c,4).astype(int)
        R[n]=m
    return R
def tris(q):return np.concatenate([q[:,[0,1,2]],q[:,[0,2,3]]])
