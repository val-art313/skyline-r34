"""Las construcciones de ejemplo que trae el mod."""
import os,sys;sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from nbt import Obra
D=os.path.join(os.path.dirname(os.path.abspath(__file__)),'..')
def casita():
    o=Obra();o.f(0,0,0,8,0,8,'cobblestone');o.f(1,0,1,7,0,7,'oak_planks')
    for x,z in((0,0),(8,0),(0,8),(8,8)):o.f(x,1,z,x,4,z,'oak_log[axis=y]')
    for y in(1,2,3):
        for i in range(1,8):
            for a,b in((i,0),(i,8),(0,i),(8,i)):o.p(a,y,b,'spruce_planks' if y==1 else 'white_terracotta' if y==2 else 'spruce_planks')
    for i in range(1,8):
        o.p(i,4,0,'oak_log[axis=x]');o.p(i,4,8,'oak_log[axis=x]');o.p(0,4,i,'oak_log[axis=z]');o.p(8,4,i,'oak_log[axis=z]')
    for z in(3,4,5):
        for x in(0,8):o.p(x,2,z,'glass_pane[north=true,south=true]')
    for x in(3,4,5):o.p(x,2,8,'glass_pane[east=true,west=true]')
    for x in(2,6):o.p(x,2,0,'glass_pane[east=true,west=true]')
    o.p(4,1,0,'oak_door[facing=south,half=lower,hinge=left]');o.p(4,2,0,'oak_door[facing=south,half=upper,hinge=left]');o.p(4,3,0,'oak_planks')
    for k in range(5):
        for x in range(-1,10):
            o.p(x,4+k,-1+k,'spruce_stairs[facing=south,half=bottom]');o.p(x,4+k,9-k,'spruce_stairs[facing=north,half=bottom]')
            if k and 0<x<8 and False:pass
        for z in range(k,9-k):
            if k>0:o.p(0,4+k,z,'white_terracotta');o.p(8,4+k,z,'white_terracotta')
    o.f(-1,9,4,9,9,4,'spruce_slab[type=bottom]');o.f(-1,8,4,9,8,4,'spruce_planks')
    o.p(0,6,4,'glass');o.p(8,6,4,'glass')
    o.p(2,1,6,'red_bed[facing=south,part=foot]');o.p(2,1,7,'red_bed[facing=south,part=head]')
    o.p(6,1,7,'chest[facing=north,type=single]');o.p(7,1,7,'crafting_table');o.p(7,1,6,'furnace[facing=west]');o.p(1,1,7,'bookshelf');o.p(1,1,6,'potted_poppy')
    o.p(1,3,4,'wall_torch[facing=east]');o.p(7,3,4,'wall_torch[facing=west]');o.p(3,2,-1,'wall_torch[facing=north]');o.p(5,2,-1,'wall_torch[facing=north]')
    o.f(3,0,-1,5,0,-1,'cobblestone_stairs[facing=south,half=bottom]');return o
def torii():
    o=Obra()
    for x in(0,8):
        o.f(x-1,0,-1,x+1,0,1,'stone_bricks');o.p(x,0,0,'polished_blackstone');o.f(x,1,0,x,8,0,'red_concrete');o.p(x,1,0,'blackstone')
        for d,f in((-1,'east'),(1,'west')):o.p(x+d,1,0,'stone_brick_stairs[facing=%s,half=bottom]'%f)
        for d,f in((-1,'south'),(1,'north')):o.p(x,1,d,'stone_brick_stairs[facing=%s,half=bottom]'%f)
    o.f(-1,6,0,9,6,0,'red_concrete');o.p(4,7,0,'gold_block')
    o.f(-2,9,0,10,9,0,'red_concrete');o.f(-3,10,0,11,10,0,'polished_blackstone')
    for z,f in((-1,'south'),(1,'north')):o.f(-3,10,z,11,10,z,'polished_blackstone_stairs[facing=%s,half=bottom]'%f)
    o.f(-2,11,0,10,11,0,'blackstone_slab[type=bottom]')
    for x,f in((-4,'west'),(12,'east')):o.p(x,10,0,'polished_blackstone_stairs[facing=%s,half=top]'%f);o.p(x,11,0,'blackstone_slab[type=bottom]')
    for x in(2,6):o.p(x,5,0,'chain[axis=y]');o.p(x,4,0,'lantern[hanging=true]')
    return o
def torre():
    import math
    o=Obra();R=4
    def anillo(y,r,b,lleno=False):
        for x in range(-r-1,r+2):
            for z in range(-r-1,r+2):
                d=math.hypot(x,z)
                if d<r+.5 and(lleno or d>=r-.5):o.p(x,y,z,b(x,y,z) if callable(b) else b)
    mezcla=lambda x,y,z:['stone_bricks','stone_bricks','cracked_stone_bricks','mossy_stone_bricks','stone_bricks'][(x*7+y*13+z*5+x*z)%5]
    anillo(0,R,'stone_bricks',True)
    for y in range(1,15):anillo(y,R,mezcla)
    for y in(5,10):
        for x in range(-3,4):
            for z in range(-3,4):
                if math.hypot(x,z)<3.5 and not(x==0 and z==-3):o.p(x,y,z,'dark_oak_planks')
    for y in range(1,15):
        if y!=14:o.p(0,y,-3,'ladder[facing=south]')
    o.p(0,1,4,'dark_oak_door[facing=north,half=lower,hinge=left]');o.p(0,2,4,'dark_oak_door[facing=north,half=upper,hinge=left]')
    for y in(7,12):
        for x,z in((4,0),(-4,0),(0,4)):o.p(x,y,z,'iron_bars[north=true,south=true]' if x else 'iron_bars[east=true,west=true]')
    anillo(14,R+1,'stone_bricks',True);o.p(0,14,-3,'ladder[facing=south]')
    for x in range(-6,7):
        for z in range(-6,7):
            d=math.hypot(x,z)
            if 4.5<=d<5.5:
                o.p(x,15,z,'stone_brick_wall[up=true]' if (x+z)%2 else 'stone_bricks')
                if not (x+z)%2:o.p(x,16,z,'torch' if (x%2==0) else 'stone_brick_slab[type=bottom]')
    for y in(2,8,13):
        o.p(3,y,0,'wall_torch[facing=west]');o.p(-3,y,0,'wall_torch[facing=east]')
    return o
if __name__=='__main__':
    d=D+'/common/src/main/resources/assets/pergamino_constructor/ejemplos/';os.makedirs(d,exist_ok=True)
    casita().litematic(d+'casita.litematic','Casita de madera');torii().litematic(d+'torii.litematic','Puerta torii');torre().litematic(d+'torre.litematic','Torre de guardia')
    # las de prueba: los otros formatos, y casos raros
    t=D+'/fabric/src/gametest/resources/prueba/';os.makedirs(t,exist_ok=True)
    torii().schem(t+'torii3.schem',3);torii().schem(t+'torii2.schem',2,2975);torii().estructura(t+'torii.nbt');casita().litematic(t+'negativa.litematic','negativa',neg=True)
    r=Obra();r.p(0,0,0,'stone');r.p(1,0,0,'oak_stairs[facing=east,half=top,shape=straight]');r.p(2,0,0,'oak_log[axis=x]');r.p(3,0,0,'stone_slab[type=double]');r.p(4,0,0,'chest[facing=west,type=single]');r.p(5,0,0,'grass_block[snowy=false]')
    r.p(0,1,0,'candle[candles=3,lit=true]');r.p(3,1,0,'repeater[facing=east,delay=3]');r.p(5,1,0,'grass');r.p(6,0,0,'oak_trapdoor[facing=north,half=top,open=true]');r.p(7,0,0,'piston[facing=down,extended=false]');r.p(8,0,0,'oak_slab[type=top,waterlogged=true]')
    r.p(9,0,0,'stone');r.p(9,1,0,'snow[layers=4]');r.p(10,0,0,'observer[facing=up]');r.p(11,0,0,'furnace[facing=south,lit=true]');r.p(12,0,0,'purple_glazed_terracotta[facing=east]');r.p(13,0,0,'noexiste:cosa');r.p(14,0,0,'grass_path');r.p(15,0,0,'stone')
    r.litematic(t+'raros.litematic','Raros',version=2500)
    # del formato viejo de MCEdit: numeros de bloque
    from nbt import guardar,S,BA
    import numpy as np
    ids=[1,53,17,44,5,98,35,20];met=[0,2,4,8,1,0,10,0]
    guardar(t+'viejo.schematic',{'Width':S(8),'Height':S(1),'Length':S(1),'Materials':'Alpha','Blocks':BA(ids),'Data':BA(met),'Entities':[],'TileEntities':[]},'Schematic')
    # una grande para medir
    g=Obra()
    for x in range(64):
        for z in range(64):
            for y in range(24):
                if x in(0,63) or z in(0,63) or y%6==0:g.p(x,y,z,['stone_bricks','oak_planks','white_concrete','glass'][(x//4+y//3+z//4)%4])
    g.litematic(t+'grande.litematic','Grande')
    for n,o in(('casita',casita()),('torii',torii()),('torre',torre())):print(n,o.caja()[1],len(o.b))
