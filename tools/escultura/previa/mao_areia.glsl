// Mão de areia do Gaara. Sobe = altura até onde a areia já se juntou (mundo), OlhoY = altura do olho, Desfaz = 0 a 1, Claro = luz do lugar, Corre = areia escorrendo
const vec3 LZ = normalize(vec3(-.45, .80, .55));
float pt(vec3 p) { return fract(sin(dot(p, vec3(12.9898, 78.233, 37.719))) * 43758.5453); }
float formado() { return Sobe - (OlhoY - vV.y) + gn(vO * 2.6) * .27; }
vec4 areia() {
    vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N; float fm = formado(); if (fm < 0.) discard; float dn = fbm3(vO * 2.1 + 5.3) * .5 + .5; if (dn < Desfaz) discard;
    float ao = vC.x, qu = vC.y * 2. - 1., fina = vF.x, occ = ao * ao * .55 + ao * .45, cp = fwidth(vO.x) + fwidth(vO.y) + fwidth(vO.z), perto = smoothstep(.030, .006, cp);
    // camadas que escorrem: riscos compridos no sentido da queda, entortados
    vec3 q = vec3(vO.x * 2.6, vO.y * .55 + Time * Corre, vO.z * 2.6), w = vec3(fbm3(q * .6), 0., fbm3(q * .6 + 4.)); float s = gn(q + w * 1.6), s2 = gn(vec3(vO.x * 7., vO.y * 1.1 + Time * Corre * 2.2, vO.z * 7.) + w * 2.), g = pt(floor(vO * 84.)), m = fbm3(vO * .8 + 3.1);
    vec3 Nb = normalize(N + vec3(s2 * .30 + (g - .5) * .35 * perto, s * .10, gn(vO * 9.) * .22)); float d = dot(Nb, LZ) * .5 + .5, x = d * .92 + m * .16 + .07; x = x * mix(.34, 1., occ) + max(qu, 0.) * .26 - max(-qu, 0.) * .26 - smoothstep(.25, .75, s) * .12;
    vec3 c = rampa(x, vec3(.200, .115, .050), vec3(.445, .290, .140), vec3(.760, .560, .310), vec3(.985, .840, .575));
    c = mix(c, vec3(.150, .082, .036), smoothstep(.45, .08, fina) * .62); c = mix(c, c * vec3(.74, .66, .56), smoothstep(.30, .70, s2) * .38);
    c = mix(c, vec3(1., .92, .72), step(.965, g) * .45 * perto * occ); c *= 1. - step(g, .07) * .28 * perto; c += vec3(.95, .74, .46) * pow(1. - abs(dot(N, V)), 3.) * .20 * occ;
    c = mix(c, vec3(.170, .098, .045), smoothstep(.16, .0, fm) * .5); c = mix(c, vec3(.140, .078, .035), smoothstep(Desfaz + .08, Desfaz, dn) * step(.001, Desfaz));
    return vec4(c * Claro, 1.);
}
vec4 contorno() { if (Mat > .5 && abs(vC.w - .5) > .465) discard; if (formado() < .05 || fbm3(vO * 2.1 + 5.3) * .5 + .5 < Desfaz + .02) discard; return vec4(vec3(.085, .044, .018) * Claro, 1.); }
