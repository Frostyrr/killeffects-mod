from PIL import Image
import numpy as np
rng=np.random.default_rng(44)
n=512
y,x=np.mgrid[-1:1:512j,-1:1:512j]
r=np.hypot(x,y)
a=np.arctan2(y,x)
out=Image.new('RGBA',(4096,4096))
def noise():
    return sum(np.asarray(Image.fromarray(rng.random((s,s)).astype('f')).resize((n,n),Image.Resampling.BICUBIC))*(6/s)**.82 for s in (6,12,24,48,96,192,384))-1.11
f,g,h=noise(),noise(),noise()
for i in range(64):
    t=i%15*2*np.pi/15
    w=f*np.cos(t)+g*np.sin(t)
    d=r+.14*w
    if i<15: v=np.exp(-3*r*r)*(.62+.51*w+.35*h)
    elif i<30: v=np.exp(-4*r*r)*(.68+.45*np.cos(5*a+15*d-t)+.2*h)
    elif i<45: v=np.exp(-7*np.abs(d-.6))*(.8+.32*h)
    elif i<60: v=np.exp(-6*x*x-3*y*y)*(.7+.35*np.sin(16*x+5*w+5*y-2*t)+.3*h)
    elif i==60: v=np.exp(-5*r*r)+np.exp(-45*r*r)
    elif i==61: v=np.exp(-10*np.sqrt(abs(x*y)))*2
    elif i==62: v=(((x*1.5)**2+(y*1.45)**2-1)**3+(x*1.5)**2*(y*1.45)**3<0)*1.
    else: v=np.ones_like(x)
    v=np.clip(v,0,1)
    alpha=v*np.clip((1-r)*5,0,1) if i<62 else v
    out.paste(Image.fromarray(np.uint8(255*np.stack([.78+.22*v,.55+.45*v,.38+.62*v,alpha],axis=2))),(i%8*n,i//8*n))
out.save('src/main/resources/assets/killeffects/flux.png')


