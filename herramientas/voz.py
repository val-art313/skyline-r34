"""Hace las frases con Piper (voz es_MX-claude-high) y deja varias tomas en salida/, con lo que se entiende de cada una en dice.json. No forma parte del mod."""
import json,os,subprocess,glob,wave
import numpy as np
from piper import PiperVoice,SynthesisConfig
F={'esperame':['¡Esperáme, no me dejes atrás!','¡Esperame! ¡No me dejes atrás!'],'con_vos':['Con vos voy a donde sea.','¡Con vos voy a donde sea!'],'atras_mio':['¡Ponéte atrás mío!','¡Ponete atrás mío!'],'aguanta':['¡Aguantá, ya casi!','¡Aguantá! ¡Ya casi!']}
os.makedirs('salida',exist_ok=True); p=PiperVoice.load('voces/es_MX-claude-high.onnx')
for k,t in F.items():
  for i,x in enumerate(t):
    for j,(l,n,w) in enumerate(((.95,.667,.8),(.82,.85,.9),(1.05,.9,1.0))):
      for r in range(2):
        with wave.open(f'salida/{k}_{i}{j}{r}.wav','wb') as o: p.synthesize_wav(x,o,syn_config=SynthesisConfig(length_scale=l,noise_scale=n,noise_w_scale=w))
from faster_whisper import WhisperModel
m=WhisperModel('small',compute_type='int8'); R={}
for f in sorted(glob.glob('salida/*.wav')):
  a=np.frombuffer(subprocess.run(['ffmpeg','-loglevel','error','-i',f,'-af','apad=pad_dur=0.5','-ac','1','-ar','16000','-f','f32le','-'],capture_output=True,check=True).stdout,np.float32); s=list(m.transcribe(a,language='es',beam_size=5)[0]); R[os.path.basename(f)]=[' '.join(x.text.strip() for x in s),round(sum(x.avg_logprob for x in s)/max(1,len(s)),2)]
json.dump(R,open('salida/dice.json','w'),ensure_ascii=False,indent=0)
