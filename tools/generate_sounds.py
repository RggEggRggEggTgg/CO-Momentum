import math, random, wave, struct, subprocess, tempfile, os
out='src/main/resources/assets/comomentum/sounds'
os.makedirs(out,exist_ok=True)
for name,duration,f in [('impact',.28,95),('dash',.24,350),('parry',.35,950)]:
 r=random.Random(7); rate=44100
 with tempfile.NamedTemporaryFile(suffix='.wav') as tmp:
  with wave.open(tmp.name,'wb') as w:
   w.setparams((1,2,rate,0,'NONE',''))
   samples=[]
   for i in range(int(rate*duration)):
    t=i/rate; phase=2*math.pi*(f*t+f*.03*(1-math.exp(-t/.06)))
    v=(.45*math.sin(phase)+.22*math.sin(phase*2.03)+.13*r.uniform(-1,1))*math.exp(-t*16)*min(1,t*800)
    samples.append(struct.pack('<h',int(v*30000)))
   w.writeframes(b''.join(samples))
  subprocess.run(['ffmpeg','-loglevel','error','-y','-i',tmp.name,'-c:a','libvorbis','-q:a','3',out+'/'+name+'.ogg'],check=True)
