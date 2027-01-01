// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.epic.EpicFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.Luzes;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

// The effects from before the remakes, fading into the smoke and fire of other people's attacks (UltCena.afunda does it for the new
// ones). Every shader of the mod is loaded through nova(), which adds that to it when it is read, so the files stay as they are.
public final class Mescla {
    // passes over the whole screen and skies
    private static final java.util.regex.Pattern NAO = java.util.regex.Pattern.compile("/fx_|_comp\\.|_lamps|_ceu|_sky|_pano|sd_abyss|sd_ov|io_sky");
    private static final String MAIN = "void main() {", SAIDA = "out vec4 fragColor;";
    // units nothing else here uses
    private static final int BRUMA = 10, COPIA = 11;

    // between abre() and fecha(): the world's effects are being drawn, with the camera's own matrices
    private static boolean janela, ha, luzes, copiou;
    // how far the body whose outline is being drawn is, or -1 (contorno)
    private static float corpo = -1;
    private static float dono = UltCena.quem(UltCena.NINGUEM), so = -1;
    private static boolean usou, usouAntes;
    // whose smoke there is, by the number that goes with each of FxDraw's quads (1 on; 0 = nobody's)
    private static final float[] DE_QUEM = new float[8], VOLTA = new float[16];
    private static int quantos, vaga, padrao = UltCena.NINGUEM;

    private Mescla() {
    }

    // ---------- whose it is ----------

    // Everything drawn from here on is of whoever has an attack of these characters up (nobody's when none has).
    public static void de(UltCena.Quem quem) {
        padrao = quem == null ? UltCena.NINGUEM : UltCena.donoDe(quem);
        poe(UltCena.quem(padrao));
    }

    // The next piece says whose it is: believed only when that one has an attack up, since the number may be anything else.
    public static void de(int id) {
        poe(UltCena.quem(UltCena.ataca(id) || EpicFx.fuma(id) ? id : padrao));
    }

    // Whose the pieces of this one count as when they are drawn by themselves.
    static int quem(int id) {
        return UltCena.ataca(id) || EpicFx.fuma(id) ? id : UltCena.NINGUEM;
    }

    static float dono() {
        return dono;
    }

    static void poe(float d) {
        dono = d;
        vaga = 0;
        for (int i = 0; i < quantos; i++) {
            if (DE_QUEM[i] == d) {
                vaga = i + 1;
            }
        }
        if (vaga == 0 && luzes && quantos < DE_QUEM.length && Luzes.serve(d)) {
            DE_QUEM[quantos++] = d;
            vaga = quantos;
        }
    }

    // What FxDraw adds to a quad's shape so that souls_vfx knows whose it is (souls_vfx.vsh).
    static int vaga() {
        marca();
        return vaga << 7;
    }

    public static void marca() {
        usou |= dono != so;
    }

    // Was anything of somebody else's than the big attacks' only owner on the screen in the last frame? Without it their smoke
    // doesn't have to say where it is.
    public static boolean usou() {
        return usouAntes || EpicFx.fuma();
    }

    // ---------- the frame (FxWorld) ----------

    // so: the only one with big attacks up, or -1
    public static void quadro(float so) {
        Mescla.so = so;
        usouAntes = usou;
        usou = false;
    }

    public static void abre() {
        janela = true;
        copiou = false;
        quantos = UltCena.nevoas(DE_QUEM, VOLTA);
        ha = quantos > 0;
        luzes = Luzes.ha();
        if (luzes && !ha) {
            System.arraycopy(Luzes.volta(), 0, VOLTA, 0, 16);
        }
        de(null);
    }

    // The outline laid over the finished picture (FxPost.kaioOutline) round a body so far away: it goes with the body into the smoke.
    static void contorno(int id, double longe, Runnable desenho) {
        abre();
        janela = luzes = false;
        ha &= Luzes.liga;
        de(id);
        corpo = (float) longe;
        try {
            desenho.run();
        } finally {
            corpo = -1;
            fecha();
        }
    }

    public static void fecha() {
        janela = false;
        ha = luzes = false;
        quantos = 0;
        de(null);
    }

    // ---------- the shaders ----------

    public static ShaderInstance nova(ResourceProvider arquivos, String nome, VertexFormat formato) throws IOException {
        return new Peca(arquivos, ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, nome), formato);
    }

    // The same for a shader that is put together elsewhere (Jinwoo's): its own main is called peca_ by then.
    public static String veste(String peca, String deQuem) {
        return peca + "\nfloat dono_;" + UltGl.BRUMA.replace("uBrm.y", "dono_") + Luzes.GLSL + """
                uniform sampler2D uBrmT; uniform mat4 uBrmI; uniform float uBrmM; uniform vec2 uBrmV; uniform float uBrmD[8];
                void main() { peca_(); if(uBrmM<.5) return; dono_=%s; vec2 q=gl_FragCoord.xy/uBrmV; vec4 p=uBrmI*vec4(vec3(q,%s)*2.-1.,1.); vec3 v=p.xyz/p.w;
                  if(uBrmL>.5&&fract(uBrmM)<.1){ vec3 n=uBrmM>2.5?face_(v):vec3(0.); fragColor.rgb+=acende_(fragColor.rgb,luz_(v,n,dono_),uBrmM<1.5?fragColor.a:1.); }
                  if(uBrm.x<.5) return;
                  float k=bruma_(q,length(v)); if(uBrmM<1.5) fragColor*=1.-k; else if(uBrmM<2.5) fragColor.a*=1.-k;
                  else fragColor.rgb=mix(fragColor.rgb,texelFetch(uBrmT,ivec2(gl_FragCoord.xy),0).rgb,k); }
                """.formatted(deQuem, peca.contains("gl_FragDepth=") || peca.contains("gl_FragDepth =") ? "gl_FragDepth" : "gl_FragCoord.z");
    }

    private static Resource le(ResourceProvider arquivos, ResourceLocation onde) {
        Resource r = arquivos.getResource(onde).orElse(null);
        String nome = onde.getPath();
        boolean contorno = nome.endsWith("/fx_kaio_outline.fsh");
        if (r == null || !nome.endsWith(".fsh") || !contorno && NAO.matcher(nome).find()) {
            return r;
        }
        try (var in = r.open()) {
            String s = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            if (contorno) {
                byte[] b = (s.replace("void main(){", "void peca_(){") + "\n" + UltGl.BRUMA
                        + "uniform float uBrmZ; void main(){ peca_(); if(uBrm.x>.5) fragColor.rgb=mix(fragColor.rgb,texture(DiffuseSampler,uv).rgb,bruma_(uv,uBrmZ)); }\n").getBytes(StandardCharsets.UTF_8);
                return new Resource(r.source(), () -> new ByteArrayInputStream(b), r::metadata);
            }
            if (!s.contains(MAIN) || !s.contains(SAIDA)) {
                return r;
            }
            boolean vfx = nome.endsWith("/souls_vfx.fsh");
            byte[] b = veste(s.replace(MAIN, "void peca_() {"), vfx ? "brmS>0&&brmS<9?uBrmD[brmS-1]:-9." : "uBrm.y").getBytes(StandardCharsets.UTF_8);
            return new Resource(r.source(), () -> new ByteArrayInputStream(b), r::metadata);
        } catch (IOException e) {
            return r;
        }
    }

    private static final class Peca extends ShaderInstance {
        private final Liga liga = new Liga();

        Peca(ResourceProvider arquivos, ResourceLocation nome, VertexFormat formato) throws IOException {
            super(onde -> java.util.Optional.ofNullable(le(arquivos, onde)), nome, formato);
        }

        @Override
        public void apply() {
            super.apply();
            liga.poe(getId());
        }
    }

    // Where one shader keeps what it is told of the smoke. poe: with the shader and its blending already on, before each draw.
    public static final class Liga {
        private int liga = -2, volta, modo, tela, donos, bruma, copia, longe;
        private boolean ligada;
        private Luzes.Fio luz;

        public void poe(int p) {
            if (janela) {
                marca();
            }
            if (!ha && !luzes && !ligada) {
                return;
            }
            if (liga == -2) {
                liga = GL20.glGetUniformLocation(p, "uBrm");
                volta = GL20.glGetUniformLocation(p, "uBrmI");
                modo = GL20.glGetUniformLocation(p, "uBrmM");
                tela = GL20.glGetUniformLocation(p, "uBrmV");
                donos = GL20.glGetUniformLocation(p, "uBrmD");
                bruma = GL20.glGetUniformLocation(p, "uBruma");
                copia = GL20.glGetUniformLocation(p, "uBrmT");
                longe = GL20.glGetUniformLocation(p, "uBrmZ");
                luz = new Luzes.Fio(p);
            }
            if (liga < 0) {
                return;
            }
            // solid ones turn into what is behind them; see-through ones thin out, by the way they are laid down
            float m = 0;
            if (corpo >= 0) {
                m = ha ? 1 : 0;
                GL20.glUniform1f(longe, corpo);
            } else if (ha || luzes) {
                int de = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
                m = !GL11.glIsEnabled(GL11.GL_BLEND) ? 3 : de == GL11.GL_ONE ? 1 : de == GL11.GL_SRC_ALPHA ? 2 : 0;
                if (m == 3 && GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING) != Minecraft.getInstance().getMainRenderTarget().frameBufferId) {
                    m = 1;
                }
                // what is only added is light itself: no other light shows on it
                if (m > 0 && m < 3 && GL11.glGetInteger(GL14.GL_BLEND_DST_RGB) == GL11.GL_ONE) {
                    m += .25f;
                }
            }
            boolean acesa = corpo < 0 && luz.poe(dono, donos >= 0 && luzes);
            if (!ha && !acesa) {
                m = 0;
            }
            ligada = m > 0;
            GL20.glUniform4f(liga, ha && m > 0 ? 1 : 0, dono, UltGl.SOME, UltGl.SOBRA);
            if (m == 0) {
                return;
            }
            if (ha && m == 3 && !copiou) {
                copiou = true;
                UltCena.retrato();
            }
            GL20.glUniform1f(modo, m);
            GL20.glUniformMatrix4fv(volta, false, VOLTA);
            GL20.glUniform1fv(donos, DE_QUEM);
            GL20.glUniform2f(tela, GlStateManager.Viewport.width(), GlStateManager.Viewport.height());
            int antes = GlStateManager._getActiveTexture();
            une(bruma, BRUMA, UltCena.bruma());
            une(copia, COPIA, UltCena.copia());
            GlStateManager._activeTexture(antes);
        }

        private static void une(int onde, int unidade, int textura) {
            GL20.glUniform1i(onde, unidade);
            GlStateManager._activeTexture(33984 + unidade);
            GlStateManager._bindTexture(textura);
        }
    }
}
