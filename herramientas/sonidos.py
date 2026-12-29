import numpy as np,subprocess,os
SR=44100;D='/home/claude/mod/common/src/main/resources/assets/clown_stand/sounds';os.makedirs(D,exist_ok=True);r=np.random.default_rng(5)
from scipy.signal import butter,sosfilt
T=lambda s:np.arange(int(SR*s))/SR
def bp(x,a,b):return sosfilt(butter(2,[a,b],'band',fs=SR,output='sos'),x)
def pon(o,x,t,g=1):i=int(t*SR);n=min(len(x),len(o)-i);o[i:i+n]+=x[:n]*g
def madera(f,g=1):t=T(.16);return g*(np.sin(2*np.pi*f*t)*np.exp(-t*38)+.6*np.sin(2*np.pi*f*2.7*t)*np.exp(-t*55)+.5*bp(r.normal(size=len(t)),900,5000)*np.exp(-t*90))
def campana(f,d=.7):t=T(d);return sum(a*np.sin(2*np.pi*f*m*t)*np.exp(-t*k) for m,a,k in((1,1,5),(2.76,.45,8),(5.4,.2,13)))
def boing(f0=130,d=.75,p=1):
    t=T(d);f=f0*(1+.9*np.exp(-t*3)*np.sin(2*np.pi*(9+7*t)*t)+.6*t);x=np.sin(2*np.pi*np.cumsum(f)/SR);return (x+.35*np.sign(x)*.4+.2*np.sin(4*np.pi*np.cumsum(f)/SR))*np.exp(-t*4.2)*np.minimum(1,t*200)*p
def chirrido(f0,f1,d):
    t=T(d);q=t/d;f=f0+(f1-f0)*q+70*np.sin(2*np.pi*31*t);ph=2*np.pi*np.cumsum(f)/SR;x=np.sin(ph)+.5*np.sin(2*ph)+.3*np.sin(3*ph);am=(.55+.45*np.sign(np.sin(2*np.pi*46*t)))*np.sin(np.pi*q)**.5;return x*am*.5+bp(r.normal(size=len(t)),1500,6000)*.12*am
def g(n,x):
    x=x/np.abs(x).max()*.82;k=int(.01*SR);x[-k:]*=np.linspace(1,0,k);x.astype('<f4').tofile('/tmp/s.raw');subprocess.run(['ffmpeg','-loglevel','error','-y','-f','f32le','-ar',str(SR),'-ac','1','-i','/tmp/s.raw','-c:a','libvorbis','-q:a','4',f'{D}/{n}.ogg'],check=True)
o=np.zeros(int(SR*1.5))
for i,(t,f) in enumerate(((.08,240),(.36,210),(.43,250),(.50,225),(.57,265),(.62,300),(.98,170),(1.0,190))):pon(o,madera(f),t,1.2 if i>5 else .8)
for i,f in enumerate((1046,1318,1568,2093)):pon(o,campana(f,.45),.12+i*.11,.16)
pon(o,campana(2637,.5),1.0,.25);g('arma',o)
o=np.zeros(int(SR*1.2));t=T(.5);pon(o,bp(r.normal(size=len(t)),200,4500)*np.exp(-t*16),0,1.3)
for i in range(26):pon(o,madera(r.uniform(180,520),r.uniform(.2,.8)),abs(r.normal())*.28+ .0)
for i in range(5):pon(o,campana(r.uniform(1400,3200),.4),.05+i*.09,.10)
g('rompe',o)
o=np.zeros(int(SR*.9));pon(o,boing(),0);pon(o,campana(1568,.5),.04,.2);g('resorte',o)
for k,(a,b) in enumerate(((620,1150),(980,560),(760,1350))):
    o=np.zeros(int(SR*.32));t=T(.14);pon(o,bp(r.normal(size=len(t)),500,3500)*np.sin(np.pi*t/.14)**2,0,.5);pon(o,chirrido(a,b,.15),.09,.9);t=T(.12);pon(o,np.sin(2*np.pi*(150-300*t)*t)*np.exp(-t*30),.10,1.1);g('globo%d'%(k+1),o)
o=np.zeros(int(SR*1.55))
for i,(t,a,b,d) in enumerate(((0,500,820,.2),(.27,760,520,.17),(.5,560,980,.22),(.8,900,600,.18),(1.05,640,1200,.3))):pon(o,chirrido(a,b,d),t,.8)
g('fuerza',o)
o=np.zeros(int(SR*.7));t=T(.6);f=2400*np.exp(-t*5)+700;pon(o,np.sin(2*np.pi*np.cumsum(f)/SR)*np.exp(-t*9),0,.6);pon(o,bp(r.normal(size=len(t)),2500,9000)*np.exp(-t*26),0,.8);pon(o,campana(1975,.6),.01,.35);g('luz',o)
import json
S={n:{'subtitle':'subtitles.clown_stand.'+n,'sounds':[{'name':'clown_stand:'+q,'attenuation_distance':24} for q in fs]} for n,fs in dict(arma=['arma'],rompe=['rompe'],resorte=['resorte'],globo=['globo1','globo2','globo3'],fuerza=['fuerza'],luz=['luz']).items()}
json.dump(S,open(D+'/../sounds.json','w'),indent=1)
