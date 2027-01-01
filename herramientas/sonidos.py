"""Todos los sonidos, sintetizados."""
import numpy as np,subprocess,json; from scipy.signal import butter,sosfilt,fftconvolve
R='common/src/main/resources/assets/agujero_negro/';F=44100;r=np.random.default_rng(67)
t=lambda s:np.arange(int(F*s))/F
def f(x,a,b,o=2): return sosfilt(butter(o,[a,b],'band',fs=F,output='sos'),x) if a and b else sosfilt(butter(o,b or a,'low' if b else 'high',fs=F,output='sos'),x)
def ru(s): return r.normal(0,1,int(F*s))
def sala(x,s=2.,m=.35,a=80,b=3500): h=ru(s)*np.exp(-t(s)*5/s); h=f(h,a,b); y=fftconvolve(x,h)/np.sqrt((h**2).sum()); o=np.zeros(len(y)); o[:len(x)]=x; return o*(1-m)+y*m
def pon(o,x,s,g=1): i=int(s*F); n=min(len(x),len(o)-i); o[i:i+n]+=x[:n]*g
def sat(x,k=1.5): return np.tanh(x*k)/np.tanh(k)
def tono(hz): return np.sin(2*np.pi*np.cumsum(hz)/F)
S={}
def esc(n,x,pico=.85,lazo=False,lejos=16,subt=True):
  x=np.asarray(x,float)
  if lazo: m=int(F*.6); w=np.linspace(0,1,m); y=x[:-m].copy(); y[:m]=y[:m]*np.sqrt(w)+x[-m:]*np.sqrt(1-w); x=y
  else: m=int(F*.003); x[:m]*=np.linspace(0,1,m); m=min(len(x)//4,int(F*.12)); x[-m:]*=np.linspace(1,0,m)
  x=x/np.abs(x).max()*pico; subprocess.run(['ffmpeg','-loglevel','error','-y','-f','f32le','-ar','44100','-ac','1','-i','-','-c:a','libvorbis','-q:a','4',R+f'sounds/{n}.ogg'],input=x.astype('<f4').tobytes(),check=True)
  S[n]={'sounds':[{'name':'agujero_negro:'+n,'attenuation_distance':lejos}],**({'subtitle':'subtitles.agujero_negro.'+n} if subt else {})}
# zumbido grave: batidos lentos y viento
s=10.6;k=t(s); x=sum(g*np.sin(2*np.pi*h*k+1.5*np.sin(2*np.pi*.1*(i+1)*k)) for i,(h,g) in enumerate(((32.7,1),(33.1,.9),(49,.55),(65.6,.4),(98.3,.2),(131.2,.12)))); x+=f(ru(s),60,260)*1.1*(.6+.4*np.sin(2*np.pi*.2*k))+f(ru(s),300,1100)*.12*(.5+.5*np.sin(2*np.pi*.3*k+1)); esc('zumbido',sat(x*.4,1.6),.8,True,16,False)
# apertura: aire que se chupa, un instante de nada, y el golpe
s=6;k=t(s); o=np.zeros(len(k)); a=t(.55); pon(o,f(ru(.55),200,6000)*(a/.55)**4,0,.9); b=t(5.3); pon(o,tono(np.interp(b,[0,.12,1.2,5.3],[120,46,30,24]))*np.exp(-b*.75)*1.6+sat(f(ru(5.3),30,900)*3)*np.exp(-b*1.6)+f(ru(5.3),900,7000)*np.exp(-b*6)*.9,.62,1); pon(o,sum(tono(h*(1-.06*t(4)/4))*g for h,g in ((55,.5),(82.5,.35),(110.5,.3),(165,.16)))*np.interp(t(4),[0,.6,2,4],[0,1,.7,0]),.9,.55); esc('apertura',sala(sat(o,1.7),3,.35),.98)
# aviso: un lamento que sube
s=2.6;k=t(s); x=sum(tono(h*np.interp(k,[0,2.2,2.6],[1,1.5,1.52])*(1+.006*np.sin(2*np.pi*5*k)))*g for h,g in ((98,1),(99.3,.8),(147,.5),(196,.35),(294,.15))); esc('aviso',sala(sat(x*.5+f(ru(s),300,2500)*.25*(k/s)**2)*np.interp(k,[0,.5,2.2,2.6],[0,.7,1,0]),1.5,.4),.75)
# pulso: tiron
s=2.4;k=t(s); x=tono(np.interp(k,[0,.18,2.4],[150,42,26]))*np.exp(-k*1.7)*1.5+f(ru(s),60,1400)*np.exp(-k*3.2)*1.3+f(ru(s),500,5000)*np.interp(k,[0,.05,.9,1.4],[0,.5,.25,0])*(.5+.5*np.sin(2*np.pi*(3+5*k)*k)); esc('pulso',sala(sat(x,1.8),1.8,.3),.95)
# colapso: todo se va para adentro y se corta
s=9;k=t(s); q=k/s; x=sat(f(ru(s),40,700)*(.3+2*q**2))+f(ru(s),700,8000)*q**4*1.3+tono(np.interp(k,[0,s],[30,190]))*(.3+q*.7)+tono(np.interp(k,[0,s],[60.5,570]))*q**2*.5; x=sat(x,1.5)*np.interp(k,[0,.8,s-.06,s],[0,.45,1,0]); esc('colapso',x,.95)
# despertar: bocanada, corazon, y pajaritos lejos
s=6;k=t(s); o=np.zeros(len(k)); a=t(.75); g=f(ru(.75),700,5200)*np.sin(np.pi*np.minimum(1,a/.75))**.7*(.4+a); pon(o,g,.25,1.1); a=t(1.1); pon(o,f(ru(1.1),350,2300)*np.sin(np.pi*a/1.1)**1.2,1.25,.55); pon(o,f(ru(.9),350,2000)*np.sin(np.pi*t(.9)/.9),3.,.3)
for i,(h,g) in enumerate(((.1,1),(.32,.7),(.85,.95),(1.07,.65),(1.75,.8),(1.98,.5),(2.8,.55),(3.03,.35),(3.95,.35),(4.2,.2))): b=t(.24); pon(o,tono(np.interp(b,[0,.03,.24],[100,58,38]))*np.minimum(1,b/.004)*np.exp(-b/.055),h,g*1.3)
for i in range(16): b=t(.09); h=r.uniform(2900,4600); pon(o,tono(h+r.uniform(-900,900)*b/.09)*np.sin(np.pi*b/.09)**2,3+r.random()*2.7,.07)
esc('despertar',sala(o,.9,.2,150,6000),.85)
# meteorito cayendo
s=4;k=t(s); q=k/3.5; x=f(ru(s),50,500)*np.minimum(1,q)**2*2+f(ru(s),500,4000)*np.minimum(1,q)**3*.8+tono(np.interp(k,[0,3.5,4],[520,150,120])*(1+.02*np.sin(2*np.pi*17*k)))*.2*np.minimum(1,q); x*=(.75+.25*np.sign(np.sin(2*np.pi*23*k))); esc('meteorito',sat(x,1.6)*np.interp(k,[0,.4,3.5,4],[.1,.25,1,0]),.9,lejos=70)
s=3.6;k=t(s); x=tono(np.interp(k,[0,.08,.6,s],[170,62,36,26]))*np.exp(-k*1.9)*1.8+sat(f(ru(s),40,1600)*3)*np.exp(-k*3.4)*1.2+f(ru(s),1500,9000)*np.exp(-k*12)*1.2
for i in range(60): pon(x,f(ru(.05),300,3500)*np.exp(-t(.05)*70),.25+r.beta(1.2,3)*2.4,r.uniform(.05,.35))
esc('impacto',sala(sat(x,2.2),2,.3),1,lejos=48)
# cofre: silbido brillante que baja
s=5.6;k=t(s); x=sum(tono(np.interp(k,[0,5.5,s],[h*2.1,h,h])*(1+.004*np.sin(2*np.pi*6*k+h)))*g for h,g in ((262,1),(330,.7),(392,.6),(523,.45),(786,.2)))*.35+f(ru(s),400,3000)*np.interp(k,[0,1,4,s],[.3,.8,.3,0])*.5; esc('cofre_cae',sala(x*np.interp(k,[0,.4,5,s],[0,.7,1,0]),1.8,.4),.7,lejos=50)
s=1.8;k=t(s); x=tono(np.interp(k,[0,.05,.5],[160,80,55]))*np.exp(-k*11)*1.3+f(ru(s),200,1800)*np.exp(-k*22)
for i,h in enumerate((523,659,784,1047,1319)): b=t(1.5); pon(x,tono(h+0*b)*np.exp(-b*3.4)*(1+.3*tono(h*2.76+0*b)*np.exp(-b*9)),.06+i*.07,.26)
esc('cofre_llega',sala(x,1.6,.35,200,7000),.85,lejos=32)
# criatura
def voz(s,h0,h1,g): k=t(s); hz=np.interp(k,[0,s*.4,s],[h0,h1,h0*.7])*(1+.05*f(ru(s),None,9)*9); ph=np.cumsum(hz)/F; x=np.exp(-(ph%1)*7); return (f(x,180,700)*1.3+f(x,900,1900)*.5+f(ru(s),300,2600)*.35*(.4+.6*np.exp(-(ph%1)*3)))*np.sin(np.pi*k/s)**.7*g
esc('devorado',sala(voz(1.5,62,84,1)+.7*voz(1.5,93,70,1)[::-1],1.5,.45),.8,lejos=20); x=np.zeros(int(F*2.2)); pon(x,voz(1.4,110,48,1),0); a=t(.9); pon(x,f(ru(.9),200,5000)*(a/.9)**3,.7,.9); esc('devorado_muere',sala(x,1.2,.4),.85,lejos=20)
# monstruos
def grito(s,h,ruge=.5): k=t(s); hz=np.interp(k,[0,.06*s,.3*s,.8*s,s],h)*(1+.035*np.sin(2*np.pi*31*k)+.02*f(ru(s),None,20)*6); ph=np.cumsum(hz)/F; x=np.tanh(3*np.sin(2*np.pi*ph))+.6*np.tanh(3*np.sin(2*np.pi*ph*1.503+1)); return (f(x,500,5200)+ruge*f(ru(s),900,7000)*(.5+.5*np.sign(np.sin(2*np.pi*ph/4))))*np.interp(k,[0,.03*s,.7*s,s],[0,1,.8,0])
esc('aullador',sala(f(grito(.8,[380,720,640,420,300],.35),300,4200),1.2,.35),.7,lejos=28)
esc('chillido',sala(sat(grito(1.7,[500,1350,1250,1120,500],.7),1.6),2,.35),.95,lejos=40)
x=voz(1.2,120,210,1)*.8; 
for i in range(14): pon(x,f(ru(.03),1500,7000)*np.exp(-t(.03)*160),.1+i*.07+r.random()*.03,.6)
esc('cuchillas',sala(x,1.,.3),.75,lejos=20)
k=t(.7); x=f(ru(.7),900,8000)*np.exp(-((k-.14)/.07)**2)*1.1+sum(np.sin(2*np.pi*h*k)*g for h,g in((2310,.3),(3470,.22),(5210,.15)))*np.exp(-np.maximum(0,k-.14)*9)*(k>.12); esc('tajo',sala(x,.6,.2,200,8000),.8,lejos=20)
x=voz(1.3,48,66,1)
for i in range(18): pon(x,f(ru(.02),600,3500)*np.exp(-t(.02)*220),.05+i*.06+r.random()*.02,.9)
esc('tejedora',sala(x,1.,.3),.75,lejos=20)
k=t(.9); x=f(ru(.9),400,5000)*np.exp(-k*9)+tono(np.interp(k,[0,.25,.9],[900,240,170]))*np.exp(-k*5)*.6*(1+.4*np.sin(2*np.pi*38*k)); esc('hebra',sala(x,.8,.25),.8,lejos=24)
k=t(1.3); esc('armadura_prende',sala(sum(tono(np.interp(k,[0,.35,1.3],[h*.5,h,h]))*g for h,g in((110,.8),(165,.5),(220,.5),(440,.25),(660,.15)))*np.interp(k,[0,.3,1.3],[0,1,0])+f(ru(1.3),800,6000)*np.exp(-((k-.3)/.06)**2)*.7,1.2,.35),.7)
k=t(.9); esc('armadura_apaga',sala(sum(tono(np.interp(k,[0,.8],[h,h*.4]))*g for h,g in((110,.8),(165,.5),(220,.5),(440,.2)))*np.exp(-k*3.5),1.,.3),.6)
json.dump(S,open(R+'sounds.json','w'),indent=1); print(len(S))
