"""Offline noise synthesis for short, nonmusical effects."""
import json,pathlib,subprocess
import numpy as np
root=pathlib.Path("src/main/resources/assets/killeffects")
(root/"sounds").mkdir(exist_ok=True)
rng=np.random.default_rng(58)
rate=44100
t=np.arange(2*rate)/rate
def noise(band):
    a=rng.normal(size=band*2+1)
    return np.interp(t*band,np.arange(a.size),a)
def hit(start,decay):
    u=np.maximum(t-start,0)
    return np.exp(-decay*u)*(1-np.exp(-320*u))
def sweep(mid,width):
    return np.exp(-((t-mid)/width)**2)
def thump(start):
    u=np.maximum(t-start,0)
    return np.sin(2*np.pi*(49*u-3*np.exp(-42*u)))*hit(start,8)
def grain(count):
    clicks=np.zeros_like(t)
    for _ in range(count):
        clicks+=hit(rng.uniform(.2,1.5),rng.uniform(60,200))
    return clicks*noise(11000)
sounds={
 "spark":grain(27)*.21+noise(860)*sweep(.42,.2)+thump(.51),
 "storm":noise(360)*sweep(.6,.42)+noise(5100)*hit(.61,16)+noise(78)*hit(.62,2)+thump(.62),
 "ward":noise(800)*sweep(.7,.24)+.38*grain(85)+noise(240)*sweep(.87,.16),
 "abyss":noise(134)*sweep(.74,.5)+noise(650)*hit(.86,4)+thump(.86),
 "cut":noise(3400)*sweep(.28,.06)+noise(580)*sweep(.44,.11)+thump(.48),
 "radiance":grain(110)*.28+noise(1150)*sweep(.89,.39)+thump(.84),
 "rustle":grain(170)*.31+noise(2500)*sweep(.44,.22)+noise(560)*sweep(.83,.36),
 "static":noise(7500)*sweep(.53,.33)*(noise(19)>.32)+thump(.62),
 "impact":noise(390)*sweep(.65,.39)+thump(.94)*1.8+noise(140)*hit(.95,3)+grain(28)*.3
}
for name,data in sounds.items():
    signal=data*np.clip(t*20,0,1)*np.clip((2-t)*5,0,1)
    signal=(signal*(.85/np.max(abs(signal)))).astype('<f4')
    subprocess.run(['ffmpeg','-y','-loglevel','error','-f','f32le','-ar',str(rate),'-ac','1','-i','pipe:0','-c:a','libvorbis','-q:a','5',str(root/'sounds'/(name+'.ogg'))],input=signal.tobytes(),check=True)
(root/'sounds.json').write_text(json.dumps({k:{'category':'player','sounds':['killeffects:'+k]} for k in sounds},indent=2))
