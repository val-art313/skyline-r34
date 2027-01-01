"""Muestra el shader del cielo en un navegador, sin abrir el juego."""
import sys,re
from playwright.sync_api import sync_playwright
src=open('common/src/main/resources/assets/agujero_negro/shaders/core/cielo.fsh').read(); cuerpo=src.split('//CUERPO')[1].split('//FIN')[0]
fs='''#version 300 es
precision highp float; uniform vec4 A; uniform vec2 B; out vec4 o; '''+cuerpo+'''
void main(){ vec2 uv=gl_FragCoord.xy/512.0*2.0-1.0; vec4 c=B.x<0.5?luna(uv,A.x,B.y):agujero(uv,A.x,A.y,A.w); vec3 cielo=mix(vec3(0.86,0.36,0.13),vec3(0.42,0.11,0.05),uv.y*0.5+0.5); if(B.x<0.5) cielo=mix(vec3(0.47,0.65,1.0),cielo,B.y); if(B.x<0.5&&max(abs(uv.x),abs(uv.y))<0.25) cielo=vec3(1.0,1.0,0.8); o=vec4(c.rgb+cielo*(1.0-c.a),1.0);} '''
html='<body style="margin:0;background:#000"><script>const FS=`'+fs+'''`;let D=[[1,1,1,0,1,0],[6,1,1,0.6,1,0],[2,1,1,0,0,0.3],[3,1,1,0,0,1]];for(const d of D){const c=document.createElement('canvas');c.width=c.height=512;document.body.append(c);const g=c.getContext('webgl2',{preserveDrawingBuffer:true});const s=(t,x)=>{const h=g.createShader(t);g.shaderSource(h,x);g.compileShader(h);if(!g.getShaderParameter(h,g.COMPILE_STATUS))console.log(g.getShaderInfoLog(h));return h};const p=g.createProgram();g.attachShader(p,s(g.VERTEX_SHADER,`#version 300 es
in vec2 p;void main(){gl_Position=vec4(p,0,1);}`));g.attachShader(p,s(g.FRAGMENT_SHADER,FS));g.linkProgram(p);g.useProgram(p);g.bindBuffer(g.ARRAY_BUFFER,g.createBuffer());g.bufferData(g.ARRAY_BUFFER,new Float32Array([-1,-1,3,-1,-1,3]),g.STATIC_DRAW);g.enableVertexAttribArray(0);g.vertexAttribPointer(0,2,g.FLOAT,false,0,0);g.uniform4f(g.getUniformLocation(p,'A'),d[0],d[1],d[2],d[3]);g.uniform2f(g.getUniformLocation(p,'B'),d[4],d[5]);g.drawArrays(g.TRIANGLES,0,3);}</script>'''
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']); g=b.new_page(viewport={'width':1040,'height':1040}); g.on('console',lambda m:print(m.text)); g.set_content(html); g.wait_for_timeout(1500); g.screenshot(path=sys.argv[1]); b.close()
