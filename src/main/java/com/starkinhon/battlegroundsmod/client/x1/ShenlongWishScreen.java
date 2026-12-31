// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;

import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.ShenlongVivo;
import com.starkinhon.battlegroundsmod.client.livro.Tela;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

// Shenlong's wish menu (preview shen.js, approved by Stark 2026-12-31): the dragon stays whole on the screen, alive
// (fx/ShenlongVivo), and says what each wish does; six wishes on each side of his head. The seven balls are the "are you
// sure": they light one by one while the click (or Enter) is held. "Dominar o mundo" is Pilaf's wish: he refuses it here and
// nothing is spent. Esc does not close it: the dragon waits for an answer.
public final class ShenlongWishScreen extends Folha {
    private static final List<String> WISHES = List.of("poder", "despertar", "alma", "deus", "dragao", "imortal", "tecnicas", "reviver", "tesouro",
            "senzu", "amigo", "dominar");
    private static final ResourceLocation[] ESFERA = new ResourceLocation[7];

    private static final Map<Character, Integer> PAL = Map.ofEntries(Map.entry('k', 0x1a1410), Map.entry('y', 0xffd23a), Map.entry('o', 0xf08a1c),
            Map.entry('w', 0xfff6d8), Map.entry('r', 0xe0362c), Map.entry('R', 0x8e1a14), Map.entry('b', 0x5ec8ff), Map.entry('B', 0x2a6fd0),
            Map.entry('g', 0x7ad24a), Map.entry('G', 0x2f7a2a), Map.entry('s', 0xcfd6de), Map.entry('S', 0x7b8794), Map.entry('c', 0x7ff3ff),
            Map.entry('C', 0x2aa7c4), Map.entry('p', 0xf2c2a0), Map.entry('n', 0x6b4a2a), Map.entry('e', 0x2fc06a), Map.entry('d', 0x9a6a20));

    private static final Map<String, String[]> ART = Map.ofEntries(Map.entry(
            "poder", new String[] {"......kk........", ".....kyyk.......", "....kyyyyk......", "...kyyyyyyk.....", "..kkkyyyykkk....", "....kyyyyk......",
                "....kyoyyk......", "....kyoyyk......", "....kyoyyk......", "..kkkkkkkkkk....", "..kooooooook....", "..kyyyyyyyyk....", "..kkkkkkkkkk...."}),
            Map.entry("reviver", new String[] {"................", "..kkk....kkk....", ".krrrk..krrrk...", "krwrrrkkrrrrrk..", "krwrrrrrrrrrrk..", "krrrrrrrrrrrrk..",
                "krrrrrrrrrrrRk..", ".krrrrrrrrrRk...", "..krrrrrrrRk....", "...krrrrrRk.....", "....krrrRk......", ".....krRk.......", "......kk........"}),
            Map.entry("alma", new String[] {".......k........", "......kbk.......", ".....kbbk.......", "....kbbbbk......", "...kbbcbbbk.....", "...kbccbbBk.....",
                "..kbbcwcbBBk....", "..kbccwccbBk....", "..kbcwwwcbBk....", "..kbcwwwcbBk....", "...kbcwcbBk.....", "....kbbbBk......", ".....kkkk......."}),
            Map.entry("imortal", new String[] {"..kkkkkkkkkk....", "..kdddddddk.....", "...kyyyyyk......", "...kyyyyyk......", "....kyyyk.......", ".....kyk........",
                "......k.........", ".....k.k........", "....k.y.k.......", "...k..y..k......", "...k.yyy.k......", "..kyyyyyyyk.....", "..kdddddddk.....",
                "..kkkkkkkkkk...."}),
            Map.entry("tesouro", new String[] {"................", "....kkkkkkk.....", "...kcwcccCCk....", "..kcwccccCCCk...", ".kkkkkkkkkkkkk..", ".kcwcccccccCCk..",
                "..kcwccccccCk...", "...kcwccccCk....", "....kcwcccCk....", ".....kcccCk.....", "......kcCk......", ".......kk.......", "................",
                "..kyyk.kyyk.kyk.", "..kook.kook.kok."}),
            Map.entry("senzu", new String[] {"................", "................", ".....kkkk.......", "....kgggGk......", "...kgwggggk.....", "..kgwgggggGk....",
                "..kgggggggGk....", "..kgggggggGk....", "...kgggggGk.....", "....kGGGGk......", ".....kkkk......."}),
            Map.entry("amigo", new String[] {"................", "...kkk....kkk...", "..knnnk..kkkkk..", "..kpppk..knnnk..", "..kpkpk..kpkpk..", "..kpppk..kpppk..",
                "...kkk....kkk...", "..kooook.kbbbbk.", ".kooooook.bbbbk.", ".kooooook.bbbbk.", ".kook.ook.bbbbk."}),
            Map.entry("dominar", new String[] {"................", "................", ".k....k....k....", ".kk..kyk..kk....", ".kyk.kyk.kyk....", ".kyykyyykyyk....",
                ".kyyyyryyyyk....", ".kyyyyyyyyyk....", ".kyryyyyyryk....", ".kyyyyyyyyyk....", ".kkkkkkkkkkk...."}),
            Map.entry("despertar", new String[] {".......k........", "......kyk.......", ".....kyoyk..k...", "....kyoooyk.kyk.", "....kyowoyk.kyk.",
                "...kyowwwoykyok.", "..kyoowwwooyook.", "..kyowwwwwoyook.", ".kyowwwwwwwooyk.", ".kyowwwwwwwwoyk.", ".kyoowwwwwwooyk.", "..kyoowwwwooyk..",
                "...kyyoooooyk...", "....kkkkkkkk...."}),
            Map.entry("dragao", new String[] {"................", "....kkkkkkkk....", "...kkooooookk...", "..kwwwoooooook..", ".kkwwwoooooookk.",
                ".kowwwooooooook.", ".kooooooroooook.", ".kooooorrrooook.", ".koooorrrrroodk.", ".kooooorrrooddk.", ".kooooororodddk.", ".kkooooooodddkk.",
                "..kooooooddddk..", "...kkooodddkk...", "....kkkkkkkk...."}),
            Map.entry("tecnicas", new String[] {"................", "..kkkkkkkkkkk...", ".knwwwwwwwwwnk..", ".knkkkkkkkkknk..", "..kwwwwwwwwwk...",
                "..kwbbwwwbbwk...", "..kwwbbbbbwwk...", "..kwwwbbbwwwk...", "..kwwbbbbbwwk...", "..kwbbwwwbbwk...", "..kwwwwwwwwwk...", ".knkkkkkkkkknk..",
                ".knwwwwwwwwwnk..", "..kkkkkkkkkkk..."}),
            Map.entry("deus", new String[] {"........kkkk....", ".......kwyyk....", "......kwyyk.....", ".....kwyyk......", "....kwyyykkkk...",
                "...kwyyyyyyyk...", "...kkkkkyyyk....", ".......kyyk.....", "......kyyk......", ".....kyyk.......", "....kyyk........", "...kyk..........",
                "...kk..........."}));

    // the twelve little pictures, side by side
    private static Tela icones;
    // the wish being held, how much of it (0 to 1), and the last ball that lit
    private String quer = "";
    private boolean segura;
    private float cheio;
    private int acesas;
    // ms since it was asked for and since it was granted (-1 = not yet)
    private float pediu = -1, feito = -1;
    private String nao = "", dito = null;
    private float naoAte = -1;

    public ShenlongWishScreen() {
        super(Component.translatable("shenlong.soulsbattlegrounds.menu"));
        for (int i = 0; i < 7; i++) {
            ESFERA[i] = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/item/esfera_dragao_" + (i + 1) + ".png");
        }
    }

    private static String tr(String k) {
        return I18n.get("shenlong.soulsbattlegrounds." + k);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    // The server granted it (ShenlongScene.state): the menu slides out and closes by itself.
    public void realizado() {
        if (feito < 0) {
            feito = 0;
            segura = false;
            treme = 12;
            a.toca("sagrado", -5);
        }
    }

    @Override
    protected boolean preso() {
        return segura || pediu >= 0 || feito >= 0;
    }

    private void escolhe(String w) {
        if (pediu >= 0 || feito >= 0) {
            return;
        }
        quer = w;
        if (w.equals("dominar")) {
            recusa(tr("desejo.dominar.resposta"));
            return;
        }
        segura = true;
        cheio = 0;
        acesas = 0;
        naoAte = -1;
        a.toca("puxa", -9);
    }

    private void recusa(String s) {
        nao = s;
        naoAte = te + 2600;
        ShenlongVivo.nega();
        a.toca("tranca", -6);
    }

    @Override
    public boolean mouseReleased(double x, double y, int botao) {
        segura = false;
        return true;
    }

    @Override
    public boolean keyReleased(int k, int scan, int mods) {
        if (teclaDeAcao(k)) {
            segura = false;
        }
        return super.keyReleased(k, scan, mods);
    }

    private String foco() {
        return segura || pediu >= 0 || feito >= 0 ? quer : em.startsWith("w:") ? em.substring(2) : "";
    }

    @Override
    protected void passo(float d) {
        String f = foco();
        int i = WISHES.indexOf(f);
        boolean calmo = segura || pediu >= 0 || feito >= 0 || i < 0;
        ShenlongVivo.olha(calmo ? 0 : i >= 6 ? 1 : -1, calmo ? 0 : 1 - i % 6 / 2.5f, feito >= 0 ? 0 : cheio);
        if (feito >= 0) {
            feito += d;
            if (feito > 460) {
                Minecraft.getInstance().setScreen(null);
            }
            return;
        }
        if (!f.equals(dito)) {
            dito = f;
            ShenlongVivo.diz(f.isEmpty() ? tr("fala.2") : tr("desejo." + f + ".desc"));
        }
        if (pediu >= 0) {
            pediu += d;
            if (pediu > 1500) {
                // it did not come: only the friend can be refused by the server (nobody else is here, or nobody is free)
                pediu = -1;
                cheio = 0;
                var rede = Minecraft.getInstance().getConnection();
                if (quer.equals("amigo")) {
                    recusa(I18n.get("message.soulsbattlegrounds.shenlong." + (rede != null && rede.getOnlinePlayers().size() > 1 ? "amigo_ocupado" : "sem_amigo")));
                }
            }
            return;
        }
        if (segura) {
            cheio = Math.min(1, cheio + d / 1000);
            int n = Mth.floor(cheio * 7 + .001f);
            if (n > acesas) {
                acesas = n;
                a.toca("liga", -10, .8f + n * .09f);
            }
            if (cheio >= 1) {
                segura = false;
                pediu = 0;
                PacketDistributor.sendToServer(new ModPayloads.ShenlongWish(quer));
            }
        } else if (cheio > 0) {
            cheio = Math.max(0, cheio - d / 260);
        }
    }

    // ---------------------------------------------------------------- the page

    @Override
    protected void pagina() {
        int[] R = ESMERALDA;
        float some = feito >= 0 ? sai(feito / 420) : 0, e = sai(te / 360) * (1 - some);
        // ink on both sides, so that the letters read well over the sky
        for (int y = a.y0 & ~1; y < 256; y += 2) {
            float w = (96 - sen(Math.max(0, y) / 255f * Math.PI) * 34 + dente(y, 3) * 2) * e, l = w - a.x0 * e;
            p.caixa(TINTA, a.x0, y, l, 2, .62f);
            p.caixa(TINTA, a.x1 - l, y, l, 2, .62f);
        }
        String foco = foco();
        for (int i = 0; i < WISHES.size(); i++) {
            desejo(i, foco, some, R);
        }
        fala(foco, some, R);
    }

    private void desejo(int i, String foco, float some, int[] R) {
        String w = WISHES.get(i);
        boolean dir = i >= 6;
        int j = i % 6;
        float ab = passa((te - 120 - j * 45) / 340, 1.2f) * (1 - some), v = Math.max(on("w:" + w), foco.equals(w) ? .6f : 0), y = 16 + j * 39, av = v * 9;
        float x = dir ? GW + 190 - 190 * ab - 44 - av : -190 + 190 * ab + 12 + av;
        String nome = tr("desejo." + w);
        float k = cabe(nome, 150, 4, false), n = p.larg(nome, k, false) + 18;
        a.placa(dir ? x - n - 4 : x + 30, y + 9, n + 10, 19, mist(TINTA, R[5], v), 1, dir ? -.3f : .3f);
        p.caixa(mist(R[2], R[6], v), x - 1, y + 1, 34, 34);
        p.caixa(mist(0x0A1A10, R[1], v), x, y + 2, 32, 32);
        p.imagem(icones().id, x, y + 2 - v * 2, 32, 32, i / 12f, 0, (i + 1) / 12f, 1, 0xFFFFFF, 1);
        a.esc(nome, dir ? x - 6 : x + 41, y + 14, v > .5f ? TINTA : PAPEL, k, dir ? 1 : -1, 1, false, -1);
        if (feito < 0) {
            bota("w:" + w, dir ? GW - 206 : 0, y - 1, 206, 37, () -> escolhe(w));
        }
    }

    // What he says, and the seven balls.
    private void fala(String foco, float some, int[] R) {
        float dy = some * 120 + (1 - sai(te / 300)) * 110;
        faixa(R, 258 + dy);
        if (te < naoAte) {
            linhas(nao, 320, 270 + dy, 560, 0xFF9682, 5, 0, 18, 1);
        } else if (foco.isEmpty()) {
            linhas(tr("fala.2"), 320, 270 + dy, 560, PAPEL, 5, 0, 18, 1);
        } else {
            a.esc(tr("desejo." + foco), 320, 267 + dy, R[6], 5, 0, 1, true, -1);
            String s = tr("desejo." + foco + ".desc");
            a.esc(s, 320, 286 + dy, PAPEL, cabe(s, 600, 4, false), 0, 1, false, -1);
        }
        int n = pediu >= 0 || feito >= 0 ? 7 : Mth.floor(cheio * 7 + .001f);
        for (int i = 0; i < 7; i++) {
            float x = 320 + (i - 3) * 27 - 9, y = 313 - (i < n ? 3 : 0) + dy;
            if (i < n) {
                luz(x + 9, y + 9, 17, 0xFF961E, .75f);
                p.imagem(ESFERA[i], x, y, 18, 18, 1);
            } else {
                p.imagem(Traco.cinza(p, ESFERA[i]), x, y, 18, 18, 1);
            }
        }
        if (feito < 0) {
            a.esc(tr(segura || pediu >= 0 ? "continua" : "segure"), 320, 341 - a.fora * .6f + dy, APAG, 3, 0, 1, false, -1);
        }
    }

    private Tela icones() {
        if (icones == null) {
            p.solta();
            icones = new Tela("desejos", 16 * 12, 16);
            for (int i = 0; i < 12; i++) {
                String[] art = ART.get(WISHES.get(i));
                for (int y = 0; y < Math.min(16, art.length); y++) {
                    for (int x = 0; x < Math.min(16, art[y].length()); x++) {
                        Integer c = PAL.get(art[y].charAt(x));
                        if (c != null) {
                            icones.p(i * 16 + x, y, c, 255);
                        }
                    }
                }
            }
            icones.sobe();
        }
        return icones;
    }
}
