// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.vai;

import java.util.List;
import java.util.Set;

import org.lwjgl.glfw.GLFW;

import com.starkinhon.battlegroundsmod.client.IntroHud;
import com.starkinhon.battlegroundsmod.client.Keybinds;
import com.starkinhon.battlegroundsmod.client.PowerSelectScreen;
import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

// A lesson of the introduction (preview intro.js, approved by Stark 2026-12-31): who the player is right now shows the move on
// the left and the real key goes down with it, one after the other. The game waits behind it.
public final class Licao extends Folha {
    private static final List<String> ORDEM = List.of("golpes", "movimento", "defesa", "katon", "lanca", "alma", "com_tudo", "voo", "aereo", "ele_vem", "devolver");
    private static final Set<String> GOKU = Set.of("voo", "aereo", "ele_vem", "devolver"), GUARDAM = Set.of("defesa", "devolver", "ele_vem"), ANDAM = Set.of("movimento", "lanca"),
            FOGO = Set.of("katon", "com_tudo");
    private static final Poses.P CORRE = Poses.pose("t 34 0 0, sobe 0 -1.6 0, bd -8 14 -8, be 8 14 -8, pd -2.4 1 8, pe 2.4 3.4 -8"),
            BLOQUEIA = Poses.pose("t 8 0 0, bd -1.2 23 6.4, be 1.2 21.4 6.8, pd -3.4 0 2, pe 3.4 0 -2"),
            VOA = Poses.pose("sobe 0 9 0, t -6 0 0, c -8 0 0, bd -10 13 -3, be 10 13 -3, pd -1.8 1 -2, pe 1.8 2.6 -1"),
            SELO = Poses.pose("t 4 0 0, bd -1 21 6.4, be 1 20.4 6.4, pd -3.6 0 2, pe 3.6 0 -1"),
            BATE = Poses.pose("t 4 34 0, bd -2 21 14, be 6 19 -2, pd -3 0 5, pe 3 .6 -5");
    private static final float VEZ = 1500;
    private static final int[] BRASA = Alma.rampa(18, .9f);

    private final String id;
    private final Dono d;
    private final Cena c = new Cena(a);
    private final String texto, aviso;
    private final List<String[]> teclas;
    private boolean disse;

    public Licao(String id) {
        super(Component.translatable("intro.soulsbattlegrounds.card." + id));
        this.id = id;
        d = Elenco.de(GOKU.contains(id) ? "goku" : "madara");
        texto = IntroHud.keys(IntroHud.opt("card." + id + ".text"));
        teclas = IntroHud.pairs(IntroHud.opt("card." + id + ".keys"));
        aviso = IntroHud.conflito(teclas);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    // The move in the middle of its way (0..1), out of the guard and back.
    static Poses.P golpe(String id, float q) {
        Poses.P para = ANDAM.contains(id) ? CORRE : GUARDAM.contains(id) ? BLOQUEIA : id.equals("voo") ? VOA : id.equals("alma") || FOGO.contains(id) ? SELO : BATE;
        float t = vai(lim(sen(q * Math.PI) * 1.5f));
        float[][] x = Poses.GUARDA.v(), y = para.v(), o = new float[x.length][];
        for (int i = 0; i < x.length; i++) {
            o[i] = new float[x[i].length];
            for (int k = 0; k < x[i].length; k++) {
                o[i][k] = mix(x[i][k], y[i][k], t);
            }
        }
        return new Poses.P(o);
    }

    // A big key, q = how far down it is; answers how wide it was.
    private float teclao(String k, float x, float y, float q) {
        int[] r = d.r();
        float t = p.larg(k, 6, true) > 80 ? p.larg(k, 4, true) > 90 ? 3 : 4 : 6, w = Math.max(30, p.larg(k, t, true) + 18), h = 28, b = Math.round(q * 4);
        p.caixa(0, x + 2, y + 5, w, h + 3, .6f);
        p.caixa(0x968880, x, y + 5, w, h);
        p.caixa(q > .5f ? r[5] : PAPEL, x, y + b, w, h);
        p.caixa(q > .5f ? r[6] : BRANCO, x + 2, y + b + 1, w - 4, 2);
        p.caixa(q > .5f ? r[4] : 0xDED2C4, x + 2, y + b + h - 4, w - 4, 3);
        a.esc(k, x + w / 2 + .5f, y + b + 14 - t, TINTA, t, 0, 1, true, -1);
        return w;
    }

    @Override
    protected void pagina() {
        int[] r = d.r();
        float e = sai(lim(te / 340)), o = a.fora;
        int n = Math.max(1, teclas.size()), vez = (int) (te / VEZ) % n;
        float q = lim((te % VEZ - 250) / 700), aperta = q > .04f && q < .5f ? 1 : 0, chao = 332 - o;
        c.fundo(GOKU.contains(id) ? "deserto" : "madara", 1.1f, 0, 1);
        a.cobre(TINTA, .42f);
        luz(150, 200, 150, r[5], .4f);
        ResourceLocation kj = Traco.kanji(p, d, r[4]);
        if (kj != null) {
            p.imagem(kj, 30, 40, 240, 240, .5f);
        }
        for (int j = -7; j <= 7; j++) {
            float l = Mth.sqrt(1 - j * j / 57.8f) * 92;
            p.caixa(TINTA, 150 - l, chao - 2 + j, l * 2, 1, .7f);
        }
        boolean anda = ANDAM.contains(id);
        float s = sen(q * Math.PI), des = anda ? s * (vez > 0 ? -50 : 70) : 0;
        if (anda && q > 0 && q < .8f) {
            for (int k = 1; k < 4; k++) {
                X1Arte.Modo m = new X1Arte.Modo().a(.22f).tinta(.8f);
                m.cor = r[5];
                m.contorno = 0;
                c.gente(d, 150 + des - k * (vez > 0 ? -16 : 16) * s, chao, 20 / 3f, 24, golpe(id, q), m);
            }
        }
        if (id.equals("alma")) {
            Traco.fogo(p::caixa, 150, chao - 2, 54, 190, r, a.t, .4f + .5f * s);
        }
        X1Arte.Modo m = Cena.modo(1.34f, PAPEL);
        m.rosto = 1;
        c.gente(d, 150 + des, chao, 20 / 3f, id.equals("golpes") || id.equals("aereo") ? 38 : 24, golpe(id, q), m);
        if (FOGO.contains(id) && q > .1f && q < .95f) {
            for (int k = 0; k < 3; k++) {
                Traco.fogo(p::caixa, 212 + k * 24, 270 - k * 6 - o, 22 + k * 8, 60 + k * 26, BRASA, a.t + k * 300, s);
            }
        }
        if (GUARDAM.contains(id) && q > 0 && q < 1) {
            for (int k = 0; k < 44; k++) {
                float g = k / 44f * Mth.TWO_PI;
                for (int j = 0; j < 2; j++) {
                    p.caixa(j > 0 ? r[6] : r[5], 150 + Mth.cos(g) * (66 + j * 3), 236 - o + Mth.sin(g) * (88 + j * 3), 3, 3, s);
                }
            }
        }
        if ((id.equals("golpes") || id.equals("aereo")) && q > .35f) {
            Traco.estalo(p, 226, 226 - o, (q - .35f) / .45f, r, 2.6f);
        }
        // the sheet
        for (int y = a.y0; y < a.y1; y++) {
            float x = 292 + (180 - y) * .24f + dente(y, 4) * 1.6f + (1 - e) * 360;
            p.caixa(r[5], x - 6, y, 7, 1);
            p.caixa(TINTA, x, y, a.x1 - x + 2, 1);
        }
        float X = 346 + (1 - e) * 300, k = cabe(getTitle().getString(), 262, 10, true), lt = p.larg(getTitle().getString(), k, true), y = 82 + o * .5f;
        a.titulo(getTitle().getString(), X + lt / 2 - 4, 48 + o * .5f, k, PAPEL, BRANCO, -1, 1);
        c.pincel(X, 66 + o * .5f, (int) Math.min(260, lt), r[4], 4, 3);
        y += linhas(texto, X - 4, y, 266, 0xE6DCE0, 5, -1, 17, 1) + 14;
        float passo = teclas.size() > 3 ? 41 : 46;
        for (int i = 0; i < teclas.size(); i++) {
            boolean sou = i == vez;
            float x = X - 6 - i * 8, yy = y + i * passo;
            if (sou) {
                a.placa(x - 14, yy - 6, 312, 44, r[2], 1, .24f);
            }
            List<String> cs = IntroHud.caps(teclas.get(i)[0]);
            boolean duas = cs.stream().anyMatch(IntroHud::repeat);
            for (String t : cs) {
                if (IntroHud.repeat(t)) {
                    a.esc(t, x + 4, yy + 10, r[6], 6, -1, 1, true, -1);
                    x += p.larg(t, 6, true) + 8;
                } else {
                    x += teclao(t, x, yy, !sou ? 0 : duas ? q > .04f && q < .2f || q > .3f && q < .46f ? 1 : 0 : aperta) + 6;
                }
            }
            String t = teclas.get(i)[1];
            float kt = cabe(t, a.x1 - a.lado - x - 14, 5, false);
            a.esc(t, x + 8, yy + 16 - kt, sou ? BRANCO : PAPEL, kt, -1, 1, false, -1);
        }
        if (!aviso.isEmpty()) {
            linhas(aviso, X - 18, Math.min(y + teclas.size() * passo, 290 - o), 270, RUIM);
        }
        String ok = IntroHud.opt("card." + id + ".button");
        ok = ok.isEmpty() ? IntroHud.opt("card.entendi") : ok;
        float v = on("in_ok"), w = 140, x = GW - w - 26 - a.lado + (1 - e) * 300, Y = 318 - o;
        a.placa(x + 4, Y + 4, w, 30, 0);
        a.placa(x, Y, w, 30, mist(r[4], r[6], v));
        a.esc(ok, x + w / 2 + 4, Y + 10, TINTA, cabe(ok, w - 20, 6, true), 0, 1, true, -1);
        bota("in_ok", x, Y - 2, w + 10, 36, this::pronto);
        int qual = ORDEM.indexOf(id);
        for (int i = 0; i < ORDEM.size() && qual >= 0; i++) {
            p.caixa(i == qual ? r[6] : i < qual ? r[4] : 0x5C4E56, X - 22 + i * 9, 334 - o, 6, 6);
        }
    }

    private void pronto() {
        if (te < 300) {
            return;
        }
        a.toca("forca", -9);
        onClose();
        if (id.equals("alma")) {
            // the lesson's button opens the Livro das Almas right there (the U)
            PowerSelectScreen.open();
        }
    }

    @Override
    public boolean keyPressed(int k, int scan, int mods) {
        if (k == GLFW.GLFW_KEY_SPACE || k == GLFW.GLFW_KEY_ENTER || k == GLFW.GLFW_KEY_KP_ENTER || k == GLFW.GLFW_KEY_ESCAPE || id.equals("alma") && Keybinds.SKILLS_MENU.matches(k, scan)) {
            pronto();
        }
        return true;
    }

    @Override
    public void removed() {
        if (!disse) {
            disse = true;
            // closed by a disconnect (IntroHud.clear on LoggingOut): nobody to tell
            if (Minecraft.getInstance().getConnection() != null) {
                PacketDistributor.sendToServer(new ModPayloads.IntroAck("card"));
            }
        }
        super.removed();
    }
}
