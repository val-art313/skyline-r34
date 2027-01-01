#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>

// La luna oscura que tapa al sol y el agujero negro. Todo se calcula aca, sin imagenes.
// ColorModulator = (tiempo en segundos, cuanto se formo de 0 a 1, brillo general, pulso)
// ModelOffset.x  = 0: la luna del eclipse   1: el agujero negro   ModelOffset.y = cuanto del sol esta tapado

layout(location = 0) in vec2 texCoord0;
layout(location = 0) out vec4 fragColor;

//CUERPO
float azar(vec2 p) { p = fract(p * vec2(123.34, 456.21)); p += dot(p, p + 45.32); return fract(p.x * p.y); }
float ruido(vec2 p, float vuelta) {
    vec2 i = floor(p), f = fract(p); f = f * f * (3.0 - 2.0 * f);
    float x0 = mod(i.x, vuelta), x1 = mod(i.x + 1.0, vuelta);
    return mix(mix(azar(vec2(x0, i.y)), azar(vec2(x1, i.y)), f.x), mix(azar(vec2(x0, i.y + 1.0)), azar(vec2(x1, i.y + 1.0)), f.x), f.y);
}

// El gas que gira: mas rapido cerca del centro. Se mezclan dos tandas para que nunca se estire del todo.
vec3 gas(vec3 p, float tiempo, vec3 dir) {
    float r = length(p.xz), a = atan(p.z, p.x) / 6.2831853 + 0.5, v = 1.25 / pow(r, 1.5), s = 0.0;
    for (int k = 0; k < 2; k++) {
        float f = fract(tiempo / 14.0 + float(k) * 0.5), g = a + v * (f - 0.5) * 14.0 * 0.55, w = 1.0 - abs(f * 2.0 - 1.0);
        float n = ruido(vec2(g * 10.0, r * 2.2 + float(k) * 17.0), 10.0) * 0.5 + ruido(vec2(g * 24.0, r * 5.5 + 7.0), 24.0) * 0.32 + ruido(vec2(g * 48.0, r * 12.0), 48.0) * 0.18;
        s += n * w;
    }
    float borde = smoothstep(2.6, 3.3, r) * (1.0 - smoothstep(6.0, 10.5, r));
    float t = clamp((r - 2.8) / 6.5, 0.0, 1.0);
    vec3 c = mix(mix(vec3(1.0, 0.93, 0.78), vec3(1.0, 0.55, 0.14), smoothstep(0.0, 0.3, t)), vec3(0.72, 0.13, 0.03), smoothstep(0.3, 1.0, t));
    vec3 tangente = normalize(vec3(-p.z, 0.0, p.x));
    float doppler = 1.0 + 0.55 * dot(tangente, -dir);
    return c * borde * (0.12 + 2.1 * s * s) * doppler * doppler * (1.9 - 1.2 * t);
}

vec4 agujero(vec2 uv, float tiempo, float forma, float pulso) {
    const float E = 11.0;
    vec2 q = uv * E; float giro = -0.32; q = mat2(cos(giro), -sin(giro), sin(giro), cos(giro)) * q;
    float b = length(q), sombra = 2.6;
    vec3 luz = vec3(0.0); float tapa = 0.0;
    float inclina = 0.17, ci = cos(inclina), si = sin(inclina);
    // un rayo por punto, doblado por la gravedad
    vec3 p = vec3(q, -14.0), d = vec3(0.0, 0.0, 1.0);
    p = vec3(p.x, ci * p.y - si * p.z, si * p.y + ci * p.z); d = vec3(d.x, ci * d.y - si * d.z, si * d.y + ci * d.z);
    vec3 h = cross(p, d); float h2 = dot(h, h); bool cae = false;
    for (int i = 0; i < 72; i++) {
        float r2 = dot(p, p), r = sqrt(r2);
        if (r < 1.02) { cae = true; break; }
        if (r > 20.0) break;
        float paso = clamp(r * 0.17, 0.06, 1.5); vec3 o = p;
        d += -1.5 * h2 * p / (r2 * r2 * r) * paso; p += d * paso;
        if (o.y * p.y < 0.0) {
            vec3 c = mix(o, p, o.y / (o.y - p.y)); float rc = length(c.xz);
            if (rc > 2.5 && rc < 10.6) { vec3 g = gas(c, tiempo, normalize(d)) * smoothstep(0.0, 0.2, forma * 1.2 - (rc - 2.5) / 8.1); luz += g * (1.0 - tapa); tapa = min(1.0, tapa + dot(g, vec3(0.30)) ); }
        }
    }
    if (cae) tapa = 1.0;
    // anillo de fotones y resplandor
    float anillo = exp(-pow((b - sombra) * 5.0, 2.0)) * 0.55; luz += vec3(1.0, 0.72, 0.38) * anillo;
    float halo = exp(-max(b - 2.4, 0.0) * 0.52) * (b > 2.45 ? 1.0 : 0.0); luz += vec3(1.0, 0.36, 0.08) * halo * (0.42 + 0.5 * pulso);
    float onda = exp(-pow((b - 2.6 - 8.0 * (1.0 - pulso)) * 1.6, 2.0)) * pulso; luz += vec3(1.0, 0.5, 0.2) * onda * 0.5;
    float dentro = 1.0 - smoothstep(8.2, 10.9, b); 
    luz *= dentro; tapa *= dentro;
    luz = luz * (1.0 + 0.6 * pulso); luz = 1.0 - exp(-luz * 1.5);
    return vec4(luz, max(tapa, clamp(max(luz.r, max(luz.g, luz.b)) * 0.6, 0.0, 1.0)));
}

// Una luna de dia, oscura y de pixeles como la del juego; cuando tapa al sol le asoma la corona.
vec4 luna(vec2 uv, float tiempo, float tapado) {
    vec2 g = (floor((uv * 0.5 + 0.5) * 64.0) + 0.5) / 64.0 * 2.0 - 1.0; float r = length(g), R = 0.34;
    vec4 c = vec4(0.0);
    float t = smoothstep(0.55, 1.0, tapado), a = atan(uv.y, uv.x), b = length(uv);
    float rayos = 0.55 + 0.45 * ruido(vec2(a * 3.8197, tiempo * 0.25), 24.0) + 0.35 * ruido(vec2(a * 7.6394 + 3.0, tiempo * 0.4 + 5.0), 48.0);
    float corona = exp(-max(b - R, 0.0) * 6.5) * rayos * t * (1.0 - smoothstep(0.7, 1.0, b));
    c.rgb = mix(vec3(1.0, 0.86, 0.62), vec3(1.0, 0.30, 0.06), smoothstep(0.0, 0.35, b - R)) * corona; c.a = corona * 0.5;
    if (r < R) {
        float m = azar(floor(g * 9.0) + 3.0) * 0.5 + azar(floor(g * 17.0) + 9.0) * 0.5; vec3 k = mix(vec3(0.115, 0.10, 0.125), vec3(0.20, 0.17, 0.19), m);
        k *= 1.0 - 0.75 * t; k += vec3(0.5, 0.16, 0.05) * smoothstep(R * 0.72, R, r) * (0.25 + 0.5 * t); c = vec4(k, 1.0);
    }
    return c;
}
//FIN

void main() {
    vec2 uv = texCoord0 * 2.0 - 1.0; float tiempo = ColorModulator.x, forma = ColorModulator.y, brillo = ColorModulator.z, pulso = ColorModulator.w;
    vec4 c = ModelOffset.x < 0.5 ? luna(uv, tiempo, ModelOffset.y) : agujero(uv, tiempo, forma, pulso);
    if (c.a <= 0.002 && dot(c.rgb, vec3(1.0)) <= 0.004) discard;
    fragColor = c * brillo;
}
