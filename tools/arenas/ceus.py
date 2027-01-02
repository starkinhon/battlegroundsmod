"""The living skies of the arenas (client/fx/ArenaSky): each ceus/<arena>.glsl, as approved in the web preview, turned into the
game's shader souls_ceu_<arena>. Run it again after changing one. Io and Beerus's planet have theirs written by hand.
A file may also have `vec3 stars(vec3 d, float t, vec3 c)`: points too small for the small picture, always worked out in full."""
import json, os, re
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = HERE + '/../../src/main/resources/assets/soulsbattlegrounds/shaders/core/'
HEAD = '''#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/%s.glsl: change it there.
uniform float Time;
uniform vec4 Veil;
// where the game's sun is, for the skies whose sun goes with it (w 0: each sky's own place for it)
uniform vec4 Sun;
// the same sky drawn first in a smaller picture (ArenaSky); SmallSize 0: this is that drawing
uniform sampler2D Small;
uniform vec2 SmallSize;
uniform vec2 Picture;
in vec3 vD;
out vec4 fragColor;
'''
TAIL = '''// What lies between the small pixels is known where they run straight on from one to the next, however fast; only where they bend
// (an edge, a thread of light) is the sky worked out.
vec3 px(ivec2 i) { return texelFetch(Small, clamp(i, ivec2(0), ivec2(SmallSize) - 1), 0).rgb; }
vec3 between() {
    vec2 at = gl_FragCoord.xy / Picture; ivec2 i = ivec2(floor(at * SmallSize - .5));
    vec3 a = px(i), b = px(i + ivec2(1, 0)), c = px(i + ivec2(0, 1)), d = px(i + 1), r = max(max(a, b), max(c, d)) - min(min(a, b), min(c, d));
    if (max(r.r, max(r.g, r.b)) > .021) {
        vec3 x = max(max(abs(px(i + ivec2(-1, 0)) + b - 2. * a), abs(a + px(i + ivec2(2, 0)) - 2. * b)), max(abs(px(i + ivec2(-1, 1)) + d - 2. * c), abs(c + px(i + ivec2(2, 1)) - 2. * d)));
        vec3 y = max(max(abs(px(i + ivec2(0, -1)) + c - 2. * a), abs(a + px(i + ivec2(0, 2)) - 2. * c)), max(abs(px(i + ivec2(1, -1)) + d - 2. * b), abs(b + px(i + ivec2(1, 2)) - 2. * d)));
        x += y; if (max(x.r, max(x.g, x.b)) > .080) return sky(normalize(vD), Time);
    }
    return texture(Small, at).rgb;
}
void main() {
    if (Veil.a >= 1.) { fragColor = vec4(Veil.rgb, 1.); return; }
    vec3 c = SmallSize.x > 0. ? between() : sky(normalize(vD), Time);
    if (SmallSize.x > 0.) c += stars(normalize(vD), Time, c);
    fragColor = vec4(mix(c, Veil.rgb, Veil.a), 1.);
}
'''
# Over the lands of the Souls world the sun of these goes where the game's is, so the glow, the shadows and the disc are one sun (Stark
# 2027-01-02: "2 sols"). Shibuya, Kyoto and Myoboku are a dusk and a dawn painted round a low sun: theirs stays (LandSkies hides the game's).
FOLLOW = ('kame', 'dagon', 'hanami', 'picos', 'templos', 'norte', 'nevoa', 'aldeia')
def follow(s):
    s, n = re.subn(r'const vec3 (SOL|SUN) = (vec3\([^)]*\));', r'vec3 \1 = Sun.w > 0. ? Sun.xyz : \2;', s)
    assert n == 1
    # the clouds keep a side in the shade with the sun straight above
    return re.sub(r'(SOL|SUN)\.xz', r'(Sun.w > 0. ? vec2(Sun.x, .45) : \1.xz)', s)
NONE = 'vec3 stars(vec3 d, float t, vec3 c) { return vec3(0.); }\n'
eye = [1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]
def u(n, *v): return dict(name=n, type='float', count=len(v), values=list(v))
JSON = dict(vertex='soulsbattlegrounds:souls_arena_sky', fragment='', samplers=[dict(name='Small')], uniforms=[
    dict(name='ModelViewMat', type='matrix4x4', count=16, values=eye), dict(name='ProjMat', type='matrix4x4', count=16, values=eye),
    u('Time', 0.), u('Veil', 0., 0., 0., 0.), u('Sun', 0., 0., 0., 0.), u('SmallSize', 0., 0.), u('Picture', 1., 1.)])
if __name__ == '__main__':
    base = open(HERE + '/ceus/base.glsl').read()
    # the arenas' and, from the preview of the Souls world (tools/mundo), the lands'
    for f in sorted(os.listdir(HERE + '/ceus')) + ['../../mundo/ceus/%s.glsl' % k for k in ('namek', 'paozu', 'terras', 'karin', 'deserto',
            'folha', 'morte', 'vale', 'chuva', 'myoboku', 'nevoa', 'vento', 'templos', 'kyoto', 'aldeia', 'dagon', 'jogo',
            'hanami', 'negra', 'shibuya', 'colonia', 'norte', 'picos')]:
        k = os.path.basename(f)[:-5]
        if k == 'base': continue
        s = open(HERE + '/ceus/' + f).read(); s = follow(s) if k in FOLLOW else s; n = 'souls_ceu_' + k
        open(OUT + n + '.fsh', 'w').write(HEAD.replace('arenas/ceus/%s', 'mundo/ceus/%s' if '/' in f else 'arenas/ceus/%s') % k + base + s + ('' if 'vec3 stars(' in s else NONE) + TAIL)
        json.dump(dict(JSON, fragment='soulsbattlegrounds:' + n), open(OUT + n + '.json', 'w'), indent=4)
        print(n)
