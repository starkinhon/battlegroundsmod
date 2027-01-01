// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL20;

import net.minecraft.world.phys.Vec3;

// The light one attack throws on somebody else's effects: smoke, stone, sand, whatever isn't light itself takes its colour on the
// side that faces it. Every attack says each frame where its light is (poe); the four strongest go to the shaders that already
// know whose each piece is (UltGl.comNevoa, Mescla.veste), so an attack never lights itself and a lone one stays as it was.
public final class Luzes {
    private static final int QUANTAS = 4;

    // dono: as UltCena.quem says it, and a quarter more when pieces that don't know whose they are may be this one's own
    private record Luz(Vec3 p, float r, float g, float b, float alcance, float dono) {
        float nota(Vec3 cam) {
            return Math.max(r, Math.max(g, b)) * alcance / (10 + (float) p.distanceTo(cam));
        }
    }

    private static List<Luz> vem = new ArrayList<>(), agora = new ArrayList<>();
    // for the shaders: where (from the camera, turned with it) and how far it goes; colour and whose
    static final float[] P = new float[QUANTAS * 4], C = new float[QUANTAS * 4], VOLTA = new float[16];
    private static int ha;
    private static boolean soltos;
    // for comparing in the test game
    public static boolean liga = true;

    private Luzes() {
    }

    // For the text of a shader: what the lights give at p (from the camera); n: which way it faces, or zero; eu: whose it is.
    public static final String GLSL = """

            uniform vec4 uBrmP[4]; uniform vec4 uBrmC[4]; uniform float uBrmL;
            vec3 luz_(vec3 p, vec3 n, float eu){ vec3 s=vec3(0.); if(eu<0.) return s;
              for(int i=0;i<4;i++){ if(float(i)>=uBrmL) break; float de=uBrmC[i].w; if(abs(de-eu)<.5||(eu>2040.&&fract(de)>.1)) continue;
                vec3 L=uBrmP[i].xyz-p; float d=length(L), a=uBrmP[i].w, f=(1.-smoothstep(a*1.4,a*3.6,d))/(1.+d*d/(a*a)*1.5);
                if(dot(n,n)>.5) f*=.25+.75*max(dot(n,L)/max(d,.01),0.); s+=uBrmC[i].rgb*f; }
              return s/(1.+max(s.r,max(s.g,s.b))*.45); }
            vec3 acende_(vec3 c, vec3 l, float a){ // what is light itself takes none: too bright, or bright and of one strong colour (fire)
              a=max(a,.08); float m=max(c.r,max(c.g,c.b)), s=(m-min(c.r,min(c.g,c.b)))/max(m,1e-3); m/=a;
              float k=(1.-smoothstep(.95,1.4,m))*(1.-smoothstep(.45,.8,s)*smoothstep(.12,.38,m)), f=max(l.r,max(l.g,l.b));
              if(f<1e-3) return vec3(0.); float t=1.-exp(-f*2.4); // pale smoke has no room left for more light: it leans to its colour
              return k*(c*(l/f-1.)*t*.92*smoothstep(.06,.5,m)+l*(c*(2.7-1.85*smoothstep(.2,.7,m))+.07*a*(1.-smoothstep(.2,.7,m)))); }
            vec3 face_(vec3 p){ vec3 n=cross(dFdx(p),dFdy(p)); float k=length(n); return k<1e-9?vec3(0.):dot(n,p)>0.?-n/k:n/k; }
            """;

    public static boolean quer() {
        return UltCena.mistura() && UltCena.on();
    }

    // alcance: blocks to where it is at a quarter or so of what it was
    static void poe(Vec3 p, float r, float g, float b, float forca, float alcance, float dono) {
        if (p == null || !(forca > .02f) || !(alcance > .1f) || !Float.isFinite(r + g + b + forca + alcance) || !quer()) {
            return;
        }
        float k = Math.min(forca, 1.6f), d = dono;
        if (d >= 2047) {
            // nobody knows whose it is: it could be lighting its own
            return;
        }
        // what is close together is one light
        for (int i = 0; i < vem.size(); i++) {
            Luz x = vem.get(i);
            if (x.dono == d && x.p.distanceToSqr(p) < .16 * alcance * alcance) {
                float a = Math.max(x.r, Math.max(x.g, x.b)), c = Math.max(r, Math.max(g, b)) * k, t = c / Math.max(a + c, 1e-3f), teto = Math.min(1, 1.6f / Math.max(a + c, 1e-3f));
                vem.set(i, new Luz(x.p.lerp(p, t), (x.r + r * k) * teto, (x.g + g * k) * teto, (x.b + b * k) * teto, Math.max(x.alcance, alcance), d));
                return;
            }
        }
        if (vem.size() < 64) {
            vem.add(new Luz(p, r * k, g * k, b * k, alcance, d));
        }
    }

    public static void poe(Vec3 p, float[] cor, float forca, float alcance, int dono) {
        poe(p, cor, forca, alcance, UltCena.quem(dono));
    }

    static void poe(Vec3 p, float[] cor, float forca, float alcance, float dono) {
        poe(p, cor[0], cor[1], cor[2], forca, alcance, dono);
    }

    // A light that goes with its owner all the time, whatever kit they have.
    static void aura(Vec3 p, float[] cor, float forca, float alcance, int dono) {
        poe(p, cor, forca, alcance, UltCena.quem(dono) + .25f);
    }

    static void poe(LuaPele.Luz l, float forca, int dono) {
        if (l != null) {
            poe(l.pos(), l.cor(), l.forca() * forca, l.alcance() / 1.9f, dono);
        }
    }

    // Everybody's but the big ults', which say theirs in UltCena.
    public static void pele() {
        if (quer()) {
            LuaPele.luzes();
            LuffyPele.luzes();
            ShigPele.luzes();
            poe(MakimaPele.luz(), 1.3f, UltCena.NINGUEM);
        }
    }

    // UltCena.quadro: what was said in the last frame is what this one shows. soltos: is anybody up whose pieces don't say whose they are?
    static void quadro(Vec3 cam, Matrix4f vista, Matrix4f lente, boolean soltos) {
        List<Luz> x = agora;
        agora = vem;
        vem = x;
        vem.clear();
        ha = 0;
        Luzes.soltos = soltos;
        if (agora.isEmpty() || !quer()) {
            return;
        }
        if (agora.size() > QUANTAS) {
            agora.sort((a, b) -> Float.compare(b.nota(cam), a.nota(cam)));
        }
        ha = Math.min(QUANTAS, agora.size());
        for (int i = 0; i < ha; i++) {
            Luz l = agora.get(i);
            Vector3f p = vista.transformPosition(l.p.subtract(cam).toVector3f());
            P[i * 4] = p.x;
            P[i * 4 + 1] = p.y;
            P[i * 4 + 2] = p.z;
            P[i * 4 + 3] = l.alcance;
            C[i * 4] = l.r;
            C[i * 4 + 1] = l.g;
            C[i * 4 + 2] = l.b;
            C[i * 4 + 3] = l.dono;
        }
        new Matrix4f(lente).invert().get(VOLTA);
    }

    // How many lights a piece of this one has to look at: none when they are all its own.
    static int pra(float dono) {
        if (!liga || dono > 2040 && !soltos) {
            return 0;
        }
        for (int i = 0; i < ha; i++) {
            if (Math.abs(C[i * 4 + 3] - dono) > .5f) {
                return ha;
            }
        }
        return 0;
    }

    // Is there anything for a piece of this one to know whose it is for?
    public static boolean serve(float dono) {
        return ha > 0 && (dono <= 2040 || soltos);
    }

    // The same for the shaders outside the ults (Mescla.Liga).
    public static final class Fio {
        private final int p, c, l;
        private boolean ligada;

        public Fio(int programa) {
            p = GL20.glGetUniformLocation(programa, "uBrmP");
            c = GL20.glGetUniformLocation(programa, "uBrmC");
            l = GL20.glGetUniformLocation(programa, "uBrmL");
        }

        // muitos: its quads may be of more than one
        public boolean poe(float dono, boolean muitos) {
            int n = muitos ? ha : pra(dono);
            if (n > 0) {
                GL20.glUniform4fv(p, P);
                GL20.glUniform4fv(c, C);
            }
            if (n > 0 || ligada) {
                GL20.glUniform1f(l, n);
            }
            ligada = n > 0;
            return ligada;
        }
    }

    public static float[] volta() {
        return VOLTA;
    }

    public static boolean ha() {
        return liga && ha > 0;
    }
}
