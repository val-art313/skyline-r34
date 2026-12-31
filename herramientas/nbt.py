"""Escribe NBT comprimido (lo justo para hacer construcciones de ejemplo y de prueba)."""
import gzip,struct
class I(int):pass
class S(int):pass
class L(int):pass
class B(int):pass
class LA(list):pass
class IA(list):pass
class BA(bytes):pass
def tid(v):
    return {B:1,S:2,I:3,int:3,L:4,float:6,BA:7,str:8,list:9,dict:10,IA:11,LA:12}[type(v)]
def cuerpo(v):
    t=tid(v)
    if t==1:return struct.pack('>b',v)
    if t==2:return struct.pack('>h',v)
    if t==3:return struct.pack('>i',v)
    if t==4:return struct.pack('>q',v)
    if t==6:return struct.pack('>d',v)
    if t==7:return struct.pack('>i',len(v))+bytes(v)
    if t==8:b=v.encode();return struct.pack('>H',len(b))+b
    if t==9:return struct.pack('>bi',tid(v[0]) if v else 0,len(v))+b''.join(map(cuerpo,v))
    if t==10:return b''.join(struct.pack('>b',tid(x))+cuerpo(k)+cuerpo(x) for k,x in v.items())+b'\0'
    if t==11:return struct.pack('>i',len(v))+struct.pack('>%di'%len(v),*v)
    if t==12:return struct.pack('>i',len(v))+struct.pack('>%dq'%len(v),*v)
def guardar(fn,raiz,nombre=''):
    open(fn,'wb').write(gzip.compress(b'\x0a'+cuerpo(nombre)+cuerpo(raiz),mtime=0))
def estado(s):
    n,_,p=s.partition('[');r={'Name':n if ':' in n else 'minecraft:'+n}
    if p:r['Properties']=dict(x.split('=') for x in p[:-1].split(','))
    return r
class Obra:
    """Una construccion: bloques sueltos por posicion."""
    def __init__(s):s.b={}
    def p(s,x,y,z,b):
        if b is None:s.b.pop((x,y,z),None)
        else:s.b[x,y,z]=b
    def f(s,x0,y0,z0,x1,y1,z1,b):
        for x in range(min(x0,x1),max(x0,x1)+1):
            for y in range(min(y0,y1),max(y0,y1)+1):
                for z in range(min(z0,z1),max(z0,z1)+1):s.p(x,y,z,b)
    def caja(s):
        k=list(s.b);m=[min(a[i] for a in k) for i in range(3)];M=[max(a[i] for a in k) for i in range(3)];return m,[M[i]-m[i]+1 for i in range(3)]
    def denso(s):
        m,(a,h,l)=s.caja();pal=['air'];ix={'air':0};d=[0]*(a*h*l)
        for (x,y,z),b in s.b.items():
            if b not in ix:ix[b]=len(pal);pal.append(b)
            d[((y-m[1])*l+z-m[2])*a+x-m[0]]=ix[b]
        return (a,h,l),pal,d
    def litematic(s,fn,nombre,autor='val_313',version=4189,neg=False):
        (a,h,l),pal,d=s.denso();bits=max(2,(len(pal)-1).bit_length());w=[0]*((len(d)*bits+63)//64)
        if neg:d=[d[i] for i in range(len(d))]
        for i,v in enumerate(d):
            q=i*bits;k,o=q//64,q%64;w[k]|=(v<<o)&(2**64-1)
            if o+bits>64:w[k+1]|=v>>(64-o)
        w=[x-2**64 if x>=2**63 else x for x in w];T=lambda x,y,z:{'x':I(x),'y':I(y),'z':I(z)}
        reg={'Position':T(a-1,h-1,l-1) if neg else T(0,0,0),'Size':T(-a,-h,-l) if neg else T(a,h,l),'BlockStatePalette':[estado(p) for p in pal],'BlockStates':LA(w),'TileEntities':[],'Entities':[],'PendingBlockTicks':[],'PendingFluidTicks':[]}
        guardar(fn,{'Version':I(6),'SubVersion':I(1),'MinecraftDataVersion':I(version),'Metadata':{'Name':nombre,'Author':autor,'Description':'','RegionCount':I(1),'TotalVolume':I(a*h*l),'TotalBlocks':I(len(s.b)),'TimeCreated':L(0),'TimeModified':L(0),'EnclosingSize':T(a,h,l)},'Regions':{nombre:reg}})
    def schem(s,fn,v=3,version=3700):
        (a,h,l),pal,d=s.denso();o=bytearray()
        for x in d:
            while x>127:o.append(x&127|128);x>>=7
            o.append(x)
        P={(p if ':' in p else 'minecraft:'+p):I(i) for i,p in enumerate(pal)};c={'Version':I(v),'DataVersion':I(version),'Width':S(a),'Height':S(h),'Length':S(l),'Offset':IA([0,0,0])}
        if v==3:c['Blocks']={'Palette':P,'Data':BA(o),'BlockEntities':[]};guardar(fn,{'Schematic':c})
        else:c.update({'PaletteMax':I(len(pal)),'Palette':P,'BlockData':BA(o),'BlockEntities':[]});guardar(fn,c,'Schematic')
    def estructura(s,fn,version=3700):
        m,(a,h,l)=s.caja();pal=[];bl=[]
        for (x,y,z),b in s.b.items():
            if b not in pal:pal.append(b)
            bl.append({'pos':[I(x-m[0]),I(y-m[1]),I(z-m[2])],'state':I(pal.index(b))})
        guardar(fn,{'DataVersion':I(version),'size':[I(a),I(h),I(l)],'palette':[estado(p) for p in pal],'blocks':bl,'entities':[]})
