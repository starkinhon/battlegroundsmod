// Namek's sky as Stark loved it in Freeza's preview (forja/freeza-boss-remake, imperador.js NAM): deep green, long flat clouds of
// a darker and a yellow green painted one over the other, always sliding
float fio(vec3 p) { p *= 5.2; return vn(p) * .60 + vn(p * 2.1 + 2.4) * .29 + vn(p * 4.3 + 4.8) * .11; }
vec3 sky(vec3 d, float t) {
    float y = max(d.y, 0.); vec3 c = mix(vec3(.30, .66, .42), vec3(.035, .33, .25), pow(smoothstep(0., .55, y), .75));
    if (d.y > .012) {
        vec2 p = d.xz * 120. / d.y; float n = fio(vec3(p.x * .0011 + t * .0006, .41, p.y * .0036)), m = fio(vec3(p.x * .0031 - t * .001, .77, p.y * .0085)), q = n * .72 + m * .34;
        float k = smoothstep(1150., 330., 120. / d.y) * smoothstep(.02, .1, d.y);
        c = mix(c, vec3(.30, .62, .24), smoothstep(.500, .515, q) * k * .8); c = mix(c, vec3(.80, .86, .34), smoothstep(.575, .590, q) * k * .72);
    }
    return mix(c, vec3(.36, .70, .47), smoothstep(.0, -.03, d.y));
}
