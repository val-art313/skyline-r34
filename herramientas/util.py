import numpy as np, cv2
rng=np.random.default_rng(7)
def ruido(h,w,c,seed=0,tile=True):
  r=np.random.default_rng(seed);g=r.random((c,c)); y=np.arange(h)/h*c;x=np.arange(w)/w*c;yi=y.astype(int);xi=x.astype(int);fy=y-yi;fx=x-xi;fy=fy*fy*(3-2*fy);fx=fx*fx*(3-2*fx)
  a=g[np.ix_(yi%c,xi%c)];b=g[np.ix_(yi%c,(xi+1)%c)];d=g[np.ix_((yi+1)%c,xi%c)];e=g[np.ix_((yi+1)%c,(xi+1)%c)]
  return (a*(1-fx)+b*fx)*(1-fy)[:,None]+(d*(1-fx)+e*fx)*fy[:,None]
def fbm(h,w,c=4,o=5,seed=0,g=.5):
  s=0;a=1;t=0
  for i in range(o): s=s+a*ruido(h,w,c<<i,seed+i*13);t+=a;a*=g
  return s/t
def ss(a,b,x): t=np.clip((x-a)/(b-a),0,1);return t*t*(3-2*t)
def mez(a,b,t): t=np.asarray(t);return np.asarray(a,float)*(1-t[...,None])+np.asarray(b,float)*t[...,None]
def grises(n,cont): return np.clip((n-.5)*cont+.5,0,1)
