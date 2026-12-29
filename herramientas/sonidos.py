"""Todos los sonidos, sintetizados."""
import numpy as np,subprocess,json,os; from scipy.signal import butter,sosfilt,fftconvolve
R='common/src/main/resources/assets/apagon/';F=44100;r=np.random.default_rng(4)
t=lambda s:np.arange(int(F*s))/F
def f(x,a,b,o=2): return sosfilt(butter(o,[a,b],'band',fs=F,output='sos'),x) if a and b else sosfilt(butter(o,b or a,'low' if b else 'high',fs=F,output='sos'),x)
def ru(s): return r.normal(0,1,int(F*s))
def env(n,a,d): k=np.arange(n)/F; return np.minimum(1,k/max(a,1e-4))*np.exp(-np.maximum(0,k-a)/d)
def sala(x,s=.6,m=.25): h=ru(s)*np.exp(-t(s)*5/s); h=f(h,150,5000); y=fftconvolve(x,h)/np.sqrt((h**2).sum()); o=np.zeros(len(y)); o[:len(x)]=x; return o*(1-m)+y*m
def pon(o,x,s,g=1): i=int(s*F); n=min(len(x),len(o)-i); o[i:i+n]+=x[:n]*g
def sat(x,k=1.5): return np.tanh(x*k)/np.tanh(k)
S={}
def esc(n,x,pico=.85,lazo=False,lejos=16,subt=True):
  x=np.asarray(x)
  if lazo: m=int(F*.12); w=np.linspace(0,1,m); y=x[:-m].copy(); y[:m]=y[:m]*np.sqrt(w)+x[-m:]*np.sqrt(1-w); x=y
  else: m=int(F*.004); x[:m]*=np.linspace(0,1,m); m=min(len(x)//4,int(F*.03)); x[-m:]*=np.linspace(1,0,m)
  x=x/np.abs(x).max()*pico; p=subprocess.run(['ffmpeg','-loglevel','error','-y','-f','f32le','-ar','44100','-ac','1','-i','-','-c:a','libvorbis','-q:a','4',R+f'sounds/{n}.ogg'],input=x.astype('<f4').tobytes(),check=True)
  S[n]={'sounds':[{'name':'apagon:'+n,'attenuation_distance':lejos}],**({'subtitle':'subtitles.apagon.'+n} if subt else {})}
def motor(s,hz0,hz1=None):
  k=t(s); hz=np.linspace(hz0,hz1 or hz0,len(k)) if np.isscalar(hz0) else hz0; ph=np.cumsum(hz)/F; p=ph%1; g=np.exp(-p*9)*(1+.12*np.sin(2*np.pi*ph/4)+.1*np.sin(2*np.pi*ph/7)); x=g*np.sin(2*np.pi*p*3.2)+.5*g*f(ru(s),60,900)*.9; return sat(f(x,45,1500)+.10*f(ru(s),700,3500)*(.4+g)+.18*np.sin(2*np.pi*ph*2)*.5,1.8)
esc('motor',motor(3.12,25),.7,True,26)
def tirar(): k=t(.55); z=np.sin(2*np.pi*np.cumsum(60+260*np.sin(np.pi*np.minimum(1,k/.4)))/F); return f(ru(.55)*(.5+.5*np.sign(z)),300,4500)*np.sin(np.pi*np.minimum(1,k/.55))**.6
esc('cuerda',sala(np.concatenate([tirar(),motor(.45,14,5)*np.linspace(.8,0,int(F*.45))*.5])),.7)
k=t(1.5); hz=np.interp(k,[0,.3,.5,.7,1.5],[8,13,10,20,25]); esc('arranque',motor(1.5,hz)*np.interp(k,[0,.1,1.2,1.5],[.3,.8,1,.6]),.85,lejos=24)
k=t(1.6); hz=np.interp(k,[0,.7,1.6],[25,13,3]); esc('ahogo',motor(1.6,hz)*np.interp(k,[0,1,1.6],[1,.7,0]),.8,lejos=24)
o=np.zeros(int(F*1.1)); pon(o,f(ru(.05),500,7000)*env(int(F*.05),.0005,.008),0,2); pon(o,np.sin(2*np.pi*88*t(.3))*env(int(F*.3),.001,.06),0,1.3); pon(o,f(ru(.6),900,9000)*(r.random(int(F*.6))>.96)*env(int(F*.6),.001,.16),.02,1.8); esc('termica',sala(o,.7,.3),.95,lejos=24)
o=np.zeros(int(F*.18)); pon(o,f(ru(.03),1200,9000)*env(int(F*.03),.0003,.004),0,1); pon(o,np.sin(2*np.pi*420*t(.05))*env(int(F*.05),.0003,.01),.002,.8); pon(o,f(ru(.03),1800,9000)*env(int(F*.03),.0003,.003),.05,.7); esc('interruptor',o.copy(),.6); esc('linterna',f(o.copy(),1500,12000),.6)
k=t(1.0); z=sum(np.sin(2*np.pi*100*h*k+h)/h**.8 for h in(1,2,3,4,6,9)); g=(np.sin(2*np.pi*7*k)+np.sin(2*np.pi*11.3*k+1)>.1)*1.; g=f(g,None,60); esc('zumbido',sat(z*g+.35*f(ru(1),2500,9000)*g)*np.interp(k,[0,.05,.8,1],[0,1,1,0]),.6,lejos=20)
o=np.zeros(int(F*.7))
for i in range(26): pon(o,f(ru(.03),1500,14000)*env(int(F*.03),.0002,.004),r.beta(1,2.6)*.6,r.uniform(.3,1.2))
pon(o,f(ru(.12),300,8000)*env(int(F*.12),.0004,.03),0,1.4); esc('chispa',sala(o,.4,.2),.85,lejos=20)
x=f(ru(2.2),500,9000)*(.75+.25*f(ru(2.2),None,6)*12); esc('estatica',x,.5,True,12)
k=t(.8); esc('alarma',sat(np.sin(2*np.pi*(820+240*(k%.4>.2))*k)+.4*np.sin(2*np.pi*(1640+480*(k%.4>.2))*k),2)*np.interp(k,[0,.01,.75,.8],[0,1,1,0]),.7,lejos=32)
def lat(g): return np.sin(2*np.pi*np.cumsum(np.interp(t(.22),[0,.03,.22],[95,58,38]))/F)*env(int(F*.22),.004,.055)*g
o=np.zeros(int(F*.62)); pon(o,lat(1),0); pon(o,lat(.7),.19); esc('corazon',o,.9,subt=False)
def aire(s,a,b,g): k=t(s); return f(ru(s),a,b)*np.sin(np.pi*k/s)**1.3*g
o=np.zeros(int(F*2.1)); pon(o,aire(.8,900,4200,1),.02); pon(o,aire(1.0,450,2600,.75),1.0); esc('respira',o,.45,lejos=10)
o=np.zeros(int(F*2.6))
for i,(s,g) in enumerate(((.0,1.5),(.55,1.1),(1.0,1.),(1.5,.8),(2.0,.6))): pon(o,aire(.32,700,5200,g)+0,s); pon(o,aire(.22,350,2200,g*.8),s+.3)
esc('jadeo',o,.9,lejos=18)
def golpe(g,h=70): n=int(F*.6); return (np.sin(2*np.pi*np.cumsum(np.interp(t(.6),[0,.05,.6],[h*2,h,h*.7]))/F)*env(n,.001,.09)*1.3+f(ru(.6),120,1800)*env(n,.0008,.035)+.5*f(ru(.6),700,3000)*env(n,.0005,.012))*g
o=np.zeros(int(F*.8)); pon(o,golpe(1),0); esc('golpe',sala(sat(o,2),.9,.35),1,lejos=30)
o=np.zeros(int(F*.4)); pon(o,golpe(.8,48)[:int(F*.35)],0); pon(o,f(ru(.12),900,5000)*env(int(F*.12),.02,.03),.05,.25); esc('paso',sala(o,.4,.2),.7,lejos=18)
s=2.1;k=t(s); g=np.zeros(len(k))
for h in(311,329,466,622,659,880,933,1245,1397): g+=np.sign(np.sin(2*np.pi*np.cumsum(h*(1+.03*np.sin(2*np.pi*r.uniform(5,9)*k)-.12*k/s))/F+r.random()*6))*r.uniform(.5,1)
x=f(g,250,6500)*.16+f(ru(s),300,9000)*.55*(1+.7*np.sign(np.sin(2*np.pi*31*k)))+sum(np.sin(2*np.pi*50*h*k)/h for h in range(1,9))*.4; esc('susto',sat(x*np.interp(k,[0,.004,.9,1.7,s],[0,1,.9,.35,0]),2.2),1,lejos=32)
s=12;k=t(s); x=sum(np.sin(2*np.pi*h*k+3*np.sin(2*np.pi*.07*k*(i+1)))*g for i,(h,g) in enumerate(((36,1),(54.3,.7),(73,.45),(109,.25),(146.8,.12))))+f(ru(s),90,420)*.5*(.5+.5*np.sin(2*np.pi*.11*k))+.05*np.sin(2*np.pi*np.cumsum(1180-30*k)/F)*np.sin(np.pi*k/s)**4; esc('ambiente',sala(x*np.interp(k,[0,2.5,9,12],[0,1,1,0]),1.6,.45),.75,lejos=32)
o=np.zeros(int(F*.35)); pon(o,f(ru(.05),900,8000)*env(int(F*.05),.0005,.008),0,1); pon(o,np.sin(2*np.pi*1900*t(.2))*env(int(F*.2),.0005,.03),.004,.35); pon(o,np.sin(2*np.pi*140*t(.2))*env(int(F*.2),.001,.03),.0,.7); esc('fusible',o,.75)
# la caja de musica gastada de la mascota: una melodia propia, desafinada
s=3.4; o=np.zeros(int(F*s)); no=[659,784,622,740,587,554,494]; 
for i,h in enumerate(no): n=int(F*1.2); h*=1-.012*i; pon(o,(np.sin(2*np.pi*h*t(1.2))+.4*np.sin(2*np.pi*h*2.76*t(1.2))*np.exp(-t(1.2)*9)+.2*np.sin(2*np.pi*h*5.4*t(1.2))*np.exp(-t(1.2)*18))*env(n,.002,.32),.05+i*(.24+.03*i),.8)
esc('risa',sala(o+f(ru(s),1500,6000)*.012,1.4,.4),.6,lejos=28)
s=2.4;k=t(s); hz=140+90*np.sin(2*np.pi*.8*k)+40*f(ru(s),None,5)*14; ph=np.cumsum(hz)/F; x=f(np.exp(-(ph%1)*14),300,3800)*np.interp(k,[0,.3,1.6,1.9],[0,1,.7,0]); pon(x,golpe(1.2),1.8); pon(x,f(ru(.05),900,7000)*env(int(F*.05),.0005,.01),0,.8); esc('puerta_hotel',sala(x,1.1,.35),.85,lejos=24)
json.dump(S,open(R+'sounds.json','w'),indent=1); print(len(S))
