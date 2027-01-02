// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.starkinhon.battlegroundsmod.power.powers.aizen.AizenNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.toji.TjNet;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.CutsceneCamera;
import com.starkinhon.battlegroundsmod.client.fx.BnFx;
import com.starkinhon.battlegroundsmod.client.fx.DomainScene;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.FxPost;
import com.starkinhon.battlegroundsmod.client.fx.FxShaders;
import com.starkinhon.battlegroundsmod.client.fx.ItadoriDomainScene;
import com.starkinhon.battlegroundsmod.client.fx.OpmBlocks;
import com.starkinhon.battlegroundsmod.client.fx.Mescla;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.SpaceScene;
import com.starkinhon.battlegroundsmod.client.fx.SukunaDomainScene;
import com.starkinhon.battlegroundsmod.client.fx.Warm;
import com.starkinhon.battlegroundsmod.client.fx.epic.EpicFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

// The big ults as in the approved previews (Stark 2026-12-28: "quero que você coloque todos no mod oficial, tá MUITO BOM"): the
// sky answers the attack, its light paints the houses and the plants round it, things throw shadows, and fire and dust are
// volumes. One pass repaints the finished picture of the world (cena_*), then the pieces, then the volume, then the glow.
// The light camera only opens for whoever used it; the enemy keeps theirs, only the world changes for them (it is a PvP mod).
//
// With the option off, a shader pack on or a card that refuses a shader, on() is false and every attack keeps the effects it
// had before.
public final class UltCena {
    // Gaara's go on their own count: a quicksand waits up to 40 s for someone, and must not push a blow out nor be pushed
    private static final int AREIA = 14;
    private static final int MAX = 8, MAP = 256, NIVEIS = 6;
    private static final List<UltAto> ATOS = new ArrayList<>();
    private static UltAto palco;
    // The moon night of a Gear 5's fight. Not one of the ATOS: it takes the place of the real world's picture, and whatever
    // ult is up paints over it.
    private static AtoLuaG5 noiteG5;
    // over a while ago: the old effects count their own time underneath, some for seconds longer (the clouds of Saitama's
    // Sneeze, 4 s), and what they still had to show stays out too, or it would come back after ours
    private static final Map<UltAto, Double> FINDOS = new HashMap<>();
    private static final double SOBRA = 160;

    private static TextureTarget hdr, outro, segundo, base;
    // the volumes' own, one for each size they ask for (two acts of different sizes at once made it again twice per frame)
    private static final Map<Integer, TextureTarget> FUMACAS = new HashMap<>();
    // Attacks of two people in the same place (Stark 2026-12-30: "meio q sao como agua e oleo, nao se misturam"): the smoke
    // and fire of these volumes leave where they begin in nevoa, and the pieces drawn after them sink into it.
    private static final Map<Integer, TextureTarget> FUNDAS = new HashMap<>();
    private static TextureTarget nevoa, tras;
    // whose smoke is in it, and whether there is anybody else's attack to sink into one
    private static final java.util.Set<Float> NELA = new java.util.HashSet<>();
    private static boolean varios;
    private static float so = -1;
    private static int parteBase = 2;
    // nobody in particular: it sinks into everyone's
    public static final int NINGUEM = -2;
    // where the pieces are being drawn: the ults' own picture, or the game's when null
    private static RenderTarget tela;
    // off only while testing, to photograph the same moment both ways (Souls Dev, /devc par)
    public static boolean mistura = true;
    private static final TextureTarget[] DESCE = new TextureTarget[NIVEIS], SOBE = new TextureTarget[NIVEIS];
    private static int alturas;
    private static UltAto alturasDe;
    private static final float[] ALTURA = new float[MAP * MAP];
    private static float topo;
    private static int linha;
    // the next one to paint the sky, while it takes over from palco, and how far that is
    private static UltAto vem;
    private static float virada;
    // Two people with an ult up at once (Stark 2026-12-28): the sky and the ground are split between palco and par, each on
    // the side of who used it. divisa: 1 = all palco's, -1 = all par's. When one of them ends the line runs over their side.
    private static UltAto par, perde;
    private static float nasce, cai, caiEm, divisa, choque, empurra, escuro;
    private static float eixo, relogio;
    private static final float[] PA = new float[2], PB = new float[2];
    private static float parcial, aberto = 1;
    // the game's matrices of this frame, for the pieces the Giant's scenes bring
    static Matrix4f vista, lente;
    // nothing of it reached the last frame (too far, inside an expansion): the old effects are the ones that show
    private static boolean apagado;
    // the camera is inside an expansion that took the whole picture: no ground, sky or height of the world is left in it,
    // so the attacks bring only their pieces, their smoke and their light
    private static boolean coberto;
    private static long ultimo;

    private UltCena() {
    }

    // ---------- whether it runs ----------

    // On low effects quality the attacks keep the old look, the light one.
    public static boolean on() {
        return FxConfig.attackLight() && FxConfig.effectQuality() > 0 && UltGl.ok() && !FxShaders.flat() && !com.starkinhon.battlegroundsmod.client.compat.IrisCompat.packOn();
    }

    public static boolean active() {
        return (!ATOS.isEmpty() || noiteG5 != null) && on();
    }

    // How much of the sky is the Gear 5 fight's night.
    public static float noite() {
        return noiteG5 == null || coberto || !on() ? 0 : noiteG5.quanta();
    }

    // How far the attacks have taken the sky over, 0 to 1: they paint on top of the world's and let a little of it through, so
    // whatever moves in an arena's own sky (ArenaSky) makes way for them.
    public static float tomaCeu() {
        float d = noite();
        if (coberto || !active()) {
            return d;
        }
        for (UltAto a : ATOS) {
            if (!a.deixaCeu()) {
                d = Math.max(d, a.escuro * UltAto.su(a.foco));
            }
        }
        return UltAto.su(d / .45f);
    }

    // Is the new scene showing this one now? (Then the old pieces it takes the place of stay out.)
    public static boolean cobre(String skill) {
        if (ATOS.isEmpty() && FINDOS.isEmpty() || apagado || skill == null || !on()) {
            return false;
        }
        for (UltAto a : ATOS) {
            if (a.cobre(skill)) {
                return true;
            }
        }
        if (!FINDOS.isEmpty()) {
            double now = agora();
            FINDOS.values().removeIf(quando -> now - quando > SOBRA || now < quando - 1);
            for (UltAto a : FINDOS.keySet()) {
                if (a.cobre(skill)) {
                    return true;
                }
            }
        }
        return false;
    }

    // The old pieces of a skill's vfx list (FxWorld) the new scene does instead. Screen things (shake, impact frame) stay.
    public static boolean esconde(String skill, String tipo) {
        return switch (tipo) {
            case "fumaca" -> cobre(skill) || AtoChuva.SKILL.equals(skill) && chove();
            case "chamas" -> AtoQueda.SKILL.equals(skill) && cobre(skill);
            case "clarao", "estrela", "anelChao", "fogo", "faiscas", "bolinha", "rachaduras", "pilares", "plasma", "nuvem", "jatoFogo", "rastroBoca" -> cobre(skill);
            case "olho", "anelCabeca", "olhoChao" -> skill != null && skill.startsWith("madara.") && cobre(skill);
            case "raios", "bracoEspada", "corte" -> skill != null && dos3(skill) && cobre(skill);
            case "anel" -> (gojo(skill) || bills(skill) || aizen(skill) || skill != null && skill.startsWith("madara.")) && cobre(skill);
            default -> false;
        };
    }

    // Bills' rain is up: his own purple dust takes the place of the grey smoke, the rest of its look is today's.
    private static boolean chove() {
        if (!apagado && on()) {
            for (UltAto a : ATOS) {
                if (a instanceof AtoChuva) {
                    return true;
                }
            }
        }
        return false;
    }

    // Bills' moves with a whole new look (the end of his Shift + C has its cutscene before it, see dispensa).
    private static boolean bills(String skill) {
        return skill != null && (skill.equals(AtoEsfera.SKILL) || skill.equals(AtoHakaiBola.SKILL) || skill.equals(AtoHakaizinho.SKILL));
    }

    // Madara's moves that bend the air their own way.
    private static boolean madara(String skill) {
        return skill != null && (skill.equals("madara.katon") || skill.equals("madara.katon_gigante") || olhos(skill) || dos3(skill));
    }

    private static boolean olhos(String skill) {
        return skill.equals(AtoOlhar.SKILL) || skill.equals(AtoIzanami.SKILL);
    }

    // The Susanoo's two and the neck grab.
    private static boolean dos3(String skill) {
        return skill.equals("madara.susanoo") || skill.equals("madara.susanoo_corte") || skill.equals("madara.agarrao");
    }

    private static boolean aizen(String skill) {
        return skill != null && skill.startsWith("aizen.");
    }

    private static boolean gojo(String skill) {
        return skill != null && (skill.equals("gojo.azul") || skill.equals("gojo.vermelho") || skill.equals("gojo.azul_black_flash"));
    }

    // Things of the screen in a skill's vfx list that Gojo's new Blue and Red do their own way (the space they bend) or
    // left out (the Blue has no flash and no blur). Asked when the piece is born, which may be before the ball is here.
    public static boolean dispensa(String skill, String tipo) {
        if ((tipo.equals("distorcao") || skill != null && (olhos(skill) || dos3(skill)) && (tipo.equals("blurRadial") || tipo.equals("flash"))) && madara(skill) && on() && (!apagado || ATOS.isEmpty())) {
            return true;
        }
        if (aizen(skill)) {
            // his scenes bend the air themselves, and his one finger has no flash
            return (tipo.equals("distorcao") || tipo.equals("flash") && skill.startsWith(AtoDedo.SKILL)) && on() && (!apagado || ATOS.isEmpty());
        }
        if (tipo.equals("distorcao") && on() && (bills(skill) && (!apagado || ATOS.isEmpty()) || AtoQueda.SKILL.equals(skill) && cobre(skill))) {
            return true;
        }
        if (!gojo(skill) || !on() || apagado && !ATOS.isEmpty()) {
            return false;
        }
        return tipo.equals("distorcao") || skill.equals("gojo.azul") && (tipo.equals("flash") || tipo.equals("blurRadial"));
    }

    // Is the new look drawing this very ball now? (Then its old renderer leaves it alone.)
    public static boolean mostra(Object fonte) {
        if (ATOS.isEmpty() || apagado || !on()) {
            return false;
        }
        for (UltAto a : ATOS) {
            if (a instanceof AtoGojo g && g.mostra(fonte)) {
                return true;
            }
        }
        return false;
    }

    // Gojo's Blue is born (AzulRenderer.orb).
    public static void azul(com.starkinhon.battlegroundsmod.client.fx.AzulRenderer.Orb orbe) {
        poe(new AtoAzul(orbe, agora()));
    }

    // Gojo's Red lights up at his fingertip (VermelhoRenderer.orb), or is fired (blast).
    public static void vermelho(com.starkinhon.battlegroundsmod.client.fx.VermelhoRenderer.Orb orbe) {
        poe(new AtoVermelho(orbe, null, agora()));
    }

    public static void vermelho(com.starkinhon.battlegroundsmod.client.fx.VermelhoRenderer.Blast tiro) {
        AtoVermelho melhor = null;
        for (UltAto a : ATOS) {
            if (a instanceof AtoVermelho v && v.espera(tiro) && (melhor == null || v.longe(tiro) < melhor.longe(tiro))) {
                melhor = v;
            }
        }
        if (melhor != null) {
            melhor.dispara(tiro);
        } else {
            poe(new AtoVermelho(null, tiro, agora()));
        }
    }

    // The Red reaches the parked Blue (RoxoRenderer.irrestrito): whose it is, only the Red knows.
    public static void irrestrito(com.starkinhon.battlegroundsmod.client.fx.RoxoRenderer.Irr irr) {
        int dono = -1;
        AtoAzul azul = null;
        for (UltAto a : ATOS) {
            if (a instanceof AtoVermelho v && v.vaiPara(irr.center())) {
                dono = v.dono;
                v.vira(irr.born() + irr.implode());
            } else if (a instanceof AtoAzul z && z.centro().distanceToSqr(irr.center()) < 36
                    && (azul == null || z.centro().distanceToSqr(irr.center()) < azul.centro().distanceToSqr(irr.center()))) {
                azul = z;
            }
        }
        if (azul != null) {
            azul.engole();
        }
        AtoIrrestrito novo = new AtoIrrestrito(irr, dono, agora());
        poe(novo);
        if (palco != null && palco.camada() && par == null && vem == null) {
            palco = novo;
        }
    }

    // The Shift + Z goes on (BlackFlashRenderer.event): the slow motion, the punch, the throw.
    public static void flash(int qual, int id, Vec3 onde, Vec3 rumo, float carga) {
        AtoFlash f = acha(AtoFlash.class, id);
        if (f != null) {
            f.aviso(qual, onde, rumo, carga, agora());
        }
    }

    // Sukuna's open Domain (ShrineOpenScene).
    public static void aberta(com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene.Open aberta) {
        poe(new AtoAberta(aberta, agora()));
    }

    // Is this one's open Domain what is on the screen now? (Then its plain version stays out.)
    public static boolean aberta(int dono) {
        return !apagado && !coberto && on() && (palco instanceof AtoAberta || palco instanceof AtoFlechaDivina && acha(AtoAberta.class, dono) != null) && palco.dono == dono;
    }

    // Is a scene that takes the whole world up? (Then nothing else colours the picture.)
    public static boolean sozinha() {
        return !apagado && !coberto && on() && palco != null && palco.manda();
    }

    // Sukuna's fire arrow (FugaRenderer.receive), phase by phase.
    public static void flecha(int id, int fase, Vec3 pos, Vec3 dir, float quanto) {
        double now = agora();
        if (fase == com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga.START) {
            poe(quanto > 0 ? new AtoFlechaDivina(id, pos, quanto == com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga.FECHADA, now) : new AtoFlecha(id, pos, now));
            return;
        }
        AtoFlechaDivina d = acha(AtoFlechaDivina.class, id);
        if (d != null && !d.cortado()) {
            switch (fase) {
                case com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga.SHOT -> d.dispara(pos, dir, now);
                case com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga.TURN -> d.vira(pos, dir, quanto);
                case com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga.HIT -> d.explode(pos, dir, now);
                default -> d.corta(now);
            }
            return;
        }
        AtoFlecha a = acha(AtoFlecha.class, id);
        if (a == null) {
            return;
        }
        switch (fase) {
            case com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga.SHOT -> a.dispara(pos, dir, now);
            case com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga.TURN -> a.vira(pos, dir, quanto);
            case com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga.HIT -> a.explode(pos, dir, now);
            default -> a.corta(now);
        }
    }

    // Is the scene of this one's arrow still up?
    public static boolean temFlecha(int id) {
        return acha(AtoFlecha.class, id) != null || acha(AtoFlechaDivina.class, id) != null;
    }

    // Freeza Poder Total (FzNet.CENA), move by move and moment by moment.
    public static void freeza(int id, int golpe, int fase, Vec3 pos, Vec3 dir, float b, float c) {
        double now = agora();
        AtoFreeza a = null;
        for (UltAto x : ATOS) {
            if (x instanceof AtoFreeza f && f.dono == id && f.golpe == golpe && !f.cortado() && fase != 0) {
                a = f;
            }
        }
        if (a == null) {
            a = AtoFreeza.novo(golpe, id, fase, pos, dir, b, c, now);
            if (a == null) {
                return;
            }
            poe(a);
        }
        if (fase == com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet.CORTOU) {
            a.corta(now);
        } else if (fase > 0) {
            a.fase(fase, pos, dir, b, c, now);
        }
    }

    // The SubAlma Goku (GokuNet.CENA), and whoever fights with his moves.
    public static void goku(int id, int golpe, int fase, Vec3 pos, Vec3 dir, float b, float c) {
        double now = agora();
        if (golpe == com.starkinhon.battlegroundsmod.power.powers.sub.jj.NobaraNet.NOBARA) {
            nobara(id, fase, pos, dir, b, c, now);
            return;
        }
        AtoGoku a = null;
        for (UltAto x : ATOS) {
            if (x instanceof AtoGoku g && g.dono == id && g.golpe == golpe && !g.cortado() && (fase != 0 || golpe == com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet.KAIO && g.t < g.fim() - .9f
                    || golpe == com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoNet.FUMO || g instanceof AtoShika s && s.junta() || g instanceof AtoNanami n && n.continua())) {
                a = g;
            }
        }
        if (a == null) {
            if (fase == 0 && freeza() && (a = AtoGoku.novo(golpe, id, pos, dir, b, c, now)) != null) {
                poe(a);
            }
            return;
        }
        a.ouve(now);
        if (fase == com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet.CORTOU) {
            a.corta(now);
        } else {
            // another level of the Kaioken (or puff of a clone's smoke) goes on with the act that is up
            a.fase(fase == 0 ? 2 : fase, pos, dir, b, c);
        }
    }

    // Gaara's sand (SubNet.GA_* and his shield's wall): each stream the server keeps sending is an act of its own.
    public static void gaara(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        double now = agora();
        AtoGaara g = null;
        int quantos = 0;
        for (UltAto x : ATOS) {
            if (x instanceof AtoGaara y) {
                quantos++;
                g = y.ouve(kind, id, dir) ? y : g;
            }
        }
        if (g == null) {
            if (c == 1 || quantos >= AREIA || !freeza() || (g = AtoGaara.novo(kind, id, pos, dir, a, b, c, now)) == null) {
                return;
            }
            ATOS.add(g);
            apagado = false;
        }
        g.tempo(now);
        g.recebe(pos, dir, a, b, c);
    }

    // Byakuya's (SubNet.BL_*). False = the old look takes it.
    public static boolean byakuya(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        return AtoByakuya.recebe(kind, id, pos, dir, a, b, c, agora());
    }

    static List<AtoByakuya> byakuya(int id) {
        List<AtoByakuya> l = new ArrayList<>();
        for (UltAto x : ATOS) {
            if (x instanceof AtoByakuya b && b.dono == id) {
                l.add(b);
            }
        }
        return l;
    }

    static void novo(UltAto a) {
        poe(a);
    }

    // Two powers met (ClashFx). Null = the new look is off here.
    public static AtoClash clash(com.starkinhon.battlegroundsmod.client.fx.ClashFx.Duel d) {
        if (!freeza()) {
            return null;
        }
        AtoClash a = new AtoClash(d, agora());
        poe(a);
        return a;
    }

    static boolean temByakuya(int id) {
        for (UltAto x : ATOS) {
            if (x instanceof AtoByakuya b && b.dono == id) {
                return true;
            }
        }
        return false;
    }

    // His sword while one of his moves has it (ByakuyaEspada): the least of the blade, the most of the light.
    static float[] espada(int id) {
        if (ATOS.isEmpty() || apagado || !on()) {
            return null;
        }
        float[] l = null;
        for (UltAto x : ATOS) {
            float[] e = x instanceof AtoByakuya b && b.dono == id && !b.cortado() ? b.espada() : null;
            if (e != null) {
                l = l == null ? e : new float[] {Math.min(l[0], e[0]), Math.max(l[1], e[1]), Math.max(l[2], e[2])};
            }
        }
        return l;
    }

    private static final java.util.Set<Integer> MOLDADOS = new java.util.HashSet<>();

    // Mestre Kame's moves squeeze and turn bodies: his own as he swells, and whoever the Mafuba takes. Kakashi's Kamui swallows them.
    public static void moldaPre(net.neoforged.neoforge.client.event.RenderLivingEvent.Pre<?, ?> event) {
        if (ATOS.isEmpty() || apagado || event.isCanceled()) {
            return;
        }
        for (UltAto x : ATOS) {
            if (x instanceof AtoGoku a && a.molda(event.getEntity(), event.getPoseStack(), event.getPartialTick())) {
                MOLDADOS.add(event.getEntity().getId());
                return;
            }
            if (x instanceof AtoMiwa m && m.sumiu(event.getEntity().getId())) {
                // Miwa is between one place and the other
                event.getPoseStack().pushPose();
                event.getPoseStack().scale(.001f, .001f, .001f);
                MOLDADOS.add(event.getEntity().getId());
                return;
            }
        }
    }

    public static void moldaPost(net.neoforged.neoforge.client.event.RenderLivingEvent.Post<?, ?> event) {
        if (MOLDADOS.remove(event.getEntity().getId())) {
            event.getPoseStack().popPose();
        }
    }

    // Toji, the final boss (TjNet.CENA), the same way.
    public static void toji(int id, int golpe, int fase, Vec3 pos, Vec3 dir, float b, float c) {
        double now = agora();
        AtoToji a = toji(id, golpe);
        if (fase == 0 && on()) {
            if (a != null) {
                a.corta(now);
            }
            a = AtoToji.novo(golpe, id, pos, dir, b, c, now);
            if (a != null) {
                poe(a);
            }
        } else if (a != null) {
            a.recebe(fase, pos, dir, b, now);
        }
    }

    private static AtoToji toji(int id, int golpe) {
        for (int i = ATOS.size() - 1; i >= 0; i--) {
            if (ATOS.get(i) instanceof AtoToji t && t.dono == id && t.golpe == golpe && !t.cortado()) {
                return t;
            }
        }
        return null;
    }

    // One more tick of his chain turning, or its end: true = it is drawn here.
    public static boolean tojiCorrente(int id, boolean gira) {
        if (toji(id, TjNet.CORRENTE) instanceof AtoCorrente a) {
            a.volta(gira, agora());
            return true;
        }
        return false;
    }

    // A building starts to fall over: true = one of his moves had it read and draws it.
    public static boolean tojiTomba(Vec3 canto, int lado, float espera) {
        for (UltAto x : ATOS) {
            if (x instanceof AtoCacador a && !a.cortado() && a.tomba(canto, lado, espera)) {
                return true;
            }
        }
        return false;
    }

    // Hashirama (HsNet): the new look of his moves takes the server's own events. false = draw this one the old way.
    public static boolean hashirama(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        if (!freeza()) {
            return false;
        }
        double now = agora();
        if (kind == com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet.STAKES && c == 2) {
            for (UltAto x : ATOS) {
                if (x instanceof AtoFlores f && f.estaca(pos, now)) {
                    return true;
                }
            }
        }
        int golpe = AtoHashirama.golpe(kind, a);
        if (golpe < 0) {
            return false;
        }
        AtoHashirama ato = null;
        for (UltAto x : ATOS) {
            if (x instanceof AtoHashirama h && h.dono == id && h.golpe == golpe && !h.cortado()) {
                ato = h;
            }
        }
        if (ato == null || AtoHashirama.comeca(kind, a, b, c)) {
            ato = AtoHashirama.novo(kind, id, pos, dir, a, b, c, now);
            if (ato == null) {
                return false;
            }
            poe(ato);
        }
        ato.evento(kind, pos, dir, a, b, c, now);
        return !AtoHashirama.fica(kind, a, b);
    }

    // Is one of his moves on the screen in the new look?
    public static boolean hashiramaVivo() {
        if (!freeza()) {
            return false;
        }
        for (UltAto x : ATOS) {
            if (x instanceof AtoHashirama) {
                return true;
            }
        }
        return false;
    }

    // One of the trees of his Floresta Profunda comes out there in so many seconds (HsMata).
    static void arvore(Vec3 pos, float atraso, float alto) {
        for (UltAto x : ATOS) {
            if (x instanceof AtoFloresta f && !f.cortado() && f.centro().distanceTo(pos) < 120) {
                f.arvore(pos, atraso, alto);
                return;
            }
        }
    }

    // Do the effects of his (Freeza's, Toji's) the new look takes the place of stay out?
    public static boolean freeza() {
        // Itadori's ring lights itself from these acts, so his moves keep their new look in there; the other expansions use the old one
        return on() && !escondido(Minecraft.getInstance().gameRenderer.getMainCamera()) && (!coberto || ItadoriDomainScene.inside());
    }

    // Nanami's ruler on this one: is it up (medido), did it break just now (quebrou)?
    static boolean medido(int alvo) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoPonto p && p.dono == alvo && p.marcado()) {
                return true;
            }
        }
        return false;
    }

    static boolean quebrou(int alvo) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoPonto p && p.dono == alvo && p.quebrou()) {
                return true;
            }
        }
        return false;
    }

    // Piccolo's move that is up on this body, when it is being shown.
    static AtoPiccolo piccolo(int id) {
        if (ATOS.isEmpty() || apagado || !on()) {
            return null;
        }
        AtoPiccolo p = null;
        for (UltAto a : ATOS) {
            p = a instanceof AtoPiccolo x && x.dono == id && !x.cortado() ? x : p;
        }
        return p;
    }

    // Naruto's moves: how a body turns and shakes in them (null = as it stands), his meditation, the stones they lift.
    static org.joml.Quaternionf giraNaruto(Entity e, float parcial) {
        if (!ATOS.isEmpty() && !apagado && on()) {
            for (UltAto a : ATOS) {
                org.joml.Quaternionf q = a instanceof AtoNaruto n ? n.corpo(e, parcial) : null;
                if (q != null) {
                    return q;
                }
            }
        }
        return null;
    }

    static Vector3f tremeNaruto(Entity e) {
        if (!ATOS.isEmpty() && !apagado && on()) {
            for (UltAto a : ATOS) {
                Vector3f q = a instanceof AtoNaruto n ? n.treme(e) : null;
                if (q != null) {
                    return q;
                }
            }
        }
        return null;
    }

    // Gaara's hand in the new look: how much higher than the server says it is drawn, how lit the place is and the colour of
    // the night (null = it is the old look's).
    public static float[] maoGaara(int id) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoMao m && m.id == id && !apagado) {
                return m.jeito();
            }
        }
        return null;
    }

    // How thin Gaara's coffin squeezes this one.
    static float apertaGaara(Entity e) {
        float k = 1;
        if (!ATOS.isEmpty() && !apagado && on()) {
            for (UltAto a : ATOS) {
                k = a instanceof AtoGaara g ? Math.min(k, g.aperta(e)) : k;
            }
        }
        return k;
    }

    static AtoSabio sabio(int id) {
        return acha(AtoSabio.class, id);
    }

    // Shikamaru's: is his shadow out after somebody, and is this one of his papers, drawn by the new look?
    static boolean sombra(int dono) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoShika s && s.dono == dono && s.corre()) {
                return true;
            }
        }
        return false;
    }

    public static boolean papel(int id, Vec3 pos) {
        if (!ATOS.isEmpty() && !apagado && on()) {
            for (UltAto a : ATOS) {
                if (a instanceof AtoPapeis p && p.tem(id, pos)) {
                    return true;
                }
            }
        }
        return false;
    }

    static void pedrasNaruto(Vec3 cam) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoNaruto n) {
                n.pedras(cam);
            }
        }
    }

    // Is this ball, disc, beam or aura of the server's drawn by one of his moves now?
    public static boolean guarda(int kind, int id) {
        if (ATOS.isEmpty() || apagado || !on()) {
            return false;
        }
        for (UltAto a : ATOS) {
            if (a instanceof AtoFreeza f && f.guarda(kind, id) || a instanceof AtoGoku g && g.guarda(kind, id)) {
                return true;
            }
        }
        return false;
    }

    // The effects of Sasuke's that carry an id of their own (SasukeNet.daCena): true = his new look took this one.
    public static boolean sasuke(int kind, int id, Vec3 pos, float b, float c) {
        if (ATOS.isEmpty() || apagado || !on()) {
            return false;
        }
        for (UltAto a : ATOS) {
            if (a instanceof AtoSasuke s && s.recebe(kind, id, pos, b, c)) {
                return true;
            }
        }
        return false;
    }

    // Nobara's moves are all one act: whatever comes first brings it up.
    private static void nobara(int id, int fase, Vec3 pos, Vec3 dir, float b, float c, double now) {
        AtoNobara a = acha(AtoNobara.class, id);
        if (a == null) {
            if (!freeza()) {
                return;
            }
            poe(a = new AtoNobara(id, pos, dir, now));
        }
        a.ouve(now);
        a.fase(fase, pos, dir, b, c);
    }

    // The effects of hers that carry an id of their own (NobaraNet.daCena): true = her new look took this one.
    public static boolean nobara(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        boolean pegou = false;
        for (UltAto x : ATOS) {
            if (x instanceof AtoNobara n) {
                n.ouve(agora());
                pegou |= n.recebe(kind, id, pos, dir, a, b, c);
            }
        }
        return pegou && !apagado && on();
    }

    // Rukia's moves (SubNet.BL_*), as the server sends them. true = her new look took this one.
    public static boolean rukia(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        double now = agora();
        if (c != 0 && kind != SubNet.BL_ICE) {
            // what goes on belongs to whichever look began it
            for (UltAto x : ATOS) {
                if (x.dono == id && kind == SubNet.BL_SOREN && x instanceof AtoSoren s && !s.cortado() && !s.saiu()) {
                    s.solta(pos, c, now);
                    return true;
                }
                if (x.dono == id && kind == SubNet.BL_BANKAI && x instanceof AtoBankai k && !k.acabando()) {
                    k.acaba(now);
                    return true;
                }
            }
            return false;
        }
        AtoEstatuas gelo = null;
        for (UltAto x : ATOS) {
            if (x instanceof AtoEstatuas s && (s.cabe(pos) || c != 0)) {
                gelo = s;
                if (c == 1 && s.parte(id, now) || c == 2 && s.derrete(id, now)) {
                    return true;
                }
            }
        }
        if (c != 0 || !freeza()) {
            return false;
        }
        switch (kind) {
            case SubNet.BL_TSUKI -> {
                Entity ela = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity((int) b);
                poe(new AtoTsukishiro((int) b, pos, ela == null ? null : pos.subtract(ela.position()), a, now));
            }
            case SubNet.BL_HAKUREN -> poe(new AtoHakuren(id, pos, dir, now));
            case SubNet.BL_SHIRAFUNE -> poe(new AtoShirafune(id, pos, dir, a, (int) b, now));
            case SubNet.BL_RIKU -> poe(new AtoRikujokoro((int) a, id, pos, now));
            case SubNet.BL_SOREN -> poe(new AtoSoren(id, pos, now));
            case SubNet.BL_BANKAI -> poe(new AtoBankai(id, pos, now));
            case SubNet.BL_ICE, SubNet.BL_FLOWER -> {
                boolean flor = kind == SubNet.BL_FLOWER;
                int jeito = flor ? SubNet.ICE_FLOWER : (int) b >> 1;
                // Tsukishiro's 49 ticks, the stake's 40, the flower's 43; the other two break with the move
                float dura = flor ? 2.15f : jeito == SubNet.ICE_TSUKI ? 2.45f : 2;
                Entity quem = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(id);
                Vec3 onde = quem == null ? pos : quem.position();
                for (UltAto x : ATOS) {
                    if (jeito == SubNet.ICE_HAKUREN && x instanceof AtoHakuren h && AtoHakuren.TP - h.t > .4f && h.centro().distanceToSqr(onde) < 16 * 16) {
                        dura = AtoHakuren.TP - h.t;
                    } else if (jeito == SubNet.ICE_SHIRA && x instanceof AtoShirafune s) {
                        float q = s.fere(pos);
                        dura = q > 0 ? q : dura;
                    }
                }
                if (gelo == null) {
                    poe(gelo = new AtoEstatuas(onde, now));
                }
                gelo.gela(id, jeito, onde, pos, dura, now);
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    // Her sword is being drawn in her hand: one of her moves wants to know where.
    public static void espada(LivingEntity e, net.minecraft.world.item.ItemStack stack, com.mojang.blaze3d.vertex.PoseStack pose) {
        if (ATOS.isEmpty() || !(stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.SodeNoShirayukiItem) || com.starkinhon.battlegroundsmod.client.compat.IrisCompat.shadowPassNow()) {
            return;
        }
        for (UltAto a : ATOS) {
            if (a instanceof AtoRukia && a.dono == e.getId()) {
                RukiaPecas.visto(e, stack, pose);
                return;
            }
        }
    }

    // Choso's blood (ChosoNet.daCena): his moves take the streams that are theirs; the pools, the claws that come out of them and what
    // bursts out of who is hit are nobody's. true = the new look took this one.
    public static boolean choso(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        if (!freeza()) {
            return false;
        }
        AtoPocas chao = null;
        for (UltAto x : ATOS) {
            if (x instanceof AtoChoso h && h.recebe(kind, id, pos, dir, a, b, c)) {
                return true;
            }
            chao = x instanceof AtoPocas s && s.perto(pos) ? s : chao;
        }
        if (!AtoPocas.meu(kind)) {
            return false;
        }
        if (chao == null) {
            if (AtoPocas.acaba(kind, a)) {
                return true;
            }
            poe(chao = new AtoPocas(pos, agora()));
        }
        chao.vem(kind, id, pos, dir, a, b, c, agora());
        return true;
    }

    // The effects that are Inumaki's alone (InumakiNet.daCena): while the new look is up none of the old ones is drawn.
    public static boolean inumaki(int kind, int id, float valor) {
        if (!freeza()) {
            return false;
        }
        for (int i = ATOS.size() - 1; i >= 0; i--) {
            if (ATOS.get(i) instanceof AtoInumaki n && n.recebe(kind, id, valor)) {
                break;
            }
        }
        return true;
    }

    // Is his collar down off his mouth now?
    public static boolean gola(int id) {
        if (ATOS.isEmpty() || apagado || !on()) {
            return false;
        }
        for (UltAto a : ATOS) {
            if (a instanceof AtoInumaki n && n.dono == id && n.gola()) {
                return true;
            }
        }
        return false;
    }

    // The Chidori went through this one: the Senbon that held them lets go.
    static void solta(int id) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoSenbon s) {
                s.solta(id);
            }
        }
    }

    // How much bigger than itself one of his moves draws this one now (the Psycho Bomb swells it from inside).
    public static float incha(int id) {
        float s = 1;
        for (UltAto a : ATOS) {
            if (a instanceof AtoFreezaSub f && !apagado && on()) {
                s *= f.incha(id);
            }
        }
        return s;
    }

    // How red Namek's sky is because of this one.
    static float namek(int dono) {
        float k = 0;
        for (UltAto a : ATOS) {
            k = a instanceof AtoTotal t && t.dono == dono ? Math.max(k, t.namek()) : k;
        }
        return k;
    }

    // The small move of his with the most light now, besides this one.
    static AtoFreeza outro(AtoFreeza de) {
        AtoFreeza melhor = null;
        for (UltAto a : ATOS) {
            if (a != de && a instanceof AtoFreeza f && f.dono == de.dono && f.pequeno() && (melhor == null || f.v.get("uLuz") > melhor.v.get("uLuz"))) {
                melhor = f;
            }
        }
        return melhor;
    }

    public static void warm() {
        UltGl.warm(false);
    }

    // What this soul's attacks draw that takes long to put together.
    public static void aquecer(String alma) {
        switch (alma) {
            case "manipulator" -> {
                AtoHogyoku.CASULO.aquece();
                AtoCaixa.PLACAS.aquece();
                AtoKyoka.VIDRO.aquece();
                AtoDanku.PLACA.aquece();
            }
            case "shigaraki" -> {
                ShigTenta.aquece();
                ShigPecas.aquece();
            }
            case "gaara" -> GaaraPecas.aquece();
            case "inumaki" -> InumakiPecas.aquece();
            case "uchiha_ghost" -> Rocha.prepara();
            case "toji" -> TojiPecas.VIDRO.aquece();
            default -> {
            }
        }
    }

    // The pictures the scene is put together on, before the first attack of the fight asks for all of them in one frame.
    public static void aquecerTelas() {
        if (hdr != null) {
            return;
        }
        Warm.add(() -> {
            var main = Minecraft.getInstance().getMainRenderTarget();
            hdr = UltGl.fit(hdr, main.width, main.height, true);
            return true;
        });
        for (int i = 0; i < NIVEIS; i++) {
            int k = i;
            Warm.add(() -> {
                var main = Minecraft.getInstance().getMainRenderTarget();
                DESCE[k] = UltGl.fit(DESCE[k], main.width >> k + 1, main.height >> k + 1, false);
                if (k < NIVEIS - 1) {
                    SOBE[k] = UltGl.fit(SOBE[k], DESCE[k].width, DESCE[k].height, false);
                }
                return true;
            });
        }
        Warm.add(() -> {
            var main = Minecraft.getInstance().getMainRenderTarget();
            int parte = (main.height > 1200 ? 3 : 2) + (FxConfig.effectQuality() < 2 ? 1 : 0);
            FUMACAS.put(parte, UltGl.fit(FUMACAS.get(parte), main.width / parte, main.height / parte, false));
            return true;
        });
        // the height map is read whole when an attack begins, and the first time is the slow one: a few rows a frame, twice over.
        // It belongs to nobody, so the attack that comes still reads its own.
        int[] feitas = {0};
        Warm.add(() -> {
            var mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null || alturasDe != null) {
                return true;
            }
            if (alturas == 0) {
                alturas = UltGl.floats(MAP);
            }
            int de = feitas[0] % MAP;
            if (de == 0) {
                mapaX = mc.player.getBlockX() - MAP / 2;
                mapaZ = mc.player.getBlockZ() - MAP / 2;
                mapaY = mc.player.getY();
            }
            faixa(mc.level, de, 16);
            UltGl.rows(alturas, MAP, de, 16, ALTURA);
            feitas[0] += 16;
            return feitas[0] >= MAP * 2;
        });
    }

    // The game's files were read (again): this is the loading screen, the best moment to hand the shaders to the card.
    public static void reload() {
        UltGl.reload();
        if (FxConfig.attackLight() && FxConfig.effectQuality() > 0 && !com.starkinhon.battlegroundsmod.client.compat.IrisCompat.packOn()) {
            UltGl.warm(true);
        }
        if (!FxShaders.flat()) {
            com.starkinhon.battlegroundsmod.client.fx.jw.JwWarm.shaders();
        }
    }

    public static void clear() {
        ATOS.forEach(UltAto::livra);
        ATOS.clear();
        FINDOS.clear();
        Olhos.limpa();
        LEVOU.clear();
        RukiaPecas.esquece();
        palco = null;
        noiteG5 = null;
        vem = null;
        par = null;
        perde = null;
        alturasDe = null;
        aberto = 1;
        tapado = 0;
    }

    // The world is about to turn back (ClientHooks.rewind drops every effect): what has to outlive that, and its way back in.
    public static Object guarda() {
        double now = agora();
        List<UltAto> l = new ArrayList<>();
        ATOS.removeIf(a -> {
            a.tempo(now);
            return a instanceof AtoIzanami z && z.poupa() && l.add(a);
        });
        return l;
    }

    public static void devolve(Object guardados) {
        for (Object a : (List<?>) guardados) {
            ATOS.add((UltAto) a);
        }
    }

    static float parcial() {
        return parcial;
    }

    static double agora() {
        return (ScreenFx.now() + parcial) / 20.0;
    }

    // ---------- what the server tells ----------

    // Every pose the server asks for (SkillAnimations.play); "" = it stopped.
    public static void pose(int id, String skill) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        if (skill.equals(AtoCaixa.SKILL)) {
            caixaDe = id;
        }
        double now = agora();
        for (UltAto a : ATOS) {
            if (a.dono == id) {
                if (skill.isEmpty()) {
                    a.poseCortou(now);
                } else if (!a.minha(skill)) {
                    solta(a, now);
                }
            }
        }
        Entity e = level.getEntity(id);
        if (e == null) {
            return;
        }
        Vec3 p = e.position();
        UltAto novo = switch (skill) {
            case "madara.meteoro", "madara.meteoro_duplo" -> new AtoMeteoro(id, p, now, skill);
            case "madara.katon" -> new AtoKaton(id, p, now);
            case "madara.katon_gigante" -> new AtoBola(id, p, now);
            case "madara.mangekyo_olhar" -> new AtoOlhar(id, p, now);
            case "madara.izanami_uso" -> new AtoIzanami(id, p, now);
            case "madara.susanoo_corte" -> new AtoTalho(id, p, now);
            case "madara.agarrao_dash" -> new AtoAgarrao(id, p, now);
            case "bills.destruction_touch" -> new AtoBills(id, p, now);
            case AtoChuva.SKILL -> new AtoChuva(id, p, now);
            case AtoEsfera.SKILL -> new AtoEsfera(id, p, now);
            case AtoHakaiBola.SKILL -> new AtoHakaiBola(id, p, now);
            case AtoHakaizinho.SKILL -> new AtoHakaizinho(id, p, now);
            case "pain.vila" -> new AtoVila(id, embaixo(level, p), now);
            case "goku.genki" -> new AtoGenki(id, embaixo(level, p), now);
            case "shig.fim" -> new AtoFim(id, embaixo(level, p), now);
            case "barbanegra.terremoto" -> new AtoTerremoto(id, embaixo(level, p), now);
            case "gilgamesh.enuma" -> new AtoEnuma(id, p, now);
            case com.starkinhon.battlegroundsmod.power.powers.gojo.AzulFlash.HOLD_ANIMATION -> new AtoFlash(id, p, now);
            default -> null;
        };
        if (novo != null) {
            poe(novo);
        }
    }

    // ---------- Bills ----------

    // A ball as its own renderer keeps it: that one goes on following the server, the new look only asks where it is.
    public interface Bola {
        // Works out this frame (now in ticks); safe to ask more than once.
        void em(double now);

        Vec3 pos();

        float raio();

        // blocks a tick
        Vec3 vel();

        boolean viva();
    }

    // The newest act of a kind that answers yes.
    private static <T extends UltAto> T acha(Class<T> tipo, java.util.function.Predicate<T> qual) {
        for (int i = ATOS.size() - 1; i >= 0; i--) {
            if (tipo.isInstance(ATOS.get(i)) && qual.test(tipo.cast(ATOS.get(i)))) {
                return tipo.cast(ATOS.get(i));
            }
        }
        return null;
    }

    // The Esfera da Destruição's ball is born (SphereRenderer).
    public static void esfera(Bola b) {
        if (!on()) {
            return;
        }
        AtoEsfera a = acha(AtoEsfera.class, x -> x.espera(b.pos()));
        if (a == null) {
            // only seen from here on
            a = new AtoEsfera(-1, b.pos(), agora() - 1.5);
            a.momento("soltar", agora());
            poe(a);
        }
        a.recebe(b);
    }

    // It hit the ground.
    public static void esferaExplode(Vec3 pos, boolean despertado) {
        AtoEsfera a = acha(AtoEsfera.class, x -> x.voa() && x.centro().distanceToSqr(pos) < 40 * 40);
        if (a == null && on()) {
            a = new AtoEsfera(-1, pos, agora() - 1.5);
            poe(a);
        }
        if (a != null) {
            a.explode(pos, despertado, agora());
        }
    }

    // Who took each one to space (EsferaCutscene), for when the two come back.
    private static final Map<Integer, Integer> LEVOU = new HashMap<>();

    public static void espaco(int quem, int alvo) {
        LEVOU.put(alvo, quem);
    }

    // The sun starts to come down with its target (EsferaRenderer).
    public static void sol(int alvo, Bola b) {
        Integer quem = LEVOU.remove(alvo);
        if (on()) {
            AtoQueda a = new AtoQueda(quem == null ? -1 : quem, b, agora());
            Entity e = a.entidade();
            if (e != null) {
                a.rumo(b.pos().x - e.getX(), b.pos().z - e.getZ());
            }
            poe(a);
        }
    }

    // The Hakai's ball is born (HakaiRenderer).
    public static void hakai(Bola b) {
        if (!on()) {
            return;
        }
        AtoHakaiBola a = acha(AtoHakaiBola.class, x -> x.espera(b.pos()));
        if (a == null) {
            a = new AtoHakaiBola(-1, b.pos().subtract(0, 3.2, 0), agora() - 5);
            a.momento("lancar", b.pos(), -1, 0, agora());
            poe(a);
        }
        a.recebe(b);
    }

    // The Hakaizinho leaves the finger (HakaiRenderer).
    public static void hakaizinho(Vec3 de, Vec3 vel, int ticks) {
        if (!on()) {
            return;
        }
        AtoHakaizinho a = acha(AtoHakaizinho.class, x -> x.espera(de));
        if (a == null) {
            a = new AtoHakaizinho(-1, de, agora());
            poe(a);
        }
        a.lanca(de, vel, ticks, agora());
    }

    private static void bills(String skill, String momento, Vec3 pos, int id, int ticks) {
        double now = agora();
        switch (skill) {
            case AtoChuva.SKILL -> {
                AtoChuva a = acha(AtoChuva.class, x -> !x.cortado() && x.centro().distanceToSqr(pos) < 170 * 170);
                if (a != null) {
                    a.momento(momento, pos, now);
                }
            }
            case AtoEsfera.SKILL -> {
                AtoEsfera a = acha(AtoEsfera.class, x -> x.voa() && x.centro().distanceToSqr(pos) < 12 * 12);
                if (a != null) {
                    a.momento(momento, now);
                }
            }
            case AtoQueda.SKILL -> {
                AtoQueda a = momento.equals("impacto") ? acha(AtoQueda.class, x -> x.espera() && x.centro().multiply(1, 0, 1).distanceToSqr(pos.multiply(1, 0, 1)) < 48 * 48) : null;
                if (a != null) {
                    a.bate(pos, now);
                }
            }
            case AtoHakaiBola.SKILL -> {
                AtoHakaiBola a = acha(AtoHakaiBola.class, x -> x.viva() && x.centro().distanceToSqr(pos) < 12 * 12);
                if (a != null) {
                    a.momento(momento, pos, id, ticks, now);
                }
            }
            case AtoHakaizinho.SKILL -> {
                boolean apaga = momento.equals("pulverizar");
                if (apaga || momento.equals("acerto")) {
                    AtoHakaizinho a = acha(AtoHakaizinho.class, x -> x.passa(pos));
                    if (a == null && on()) {
                        // something else erased it the same way (the Esfera's second explosion)
                        a = new AtoHakaizinho(-1, pos, now);
                        poe(a);
                    }
                    if (a != null && apaga) {
                        a.pulveriza(pos, now);
                    } else if (a != null) {
                        a.acerta(pos, now);
                    }
                }
            }
            default -> {
            }
        }
    }

    // A meteor starts to fall (MeteorRenderer).
    public static void meteoro(Pedra pedra) {
        for (int i = ATOS.size() - 1; i >= 0; i--) {
            if (ATOS.get(i) instanceof AtoMeteoro m && m.recebe(pedra, agora())) {
                return;
            }
        }
        // thrown with no pose (a boss's own timing): it starts here
        AtoMeteoro m = new AtoMeteoro(-1, pedra.chao(), agora() - 1, pedra.skill());
        m.recebe(pedra, agora());
        poe(m);
    }

    // Madara's Great Fireball (KatonBallRenderer.update): 0 it grows over his head, 1 it flies, 2 it is gone (radius over 0: it
    // burst there).
    public static void bola(int id, int dono, int modo, Vec3 pos, Vec3 vel, float raio, float maior, int ticks) {
        AtoBola b = null;
        for (UltAto a : ATOS) {
            if (a instanceof AtoBola x && !x.cortado() && (x.bola == id || modo < 2 && x.bola < 0 && x.dono == dono)) {
                b = x;
            }
        }
        double now = agora();
        if (b == null) {
            if (modo == 2 || !on()) {
                return;
            }
            Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(dono);
            b = new AtoBola(dono, e == null ? pos : e.position(), now);
            poe(b);
        }
        if (modo == 0) {
            b.cresce(id, (float) pos.y, raio, maior, Math.max(1, ticks), now);
        } else if (modo == 1) {
            b.lanca(id, pos, vel, raio, Math.max(1, ticks), now);
        } else if (raio > 0) {
            b.explode(pos, raio, now);
        } else {
            b.some(now);
        }
    }

    // Madara's counter, phase by phase (SusanooArm.update).
    public static void susanoo(int id, int alvo, int fase) {
        AtoContra a = acha(AtoContra.class, id);
        boolean nova = fase == com.starkinhon.battlegroundsmod.client.fx.SusanooArm.GUARD;
        if (nova || a == null) {
            Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(id);
            if (e == null || !on() || !nova && fase != com.starkinhon.battlegroundsmod.client.fx.SusanooArm.GRAB) {
                return;
            }
            if (a != null) {
                a.corta(agora());
            }
            a = new AtoContra(id, e.position(), agora());
            poe(a);
        }
        if (!nova) {
            a.fase(fase, alvo, agora());
        }
    }

    // A moment of a skill the server tells (SkillEffects.play): on whom, for how many ticks.
    public static void momento(String skill, String momento, Vec3 pos, Vec3 dir, int id, int ticks) {
        if (skill.startsWith("bills.")) {
            bills(skill, momento, pos, id, ticks);
            return;
        }
        if (skill.equals("madara.susanoo_corte")) {
            for (int i = ATOS.size() - 1; i >= 0; i--) {
                if (ATOS.get(i) instanceof AtoTalho a && (momento.equals("corte") ? a.espera() && a.centro().distanceToSqr(pos) < 100 : momento.equals("acerto") && a.voa(pos))) {
                    if (momento.equals("corte")) {
                        a.solta(pos, dir, agora());
                    } else {
                        a.acerta(pos, agora());
                    }
                    return;
                }
            }
            return;
        }
        if (skill.equals("madara.agarrao")) {
            for (int i = ATOS.size() - 1; i >= 0; i--) {
                if (ATOS.get(i) instanceof AtoAgarrao a && a.espera() && (id >= 0 ? a.dono == id : a.centro().distanceToSqr(pos) < 100)) {
                    a.momento(momento, pos, agora());
                    return;
                }
            }
            return;
        }
        if (skill.equals(AtoOlhar.SKILL)) {
            if (momento.equals("stun")) {
                double now = agora();
                for (int i = ATOS.size() - 1; i >= 0; i--) {
                    ATOS.get(i).tempo(now);
                    if (ATOS.get(i) instanceof AtoOlhar o && o.dono != id && o.espera()) {
                        o.prende(id, ticks);
                        return;
                    }
                }
            }
        } else if (skill.equals(AtoIzanami.SKILL)) {
            double now = agora();
            AtoIzanami z = null;
            for (UltAto a : ATOS) {
                if (a instanceof AtoIzanami x && x.espera() && (momento.equals("fim") ? x.centro().distanceToSqr(pos) < 9 : x.dono == id)) {
                    z = x;
                }
            }
            if (z == null && momento.equals("cutscene") && on()) {
                // the one looking only got here now
                z = new AtoIzanami(id, pos, now);
                poe(z);
            }
            if (z == null) {
                return;
            }
            z.tempo(now);
            switch (momento) {
                case "gravando" -> z.grava(ticks);
                case "cutscene" -> z.para();
                case "voltar" -> z.volta(ticks);
                case "fim" -> z.acaba();
                default -> {
                }
            }
        }
    }

    // A client tick (FxWorld.tick).
    public static void tick() {
        for (UltAto a : ATOS) {
            if (a instanceof AtoIzanami z) {
                z.grava();
            }
        }
    }

    public static void bloco(BlockPos p, net.minecraft.world.level.block.state.BlockState era, net.minecraft.world.level.block.state.BlockState vira) {
        HsMata.bloco(p, era, vira);
        if (vira.isAir() && !ATOS.isEmpty()) {
            int z = p.getZ() - mapaZ;
            sujaDe = Math.min(sujaDe, z);
            sujaAte = Math.max(sujaAte, z);
        }
        for (UltAto a : ATOS) {
            if (a instanceof AtoIzanami z) {
                z.bloco(p, era, vira);
            } else if (vira.isAir() && a instanceof AtoTalho k) {
                k.bloco(p, era);
            } else if (vira.isAir() && a instanceof AtoAgarrao k) {
                k.bloco(p, era);
            } else if (vira.isAir() && a instanceof AtoAizen k) {
                k.bloco(p, era);
            } else if (vira.isAir() && a instanceof AtoDestruicao k) {
                k.bloco(p, era);
            }
        }
    }

    // Is the one looking caught in the Mangekyo, with its own dark on? (Then the game's blindness stays off the picture: it would
    // black out the sky too.)
    public static boolean cega() {
        return palco instanceof AtoOlhar o && !apagado && !coberto && on() && o.cega();
    }

    // A piece of a skill's vfx list is born (FxWorld.spawn).
    public static void peca(String skill, String tipo, Vec3 pos, Vec3 dir, int life) {
        if (!skill.equals("bills.destruction_touch")) {
            return;
        }
        for (int i = ATOS.size() - 1; i >= 0; i--) {
            // the newest one that still waits for it, near enough to be this one's
            if (ATOS.get(i) instanceof AtoBills a && a.centro().distanceToSqr(pos) < 90 * 90) {
                a.peca(tipo, pos, dir, life, agora());
                return;
            }
        }
    }

    public static void apaga(String skill) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoBills b && b.minha(skill)) {
                b.apaga(agora());
            } else if (a instanceof AtoTalho k && k.minha(skill)) {
                k.apaga(agora());
            }
        }
    }

    // Pain's ring on the ground and his shell (PnFx.receive).
    public static void vila(int id, boolean solta, Vec3 pos, float raio, float ticks) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoVila v && v.espera() && (v.dono == id || v.ancora.distanceToSqr(pos) < 80 * 80)) {
                if (solta) {
                    v.solta(pos, raio, ticks, agora());
                } else {
                    v.para(agora());
                }
                return;
            }
        }
    }

    // Shigaraki's hand on the ground, or his move cut short (EndFx.receive).
    public static void fim(int id, boolean tocou, Vec3 pos, float vel, float alcance, boolean quebra) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoFim f && f.dono == id && f.espera()) {
                if (tocou) {
                    f.toca(pos, vel, alcance, quebra, agora());
                } else {
                    f.corta(agora());
                }
                return;
            }
        }
    }

    static boolean temAto(UltAto a) {
        return ATOS.contains(a);
    }

    // The newest one of a kind this person is still in the middle of.
    static <T extends UltAto> T acha(Class<T> tipo, int id) {
        for (int i = ATOS.size() - 1; i >= 0; i--) {
            if (ATOS.get(i).dono == id && tipo.isInstance(ATOS.get(i)) && !ATOS.get(i).cortado()) {
                return tipo.cast(ATOS.get(i));
            }
        }
        return null;
    }

    // Is a round wave of the server's at this place one that a scene here already runs by itself?
    public static boolean anel(Vec3 pos) {
        if (ATOS.isEmpty() || apagado || !on()) {
            return false;
        }
        for (UltAto a : ATOS) {
            if (a.semAnel() && a.ancora.distanceToSqr(pos) < 140 * 140) {
                return true;
            }
        }
        return false;
    }

    // Barba Negra's hole, dome and wave, as they come (BnFx.receive).
    public static void terremoto(int id, int qual, Vec3 pos) {
        AtoTerremoto a = ATOS.isEmpty() ? null : acha(AtoTerremoto.class, id);
        if (a != null) {
            a.marca(qual, qual == 0 ? pos : piso(a, pos), agora());
        }
    }

    // ---------- Aizen ----------

    // who asked for the last Black Box here (the box itself doesn't say)
    private static int caixaDe = -1;

    // Everything Aizen's kit tells (AizenNet), before its old timeline hears it.
    public static void aizen(int kind, int id, Vec3 pos, Vec3 dir, float a, float b) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !on()) {
            return;
        }
        double now = agora();
        for (UltAto x : ATOS) {
            if (x instanceof AtoAizen) {
                x.tempo(now);
            }
        }
        Entity e = level.getEntity(id);
        Vec3 pes = e == null ? pos : e.position();
        switch (kind) {
            case AizenNet.RAIKO -> {
                AtoRaikoho r = acha(AtoRaikoho.class, id);
                if (a < 1 || r == null || !r.espera()) {
                    if (r != null && r.espera()) {
                        r.corta(now);
                    }
                    poe(r = new AtoRaikoho(id, pes, now));
                }
                if (a >= 1) {
                    r.dispara(pos, dir, now);
                }
            }
            case AizenNet.SOKA -> poe(new AtoSokatsui(id, pos, dir, a, now));
            case AizenNet.DEDO_STOP -> poe(new AtoDedo(id, pos, dir, now));
            case AizenNet.DEDO_CUT -> {
                AtoDedo d = acha(AtoDedo.class, id);
                if (d == null || d.cortou()) {
                    poe(d = new AtoDedo(id, pos.add(0, .5, 0), dir.scale(-1), now));
                }
                d.corta(pos, dir, now);
            }
            case AizenNet.DANKU -> {
                AtoDanku d = acha(AtoDanku.class, id);
                if (a < .5f) {
                    if (d != null) {
                        d.quebra(now);
                    }
                    poe(new AtoDanku(id, pos, dir, now));
                } else if (d != null) {
                    if (a < 1.5f) {
                        d.bate(now);
                    } else {
                        d.quebra(now);
                    }
                }
            }
            case AizenNet.FRAGOR -> poe(new AtoFragor(id, pos, dir, a, now));
            case AizenNet.HADO99 -> poe(new AtoHado99(id, pos, dir, a, now));
            case AizenNet.PRESS -> {
                AtoPressao p = acha(AtoPressao.class, id);
                if (p == null || p.soltou()) {
                    poe(p = new AtoPressao(id, pos, now));
                }
                p.segura(pos, a, b, now);
            }
            case AizenNet.PRESS_BOOM -> {
                AtoPressao p = acha(AtoPressao.class, id);
                if (p != null && !p.soltou()) {
                    p.solta(pos, a, b, now);
                }
            }
            case AizenNet.HOGYOKU -> {
                AtoHogyoku h = acha(AtoHogyoku.class, id);
                if (h == null || h.acabada()) {
                    poe(new AtoHogyoku(id, pes, a / 20, now));
                } else {
                    h.idade(a / 20, now);
                }
            }
            case AizenNet.HOGYOKU_END -> {
                AtoHogyoku h = acha(AtoHogyoku.class, id);
                if (h != null) {
                    h.acaba();
                }
            }
            case AizenNet.MIRROR_CRACK, AizenNet.MIRROR_BREAK -> {
                AtoKyoka k = null;
                for (UltAto x : ATOS) {
                    if (x instanceof AtoKyoka y && y.clone == id) {
                        k = y;
                    }
                }
                if (k == null) {
                    int dono = e instanceof com.starkinhon.battlegroundsmod.power.powers.aizen.AizenIllusion c
                            ? c.owner().map(level::getPlayerByUUID).map(Entity::getId).orElse(id) : id;
                    poe(k = new AtoKyoka(dono, id, pos, dir, now));
                }
                if (kind == AizenNet.MIRROR_BREAK) {
                    k.quebra(now);
                }
            }
            default -> {
            }
        }
    }

    // The Black Box, every tick of it (BlackBoxRenderer.box): half as wide, how tall and how charged; mode 1 = shut, 2 = gone.
    public static void caixa(int id, int modo, Vec3 base, Vec3 tamanho, boolean desperto) {
        AtoCaixa c = null;
        for (UltAto a : ATOS) {
            if (a instanceof AtoCaixa x && x.caixa == id) {
                c = x;
            }
        }
        double now = agora();
        if (c == null) {
            if (modo != 0 || !on()) {
                return;
            }
            poe(c = new AtoCaixa(id, caixaDe, base, (float) tamanho.x, (float) tamanho.y, desperto, now));
        }
        c.tempo(now);
        if (modo == 2) {
            c.corta(now);
        } else if (modo == 1) {
            c.fecha((float) tamanho.x, (float) tamanho.y, now);
        } else {
            c.cresce((float) tamanho.x, (float) tamanho.y, now);
        }
    }

    // Soco Sério (OpmFx.receive): 0 he winds up, 1 the fist lands, 2 he was stopped.
    public static void soco(int id, int qual, Vec3 pos, Vec3 frente) {
        AtoSoco a = acha(AtoSoco.class, id);
        if (qual == 0 || qual == 1 && a == null) {
            a = new AtoSoco(id, pos, frente, agora());
            poe(a);
        }
        if (a != null && qual == 1) {
            a.soca(pos, frente, agora());
        } else if (a != null && qual == 2) {
            a.corta(agora());
        }
    }

    // The sky of Luffy's Leo Bazooka and King Kong Gun (LuffyPele).
    static void tarde(LfGolpe g) {
        poe(new AtoTarde(g, agora()));
    }

    // Saitama's normal moves (OpmFx.normal, 0 = the barrage): true = the new air is drawn, the old one stays out.
    public static boolean saitama(int sub, int id, Vec3 pos, Vec3 dir, int other) {
        if (!on()) {
            return false;
        }
        double now = agora();
        Vec3 plano = new Vec3(dir.x, 0, dir.z);
        plano = plano.lengthSqr() < 1.0e-6 ? new Vec3(0, 0, 1) : plano.normalize();
        switch (sub) {
            case 0 -> poe(new AtoSocos(id, pos, dir, now));
            case 1 -> poe(new AtoGancho(id, pos, plano, now));
            case 2 -> poe(new AtoChute(id, pos, plano, now));
            case 3 -> poe(new AtoCounter(id, other, pos, plano, now));
            case 4 -> {
                AtoCounter a = acha(AtoCounter.class, id);
                if (a == null) {
                    return false;
                }
                a.peteleco(pos, plano);
            }
            case 5 -> poe(new AtoSocoAr(id, pos, dir, now));
            case 6 -> poe(new AtoPulo(id, pos.subtract(dir), pos, other > 0 ? other : com.starkinhon.battlegroundsmod.power.powers.opm.OpmNormal.PJ_LAND, now));
            case 7, 8 -> {
                AtoPulo a = acha(AtoPulo.class, id);
                if (a == null) {
                    return false;
                }
                if (sub == 7) {
                    a.cai(pos, plano);
                } else {
                    a.estoura();
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    // One of the hits of his normal moves (OpmFx, OPM_FLASH and OPM_RING): true = the move near it draws its own light.
    public static boolean saitamaAcerto(int id, Vec3 pos, float quanto) {
        AtoSaitama perto = null;
        if (on()) {
            for (UltAto a : ATOS) {
                if (a instanceof AtoSaitama s && s.camada() && !s.cortado() && (perto == null || s.centro().distanceToSqr(pos) < perto.centro().distanceToSqr(pos))
                        && s.centro().distanceToSqr(pos) < 40 * 40) {
                    perto = s;
                }
            }
            if (id > 0) {
                for (UltAto a : ATOS) {
                    // whoever was flicked comes down far from him
                    if (a == perto || a instanceof AtoCounter) {
                        ((AtoSaitama) a).acerto(id, pos, quanto);
                    }
                }
            }
        }
        return perto != null;
    }

    // Modo Sério (OpmFx.wake).
    public static boolean saitamaSerio(int id, Vec3 pos, Vec3 olha) {
        if (!on()) {
            return false;
        }
        Vec3 plano = new Vec3(olha.x, 0, olha.z);
        poe(new AtoModo(id, pos, plano.lengthSqr() < 1.0e-6 ? new Vec3(0, 0, 1) : plano.normalize(), agora()));
        return true;
    }

    // Omni: 0 he winds up, 1 the slam (dir.y = how high the target goes, pegou = there is one), 2 he was stopped.
    public static void omni(int id, int qual, Vec3 pos, Vec3 dir, boolean pegou) {
        AtoOmni a = acha(AtoOmni.class, id);
        if (qual == 2) {
            if (a != null) {
                a.corta(agora());
            }
            return;
        }
        if (a == null) {
            if (!on()) {
                return;
            }
            a = new AtoOmni(id, pos, new Vec3(dir.x, 0, dir.z).normalize(), agora());
            poe(a);
        }
        if (qual == 1) {
            a.bate(pos, dir, pegou ? (float) dir.y : 0, agora());
        }
    }

    // One hop of it, from rock to rock.
    public static void omniSalto(int id, int i, Vec3 de, Vec3 para) {
        AtoOmni a = acha(AtoOmni.class, id);
        if (a != null) {
            a.salta(i, de, para);
        }
    }

    // Virada de Mesa: it starts, or he was stopped.
    public static void mesa(int id, boolean corta, Vec3 pos, Vec3 dir) {
        if (!corta && on()) {
            poe(new AtoMesa(id, pos, dir, agora()));
        } else if (corta && acha(AtoMesa.class, id) != null) {
            acha(AtoMesa.class, id).corta(agora());
        }
    }

    // Espirro: 0 he pulls the air in, 1 the sneeze, 2 he was stopped.
    public static void espirro(int id, int qual, Vec3 pos, Vec3 dir) {
        AtoEspirro a = acha(AtoEspirro.class, id);
        if (qual == 2) {
            if (a != null) {
                a.corta(agora());
            }
            return;
        }
        if (a == null) {
            if (!on()) {
                return;
            }
            a = new AtoEspirro(id, pos, dir, agora());
            poe(a);
        }
        if (qual == 1) {
            a.espirra(pos, dir, agora());
        }
    }

    // Luffy's Kaminari (KaminariFx): he goes.
    public static void kaminari(com.starkinhon.battlegroundsmod.client.fx.KaminariFx.Voo voo, Vec3 frente) {
        poe(new AtoKaminari(voo, frente, agora()));
    }

    // Is the sky of one of the Gear 5 Giant's moves up?
    public static boolean gigante() {
        for (UltAto a : ATOS) {
            if (a instanceof AtoGigante) {
                return true;
            }
        }
        return false;
    }

    // One of the Gear 5 Giant's moves: its page already runs in G5Cena, this is only its sky.
    static void gigante(G5Ceu golpe) {
        poe(new AtoGigante(golpe, agora()));
    }

    // A Gear 5 Luffy near is fighting (LuffyFx, every frame while he is at it): the moon night over it.
    public static void luaG5(Entity e) {
        if (!on() || e.distanceToSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()) > 160 * 160) {
            return;
        }
        double now = agora();
        if (noiteG5 == null) {
            noiteG5 = new AtoLuaG5(e.getId(), e.position(), AtoLuaG5.rumoDaLua(e), now);
        }
        noiteG5.luta(e, now);
    }

    // The Joy Boy boss beaten the first time: the same night, as his scene says (G5Lua, every frame).
    static void luaG5(G5Lua g) {
        if (!on()) {
            return;
        }
        double now = agora();
        if (noiteG5 == null) {
            noiteG5 = new AtoLuaG5(g.dono, g.olho(), g.rumoLua(), now);
        }
        noiteG5.cena(g, now);
    }

    // Gojo's beating (SurraFx): the Blue lights up or the first punch lands.
    public static void surra(com.starkinhon.battlegroundsmod.client.fx.SurraFx.Luta luta) {
        poe(new AtoSurra(luta, agora()));
    }

    // The Domínio do Monarca (JwDominio.receive), t seconds old.
    public static void dominio(int id, Vec3 pos, float t) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoDominio d && d.dono == id && !d.cortado() && d.ancora.distanceToSqr(pos) < 4) {
                return;
            }
        }
        AtoDominio d = new AtoDominio(id, pos, agora());
        d.acerta(agora(), UltAto.INI + t);
        poe(d);
    }

    // Kokushibo's 16th Form (MoonFormsRenderer.receive).
    public static void lua(int id, Vec3 pes, Vec3 frente, com.starkinhon.battlegroundsmod.power.powers.kokushibo.MoonForms.Form forma,
            com.starkinhon.battlegroundsmod.power.powers.kokushibo.MoonForms.Basis base) {
        poe(new AtoLua(id, pes, frente, forma, base, agora()));
    }

    // Enuma Elish's turning points (GgFx.receive): 3 the beam got there, 4 the space tears, 5 it closes.
    public static void enuma(int id, int qual, Vec3 pos) {
        AtoEnuma a = acha(AtoEnuma.class, id);
        if (a != null) {
            a.marca(qual, pos, agora());
        }
    }

    // Goku's ball (GokuFx.genki) and where it blew up (DbFx.receive).
    public static void genki(int fluxo, Vec3 pos, Vec3 pes, float raio, boolean carrega, boolean acabou) {
        AtoGenki melhor = null;
        for (UltAto a : ATOS) {
            if (!(a instanceof AtoGenki g) || !g.espera()) {
                continue;
            }
            if (g.fluxo == fluxo) {
                melhor = g;
                break;
            }
            // its first word: the stream has a number of its own, so it goes to who is standing where it says
            if (g.fluxo < 0 && carrega && g.longe(pes) < 36 && (melhor == null || g.longe(pes) < melhor.longe(pes))) {
                melhor = g;
            }
        }
        if (melhor != null) {
            melhor.fluxo = fluxo;
            melhor.bola(pos, raio, carrega, acabou, agora());
        }
    }

    public static void genkiBoom(Vec3 pos, double chao, float raio) {
        AtoGenki melhor = null;
        for (UltAto a : ATOS) {
            // the ball nearest to it: this message does not say whose it was
            if (a instanceof AtoGenki g && g.espera() && g.ultima().distanceToSqr(pos) < 400
                    && (melhor == null || g.ultima().distanceToSqr(pos) < melhor.ultima().distanceToSqr(pos))) {
                melhor = g;
            }
        }
        if (melhor != null) {
            melhor.explode(pos, chao, raio, agora());
        }
    }

    // On the ground under who jumped or flies (their feet when they are under a roof).
    private static Vec3 embaixo(ClientLevel level, Vec3 p) {
        if (dentro()) {
            // the floor of an expansion is not made of blocks: it is where they stand
            return p;
        }
        int y = com.starkinhon.battlegroundsmod.client.fx.ClientHeights.noLeaves(level, Mth.floor(p.x), Mth.floor(p.z));
        return new Vec3(p.x, Math.min(p.y, y), p.z);
    }

    static Vec3 embaixo(Vec3 p) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null || !level.isLoaded(BlockPos.containing(p)) ? p : embaixo(level, p);
    }

    // A place the server took from the ground: inside an expansion that ground is the world's, far below, so it goes back up
    // to the floor the attack started on.
    static Vec3 piso(UltAto a, Vec3 p) {
        return dentro() && p.y < a.ancora.y - 3 ? new Vec3(p.x, a.ancora.y, p.z) : p;
    }

    static void refaz(UltAto a) {
        if (alturasDe == a) {
            alturasDe = null;
        }
    }

    // The top of the ground under a point round an attack, from its anchor (the given height when that chunk is not here).
    static float chao(Vec3 ancora, double x, double z, float senao) {
        ClientLevel level = Minecraft.getInstance().level;
        BlockPos p = BlockPos.containing(ancora.x + x, ancora.y, ancora.z + z);
        return level == null || coberto || !level.isLoaded(p) ? senao : (float) (com.starkinhon.battlegroundsmod.client.fx.ClientHeights.noLeaves(level, p.getX(), p.getZ()) - ancora.y);
    }

    // The two spheres of the Purple appear (RoxoRenderer.orb).
    public static void roxo(int id) {
        Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(id);
        if (e != null) {
            poe(new AtoRoxo(id, e.position(), agora()));
        }
    }

    // One rock on its way, as MeteorRenderer keeps it.
    public interface Pedra {
        String skill();

        Vec3 inicio();

        Vec3 fim();

        // where it hits, on the ground
        Vec3 chao();

        // ticks falling so far (it stops while something holds it) and in all
        double idade(float partial);

        int ticks();

        // moved by a clash
        Vec3 empurrada(float partial);

        // still in the air or landed as it should: false when something erased it
        boolean viva();

        float raio();

        float cratera();

        float fundo();

        float onda();

        float dano();

        float acelera();
    }

    private static void poe(UltAto a) {
        ATOS.add(a);
        apagado = false;
        while (ATOS.stream().filter(x -> !(x instanceof AtoGaara)).count() > MAX) {
            // the small ones go before a big attack does
            int qual = 0;
            while (ATOS.get(qual) instanceof AtoGaara || ATOS.get(qual).manda() && qual < ATOS.size() - 2) {
                qual++;
            }
            for (int i = ATOS.size() - 2; i >= 0; i--) {
                qual = ATOS.get(i).camada() && !ATOS.get(i).dura() && !(ATOS.get(i) instanceof AtoGaara) ? i : qual;
            }
            UltAto velho = ATOS.remove(qual);
            velho.livra();
            larga(velho);
        }
    }

    // It is over: who was coming in is the one now.
    private static void larga(UltAto a) {
        if (a == palco) {
            palco = par != null ? par : vem;
            par = null;
            perde = null;
            vem = null;
            if (palco != null) {
                palco.foco = 1;
            }
        } else if (a == vem) {
            vem = null;
        } else if (a == par) {
            par = null;
            perde = null;
        }
    }

    private static void solta(UltAto a, double now) {
        if (a.cameraSolta < 0) {
            a.cameraSolta = now;
        }
    }

    // ---------- the light camera ----------

    private static UltAto meu(double now) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || ATOS.isEmpty() || !FxConfig.get(FxConfig.ULT_CAMERA) || CutsceneCamera.anyOpen()) {
            return null;
        }
        for (int i = ATOS.size() - 1; i >= 0; i--) {
            UltAto a = ATOS.get(i);
            if (a.dono == p.getId() && !a.semCamera()) {
                a.tempo(now);
                if (p.hurtTime > 0 && a.t > UltAto.INI + .1f || a.cortado()) {
                    // hit: the camera comes back at once, the fight is theirs again
                    solta(a, now);
                }
                return a;
            }
        }
        return null;
    }

    private static Lente lente(float partial) {
        double now = (ScreenFx.now() + partial) / 20.0;
        UltAto a = meu(now);
        if (a == null) {
            // no ult of theirs: the Gear 5's own moves open it too
            if (!FxConfig.get(FxConfig.ULT_CAMERA) || CutsceneCamera.anyOpen()) {
                return null;
            }
            // and so do Luffy's heavy moves before it
            Lente g = G5Cena.lente(Minecraft.getInstance().player, partial);
            if (g == null) {
                g = LuffyPele.lente(Minecraft.getInstance().player);
            }
            // and Itadori's ring while it comes together round them
            if (g == null) {
                g = RingueCena.lente(ItadoriDomainScene.ring());
            }
            // and Makima's
            return g != null ? g : MakimaPele.lente(Minecraft.getInstance().player);
        }
        float nivel = a.cameraSolta < 0 ? 1 : 1 - UltAto.lento((float) (now - a.cameraSolta) / .6f);
        if (nivel <= .001f || a.t > a.fim()) {
            return null;
        }
        Lente c = new Lente();
        a.camera(c, nivel);
        LocalPlayer p = Minecraft.getInstance().player;
        if (Math.abs(c.gira) > .05f && a.livre() && p != null && (p.input.leftImpulse != 0 || p.input.forwardImpulse != 0 || p.input.jumping)) {
            // they want to walk: nobody walks with the camera looking at their face
            solta(a, now);
        }
        return c;
    }

    // What the combat camera adds to its place: behind, side, up (blocks), up-tilt (degrees) and how much of that tilt the
    // camera's place follows; then 1 = on top of the Gear's camera, and how far round them it is (radians). Null = nothing going on.
    public static float[] ombro(float partial) {
        Lente c = lente(partial);
        return c == null ? null : new float[] {c.d - 4, c.lado - .95f, c.alto - .15f, c.sobe, c.orb, c.soma ? 1 : 0, c.gira};
    }

    public static void onFov(ViewportEvent.ComputeFov event) {
        float cena = event.usedConfiguredFov() ? com.starkinhon.battlegroundsmod.client.fx.ClashFx.fov() : 0;
        if (cena > 0) {
            // the clash's shots bring their own
            event.setFOV(cena);
            return;
        }
        if (!event.usedConfiguredFov() || Minecraft.getInstance().options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
            return;
        }
        Lente c = lente((float) event.getPartialTick());
        if (c != null && c.fov != 70) {
            event.setFOV(Math.min(120, event.getFOV() + c.fov - 70));
        }
    }

    // ---------- the frame ----------

    static boolean escondido(Camera camera) {
        return camera.getFluidInCamera() != FogType.NONE || SpaceScene.active();
    }

    private static boolean dentro() {
        return DomainScene.inVoid() || ItadoriDomainScene.inside() || SukunaDomainScene.covers();
    }

    // The strongest light an attack is throwing near here, for a place that lights itself (RingueCena). Null = none.
    record Clarao(Vec3 onde, float r, float g, float b, float luz, float alcance) {
    }

    static Clarao clarao(Vec3 perto, double raio) {
        UltAto melhor = null;
        for (UltAto a : ATOS) {
            if (a.v.get("uLuz") > .01f && a.v.all("uCorL") != null && a.centro().distanceToSqr(perto) < raio * raio && (melhor == null || a.v.get("uLuz") > melhor.v.get("uLuz"))) {
                melhor = a;
            }
        }
        if (melhor == null) {
            return null;
        }
        float[] p = melhor.v.all("uBola"), c = melhor.v.all("uCorL");
        return new Clarao(melhor.ancora.add(p[0], p[1], p[2]), c[0], c[1], c[2], melhor.v.get("uLuz"), melhor.v.get("uAlc"));
    }

    static boolean coberto() {
        return coberto;
    }

    // Inside FxWorld's pass, over the finished world and under every other effect.
    public static void quadro(RenderLevelStageEvent event) {
        NELA.clear();
        Mescla.quadro(so);
        so = -1;
        lenteAgora = lente = event.getProjectionMatrix();
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        long nano = System.nanoTime();
        float dt = Mth.clamp((nano - ultimo) / 1.0e9f, 0, .1f);
        ultimo = nano;
        coberto = dentro();
        Luzes.quadro(event.getCamera().getPosition(), event.getModelViewMatrix(), lente, kits() || MakimaPele.active());
        if (level == null || ATOS.isEmpty() && noiteG5 == null) {
            return;
        }
        parcial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double now = agora();
        Camera camera = event.getCamera();
        Vec3 cam = camera.getPosition();
        for (Iterator<UltAto> it = ATOS.iterator(); it.hasNext();) {
            UltAto a = it.next();
            a.tempo(now);
            if (a.acabou()) {
                a.livra();
                larga(a);
                it.remove();
                FINDOS.put(a, now);
            }
        }
        if (noiteG5 != null) {
            noiteG5.tempo(now);
            if (noiteG5.acabou()) {
                noiteG5 = null;
            }
        }
        if (ATOS.isEmpty() && noiteG5 == null) {
            return;
        }
        if (!on() || escondido(camera)) {
            apagado = true;
            if (noiteG5 != null && !coberto && on() && !SpaceScene.active() && camera.getFluidInCamera() == FogType.WATER) {
                try {
                    noiteNaAgua(event, mc, level, camera, cam, now, dt);
                } catch (RuntimeException e) {
                    BattlegroundsMod.LOGGER.error("The moon night failed to draw under water", e);
                    clear();
                    UltGl.falhou();
                } finally {
                    UltGl.end();
                }
            }
            return;
        }
        escolhe(cam, dt);
        apagado = palco == null;
        if (apagado && (noiteG5 == null || coberto)) {
            try {
                leve(event, mc, level, camera, cam, now);
            } catch (RuntimeException e) {
                BattlegroundsMod.LOGGER.error("The ults' scene failed to draw", e);
                clear();
                UltGl.falhou();
            } finally {
                UltGl.end();
            }
            return;
        }
        // the moon night is the world's: it waits outside an expansion
        AtoLuaG5 espera = coberto ? noiteG5 : null;
        if (coberto) {
            noiteG5 = null;
        }
        try {
            pinta(event, mc, level, camera, cam, now, dt);
            if (espera != null) {
                noiteG5 = espera;
            }
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("The ults' scene failed to draw", e);
            clear();
            UltGl.falhou();
        } finally {
            UltGl.end();
        }
    }

    // Only what goes on without touching the world: its pieces, straight on the game's picture.
    private static void leve(RenderLevelStageEvent event, Minecraft mc, ClientLevel level, Camera camera, Vec3 cam, double now) {
        UltGl.begin();
        mc.getMainRenderTarget().bindWrite(true);
        float dia = coberto ? 1 : dia(level);
        for (UltAto x : ATOS) {
            if (x.quieto()) {
                apagado = false;
                x.passa(now);
                x.quadro(now);
                comuns(x, event, level, camera, cam, now, dia, mc);
                x.malhas();
                x.meio();
                x.frente();
            }
        }
    }

    private static float nota(UltAto a, Vec3 cam) {
        double d = a.centro().distanceTo(cam);
        return a.fora || a.quieto() || d > 320 || coberto && fica(a) ? 0 : (float) (a.peso() * a.vale() * (1 + (a == palco ? .4 : 0)) / (60 + d));
    }

    // An act that takes the whole world stays out of an expansion's own space, unless it is made for it.
    private static boolean fica(UltAto a) {
        return a.manda() && !a.noVazio();
    }

    // His big arrow over his own open Domain: the arrow has the scene, the Santuário goes on under it.
    private static boolean maior(UltAto a, UltAto b) {
        return a instanceof AtoFlechaDivina && b instanceof AtoAberta && a.dono == b.dono;
    }

    // Sukuna's arrow eating this one's expansion, or null.
    static AtoFlechaDivina divina(int dono) {
        AtoFlechaDivina a = acha(AtoFlechaDivina.class, dono);
        return a == null || a.cala() <= 0 ? null : a;
    }

    // It was cut, or what is left of it is just enough for the line to run over it.
    private static boolean acabando(UltAto a) {
        return a.cortado() || a.t > a.fim() - 1.9f || !a.ceuFica() && a.pico > .5f && a.escuro < .4f * a.pico;
    }

    // The strongest near repaints the sky and the light. With another person's up as well the two share it; a second one of
    // the same person takes over with a fade.
    private static void escolhe(Vec3 cam, float dt) {
        UltAto dono = null;
        for (UltAto a : ATOS) {
            if (a.manda() && nota(a, cam) > 0 && !(a instanceof AtoFlechaDivina && a.cortado() && !coberto)
                    && (dono == null || maior(a, dono) || a.dono == Minecraft.getInstance().player.getId() && !maior(dono, a))) {
                dono = a;
            }
        }
        if (dono != null) {
            if (palco != null && palco != dono && (maior(dono, palco) || maior(palco, dono)) && palco.peso() > 0) {
                // one scene of his gives way to the other
                if (vem != dono) {
                    vem = dono;
                    vem.foco = 1;
                    virada = 0;
                }
                par = perde = null;
                if ((virada += dt * 1.25f) < 1) {
                    return;
                }
            }
            palco = dono;
            palco.foco = 1;
            par = vem = perde = null;
            return;
        }
        UltAto melhor = null;
        double nota = 0;
        for (UltAto a : ATOS) {
            double n = nota(a, cam);
            if (n > nota) {
                nota = n;
                melhor = a;
            }
        }
        if (coberto) {
            // no sky to share or to hand over in there: the strongest one holds the light
            palco = melhor;
            par = vem = perde = null;
            if (palco != null) {
                palco.foco = 1;
            }
            return;
        }
        if (palco == null) {
            palco = melhor;
            if (palco != null) {
                palco.foco = palco.camada() ? 1 : 0;
            }
        }
        if (palco != null && par == null && vem == null && palco.camada() && melhor != null && melhor.camada()) {
            // no sky to hand over: whichever is the strongest one simply holds the light, the next one keeps the second
            palco = melhor;
            palco.foco = 1;
            return;
        }
        if (palco != null) {
            if (par != null) {
                divide(cam, dt);
                return;
            }
            if (vem == null && !acabando(palco)) {
                float forte = 0;
                for (UltAto a : ATOS) {
                    float n = a.dono == palco.dono || a.pico < .04f || acabando(a) || a.t > a.fim() - 3 ? 0 : nota(a, cam);
                    if (n > forte) {
                        forte = n;
                        par = a;
                    }
                }
                if (par != null && palco.pico < .04f) {
                    // nothing of the first one is up there yet: the sky is the other's
                    palco = par;
                    par = null;
                }
                if (par != null) {
                    par.foco = 1;
                    perde = null;
                    nasce = cai = empurra = 0;
                    onde(palco, PA, 1);
                    onde(par, PB, 1);
                    eixo = (float) Math.atan2(PB[1] - PA[1], PB[0] - PA[0]);
                    divide(cam, dt);
                    return;
                }
            }
            // another one near is the strong one now: its sky comes in over this one, and the real sky never shows between them
            if (vem == null && melhor != null && melhor != palco && melhor.pico >= .04f) {
                vem = melhor;
                vem.foco = 1;
                virada = 0;
            }
            if (vem != null && (virada += dt * 1.7f) >= 1) {
                palco = vem;
                palco.foco = 1;
                vem = null;
            } else {
                palco.foco = Mth.clamp(palco.foco + (melhor != null ? dt : -dt) * 2.2f, 0, 1);
                if (melhor == null && palco.foco <= 0) {
                    palco = null;
                }
            }
        }
    }

    // Where the line between the two skies is now.
    private static void divide(Vec3 cam, float dt) {
        relogio = (relogio + dt) % 3600;
        palco.foco = Math.min(1, palco.foco + dt * 2.2f);
        nasce += dt / 1.5f;
        if (perde == null && (acabando(palco) || acabando(par))) {
            // both at once: the one with less left of it goes
            boolean primeiro = acabando(palco) && (!acabando(par) || par.fim() - par.t > palco.fim() - palco.t || par.cortado());
            perde = primeiro ? palco : par;
            escuro = perde.v.get("uDark");
        }
        // whoever burns brighter pushes the line; the smoothing keeps it a shove, never a jump
        empurra += (forca(palco) - forca(par) - empurra) * (1 - (float) Math.exp(-dt * 2.6f));
        float k = UltAto.mx(1, .05f * Mth.sin(relogio * 2.3f) + .03f * Mth.sin(relogio * 5.1f + 1) + .3f * empurra, UltAto.lento(nasce));
        if (perde != null) {
            cai += dt / 1.5f;
            caiEm = UltAto.lento(cai);
            k = UltAto.mx(k, perde == par ? 1.12f : -1.12f, caiEm);
        } else {
            caiEm = 0;
        }
        divisa = k;
        choque = UltAto.cl(UltAto.lento(nasce) * 1.6f, 0, 1) * (1 - UltAto.cl((caiEm - .9f) / .1f, 0, 1));
        // the line follows the two of them, slow to turn when they are in each other's face
        float anda = 1 - (float) Math.exp(-dt * 3);
        onde(palco, PA, anda);
        onde(par, PB, anda);
        double dx = PB[0] - PA[0], dz = PB[1] - PA[1], longe = Math.sqrt(dx * dx + dz * dz);
        if (longe > .5) {
            float vira = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(dz, dx)) - (float) Math.toDegrees(eixo));
            float ate = (float) Math.min(1.2, .12 + longe * .035) * dt;
            eixo += UltAto.cl((float) Math.toRadians(vira) * anda, -ate, ate);
        }
        if (cai >= 1) {
            perde.fora = true;
            palco = perde == palco ? par : palco;
            palco.foco = 1;
            par = null;
            perde = null;
        }
    }

    private static float forca(UltAto a) {
        return .6f * Math.min(1, a.v.get("uDark")) + .4f * Math.min(1, a.v.get("uLuz"));
    }

    // Who used it, in the world, or where they were last seen.
    private static void onde(UltAto a, float[] p, float anda) {
        Entity e = a.entidade();
        if (e == null && anda < 1) {
            return;
        }
        Vec3 q = e == null ? a.centro() : e.getPosition(parcial);
        p[0] += ((float) q.x - p[0]) * anda;
        p[1] += ((float) q.z - p[1]) * anda;
    }

    // The colour each one's cloud and lightning take where the two skies meet.
    private static float[] cor(UltAto a) {
        if (a instanceof AtoHashirama h) {
            return h.cor();
        }
        if (a instanceof AtoFreeza f) {
            return f.cor();
        }
        return switch (a.nome) {
            case "terremoto" -> new float[] {.56f, .24f, 1.05f};
            case "caixa", "pressao", "dedo" -> new float[] {.5f, .24f, 1.05f};
            case "raikoho" -> new float[] {1.12f, .92f, .4f};
            case "sokatsui", "danku" -> new float[] {.16f, .52f, 1.1f};
            case "hogyoku" -> new float[] {.95f, .88f, 1.1f};
            case "fragor" -> new float[] {1.12f, .6f, .16f};
            case "hado99" -> new float[] {.86f, .28f, 1};
            case "enuma" -> new float[] {1.15f, .16f, .14f};
            case "meteoro" -> new float[] {1.15f, .5f, .16f};
            case "roxo", "irrestrito" -> new float[] {.74f, .3f, 1.15f};
            case "bills" -> new float[] {1.05f, .28f, .85f};
            case "chuva" -> new float[] {.62f, .34f, 1.15f};
            case "esfera" -> new float[] {1.15f, .52f, .14f};
            case "vila" -> new float[] {.72f, .74f, 1.05f};
            case "fim" -> new float[] {.78f, .68f, .55f};
            case "genki" -> new float[] {.28f, .68f, 1.15f};
            case "soco", "sa_modo", "sa_mesa" -> new float[] {.95f, .97f, 1};
            case "sa_omni", "sa_espirro" -> new float[] {1.1f, .95f, .6f};
            case "tarde" -> new float[] {1.15f, .3f, .2f};
            case "kaminari" -> new float[] {1.15f, .92f, .42f};
            case "gigante", "luag5" -> new float[] {.38f, .78f, 1.15f};
            case "surra", "azul" -> new float[] {.16f, .5f, 1.15f};
            case "vermelho" -> new float[] {1.15f, .16f, .14f};
            case "dominio" -> new float[] {.16f, .5f, 1.15f};
            case "lua" -> new float[] {.6f, .5f, 1.1f};
            case "contra", "talho" -> new float[] {.16f, .5f, 1.15f};
            case "agarrao" -> new float[] {.9f, .74f, .6f};
            case "olhar", "izanami" -> new float[] {1.05f, .08f, .08f};
            case "flecha", "flecha_divina", "katon", "bola" -> new float[] {1.15f, .42f, .1f};
            default -> new float[] {1, 1, 1};
        };
    }

    // How long (seconds) the sky has been out of reach.
    private static float tapado;

    // From inside a cave the sky's dark doesn't reach. It is a cave only when neither the camera nor who is watching sees any sky,
    // and for longer than a moment: a scene's camera crossing a rock or a roof made the night drop and the day's blue sky burst in.
    private static void abre(ClientLevel level, Minecraft mc, Vec3 cam, float dt) {
        float quer = 1;
        if (!coberto && level.dimensionType().hasSkyLight()) {
            int luz = level.getBrightness(LightLayer.SKY, BlockPos.containing(cam));
            if (mc.player != null) {
                luz = Math.max(luz, level.getBrightness(LightLayer.SKY, BlockPos.containing(mc.player.getEyePosition())));
            }
            quer = UltAto.su(luz / 6f);
        }
        tapado = quer < 1 ? tapado + dt : 0;
        if (quer >= aberto || tapado > 1.5f) {
            aberto += (quer - aberto) * (1 - (float) Math.exp(-dt * 4));
        }
    }

    // The camera under water: the ults stay out, but the moon night goes on in there. Without it the water flashed the day's blue
    // every time the camera dipped.
    private static void noiteNaAgua(RenderLevelStageEvent event, Minecraft mc, ClientLevel level, Camera camera, Vec3 cam, double now, float dt) {
        RenderTarget main = mc.getMainRenderTarget();
        AtoLuaG5 n = noiteG5;
        vista = event.getModelViewMatrix();
        lente = event.getProjectionMatrix();
        float dia = dia(level);
        abre(level, mc, cam, dt);
        n.noite = 1 - dia;
        n.quadro(now);
        comuns(n, event, level, camera, cam, now, dia, mc);
        n.foco = 1;
        pesa(n, (float) n.centro().distanceTo(cam));
        mapa(level, n, now);
        alturasPra(n);
        n.v.set("uAgua", 1);
        UltGl.begin();
        base = UltGl.fit(base, main.width, main.height, false);
        base.bindWrite(true);
        UltGl.texture("uProf", FxPost.sceneDepth());
        UltGl.texture("uAlt", alturas);
        UltGl.texture("uCena", FxPost.sceneColor());
        UltGl.screen("cena_luag5", n.v, null, false);
        n.v.set("uAgua", 0);
        main.bindWrite(true);
        UltGl.texture("uA", base.getColorTextureId());
        UltGl.texture("uB", base.getColorTextureId());
        UltGl.texture("uC", FxPost.sceneColor());
        UltGl.screen("sai", n.v, new Vals().set("uK", 0).set("uForca", n.peso()).set("uFica", 0), false);
    }

    // What the weight of the scene in front takes down.
    private static final String[] PESAM = {"uDark", "uLuz", "uLuz2", "uSombF", "uCinza", "uOndaF", "uRachaF", "uBrasa"};

    private static void pinta(RenderLevelStageEvent event, Minecraft mc, ClientLevel level, Camera camera, Vec3 cam, double now, float dt) {
        RenderTarget main = mc.getMainRenderTarget();
        int w = main.width, h = main.height;
        UltAto a = palco == null ? noiteG5 : palco;
        vista = event.getModelViewMatrix();
        lente = event.getProjectionMatrix();
        // whoever is in an expansion is fully lit, whatever the hour outside
        float dia = coberto ? 1 : dia(level);
        // the scene of this expansion's own space is the void itself
        boolean vazio = coberto && !a.noVazio();
        abre(level, mc, cam, dt);
        for (UltAto x : ATOS) {
            x.noite = 1 - dia;
            x.passa(now);
            x.quadro(now);
            if (coberto && !x.noVazio()) {
                // the expansion's own sky and floor stay as they are
                x.v.set("uDark", 0).set("uBrasa", 0);
            }
            x.escuro = x.v.get("uDark");
            x.pico = Math.max(x.pico, x.escuro);
            comuns(x, event, level, camera, cam, now, dia, mc);
            float[] p = x.v.all("uBola"), c = x.v.all("uCorL");
            if (p != null && c != null && !coberto) {
                Luzes.poe(x.ancora.add(p[0], p[1], p[2]), c, x.v.get("uLuz"), x.v.get("uAlc"), chave(x));
            }
        }
        Vals v = a.v;
        if (noiteG5 != null) {
            noiteG5.noite = 1 - dia;
            noiteG5.quadro(now);
            if (palco != null) {
                // the ult's own dark goes on top of this one's
                noiteG5.v.set("uDark", noiteG5.v.get("uDark") * (1 - .7f * UltAto.cl(palco.escuro * UltAto.su(palco.foco), 0, 1)));
            }
            comuns(noiteG5, event, level, camera, cam, now, dia, mc);
            noiteG5.foco = 1;
            pesa(noiteG5, (float) noiteG5.centro().distanceTo(cam));
        }
        if (palco == null) {
            // only the night
        } else if (par != null) {
            // near one of them is near the fight: neither side gives in to the distance alone
            float perto = (float) Math.min(a.centro().distanceTo(cam), par.centro().distanceTo(cam));
            pesa(a, perto);
            pesa(par, perto);
            if (perde != null) {
                // its sky stays as it was until the line gets there
                perde.v.set("uDark", Math.max(perde.v.get("uDark"), escuro * choque));
            }
        } else {
            pesa(a, (float) a.centro().distanceTo(cam));
        }
        if (vem != null) {
            pesa(vem, (float) vem.centro().distanceTo(cam));
        }
        if (!coberto) {
            mapa(level, a, now);
        }
        for (UltAto x : ATOS) {
            alturasPra(x);
            x.depois(cam);
        }
        if (noiteG5 != null) {
            alturasPra(noiteG5);
        }
        if (a.camada() && !a.duasLuzes()) {
            segundaLuz(a, cam);
        }

        // loose blocks go in before the repaint, so the scene lights them like the ground they came from
        boolean mexeu = false;
        Matrix4fStack pilha = RenderSystem.getModelViewStack();
        pilha.pushMatrix();
        pilha.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        try {
            main.bindWrite(true);
            mexeu = EpicFx.blocosCedo(cam) | BnFx.blocosCedo(cam) | OpmBlocks.blocosCedo(cam) | com.starkinhon.battlegroundsmod.client.fx.OpmFx.placaCedo(cam, now * 20) | com.starkinhon.battlegroundsmod.client.fx.LuffyFx.blocosCedo(cam, now * 20);
            for (UltAto x : ATOS) {
                if (!coberto && x.centro().distanceTo(cam) < 260) {
                    main.bindWrite(true);
                    mexeu |= x.blocos(cam);
                }
            }
        } finally {
            RenderSystem.restoreProjectionMatrix();
            pilha.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
        UltGl.begin();
        main.bindWrite(true);
        mexeu |= G5Cena.blocosCedo(vista, lente);
        for (UltAto x : ATOS) {
            if (!coberto && x.centro().distanceTo(cam) < 260) {
                main.bindWrite(true);
                mexeu |= x.terra();
            }
        }
        if (mexeu) {
            FxPost.captureScene();
        }
        hdr = UltGl.fit(hdr, w, h, true);
        hdr.copyDepthFrom(main);
        UltGl.texture("uProf", FxPost.sceneDepth());
        UltGl.texture("uAlt", alturas);
        int mundo = FxPost.sceneColor();
        if (noiteG5 != null && palco != null) {
            // the ults see the night as if it were the world
            base = UltGl.fit(base, w, h, false);
            base.bindWrite(true);
            UltGl.texture("uCena", mundo);
            UltGl.screen("cena_luag5", noiteG5.v, null, false);
            mundo = base.getColorTextureId();
        }
        hdr.bindWrite(true);
        UltGl.texture("uCena", mundo);
        if (par != null) {
            outro = UltGl.fit(outro, w, h, false);
            outro.bindWrite(true);
            UltGl.screen("cena_" + (vazio ? "gojo" : a.cena), v, null, false);
            segundo = UltGl.fit(segundo, w, h, false);
            segundo.bindWrite(true);
            UltGl.screen("cena_" + par.cena, par.v, null, false);
            hdr.bindWrite(true);
            UltGl.texture("uA", outro.getColorTextureId());
            UltGl.texture("uB", segundo.getColorTextureId());
            float mx = (PA[0] + PB[0]) / 2 - (float) a.ancora.x, mz = (PA[1] + PB[1]) / 2 - (float) a.ancora.z;
            float meia = Math.max(.5f, (float) Math.hypot(PB[0] - PA[0], PB[1] - PA[1]) / 2), ex = Mth.cos(eixo) * meia, ez = Mth.sin(eixo) * meia;
            UltGl.screen("divide", v, new Vals().set("uPA", mx - ex, 0, mz - ez).set("uPB", mx + ex, 0, mz + ez).set("uCor1", cor(a)).set("uCor2", cor(par))
                    .set("uDiv", divisa).set("uChoque", choque * aberto).set("uT", relogio), false);
        } else {
            UltGl.screen("cena_" + (vazio ? "gojo" : a.cena), v, null, false, !coberto && a.manda() && !(a instanceof AtoFlechaDivina));
        }
        if (vem != null) {
            outro = UltGl.fit(outro, w, h, false);
            outro.bindWrite(true);
            UltGl.screen("cena_" + vem.cena, vem.v, null, false);
            hdr.bindWrite(true);
            UltGl.texture("uA", outro.getColorTextureId());
            UltGl.screen("troca", v, new Vals().set("uK", UltAto.su(virada)), true);
        }
        boolean solidas = false;
        List<UltAto> camadas = new ArrayList<>();
        for (UltAto x : ATOS) {
            if (coberto && fica(x)) {
                continue;
            }
            if (x.naFila()) {
                camadas.add(x);
                continue;
            }
            x.solidas = false;
            x.malhas();
            solidas |= x.solidas;
        }
        // the volume at half size (a third on big screens), stopped by whatever is in front of it
        boolean medio = FxConfig.effectQuality() < 2;
        int parte = parteBase = (h > 1200 ? 3 : 2) + (medio ? 1 : 0);
        varios = varios();
        tela = hdr;
        // each person's attack is laid whole over the ones farther away than it; what of one goes into the smoke of another sinks in it
        Map<Float, List<UltAto>> grupos = new java.util.LinkedHashMap<>();
        for (UltAto x : ATOS) {
            if (!x.naFila() && !(coberto && fica(x))) {
                grupos.computeIfAbsent(varios ? chave(x) : 0f, k -> new ArrayList<>()).add(x);
            }
        }
        List<List<UltAto>> ordem = new ArrayList<>(grupos.values());
        if (ordem.size() > 1) {
            ordem.sort(java.util.Comparator.comparingDouble(g -> -g.stream().mapToDouble(x -> x.centro().distanceToSqr(cam)).min().orElse(0)));
        }
        for (List<UltAto> grupo : ordem) {
            for (UltAto x : grupo) {
                afunda(chave(x));
                x.meio();
            }
            for (UltAto x : grupo) {
                if (x.centro().distanceTo(cam) <= 420) {
                    volumes(x, w, h, parte, medio);
                }
            }
            for (UltAto x : grupo) {
                afunda(chave(x));
                x.frente();
            }
        }
        camadas.sort((x, y) -> Double.compare(y.centro().distanceToSqr(cam), x.centro().distanceToSqr(cam)));
        for (UltAto x : camadas) {
            if (x.centro().distanceTo(cam) < 420) {
                x.solidas = false;
                afunda(chave(x));
                x.malhas();
                solidas |= x.solidas;
                volumes(x, w, h, parte, medio);
                afunda(chave(x));
                x.frente();
            }
        }
        UltGl.solta();
        tela = null;
        boolean brilha = FxConfig.get(FxConfig.BLOOM);
        boolean mundoFica = noiteG5 == null;
        for (UltAto x : ATOS) {
            mundoFica &= x.mundoFica();
        }
        if (brilha) {
            brilho(hdr.getColorTextureId(), w, h, v, a.nome.equals("genki") ? .78f : .8f, !a.brilhoSo, mundoFica ? mundo : 0);
        }
        main.bindWrite(true);
        UltGl.texture("uA", hdr.getColorTextureId());
        UltGl.texture("uB", brilha ? SOBE[0].getColorTextureId() : hdr.getColorTextureId());
        UltGl.texture("uC", mundo);
        float peso = palco == null ? noiteG5.peso() : 0;
        for (UltAto x : ATOS) {
            peso = Math.max(peso, coberto && fica(x) ? 0 : x.peso());
        }
        // uFica 2: a solid light in front of the sky and of the ground at once shows no line of the horizon through it
        UltGl.screen("sai", v, new Vals().set("uK", !brilha ? 0 : par != null ? UltAto.mx(par.bloom, a.bloom, UltAto.cl(divisa * .5f + .5f, 0, 1)) : vem == null ? a.bloom : UltAto.mx(a.bloom, vem.bloom, UltAto.su(virada))).set("uForca", peso).set("uFica", !mundoFica ? 0 : a.brilhoSo ? 2 : 1), false);
        if (solidas) {
            main.copyDepthFrom(hdr);
            FxPost.refreshDepth();
        }
    }

    private static void alturasPra(UltAto x) {
        float dy = (float) (mapaY - x.ancora.y);
        x.v.set("uAltR", mapaX - (float) x.ancora.x, mapaZ - (float) x.ancora.z, MAP, topo + dy).set("uAltY", dy);
        if (coberto) {
            // the heights, the clouds and the daylight's haze are those of the world it hides
            x.v.set("uAltR", 0, 0, MAP, -1.0e5f).set("uAltY", -1.0e5f).set("uNuvem", 1.0e6f)
                    .set("uFogD", .06f, .03f, .05f);
        }
    }

    private static void volumes(UltAto x, int w, int h, int parte, boolean medio) {
        int p = Math.max(parte, x.parte);
        List<Vals> muitos = x.volLiga ? x.muitos() : null;
        if (muitos != null) {
            for (Vals own : muitos) {
                volume(x, "vol_" + x.nome, own.set("uPassos", medio ? x.passos * 2 / 3 : x.passos), w, h, p);
            }
        } else if (x.volLiga) {
            volume(x, "vol_" + x.nome, x.doVolume(new Vals().set("uPassos", medio ? x.passos * 2 / 3 : x.passos)), w, h, p);
        }
        if (x.vol2 != null && x.vol2Liga) {
            volume(x, x.vol2, x.v2.set("uPassos", medio ? x.passos2 * 2 / 3 : x.passos2), w, h, p);
        }
    }

    private static void volume(UltAto x, String shader, Vals own, int telaW, int telaH, int p) {
        // a small one only touches the piece of the screen its ball is on
        // (an act drawn in the preview's own space gives its ball in there, with its own way of looking at it)
        float[] onde = x.bolaCerta() ? quadro(x.v, own.all("uVS") == null ? x.v.all("uVS") : own.all("uVS"), own.all("viewMatrix")) : null;
        if (onde != null && onde[2] <= onde[0]) {
            return;
        }
        int w = telaW / p, h = telaH / p;
        boolean deixa = varios && UltGl.temFundo(shader);
        Map<Integer, TextureTarget> onde2 = deixa ? FUNDAS : FUMACAS;
        TextureTarget fumaca = UltGl.fit(onde2.get(p), w, h, deixa);
        onde2.put(p, fumaca);
        if (onde != null || deixa) {
            fumaca.setClearColor(0, 0, 0, 0);
            fumaca.clear(Minecraft.ON_OSX);
        }
        fumaca.bindWrite(true);
        recorta(onde, w, h, 1);
        UltGl.texture("uProf", hdr.getDepthTextureId());
        if (deixa) {
            float[] m = own.all("viewMatrix") == null ? x.v.all("viewMatrix") : own.all("viewMatrix");
            own.set("uEsF", m == null ? 1 : (float) Math.sqrt(m[0] * m[0] + m[1] * m[1] + m[2] * m[2]));
        }
        UltGl.solta();
        UltGl.screen(shader, x.v, own, false, deixa);
        if (deixa) {
            anota(fumaca, chave(x), onde, telaW / parteBase, telaH / parteBase);
            afunda(chave(x));
            UltGl.texture("uProf", fumaca.getDepthTextureId());
        }
        hdr.bindWrite(true);
        recorta(onde, hdr.width, hdr.height, 4);
        UltGl.texture("uE", fumaca.getColorTextureId());
        UltGl.screen("mistura", x.v, new Vals().set("uGan", x.ganhoVol), true);
        if (onde != null) {
            RenderSystem.disableScissor();
        }
        if (deixa) {
            UltGl.texture("uProf", hdr.getDepthTextureId());
        }
    }

    // One more volume in nevoa: on each pixel the nearest one stays.
    private static void anota(TextureTarget fumaca, float dono, float[] onde, int w, int h) {
        RenderSystem.disableScissor();
        nevoa = UltGl.fit(nevoa, w, h, true);
        if (NELA.isEmpty()) {
            nevoa.setClearColor(0, 0, 0, 0);
            nevoa.clear(Minecraft.ON_OSX);
        }
        NELA.add(dono);
        nevoa.bindWrite(true);
        recorta(onde, w, h, 1);
        UltGl.texture("uE", fumaca.getColorTextureId());
        UltGl.texture("uProf", fumaca.getDepthTextureId());
        UltGl.screen("nevoa", new Vals(), new Vals().set("uDono", dono), false, true, org.lwjgl.opengl.GL11.GL_LEQUAL);
        UltGl.texture("uBruma", nevoa.getColorTextureId());
    }

    // The same for fire and smoke from before the remakes (EpicFx): camada has its picture and the screen's depth with it.
    public static void fumaca(RenderTarget camada, int dono) {
        lente = lenteAgora;
        TextureTarget antes = nevoa;
        int w = antes != null && !NELA.isEmpty() ? antes.width : camada.width, h = antes != null && !NELA.isEmpty() ? antes.height : camada.height;
        UltGl.begin();
        nevoa = UltGl.fit(nevoa, w, h, true);
        if (NELA.isEmpty()) {
            nevoa.setClearColor(0, 0, 0, 0);
            nevoa.clear(Minecraft.ON_OSX);
        }
        NELA.add(quem(dono));
        nevoa.bindWrite(true);
        UltGl.texture("uE", camada.getColorTextureId());
        UltGl.texture("uProf", camada.getDepthTextureId());
        UltGl.screen("nevoa_velha", new Vals().mat("uVolta", new Matrix4f(lente).invert()), new Vals().set("uDono", quem(dono)), false, true, org.lwjgl.opengl.GL11.GL_LEQUAL);
        UltGl.texture("uBruma", nevoa.getColorTextureId());
        UltGl.end();
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }

    private static Matrix4f lenteAgora = new Matrix4f();

    // Is there anything up of somebody other than these?
    public static boolean mistura(int[] donos) {
        if (!mistura() || dentro() || !on()) {
            return false;
        }
        for (UltAto x : ATOS) {
            if (java.util.Arrays.stream(donos).noneMatch(d -> d == x.dono)) {
                return true;
            }
        }
        return kits();
    }

    private static boolean kits() {
        return com.starkinhon.battlegroundsmod.client.fx.gg.GgFx.active() || com.starkinhon.battlegroundsmod.client.fx.jw.JwFx.active()
                || com.starkinhon.battlegroundsmod.client.fx.PnFx.active() || com.starkinhon.battlegroundsmod.client.fx.BnFx.active();
    }

    static boolean mistura() {
        return mistura && FxConfig.attackBlend();
    }

    // Whose it is, as a number a half float holds exactly.
    public static float quem(int dono) {
        return dono == NINGUEM ? 2046 : dono < 0 ? 2047 : dono % 2000;
    }

    // An act that came without saying whose it is belongs to whoever has another one of the same character up.
    private static float chave(UltAto x) {
        if (x.dono < 0) {
            for (UltAto y : ATOS) {
                if (y.dono >= 0 && (y.getClass() == x.getClass() || y.getClass().getSuperclass() == x.getClass().getSuperclass() && x.getClass().getSuperclass() != UltAto.class)) {
                    return quem(y.dono);
                }
            }
        }
        return quem(x.dono);
    }

    // Who has one of these up now, for pieces that don't know whose they are.
    @SafeVarargs
    static int donoDe(Class<? extends UltAto>... tipos) {
        for (UltAto x : ATOS) {
            for (Class<?> c : tipos) {
                if (c.isInstance(x)) {
                    return x.dono;
                }
            }
        }
        return NINGUEM;
    }

    // The characters whose attacks still have pieces of the effects from before (Mescla).
    public enum Quem {
        SUBALMA(AtoGoku.class), MADARA(AtoMadara.class), BILLS(AtoDestruicao.class), AIZEN(AtoAizen.class), GOJO(AtoGojo.class, AtoRoxo.class), SAITAMA(AtoSaitama.class), LUA(AtoLua.class),
        SUKUNA(AtoAberta.class, AtoFlecha.class, AtoFlechaDivina.class), HASHIRAMA(AtoHashirama.class), FREEZA(AtoFreeza.class), TOJI(AtoToji.class), LUFFY(AtoKaminari.class, AtoGigante.class, AtoLuaG5.class),
        SHIGARAKI(AtoFim.class), GILGAMESH(AtoEnuma.class), CHEFES(AtoFreeza.class, AtoHashirama.class, AtoToji.class);

        private final Class<? extends UltAto>[] atos;

        @SafeVarargs
        Quem(Class<? extends UltAto>... atos) {
            this.atos = atos;
        }
    }

    public static int donoDe(Quem quem) {
        return donoDe(quem.atos);
    }

    public static boolean ataca(int id) {
        for (UltAto x : ATOS) {
            if (x.dono == id && id >= 0) {
                return true;
            }
        }
        return false;
    }

    // Whose smoke there is in this frame, and the way back from the screen to the world; how many they are.
    public static int nevoas(float[] quais, float[] volta) {
        java.util.Arrays.fill(quais, -9);
        if (NELA.isEmpty() || coberto || !mistura()) {
            return 0;
        }
        int n = 0;
        for (float d : NELA) {
            if (n < quais.length) {
                quais[n++] = d;
            }
        }
        new Matrix4f(lente).invert().get(volta);
        return n;
    }

    public static int bruma() {
        return nevoa == null ? 0 : nevoa.getColorTextureId();
    }

    public static int copia() {
        return tras == null ? 0 : tras.getColorTextureId();
    }

    // The game's picture as it is now, for the solid ones to turn into.
    public static void retrato() {
        RenderTarget onde = Minecraft.getInstance().getMainRenderTarget();
        tras = UltGl.fit(tras, onde.width, onde.height, false);
        UltGl.copia(onde, tras);
        onde.bindWrite(true);
    }

    // What this one draws from here on sinks into the smoke of the others (UltGl.afunda), when there is any.
    static void afunda(int dono) {
        afunda(quem(dono));
    }

    private static void afunda(float dono) {
        UltGl.solta();
        if (coberto || !mistura()) {
            return;
        }
        boolean nevoa = !(NELA.isEmpty() || NELA.size() == 1 && NELA.contains(dono));
        int luzes = Luzes.pra(dono);
        if (!nevoa && luzes == 0) {
            return;
        }
        RenderTarget onde = tela == null ? Minecraft.getInstance().getMainRenderTarget() : tela;
        UltGl.afunda(dono, new Matrix4f(lente).invert(), onde.width, onde.height, () -> {
            tras = UltGl.fit(tras, onde.width, onde.height, false);
            UltGl.copia(onde, tras);
            onde.bindWrite(true);
            UltGl.texture("uBrmT", tras.getColorTextureId());
        }, nevoa, luzes);
    }

    // Is more than one person's attack up? Only then the smoke has to say where it is.
    private static boolean varios() {
        if (!mistura() || coberto) {
            return false;
        }
        java.util.Set<Float> quais = new java.util.HashSet<>();
        for (UltAto x : ATOS) {
            quais.add(chave(x));
        }
        so = quais.size() == 1 ? quais.iterator().next() : -1;
        return quais.size() > 1 || !ATOS.isEmpty() && (Mescla.usou() || LuaPele.active() || MakimaPele.active() || LuffyPele.active() || ShigPele.active() || G5Cena.active() || Tinta.active());
    }

    static void recorta(float[] onde, int w, int h, int folga) {
        if (onde != null) {
            int x0 = Math.max(0, (int) Math.floor(onde[0] * w) - folga), y0 = Math.max(0, (int) Math.floor(onde[1] * h) - folga);
            RenderSystem.enableScissor(x0, y0, Math.max(1, Math.min(w, (int) Math.ceil(onde[2] * w) + folga) - x0), Math.max(1, Math.min(h, (int) Math.ceil(onde[3] * h) + folga) - y0));
        }
    }

    // The piece of the screen (0 to 1: left, bottom, right, top) the ball uVS can show on. Null = any of it; empty = none.
    static float[] quadro(Vals v) {
        return quadro(v, v.all("uVS"), null);
    }

    private static float[] quadro(Vals v, float[] s, float[] vista) {
        if (s == null) {
            return null;
        }
        return quadro(new Matrix4f().set(vista == null ? v.all("viewMatrix") : vista), new Matrix4f().set(v.all("projectionMatrix")), new Vec3(s[0], s[1], s[2]), s[3]);
    }

    // The same for a ball seen by this view and this projection.
    public static float[] quadro(Matrix4f vista, Matrix4f p, Vec3 centro, float raio) {
        Vector3f c = vista.transformPosition(centro.toVector3f());
        float r = raio * 1.02f, d = -c.z;
        if (d + r < .05f) {
            return new float[4];
        }
        if (d - r < .1f) {
            return null;
        }
        // the eight corners of the box round it, never closer than the box itself: a little loose, always enough
        float[] o = {1, 1, 0, 0};
        for (int i = 0; i < 8; i++) {
            org.joml.Vector4f q = p.transform(new org.joml.Vector4f(c.x + ((i & 1) == 0 ? -r : r), c.y + ((i & 2) == 0 ? -r : r), c.z + ((i & 4) == 0 ? -r : r), 1));
            float x = UltAto.cl(q.x / q.w * .5f + .5f, 0, 1), y = UltAto.cl(q.y / q.w * .5f + .5f, 0, 1);
            o[0] = Math.min(o[0], x);
            o[1] = Math.min(o[1], y);
            o[2] = Math.max(o[2], x);
            o[3] = Math.max(o[3], y);
        }
        return o;
    }

    // The second light of the scene goes to the next strongest of the small ones.
    private static void segundaLuz(UltAto a, Vec3 cam) {
        UltAto outra = null;
        float forte = 0;
        for (UltAto x : ATOS) {
            if (x != a && x.camada()) {
                float n = nota(x, cam) * x.v.get("uLuz");
                if (n > forte) {
                    forte = n;
                    outra = x;
                }
            }
        }
        if (outra == null) {
            a.v.set("uLuz2", 0);
            return;
        }
        float[] b = outra.v.all("uBola");
        float longe = (float) outra.centro().distanceTo(cam);
        a.v.set("uBola2", b[0] + (float) (outra.ancora.x - a.ancora.x), b[1] + (float) (outra.ancora.y - a.ancora.y), b[2] + (float) (outra.ancora.z - a.ancora.z))
                .set("uCorL2", outra.v.all("uCorL")).set("uAlc2", outra.v.get("uAlc")).set("uLuz2", outra.v.get("uLuz") * (1 - UltAto.su((longe - 230) / 80)));
    }

    private static void pesa(UltAto a, float longe) {
        float foco = UltAto.su(a.foco) * (1 - UltAto.su((longe - 230) / 80));
        for (String s : PESAM) {
            a.v.set(s, a.v.get(s) * foco * (s.equals("uDark") ? aberto : 1));
        }
        a.pesa(foco * aberto);
    }

    // The glow of a picture; the texture it comes back in.
    static int brilho(int de, int w, int h, Vals v, float limite) {
        return brilho(de, w, h, v, limite, true, 0);
    }

    // With the world's own picture, only what differs from it glows (0 = everything bright does).
    static int brilho(int de, int w, int h, Vals v, float limite, boolean cores, int mundo) {
        return brilho(de, w, h, v, limite, cores, mundo, null);
    }

    // onde: the only piece of the screen (0 to 1: left, bottom, right, top) worked on; null = all of it.
    static int brilho(int de, int w, int h, Vals v, float limite, boolean cores, int mundo, float[] onde) {
        int dw = w, dh = h;
        for (int i = 0; i < NIVEIS; i++) {
            DESCE[i] = UltGl.fit(DESCE[i], w >> i + 1, h >> i + 1, false);
            DESCE[i].bindWrite(true);
            recorta(DESCE[i], onde);
            UltGl.texture("uA", de);
            UltGl.texture("uB", i == 0 && mundo != 0 ? mundo : de);
            UltGl.screen("desce", v, new Vals().set("uPx", 1f / dw, 1f / dh).set("uLim", i == 0 ? limite : 0).set("uAz", cores ? 1 : 0).set("uFica", i == 0 && mundo != 0 ? 1 : 0), false);
            de = DESCE[i].getColorTextureId();
            dw = DESCE[i].width;
            dh = DESCE[i].height;
        }
        for (int i = NIVEIS - 2; i >= 0; i--) {
            SOBE[i] = UltGl.fit(SOBE[i], DESCE[i].width, DESCE[i].height, false);
            SOBE[i].bindWrite(true);
            recorta(SOBE[i], onde);
            UltGl.texture("uA", de);
            UltGl.texture("uB", DESCE[i].getColorTextureId());
            UltGl.screen("sobe", v, new Vals().set("uPx", 1f / DESCE[i + 1].width, 1f / DESCE[i + 1].height).set("uK", .82f), false);
            de = SOBE[i].getColorTextureId();
        }
        if (onde != null) {
            RenderSystem.disableScissor();
        }
        return de;
    }

    // The rest of the picture goes black (nothing of another frame leaks in), and only this piece is drawn on.
    private static void recorta(TextureTarget t, float[] onde) {
        if (onde == null) {
            return;
        }
        RenderSystem.disableScissor();
        RenderSystem.clearColor(0, 0, 0, 0);
        RenderSystem.clear(org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX);
        tesoura(t.width, t.height, onde);
    }

    static void tesoura(int w, int h, float[] onde) {
        int x = Mth.floor(onde[0] * w), y = Mth.floor(onde[1] * h);
        RenderSystem.enableScissor(x, y, Math.max(1, Mth.ceil(onde[2] * w) - x), Math.max(1, Mth.ceil(onde[3] * h) - y));
    }

    // 1 = day, 0 = deep night (rain and storms in between)
    static float dia(ClientLevel level) {
        return level.dimensionType().hasSkyLight() ? Mth.clamp((level.getSkyDarken(parcial) - .2f) / .8f, 0, 1) : 1;
    }

    private static void comuns(UltAto a, RenderLevelStageEvent event, ClientLevel level, Camera camera, Vec3 cam, double now, float dia, Minecraft mc) {
        Vals v = a.v;
        Vector3f c = a.rel(cam);
        Matrix4f view = new Matrix4f(event.getModelViewMatrix()).translate(-c.x, -c.y, -c.z), proj = event.getProjectionMatrix();
        v.set("uCam", c.x, c.y, c.z).mat("viewMatrix", view).mat("projectionMatrix", proj).mat("uIP", new Matrix4f(proj).invert())
                .mat("uIV", new Matrix4f(view).invert());
        if (!a.relogioProprio()) {
            // seconds of the world, wrapped long before a float loses the hundredths
            v.set("uT", a.t);
        }
        v.set("uFogD", .72f, .84f, .98f).set("uDia", dia).set("uGanho", 1 + 1.5f * (1 - dia)).set("uCeuN", UltAto.mx(.34f, 1, dia));
        float r = mc.options.getEffectiveRenderDistance() * 16f;
        v.set("uLonge", r * .6f, r * .95f);
        float nuvem = level.effects().getCloudHeight();
        v.set("uNuvem", Float.isNaN(nuvem) ? 1.0e6f : (float) (nuvem + .33 - a.ancora.y));
        float ang = level.getSunAngle(parcial);
        boolean sol = Mth.cos(ang) > 0;
        v.set("uSol", (sol ? -1 : 1) * Mth.sin(ang), Math.abs(Mth.cos(ang)) + .15f, .05f);
        Entity dono = a.entidade();
        Vector3f g = dono == null ? new Vector3f(0, 1, 0) : a.rel(dono.getPosition(parcial)).add(0, 1, 0);
        v.set("uGoku", g.x, g.y, g.z);
        corpos(a, level, camera, cam);
    }

    // The people and beasts near the camera: their light is worked out as bodies, not as blocks.
    private static void corpos(UltAto a, ClientLevel level, Camera camera, Vec3 cam) {
        List<LivingEntity> perto = new ArrayList<>();
        for (Entity e : level.entitiesForRendering()) {
            if (e instanceof LivingEntity l && l.distanceToSqr(cam) < 48 * 48 && (l != camera.getEntity() || camera.isDetached())) {
                perto.add(l);
            }
        }
        perto.sort((x, y) -> Double.compare(x.distanceToSqr(cam), y.distanceToSqr(cam)));
        int n = Math.min(8, perto.size());
        float[] c = new float[32];
        for (int i = 0; i < n; i++) {
            LivingEntity e = perto.get(i);
            Vector3f p = a.rel(e.getPosition(parcial));
            c[i * 4] = p.x;
            c[i * 4 + 1] = p.y;
            c[i * 4 + 2] = p.z;
            c[i * 4 + 3] = e.getBbHeight();
        }
        a.v.set("uCorpo", c).set("uCorpos", n);
    }

    // ---------- the height map: what stands between a light and each block ----------

    private static int mapaX, mapaZ;
    private static double mapaY, mapaEm;
    // the rows where blocks went away since they were last read (the ground sinking under Aizen's weight stayed in its own old shadow)
    private static int sujaDe = MAP, sujaAte = -1;

    private static void mapa(ClientLevel level, UltAto a, double now) {
        if (alturas == 0) {
            alturas = UltGl.floats(MAP);
        }
        // the small ones change hands all the time: the map that is there still serves while it is fresh and round them
        boolean serve = alturasDe == a || alturasDe != null && a.camada() && Math.abs(now - mapaEm) < .5 && Math.abs(a.ancora.x - mapaX - MAP / 2) < 60
                && Math.abs(a.ancora.z - mapaZ - MAP / 2) < 60;
        mapaEm = now;
        if (!serve) {
            alturasDe = a;
            mapaY = a.ancora.y;
            mapaX = (int) a.ancora.x - MAP / 2;
            mapaZ = (int) a.ancora.z - MAP / 2;
            faixa(level, 0, MAP);
            UltGl.rows(alturas, MAP, 0, MAP, ALTURA);
            linha = 0;
            sujaDe = MAP;
            sujaAte = -1;
        } else {
            // blocks break and grow: a few rows a frame keep it true
            faixa(level, linha, 16);
            UltGl.rows(alturas, MAP, linha, 16, ALTURA);
            linha = (linha + 16) % MAP;
            int de = Math.max(0, sujaDe), n = Math.min(64, Math.min(MAP - 1, sujaAte) - de + 1);
            if (n > 0) {
                faixa(level, de, n);
                UltGl.rows(alturas, MAP, de, n, ALTURA);
                sujaDe = de + n;
            }
        }
        if (sujaDe > Math.min(MAP - 1, sujaAte)) {
            sujaDe = MAP;
            sujaAte = -1;
        }
    }

    private static void faixa(ClientLevel level, int de, int quantas) {
        Map<Long, Heightmap> chunks = new HashMap<>();
        float alto = de == 0 ? -1000 : topo;
        for (int j = de; j < de + quantas; j++) {
            int z = mapaZ + j;
            // each chunk is looked up once a row
            Heightmap hm = null;
            for (int i = 0; i < MAP; i++) {
                int x = mapaX + i;
                if (i == 0 || (x & 15) == 0) {
                    hm = chunks.computeIfAbsent(((long) (x >> 4) << 32) ^ (z >> 4 & 0xFFFFFFFFL), k -> {
                        ChunkAccess ch = level.getChunk(x >> 4, z >> 4, ChunkStatus.FULL, false);
                        return ch == null ? null : ch.getOrCreateHeightmapUnprimed(Heightmap.Types.MOTION_BLOCKING);
                    });
                }
                float y = hm == null ? -1000 : (float) (hm.getFirstAvailable(x & 15, z & 15) - mapaY);
                ALTURA[j * MAP + i] = y;
                alto = Math.max(alto, y);
            }
        }
        topo = alto;
    }
}
