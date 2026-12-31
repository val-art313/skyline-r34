# Los sonidos se hacen con cuentas: no salen de ninguna grabacion.
import numpy as np, subprocess, sys, os
from scipy.signal import butter, sosfilt
from scipy.io import wavfile
R=44100; rng=np.random.default_rng(12); D=sys.argv[1]
def t(s): return np.arange(int(R*s))/R
def ruido(s): return rng.standard_normal(int(R*s))
def banda(x,a,b,o=2): return sosfilt(butter(o,[a/(R/2),min(b/(R/2),.99)],'band',output='sos'),x)
def bajo(x,b,o=2): return sosfilt(butter(o,b/(R/2),'low',output='sos'),x)
def alto(x,a,o=2): return sosfilt(butter(o,a/(R/2),'high',output='sos'),x)
def pon(o,x,en,g=1):
    i=int(en*R); n=min(len(x),len(o)-i); o[i:i+n]+=x[:n]*g
def golpe(f,cae,s=.12,arm=(1,2.76,5.4),g=(1,.5,.25)):
    q=t(s); return sum(b*np.sin(2*np.pi*f*a*q)*np.exp(-q*cae*(1+.6*i)) for i,(a,b) in enumerate(zip(arm,g)))
def chasquido(s,a,b,cae): q=t(s); return banda(ruido(s),a,b)*np.exp(-q*cae)
def eco(x,largo,mezcla,brillo):
    n=int(R*largo); h=ruido(largo)*np.exp(-np.arange(n)/R*6.9/largo); h=bajo(h,brillo); h/=np.sqrt((h**2).sum()); m=len(x)+n; y=np.fft.irfft(np.fft.rfft(x,m)*np.fft.rfft(h,m),m); o=np.zeros(m); o[:len(x)]=x; return o+y*mezcla
def sale(n,x,pico=.95,dur=1.6):
    x=np.tanh(dur*x/np.abs(x).max())/np.tanh(dur); x=x/np.abs(x).max()*pico; k=min(len(x),int(.03*R)); x[-k:]*=np.linspace(1,0,k)
    wavfile.write('/tmp/s.wav',R,(x*32767).astype(np.int16)); subprocess.run(['ffmpeg','-y','-loglevel','error','-i','/tmp/s.wav','-c:a','libvorbis','-q:a','5',f'{D}/{n}.ogg'],check=True)
def tiro(fuerza,grave,cola,seco,brillo):
    o=np.zeros(int(R*.5)); q=t(.5)
    pon(o,chasquido(.02,1800,brillo,420),0,2.2*seco); pon(o,chasquido(.12,300,4200,38),.0006,1.5); f=grave*(1+1.6*np.exp(-q*38)); pon(o,np.sin(2*np.pi*np.cumsum(f)/R)*np.exp(-q*17),0,1.5*fuerza); pon(o,bajo(ruido(.5),420)*np.exp(-q*13),.001,2.6*fuerza); return o
# AK-12: seca y rapida; tres variantes para que no suene repetida
for i in range(3):
    x=tiro(1,92+4*i,.3,1,11000); pon(x,golpe(2350+120*i,60,.07),.028,.16); pon(x,chasquido(.03,2500,9000,170),.045,.22); sale(f'ak12_tiro{i+1}',eco(x,.55,.42,2600),.92,2.4)
for i in range(2):
    x=tiro(1.7,56+3*i,.6,1.1,9000); pon(x,chasquido(.25,120,1500,14),.002,1.3); sale(f'escopeta_tiro{i+1}',eco(x,1.0,.62,1800),.97,2.8)
def mec(partes,s): 
    o=np.zeros(int(R*s))
    for en,x,g in partes: pon(o,x,en,g)
    return eco(o,.10,.22,5000)
def roce(s,a=900,b=5000): q=t(s); return banda(ruido(s),a,b)*np.sin(np.pi*q/s)**1.5
sale('cargador_sale',mec([(0,chasquido(.03,1500,7000,150),1),(.004,golpe(780,45),.6),(.03,roce(.16),.45)],.24),.6,1.3)
sale('cargador_entra',mec([(0,roce(.09),.4),(.085,chasquido(.04,900,6000,110),1.1),(.087,golpe(430,38),.9),(.13,golpe(1500,70),.35)],.26),.7,1.4)
sale('cerrojo',mec([(0,chasquido(.03,1800,8000,140),.8),(.004,golpe(1250,50),.5),(.02,roce(.10,1500,7000),.5),(.17,chasquido(.04,1200,8000,120),1.2),(.172,golpe(980,42),.9)],.34),.72,1.5)
sale('bomba_atras',mec([(0,roce(.09,500,4000),.7),(.075,chasquido(.045,700,5500,90),1.2),(.078,golpe(360,30),1)],.24),.8,1.5)
sale('bomba_adelante',mec([(0,roce(.08,600,4500),.6),(.07,chasquido(.045,900,6500,95),1.3),(.073,golpe(470,34),1),(.10,golpe(1300,60),.35)],.25),.85,1.5)
sale('cartucho',mec([(0,roce(.10,700,4500),.6),(.09,chasquido(.03,1200,6000,130),.8),(.092,golpe(640,50),.7)],.2),.6,1.3)
sale('mover',mec([(0,roce(.22,300,2600),1),(.10,golpe(900,60),.12)],.28),.35,1.1)
sale('ak12_sacar',mec([(0,roce(.24,300,3000),.8),(.20,chasquido(.03,1500,6500,130),.7),(.202,golpe(820,48),.5)],.36),.5,1.2)
sale('escopeta_sacar',mec([(0,roce(.28,250,2400),.9),(.22,golpe(420,40),.4)],.38),.5,1.2)
q=t(.07); sale('impacto',(np.sin(2*np.pi*1900*q)*np.exp(-q*70)+.4*chasquido(.07,2500,8000,160))*1.0,.7,1.2)
