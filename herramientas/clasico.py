import sys;sys.path.insert(0,'herramientas');from mano import *
import mano as M
from math import sin,pi,sqrt
def arco(sp,que,sube):
    a=sqrt(sp)*pi
    if que=='mano': A=tr(-.3*sin(a)+.64,.4*sin(2*a)-.6,-.4*sin(sp*pi)-.72)@R(45,'y')@R(sin(a)*70,'y')@R(sin(sp*sp*pi)*-20,'z'); B=tr(.64,-.6,-.72)@R(45,'y')
    else:
        A=tr(-.4*sin(a),.2*sin(2*a),-.2*sin(sp*pi))@tr(.56,-.52,-.72)@R(45+sin(sp*sp*pi)*-20,'y')@R(sin(a)*-20,'z')@R(sin(a)*-80,'x')@R(-45,'y'); B=tr(.56,-.52,-.72)
    return tr(0,sube*sin(sp*pi),0)@A@np.linalg.inv(B)
im=Image.new('RGB',(W*8,H*6));y=0
for que in('mano','espada','pico'):
    for s in((0,.3) if que=='mano' else (0,.14)):
        for i in range(8):
            Q=arco(i/7,que,s); M.mano=lambda q,Q=Q:Q; im.paste(dibuja(None,que),(i*W,y*H))
        y+=1
im.save('/tmp/a.png')
