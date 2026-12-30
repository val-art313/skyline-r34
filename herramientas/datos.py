"""Recetas, botin, textos, dimension y la casa abandonada."""
import json,os,struct,gzip
D='common/src/main/resources/data/';A='common/src/main/resources/assets/apagon/lang/'
def w(p,o): os.makedirs(os.path.dirname(p),exist_ok=True); json.dump(o,open(p,'w',encoding='utf8'),indent=1,ensure_ascii=False)
H,RS,CU,PA='minecraft:iron_ingot','minecraft:redstone','minecraft:copper_ingot','minecraft:glass_pane'
REC=dict(generador=(['HHH','RCR','HCH'],dict(H=H,R=RS,C=CU),1),tablero=(['HHH','RCR','HHH'],dict(H=H,R=RS,C=CU),1),transformador=([' C ','HCH','HRH'],dict(H=H,R=RS,C=CU),1),aislador=(['C','L','L'],dict(C=CU,L='minecraft:brick'),4),interruptor=(['L','R'],dict(L='minecraft:lever',R=RS),2),lampara=([' C ','HGH','GRG'],dict(H=H,R=RS,C=CU,G=PA),2),tubo=(['HHH','GGG',' R '],dict(H=H,R=RS,G=PA),2),tele=(['MCM','MGR','MMM'],dict(M='#minecraft:planks',C=CU,G=PA,R=RS),1),camara=(['HHC','HGR'],dict(H=H,R=RS,C=CU,G=PA),1),monitor=(['HHH','HGR',' H '],dict(H=H,R=RS,G=PA),1),alarma=(['D','R','H'],dict(D='minecraft:red_dye',H=H,R=RS),1),heladera=(['HHH','HBH','HRH'],dict(H=H,R=RS,B='minecraft:chest'),1),ropero=(['MM','PP','MM'],dict(M='#minecraft:planks',P='#minecraft:wooden_trapdoors'),1),cable=(['CCC','RRR','CCC'],dict(C=CU,R=RS),12),linterna=(['G','R','H'],dict(G=PA,R=RS,H=H),1),pila=(['C','R','H'],dict(C=CU,R=RS,H='minecraft:iron_nugget'),2))
for n,(p,k,c) in REC.items():
  w(D+f'apagon/recipe/{n}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':p,'key':k,'result':{'id':'apagon:'+n,'count':c}})
  llave='minecraft:copper_ingot' if n not in('ropero','cable') else ('minecraft:oak_planks' if n=='ropero' else 'minecraft:copper_ingot')
  w(D+f'apagon/advancement/recipes/{n}.json',{'parent':'minecraft:recipes/root','criteria':{'tiene':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':'minecraft:redstone' if n!='ropero' else '#minecraft:planks'}]}},'receta':{'trigger':'minecraft:recipe_unlocked','conditions':{'recipes':['apagon:'+n]}}},'requirements':[['tiene','receta']],'rewards':{'recipes':['apagon:'+n]}})
BL=['generador','tablero','transformador','aislador','interruptor','lampara','tubo','tele','camara','monitor','alarma','heladera','ropero']
for n in BL:
  e={'type':'minecraft:item','name':'apagon:'+n}
  if n in('heladera','ropero'): e['condition']={'type':'minecraft:match_block','blocks':'apagon:'+n,'state':{'half':'lower'}}
  w(D+f'apagon/loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[e]}]})
w(D+'minecraft/tags/block/mineable/pickaxe.json',{'values':['apagon:'+n for n in BL if n!='ropero']}); w(D+'minecraft/tags/block/mineable/axe.json',{'values':['apagon:ropero']})
def it(n,p,a=1,b=1): return {'type':'minecraft:item','name':n,'weight':p,**({'modifier':{'type':'minecraft:set_count','count':{'type':'minecraft:uniform','min':a,'max':b}}} if b>1 else {})}
w(D+'apagon/loot_table/chests/casa.json',{'type':'minecraft:chest','pools':[{'rolls':1,'entries':[it('apagon:linterna',1)]},{'rolls':{'type':'minecraft:uniform','min':4,'max':7},'entries':[it('apagon:pila',12,1,3),it('apagon:cable',14,2,8),it('minecraft:copper_ingot',10,2,6),it('minecraft:redstone',10,2,8),it('minecraft:coal',12,3,9),it('minecraft:bread',8,1,3),it('apagon:lampara',6,1,2),it('apagon:camara',4),it('apagon:interruptor',5,1,2),it('minecraft:iron_ingot',8,1,5)]}]})
# dimension del cuarto: vacia y oscura
no={'can_set_spawn':'never','can_sleep':'never'}
w(D+'apagon/dimension_type/cuarto.json',{'ambient_light':0.03,'attributes':{'minecraft:visual/ambient_light_color':'#0b0c10','minecraft:visual/fog_color':'#000000','minecraft:visual/sky_color':'#000000','minecraft:visual/sky_light_factor':0.0,'minecraft:gameplay/respawn_anchor_works':False,'minecraft:gameplay/bed_rule':no},'coordinate_scale':1.0,'has_ceiling':False,'has_ender_dragon_fight':False,'has_fixed_time':True,'has_skylight':False,'height':256,'infiniburn':'#minecraft:infiniburn_overworld','logical_height':256,'min_y':0,'monster_spawn_block_light_limit':0,'monster_spawn_light_level':0,'skybox':'none'})
w(D+'apagon/dimension/cuarto.json',{'type':'apagon:cuarto','generator':{'type':'minecraft:flat','settings':{'biome':'minecraft:the_void','features':False,'lakes':False,'layers':[],'structure_overrides':[]}}})
# ---------------- la casa abandonada, en bloques, con el plano de la casa del usuario: tres alas en T, sotano y porche
W,HT,L=17,12,15; B={}
def b(x,y,z,n,**p): B[(x,y,z)]=(n if ':' in n else 'minecraft:'+n,tuple(sorted((k,str(v).lower()) for k,v in p.items())))
def rell(x0,y0,z0,x1,y1,z1,n,**p):
  for x in range(x0,x1+1):
    for y in range(y0,y1+1):
      for z in range(z0,z1+1): b(x,y,z,n,**p)
P=4 # nivel del piso (abajo queda el sotano)
import random; R=random.Random(11)
def cuarto(x0,z0,x1,z1):
  rell(x0,P,z0,x1,P,z1,'spruce_planks')
  for x in range(x0,x1+1):
    for z in range(z0,z1+1):
      if x in(x0,x1) or z in(z0,z1):
        for y in range(P+1,P+4): b(x,y,z,'pale_oak_planks' if R.random()>.12 else 'light_gray_terracotta')
      else: rell(x,P+1,z,x,P+3,z,'air')
  for x,z in((x0,z0),(x0,z1),(x1,z0),(x1,z1)): rell(x,P+1,z,x,P+3,z,'stripped_dark_oak_log',axis='y')
  rell(x0,P+4,z0,x1,P+4,z1,'dark_oak_planks')
cuarto(0,3,5,11); cuarto(5,5,12,9); cuarto(11,3,16,11)
rell(5,P+1,6,5,P+3,8,'air'); rell(11,P+1,6,12,P+3,8,'air'); rell(5,P+1,5,5,P+3,5,'pale_oak_planks'); rell(5,P+1,9,5,P+3,9,'pale_oak_planks'); rell(12,P+1,5,12,P+3,5,'pale_oak_planks'); rell(12,P+1,9,12,P+3,9,'pale_oak_planks')
rell(6,P+1,6,10,P+3,8,'air'); rell(11,P+1,5,11,P+3,5,'pale_oak_planks'); rell(11,P+1,9,11,P+3,9,'pale_oak_planks')
# techos a dos aguas
def techo(x0,z0,x1,z1,eje):
  k=0
  while True:
    if eje=='x': a,c=z0-1+k,z1+1-k
    else: a,c=x0-1+k,x1+1-k
    if a>c: break
    y=P+5+k-1
    if eje=='x':
      for x in range(max(0,x0-1),min(W-1,x1+1)+1):
        for z,f in((a,'south'),(c,'north')):
          if 0<=z<L and (R.random()>.05 or k==0): b(x,y,z,'dark_oak_stairs',facing=f,half='bottom',shape='straight',waterlogged=False) if a!=c else b(x,y,z,'dark_oak_slab',type='bottom',waterlogged=False)
        if k and x0<=x<=x1 and x in(x0,x1): [b(x,y,z,'pale_oak_planks') for z in range(a+1,c)]
    else:
      for z in range(max(0,z0-1),min(L-1,z1+1)+1):
        for x,f in((a,'east'),(c,'west')):
          if 0<=x<W and (R.random()>.05 or k==0): b(x,y,z,'dark_oak_stairs',facing=f,half='bottom',shape='straight',waterlogged=False) if a!=c else b(x,y,z,'dark_oak_slab',type='bottom',waterlogged=False)
        if k and z in(z0,z1): [b(x,y,z,'pale_oak_planks') for x in range(a+1,c)]
    k+=1
techo(6,5,10,9,'x'); techo(0,3,5,11,'z'); techo(11,3,16,11,'z')
# puerta, porche y ventanas rotas
for y,h in((P+1,'lower'),(P+2,'upper')): b(8,y,5,'spruce_door',facing='south',half=h,hinge='left',open=False,powered=False)
rell(6,P,2,10,P,4,'spruce_slab',type='top',waterlogged=False); rell(6,P-1,2,10,P-1,2,'spruce_fence'); 
for x in(6,10): rell(x,P+1,2,x,P+3,2,'spruce_fence')
rell(6,P+4,2,10,P+4,4,'dark_oak_slab',type='bottom',waterlogged=False)
for x in(7,8,9): b(x,P,1,'spruce_stairs',facing='south',half='bottom',shape='straight',waterlogged=False)
for x,z in((2,3),(3,3),(13,3),(14,3),(2,11),(3,11),(14,11),(7,9),(9,9)):
  b(x,P+2,z,'glass_pane' if R.random()>.45 else 'air',**({'east':True,'west':True} if 0 else {}))
for z in(6,8): b(0,P+2,z,'glass_pane'); b(16,P+2,z,'glass_pane')
# adentro: dormitorio (izquierda), pasillo, cocina (derecha)
b(1,P+1,9,'gray_bed',facing='south',part='foot',occupied=False); b(1,P+1,10,'gray_bed',facing='south',part='head',occupied=False)
for y,h in((P+1,'lower'),(P+2,'upper')): b(4,y,10,'apagon:ropero',facing='west',half=h,lit=False)
b(4,P+1,4,'apagon:tele',facing='north',lit=False); b(4,P+1,4,'apagon:tele',facing='west',lit=False); b(2,P+1,10,'barrel',facing='up',open=False); b(1,P+1,4,'chest',facing='south',type='single',waterlogged=False)
b(3,P+3,7,'apagon:lampara',facing='north',lit=False); b(8,P+3,7,'apagon:lampara',facing='north',lit=False); b(14,P+3,7,'apagon:tubo',facing='north',lit=False)
for y,h in((P+1,'lower'),(P+2,'upper')): b(15,y,10,'apagon:heladera',facing='west',half=h,lit=False)
b(15,P+1,9,'furnace',facing='west',lit=False); b(15,P+1,8,'cauldron'); b(13,P+1,6,'spruce_fence'); b(13,P+2,6,'spruce_pressure_plate',powered=False); b(6,P+2,8,'apagon:interruptor',facing='north',lit=False); b(9,P+3,8,'apagon:camara',facing='north',lit=False)
B.pop((6,P+2,8)); b(7,P+2,8,'air'); b(8,P+3,6,'apagon:interruptor',facing='south',lit=False); B.pop((8,P+3,6)); b(9,P+3,8,'apagon:camara',facing='north',lit=False)
for x,y,z in((1,P+3,10),(4,P+3,4),(15,P+3,4),(12,P+3,10),(6,P+3,8)): b(x,y,z,'cobweb')
# sotano bajo el pasillo, con la trampilla
rell(5,0,4,12,P-1,10,'cobblestone'); 
for x in range(5,13):
  for z in range(4,11):
    for y in range(0,P):
      if R.random()<.3: b(x,y,z,'mossy_cobblestone')
rell(6,1,5,11,P-1,9,'air'); 
for y in range(1,P): b(6,y,8,'ladder',facing='east',waterlogged=False)
b(6,P,8,'spruce_trapdoor',facing='east',half='top',open=False,powered=False,waterlogged=False)
b(11,1,5,'apagon:generador',facing='west',lit=False); b(9,2,5,'apagon:tablero',facing='south',lit=False); b(7,1,5,'chest',facing='south',type='single',waterlogged=False); b(11,1,9,'barrel',facing='north',open=False); b(10,1,9,'coal_block'); b(11,3,9,'cobweb'); b(8,3,7,'apagon:tubo',facing='north',lit=False)
b(13,P,13,'coarse_dirt'); B.pop((13,P,13))
B={k:v for k,v in B.items() if 0<=k[0]<W and 0<=k[1]<HT+2 and 0<=k[2]<L}
# el sotano no puede quedar con agua ni tierra: el resto del terreno se respeta
b(8,0,7,'jigsaw',orientation='down_south')
def nbt(t,v):
  if t==3: return struct.pack('>i',v)
  if t==8: s=v.encode(); return struct.pack('>H',len(s))+s
  if t==9: et,l=v; return struct.pack('>bi',et if l else 0,len(l))+b''.join(nbt(et,x) for x in l)
  if t==10: return b''.join(struct.pack('>b',k[0])+nbt(8,n)+nbt(k[0],k[1]) for n,k in v.items())+b'\0'
pal=[];ix={};bl=[]
for (x,y,z),s in sorted(B.items(),key=lambda k:(k[0][1],k[0][2],k[0][0])):
  if s not in ix: ix[s]=len(pal); pal.append({'Name':(8,s[0]),**({'Properties':(10,{k:(8,v) for k,v in s[1]})} if s[1] else {})})
  e={'pos':(9,(3,[x,y,z])),'state':(3,ix[s])}
  if s[0] in('minecraft:chest','minecraft:barrel'): e['nbt']=(10,{'id':(8,s[0]),'LootTable':(8,'apagon:chests/casa')})
  if s[0]=='minecraft:jigsaw': e['nbt']=(10,{'id':(8,'minecraft:jigsaw'),'name':(8,'minecraft:empty'),'target':(8,'minecraft:empty'),'pool':(8,'minecraft:empty'),'final_state':(8,'minecraft:cobblestone'),'joint':(8,'aligned')})
  bl.append(e)
raiz={'DataVersion':(3,5141),'size':(9,(3,[W,HT+2,L])),'palette':(9,(10,pal)),'blocks':(9,(10,bl)),'entities':(9,(10,[]))}
os.makedirs(D+'apagon/structure',exist_ok=True); open(D+'apagon/structure/casa.nbt','wb').write(gzip.compress(b'\x0a\0\0'+nbt(10,raiz),mtime=0)); print('casa',len(bl),'bloques',len(pal))
w(D+'apagon/worldgen/template_pool/casa.json',{'elements':[{'element':{'element_type':'minecraft:single_pool_element','location':'apagon:casa','processors':{'processors':[]},'projection':'rigid'},'weight':1}],'fallback':'minecraft:empty'})
w(D+'apagon/worldgen/structure/casa.json',{'type':'minecraft:jigsaw','biomes':'#apagon:has_structure/casa','max_distance_from_center':80,'project_start_to_heightmap':'WORLD_SURFACE_WG','size':1,'spawn_overrides':{},'start_height':{'absolute':-P},'start_pool':'apagon:casa','step':'surface_structures','terrain_adaptation':'beard_thin','use_expansion_hack':False})
w(D+'apagon/worldgen/structure_set/casa.json',{'placement':{'type':'minecraft:random_spread','salt':664198313,'separation':12,'spacing':30},'structures':[{'structure':'apagon:casa','weight':1}]})
w(D+'apagon/tags/worldgen/biome/has_structure/casa.json',{'values':['minecraft:plains','minecraft:sunflower_plains','minecraft:meadow','minecraft:forest','minecraft:birch_forest','minecraft:taiga','minecraft:savanna','minecraft:snowy_plains']})
# ---------------- textos
ES={'block.apagon.generador':'Generador a combustible','block.apagon.tablero':'Tablero con térmica','block.apagon.transformador':'Transformador','block.apagon.aislador':'Aislador','block.apagon.interruptor':'Interruptor','block.apagon.lampara':'Lámpara colgante','block.apagon.tubo':'Tubo fluorescente','block.apagon.tele':'Televisor viejo','block.apagon.camara':'Cámara de seguridad','block.apagon.monitor':'Monitor de cámaras','block.apagon.alarma':'Alarma de presencia','block.apagon.heladera':'Heladera','block.apagon.ropero':'Ropero','block.apagon.fusiblera':'Caja de fusibles','item.apagon.cable':'Cable','item.apagon.linterna':'Linterna','item.apagon.pila':'Pila','item.apagon.fusible':'Fusible','entity.apagon.inquilino':'El Inquilino','entity.apagon.escondite':'Escondite','entity.apagon.cuarto':'Cuarto',
'apagon.gasto':'Gasta %s de los 24 que da un generador','apagon.ayuda.generador':'Clic con carbón: carga. Clic: tira de la cuerda. Agachado + clic: lo apaga','apagon.ayuda.tablero':'Salta si enchufás de más. Clic: sube o baja la térmica','apagon.ayuda.transformador':'Atrae el rayo en las tormentas y así no se rompe el motor. Se arregla con cobre','apagon.ayuda.aislador':'Para llevar los cables lejos: arriba de postes o vallas','apagon.ayuda.interruptor':'Corta la luz de lo que esté conectado después de él','apagon.ayuda.lampara':'Va en el techo','apagon.ayuda.tubo':'Va en el techo','apagon.ayuda.tele':'Solo agarra estática','apagon.ayuda.camara':'Va en la pared. Se mira desde el monitor','apagon.ayuda.monitor':'Clic: mirás por las cámaras conectadas','apagon.ayuda.alarma':'Suena si algo se mueve cerca','apagon.ayuda.heladera':'Guarda 27 cosas. Con corriente se le prende la luz','apagon.ayuda.ropero':'Clic: te escondés adentro','apagon.ayuda.fusiblera':'Lleva tres fusibles','apagon.ayuda.cable1':'Clic en un aparato y después en otro: los conecta (hasta 24 bloques)','apagon.ayuda.cable2':'Repetir los mismos dos saca el cable','apagon.ayuda.linterna1':'Clic: la prende o la apaga','apagon.ayuda.linterna2':'Agachado + clic: le cambia la pila (dura 10 minutos)','apagon.ayuda.linterna3':'Falla cuando algo está cerca','apagon.ayuda.pila1':'Para la linterna','apagon.ayuda.fusible1':'Alguien los sacó de su lugar',
'apagon.generador.lleno':'El tanque está lleno','apagon.generador.arreglado':'El motor quedó arreglado','apagon.generador.tanque':'Tanque: %s%% (%s) - Consumo: %s de %s','apagon.generador.roto':'El motor está quemado: arreglalo con un lingote de cobre','apagon.generador.vacio':'No tiene combustible: ponele carbón','apagon.generador.otra':'No arrancó. Tirá otra vez','apagon.generador.arranco':'¡Arrancó!','apagon.transformador.arreglado':'El transformador quedó arreglado','apagon.transformador.sano':'Funciona bien','apagon.transformador.quemado':'Está quemado: arreglalo con un lingote de cobre','apagon.fusiblera':'Faltan fusibles. Tenés que encontrarlos','apagon.monitor.sin_luz':'No tiene corriente','apagon.monitor.sin_camaras':'No hay cámaras conectadas','apagon.cable.primero':'Primer extremo listo. Ahora hacé clic en el otro aparato','apagon.cable.suelto':'Soltaste el cable','apagon.cable.sacado':'Sacaste el cable','apagon.cable.lejos':'Muy lejos: el cable llega hasta %s bloques','apagon.cable.lleno':'Ese aparato ya tiene %s cables','apagon.cable.falta':'Hacen falta %s cables','apagon.cable.listo':'Conectado','apagon.linterna.llena':'La pila todavía está cargada','apagon.linterna.cambiada':'Pila nueva','apagon.linterna.sin_pilas':'No tenés pilas','apagon.linterna.vacia':'Se quedó sin pila','apagon.ropero.ocupado':'Está ocupado','apagon.ropero.aguantar':'[%s] aguantar la respiración - [%s] salir','apagon.ropero.aire':'Aire','apagon.ropero.ruido':'Te escucha','apagon.camara.sin_senal':'SIN SEÑAL','apagon.camara.titulo':'CÁMARA %s / %s','apagon.camara.ayuda':'[%s] anterior - [%s] siguiente - [%s] salir',
'apagon.corte':'Se cortó la luz...','apagon.volvio':'Volvió la luz. El Inquilino se fue','apagon.se_fue':'El Inquilino se cansó de buscarte','apagon.escapaste':'No te encontró. Se fue','apagon.cuarto.despertas':'Te despertás en un cuarto de hotel que no conocés...','apagon.cuarto.pista':'Buscá los 3 fusibles y ponelos en la caja, al lado de la puerta','apagon.cuarto.fusibles':'Fusibles: %s de %s','apagon.cuarto.abierta':'La puerta se abrió. ¡Salí!','apagon.cuarto.otra_vez':'Te despertás otra vez en el mismo cuarto...','apagon.cuarto.saliste':'Saliste. Estás de vuelta donde te agarró',
'subtitles.apagon.motor':'Generador en marcha','subtitles.apagon.cuerda':'Tiran de la cuerda','subtitles.apagon.arranque':'Arranca el generador','subtitles.apagon.ahogo':'Se apaga el generador','subtitles.apagon.termica':'Salta la térmica','subtitles.apagon.interruptor':'Clic de interruptor','subtitles.apagon.zumbido':'Zumbido eléctrico','subtitles.apagon.chispa':'Chispas','subtitles.apagon.estatica':'Estática','subtitles.apagon.alarma':'Suena la alarma','subtitles.apagon.respira':'Respiración','subtitles.apagon.jadeo':'Jadeo','subtitles.apagon.golpe':'Golpean la puerta','subtitles.apagon.paso':'Pasos pesados','subtitles.apagon.susto':'¡Te agarró!','subtitles.apagon.ambiente':'Silencio raro','subtitles.apagon.linterna':'Clic de linterna','subtitles.apagon.fusible':'Encaja algo','subtitles.apagon.risa':'Una cajita de música','subtitles.apagon.puerta_hotel':'Se abre una puerta'}
EN={'block.apagon.generador':'Fuel Generator','block.apagon.tablero':'Breaker Box','block.apagon.transformador':'Transformer','block.apagon.aislador':'Insulator','block.apagon.interruptor':'Light Switch','block.apagon.lampara':'Hanging Lamp','block.apagon.tubo':'Fluorescent Tube','block.apagon.tele':'Old TV','block.apagon.camara':'Security Camera','block.apagon.monitor':'Camera Monitor','block.apagon.alarma':'Motion Alarm','block.apagon.heladera':'Fridge','block.apagon.ropero':'Wardrobe','block.apagon.fusiblera':'Fuse Box','item.apagon.cable':'Cable','item.apagon.linterna':'Flashlight','item.apagon.pila':'Battery','item.apagon.fusible':'Fuse','entity.apagon.inquilino':'The Tenant','entity.apagon.escondite':'Hiding Spot','entity.apagon.cuarto':'Room',
'apagon.gasto':'Uses %s of the 24 a generator gives','apagon.ayuda.generador':'Click with coal: refuel. Click: pull the cord. Sneak + click: turn off','apagon.ayuda.tablero':'Trips when overloaded. Click: flip the breaker','apagon.ayuda.transformador':'Takes the lightning in storms so the engine does not break. Repair with copper','apagon.ayuda.aislador':'Carries cables far: on top of poles or fences','apagon.ayuda.interruptor':'Cuts power to whatever is wired after it','apagon.ayuda.lampara':'Goes on the ceiling','apagon.ayuda.tubo':'Goes on the ceiling','apagon.ayuda.tele':'Only static on every channel','apagon.ayuda.camara':'Goes on a wall. Watch it from the monitor','apagon.ayuda.monitor':'Click: look through the wired cameras','apagon.ayuda.alarma':'Rings when something moves nearby','apagon.ayuda.heladera':'Holds 27 stacks. Lights up when powered','apagon.ayuda.ropero':'Click: hide inside','apagon.ayuda.fusiblera':'Takes three fuses','apagon.ayuda.cable1':'Click one device, then another: wires them (up to 24 blocks)','apagon.ayuda.cable2':'Repeat the same two to remove it','apagon.ayuda.linterna1':'Click: on or off','apagon.ayuda.linterna2':'Sneak + click: change the battery (lasts 10 minutes)','apagon.ayuda.linterna3':'Fails when something is close','apagon.ayuda.pila1':'For the flashlight','apagon.ayuda.fusible1':'Someone took them out of place',
'apagon.generador.lleno':'The tank is full','apagon.generador.arreglado':'The engine is fixed','apagon.generador.tanque':'Tank: %s%% (%s) - Load: %s of %s','apagon.generador.roto':'The engine is burnt: fix it with a copper ingot','apagon.generador.vacio':'No fuel: add coal','apagon.generador.otra':'It did not start. Pull again','apagon.generador.arranco':'It started!','apagon.transformador.arreglado':'The transformer is fixed','apagon.transformador.sano':'It works fine','apagon.transformador.quemado':'It is burnt: fix it with a copper ingot','apagon.fusiblera':'Fuses are missing. You have to find them','apagon.monitor.sin_luz':'No power','apagon.monitor.sin_camaras':'No cameras wired','apagon.cable.primero':'First end ready. Now click the other device','apagon.cable.suelto':'You let go of the cable','apagon.cable.sacado':'Cable removed','apagon.cable.lejos':'Too far: the cable reaches %s blocks','apagon.cable.lleno':'That device already has %s cables','apagon.cable.falta':'You need %s cables','apagon.cable.listo':'Wired','apagon.linterna.llena':'The battery is still charged','apagon.linterna.cambiada':'New battery','apagon.linterna.sin_pilas':'You have no batteries','apagon.linterna.vacia':'The battery died','apagon.ropero.ocupado':'It is taken','apagon.ropero.aguantar':'[%s] hold your breath - [%s] leave','apagon.ropero.aire':'Air','apagon.ropero.ruido':'It hears you','apagon.camara.sin_senal':'NO SIGNAL','apagon.camara.titulo':'CAMERA %s / %s','apagon.camara.ayuda':'[%s] previous - [%s] next - [%s] leave',
'apagon.corte':'The power went out...','apagon.volvio':'Power is back. The Tenant is gone','apagon.se_fue':'The Tenant got tired of looking for you','apagon.escapaste':'It did not find you. It left','apagon.cuarto.despertas':'You wake up in a hotel room you do not know...','apagon.cuarto.pista':'Find the 3 fuses and put them in the box by the door','apagon.cuarto.fusibles':'Fuses: %s of %s','apagon.cuarto.abierta':'The door opened. Get out!','apagon.cuarto.otra_vez':'You wake up in the same room again...','apagon.cuarto.saliste':'You are out, back where it caught you',
'subtitles.apagon.motor':'Generator runs','subtitles.apagon.cuerda':'Cord is pulled','subtitles.apagon.arranque':'Generator starts','subtitles.apagon.ahogo':'Generator stops','subtitles.apagon.termica':'Breaker trips','subtitles.apagon.interruptor':'Switch clicks','subtitles.apagon.zumbido':'Electric hum','subtitles.apagon.chispa':'Sparks','subtitles.apagon.estatica':'Static','subtitles.apagon.alarma':'Alarm rings','subtitles.apagon.respira':'Breathing','subtitles.apagon.jadeo':'Gasping','subtitles.apagon.golpe':'Door is pounded','subtitles.apagon.paso':'Heavy steps','subtitles.apagon.susto':'It got you!','subtitles.apagon.ambiente':'Strange silence','subtitles.apagon.linterna':'Flashlight clicks','subtitles.apagon.fusible':'Something clicks in','subtitles.apagon.risa':'A music box','subtitles.apagon.puerta_hotel':'A door opens'}
assert ES.keys()==EN.keys()
NEU=[('enchufás','enchufas'),('mirás','miras'),('escondés','escondes'),('Tirá ','Tira '),('ponele','ponle'),('arreglalo','arréglalo'),('Tenés','Tienes'),('hacé clic','haz clic'),('tenés','tienes'),('despertás','despiertas'),('Buscá','Busca'),('ponelos','ponlos'),('conocés','conoces'),('¡Salí!','¡Sal!'),('Heladera','Nevera')]
MX={k:v for k,v in ES.items()}
for k in MX:
  for a,c in NEU: MX[k]=MX[k].replace(a,c)
w(A+'es_ar.json',ES); w(A+'es_uy.json',ES); w(A+'es_mx.json',MX); w(A+'es_es.json',MX); w(A+'en_us.json',EN)
