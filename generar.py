import wave,subprocess,glob,json,os
from piper import PiperVoice,SynthesisConfig
F={'no_pares':['¡No pares!','¡No pares, no pares!','¡Dale, no pares!'],'correte':['¡Correte, que vengo!','¡Correte que vengo!'],'go':['¡Gou! ¡Gou! ¡Gou! ¡Gou! ¡Vente!','¡Góu! ¡Góu! ¡Góu! ¡Góu, vente!','[[ɡˈow! ɡˈow! ɡˈow! ɡˈow!]] ¡Vente!','[[ɡˈow, ɡˈow, ɡˈow, ɡˈow, bˈente!]]','¡Gou, gou! ¡Gou, gou! ¡Vente!'],'gosolo':['¡Gou!','[[ɡˈow!]]','¡Góu!'],'vente':['¡Vente!','¡Vénte!']}
os.makedirs('salida',exist_ok=True)
for v in ('es_MX-claude-high',):
  p=PiperVoice.load(f'voces/{v}.onnx')
  for k,t in F.items():
    for i,x in enumerate(t):
      for j,(l,n,w) in enumerate(((.95,.667,.8),(.82,.85,.9),(1.05,.9,1.0))):
        for r in range(2):
          f=f'salida/{v[3:8]}{v[-0:]and""}_{k}_{i}{j}{r}.wav'
          with wave.open(f,'wb') as o: p.synthesize_wav(x,o,syn_config=SynthesisConfig(length_scale=l,noise_scale=n,noise_w_scale=w))
from faster_whisper import WhisperModel
import numpy as np
def audio(f): return np.frombuffer(subprocess.run(['ffmpeg','-loglevel','error','-i',f,'-af','apad=pad_dur=0.5','-ac','1','-ar','16000','-f','f32le','-'],capture_output=True,check=True).stdout,np.float32)
m=WhisperModel('small',compute_type='int8'); R={}
for f in sorted(glob.glob('salida/*.wav')):
  s,_=m.transcribe(audio(f),language='es',beam_size=5,initial_prompt='Go, go, go, go, vente. No pares. Correte que vengo.' if '_go' in f else None); s=list(s); R[os.path.basename(f)]=[' '.join(x.text.strip() for x in s),round(sum(x.avg_logprob for x in s)/max(1,len(s)),2)]
json.dump(R,open('salida/dice.json','w'),ensure_ascii=False,indent=0)
