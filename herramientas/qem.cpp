// Simplifica una malla con costuras de textura: junta dos puntos vecinos y conserva sus UV.
// entrada: nv nt meta / x y z u v / a b c      salida: igual
#include <bits/stdc++.h>
using namespace std; typedef array<double,3> V;
static V sub(V a,V b){return{a[0]-b[0],a[1]-b[1],a[2]-b[2]};} static V cr(V a,V b){return{a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]};} static double dt(V a,V b){return a[0]*b[0]+a[1]*b[1]+a[2]*b[2];} static double ln(V a){return sqrt(dt(a,a));}
struct Q{double q[10]={0}; void pl(V n,double d,double w){double v[4]={n[0],n[1],n[2],d};int k=0;for(int i=0;i<4;i++)for(int j=i;j<4;j++)q[k++]+=w*v[i]*v[j];} void add(const Q&o){for(int i=0;i<10;i++)q[i]+=o.q[i];} double e(V p)const{double v[4]={p[0],p[1],p[2],1},s=0;int k=0;for(int i=0;i<4;i++)for(int j=i;j<4;j++)s+=q[k++]*v[i]*v[j]*(i==j?1:2);return s;}};
int main(){int nv,nt,meta;scanf("%d%d%d",&nv,&nt,&meta);vector<V>p;vector<int>w(nv);vector<array<double,2>>uv(nv);map<array<long,3>,int>id;
 for(int i=0;i<nv;i++){V a;scanf("%lf%lf%lf%lf%lf",&a[0],&a[1],&a[2],&uv[i][0],&uv[i][1]);array<long,3>k={lround(a[0]*2000),lround(a[1]*2000),lround(a[2]*2000)};auto it=id.find(k);if(it==id.end()){it=id.emplace(k,p.size()).first;p.push_back(a);}w[i]=it->second;}
 // puntos con la misma uv en el mismo lugar son el mismo
 {map<array<long,3>,int>m;vector<int>r(nv);for(int i=0;i<nv;i++){array<long,3>k={w[i],lround(uv[i][0]*8192),lround(uv[i][1]*8192)};r[i]=m.emplace(k,i).first->second;}
 vector<array<int,3>>T;for(int i=0;i<nt;i++){array<int,3>t;scanf("%d%d%d",&t[0],&t[1],&t[2]);for(int&x:t)x=r[x];if(w[t[0]]!=w[t[1]]&&w[t[1]]!=w[t[2]]&&w[t[0]]!=w[t[2]])T.push_back(t);}
 int n=p.size();nt=T.size();vector<set<int>>ad(n);vector<Q>q(n);vector<char>viva(nt,1);vector<int>ver(n,0);
 auto nor=[&](array<int,3>&t){return cr(sub(p[w[t[1]]],p[w[t[0]]]),sub(p[w[t[2]]],p[w[t[0]]]));};
 map<pair<int,int>,vector<int>>ed;
 for(int i=0;i<nt;i++){V a=nor(T[i]);double l=ln(a);if(l<1e-12)l=1e-12;V u={a[0]/l,a[1]/l,a[2]/l};for(int k=0;k<3;k++){int x=w[T[i][k]],y=w[T[i][(k+1)%3]];ad[x].insert(i);q[x].pl(u,-dt(u,p[x]),l/2);ed[{min(x,y),max(x,y)}].push_back(i);}}
 for(auto&e:ed){auto&v=e.second;int x=e.first.first,y=e.first.second;bool costura=v.size()!=2;if(!costura){auto g=[&](int t,int c){for(int k:T[t])if(w[k]==c)return k;return -1;};costura=g(v[0],x)!=g(v[1],x)||g(v[0],y)!=g(v[1],y);}
  if(costura){V d=sub(p[y],p[x]);double L=ln(d);for(int t:v){V a=nor(T[t]);V m=cr(d,a);double l=ln(m);if(l<1e-12)continue;m={m[0]/l,m[1]/l,m[2]/l};q[x].pl(m,-dt(m,p[x]),L*L*(v.size()==1?20:4));q[y].pl(m,-dt(m,p[x]),L*L*(v.size()==1?20:4));}}}
 typedef tuple<double,int,int,int,int>E;priority_queue<E,vector<E>,greater<E>>h;auto push=[&](int a,int b){Q s=q[a];s.add(q[b]);double L=dt(sub(p[a],p[b]),sub(p[a],p[b]));h.push({s.e(p[b])+1e-5*L*L,a,b,ver[a],ver[b]});};
 for(auto&e:ed){push(e.first.first,e.first.second);push(e.first.second,e.first.first);}int quedan=nt;
 while(quedan>meta&&!h.empty()){auto[c,a,b,va,vb]=h.top();h.pop();if(va!=ver[a]||vb!=ver[b]||ad[a].empty())continue;
  map<int,int>paso;bool ok=true;set<int>na,nb;int comunes=0;for(int t:ad[a]){bool tb=false;int wa=-1,wb=-1;for(int k:T[t]){if(w[k]==a)wa=k;else na.insert(w[k]);if(w[k]==b){tb=true;wb=k;}}if(tb){comunes++;auto it=paso.emplace(wa,wb);if(it.first->second!=wb)ok=false;}}
  if(!ok||!comunes)continue;for(int t:ad[b])for(int k:T[t])if(w[k]!=b)nb.insert(w[k]);int ig=0;for(int x:na)if(x!=b&&nb.count(x))ig++;if(ig>comunes)continue;
  for(int t:ad[a]){bool tb=false;int wa=-1;for(int k:T[t]){if(w[k]==b)tb=true;if(w[k]==a)wa=k;}if(tb)continue;if(!paso.count(wa)){ok=false;break;}V o=nor(T[t]);array<int,3>u=T[t];for(int&k:u)if(w[k]==a)k=paso[k];V m=nor(u);double lo=ln(o),lm=ln(m);if(lm<1e-9||dt(o,m)<.35*lo*lm){ok=false;break;}}
  if(!ok)continue;vector<int>ts(ad[a].begin(),ad[a].end());for(int t:ts){bool tb=false;for(int k:T[t])if(w[k]==b)tb=true;if(tb){viva[t]=0;quedan--;for(int k:T[t])ad[w[k]].erase(t);}else{for(int&k:T[t])if(w[k]==a)k=paso[k];ad[b].insert(t);}}
  ad[a].clear();q[b].add(q[a]);ver[a]++;ver[b]++;set<int>ve;for(int t:ad[b])for(int k:T[t])if(w[k]!=b)ve.insert(w[k]);for(int x:ve){push(b,x);push(x,b);}}
 map<int,int>nu;vector<int>o;for(int i=0;i<nt;i++)if(viva[i])for(int k:T[i])if(nu.emplace(k,o.size()).second)o.push_back(k);printf("%zu %d\n",o.size(),quedan);for(int k:o)printf("%.6f %.6f %.6f %.6f %.6f %d\n",p[w[k]][0],p[w[k]][1],p[w[k]][2],uv[k][0],uv[k][1],k);for(int i=0;i<nt;i++)if(viva[i])printf("%d %d %d\n",nu[T[i][0]],nu[T[i][1]],nu[T[i][2]]);}}
