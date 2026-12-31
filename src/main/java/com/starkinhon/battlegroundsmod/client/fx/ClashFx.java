// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import static com.starkinhon.battlegroundsmod.client.fx.DbFx.rel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.CutsceneCamera;
import com.starkinhon.battlegroundsmod.client.FaceCutscene;
import com.starkinhon.battlegroundsmod.client.Keybinds;
import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.client.SkillAnimations;
import com.starkinhon.battlegroundsmod.client.fx.ult.AtoClash;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;
import com.starkinhon.battlegroundsmod.client.x1.LutaArte;
import com.starkinhon.battlegroundsmod.combat.clash.Clash;
import com.starkinhon.battlegroundsmod.combat.clash.Disputa;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.Powers;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Clash de poderes on this screen (combat/clash/Clash, SubNet kinds 540-559): what the server said of each one, its clock,
// its camera, its sounds and its board, as the approved preview has them (forja/clash-v2/site/jogo.js and pagina.js, Stark
// 2026-12-31). What it looks like is client/fx/ult/AtoClash; with the new look off (low quality, a shader pack) the older
// sphere, bolts and sparks below stand in for it. The beams and the balls are drawn by their own acts, which ask here how thick
// each beam is now (grossura) and where it ends (ponta); a ball the clients fly on their own (the meteor, the giant katon, the
// Purple, the Fuga) is stopped by AttackClock and moved with the point (heldAt / shift / over).
// Only the two who clash get the camera and the board; everyone near sees and hears the rest.
public final class ClashFx {
    private static final float[] WHITE = {1f, 1f, 1f};
    // the page's seconds
    private static final float T_ROSTO = 1.15f, T_DES = 3.7f;

    private static final class Bolt {
        final Vec3[] pts;
        final float w;
        final float[] col;
        final double born;
        final float life;

        Bolt(Vec3[] pts, float w, float[] col, double born, float life) {
            this.pts = pts;
            this.w = w;
            this.col = col;
            this.born = born;
            this.life = life;
        }
    }

    private static final class Spark {
        Vec3 pos;
        Vec3 vel;
        final float size;
        final float[] col;
        final double born;
        final float life;

        Spark(Vec3 pos, Vec3 vel, float size, float[] col, double born, float life) {
            this.pos = pos;
            this.vel = vel;
            this.size = size;
            this.col = col;
            this.born = born;
            this.life = life;
        }
    }
    private enum Plano {
        ENCONTRO, OMBRO, LADO, PERTO, FIO_A, FIO_B, APERTO, CORRE, ARRASTO, ROSTO, SILHUETA, PERDEDOR, EXPLODE, VENCEDOR
    }

    // One clash. The fields are read by AtoClash.
    public static final class Duel {
        // What runs out through the air and bends it: where (null = the point), how far, how hard.
        public record Onda(Duel d, float em, Vec3 onde, float raio, float forca) {
            public float idade() {
                return d.agora - em;
            }
        }

        public final int id;
        final double born = now();
        final Random rnd;
        final float seed;
        // what the server says
        public Vec3 a = Vec3.ZERO, b = Vec3.ZERO, axis = new Vec3(0, 0, 1);
        Vec3 point, prev, lock;
        double updated = now();
        public int rgbA = 0x62C6FF, rgbB = 0xB45CFF, aId = -1, bId = -1, feixeA, feixeB;
        float[] colA, colB;
        float frozen;
        public float bolaA, bolaB;
        final int[] forca = new int[2], poder = {-1, -1}, slot = new int[2];
        final float[] energia = new float[2];
        // how long each all or nothing has been going, -1 with none
        public final float[] sh = {-1, -1};
        // what each move is, 1 or 2 (an ult), summed
        public int classes = 2;
        public int fase = -1, quem;
        public boolean fraco, chaoBoom;
        private double faseAt = now();
        private float xAntes, xAgora, t;
        public float x;
        // 0 nobody swallows the other, 1 A, 2 B
        int forte;
        int nivel;
        public Vec3 boom, way = new Vec3(0, 0, 1);
        public float size = 8.5f;
        public double ground;
        // worked out here
        public float I, longe = 30;
        public final float[] soco = new float[2];
        public final List<Onda> ondas = new ArrayList<>();
        float agora, tremor, zoom, golpeou = -99;
        private double ultimo = -1;
        private boolean abriu, sumiu, clareou, bateu;
        private Vec3 caiu;
        double piso;
        AtoClash ato;
        private Ronco ronco, alto;
        // the notices on the board
        private String aviso = "";
        private float avisoAte = -1;
        // it is over for the player at this screen
        boolean solto;
        double fimAt = -1;
        // camera
        boolean camera;
        private Plano plano = Plano.ENCONTRO;
        // which side the shot is taken from, how much higher, and for which shot that was chosen
        private float espelho = 1, sobe, vFov;
        private double ladoDe = -1;
        private double planoAt;
        private boolean corte = true;
        private Vec3 deP, deQ, vP, vQ;
        private float deF, vF = 60;
        // the older look
        final List<Bolt> bolts = new ArrayList<>();
        final List<Spark> sparks = new ArrayList<>();
        double simAt = -1, boltIn, sparkIn;

        Duel(int id, Vec3 point) {
            this.id = id;
            this.point = point;
            this.prev = point;
            this.rnd = new Random(id * 7919L + 13);
            this.seed = rnd.nextFloat() * 10;
            cores();
        }

        private void cores() {
            colA = FxDraw.rgb(rgbA);
            colB = FxDraw.rgb(rgbB);
        }

        // seconds of this phase
        public float q(float partial) {
            return Math.max(0, (float) (now() - faseAt + partial) / 20);
        }

        public float x(float partial) {
            return Mth.lerp(partial, xAntes, xAgora);
        }

        boolean choca() {
            return fase >= 0 && fase <= Clash.ARRASTA && boom == null;
        }

        boolean over() {
            return boom != null || fase == Clash.NADA;
        }

        // Where the two meet: with two beams it rises as the ki grows.
        public Vec3 ponto(float partial) {
            Vec3 p = prev.lerp(point, partial);
            return bolaA > 0 || bolaB > 0 || fase >= Clash.DESINT ? p : p.add(0, .55 * I * (1 - Math.min(1, Math.abs(axis.y) * 2)), 0);
        }

        // The ball's radius (the page's Rn), for the older look and for how much it bends the air.
        float raio() {
            float q = q(0);
            float k = fase == Clash.SEGURA ? Mth.lerp(su(q / .42f), 1, .34f) : fase == Clash.ARRASTA ? .3f : 1;
            return (.95f + 1.15f * I) * k * (1 + .07f * (soco[0] + soco[1]));
        }

        // How fast the world of the effects goes now: it stops on the shock, on the breath and on the blast.
        public float ritmo(float q) {
            return switch (fase) {
                case Clash.ENCONTRO -> q < .16f ? 0 : q < .62f ? .10f : Mth.lerp(su((q - .62f) / .3f), .10f, 1);
                case Clash.SEGURA -> q < .10f ? 0 : .16f;
                case Clash.DESINT -> .3f;
                case Clash.EXPLODE -> q < .11f ? 0 : Mth.lerp(su((q - .11f) / .5f), .35f, 1);
                default -> 1;
            };
        }

        public Vec3 reto() {
            Vec3 f = new Vec3(axis.x, 0, axis.z);
            return f.lengthSqr() < .05 ? new Vec3(0, 0, 1) : f.normalize();
        }

        // Straight up or down, or the meteor: there is no ground between the two.
        boolean torto() {
            return Math.abs(axis.y) > .6;
        }

        // The ground at so much of the way from A to B.
        public Vec3 chaoEm(float k) {
            Vec3 p = a.lerp(b, k);
            return new Vec3(p.x, chao(p.add(0, 1, 0)), p.z);
        }

        public boolean noChao() {
            Vec3 m = a.lerp(b, .5);
            return !torto() && m.y - chaoEm(.5f).y < 6;
        }

        Entity de(int l) {
            var level = Minecraft.getInstance().level;
            return level == null ? null : level.getEntity(l == 0 ? aId : bId);
        }

        boolean falls(int l) {
            Entity e = de(l);
            return e != null && e.position().distanceToSqr(l == 0 ? a : b) > 8 * 8 && fase <= Clash.SEGURA;
        }

        // Where one's feet are.
        public Vec3 pes(boolean ladoA, float partial) {
            Entity e = de(ladoA ? 0 : 1);
            Vec3 o = ladoA ? a : b;
            Vec3 p = e == null ? null : e.getPosition(partial);
            return p == null || fase < Clash.DESINT && p.distanceToSqr(o) > 8 * 8 ? o.add(0, -1.1, 0) : p;
        }

        // Whoever loses, where they are now (where they last were, once gone); null on a draw.
        public Vec3 perdedor(float partial) {
            if (quem == 0) {
                return null;
            }
            Entity e = de(quem > 0 ? 1 : 0);
            if (e != null && !e.isRemoved()) {
                caiu = pes(quem < 0, partial);
            }
            return caiu;
        }

        public LivingEntity corpo() {
            return quem != 0 && de(quem > 0 ? 1 : 0) instanceof LivingEntity e ? e : null;
        }

        // 1: the player at this screen is side A, -1: side B, 0: watching.
        int lado() {
            Minecraft mc = Minecraft.getInstance();
            return mc.player == null ? 0 : aId == mc.player.getId() ? 1 : bId == mc.player.getId() ? -1 : 0;
        }

        public boolean meu() {
            return lado() != 0;
        }

        // The clock of this screen: what fades and what is timed inside a phase. Called every frame, and every tick.
        public void anda(float partial) {
            double em = now() + partial;
            float dt = ultimo < 0 ? 0 : (float) (em - ultimo) / 20;
            if (dt < 0) {
                return;
            }
            ultimo = em;
            dt = Math.min(dt, .2f);
            agora = (float) (em - born) / 20;
            float q = q(partial);
            x = x(partial);
            tremor *= exp(-dt * 4.2f);
            for (int l = 0; l < 2; l++) {
                soco[l] *= exp(-dt * 9);
                if (sh[l] >= 0) {
                    sh[l] += dt;
                }
            }
            zoom = Mth.lerp(1 - exp(-dt * 7.7f), zoom, sh[0] >= 0 || sh[1] >= 0 ? 1 : 0);
            ondas.removeIf(o -> o.idade() > .6f);
            switch (fase) {
                case Clash.ENCONTRO -> {
                    I = .34f * su(q);
                    if (q > .60f && !abriu) {
                        abriu = true;
                        anel(chaoEm(.5f), 1.6f, 17, 1.7f, 0);
                        onda(null, 15, .9f);
                        tremor = .55f;
                        som("abre", 1, 1);
                    }
                }
                case Clash.DISPUTA -> I += (new float[] {.34f, .66f, 1}[nivel] - I) * (1 - exp(-dt * 2.6f));
                case Clash.DESINT -> {
                    if (q > T_ROSTO && !sumiu) {
                        sumiu = true;
                        tremor = .5f;
                        som("some", 1, 1);
                        plano(Plano.SILHUETA, true);
                    }
                    tremor = Math.max(tremor, q > T_ROSTO ? .10f + .30f * su((q - T_ROSTO) / 2) : .05f);
                }
                case Clash.EXPLODE, Clash.FIM, Clash.NADA -> {
                    I *= exp(-dt * 3);
                    if (fase == Clash.EXPLODE && q > .08f && !clareou) {
                        clareou = true;
                        if (perto(48)) {
                            ScreenFx.flash(0xFFF7EB, .55f, 5);
                        }
                    }
                    if (fase == Clash.FIM && plano == Plano.PERDEDOR && q > 1.45f) {
                        plano(Plano.VENCEDOR, true);
                    }
                }
                default -> {
                }
            }
        }

        void onda(Vec3 onde, float raio, float forca) {
            ondas.add(new Onda(this, agora, onde, raio, forca));
        }

        void anel(Vec3 onde, float dura, float abre, float e, float espera) {
            if (ato != null) {
                ato.anelNovo(onde, dura, abre, e, espera);
            }
        }

        void plano(Plano p, boolean corta) {
            if (plano != p || corta) {
                plano = p;
                planoAt = ultimo < 0 ? now() : ultimo;
                corte = corta || vP == null;
                deP = vP;
                deQ = vQ;
                deF = vF;
            }
        }

        // The shot follows the fight: each level has its own, and whoever hangs by a thread calls it.
        private void dirige(double em) {
            int me = lado() < 0 ? -1 : 1;
            float x = this.x * me, a = Math.abs(x), pq = (float) (em - planoAt) / 20;
            boolean fio = plano == Plano.FIO_A || plano == Plano.FIO_B;
            if (torto()) {
                plano(Plano.PERTO, false);
            } else if (pq < 1.1f && plano != Plano.OMBRO) {
                return;
            } else if (a > .62f && t > 1) {
                plano(x < 0 ? Plano.FIO_A : Plano.FIO_B, false);
            } else if (a < .5f && fio) {
                plano(nivel > 1 ? Plano.PERTO : Plano.LADO, false);
            } else if (!fio) {
                plano(new Plano[] {Plano.OMBRO, Plano.LADO, Plano.PERTO}[nivel], false);
            }
        }

        boolean perto(double raio) {
            Minecraft mc = Minecraft.getInstance();
            return mc.player != null && (meu() || mc.player.position().distanceToSqr(boom != null ? boom : point) < raio * raio);
        }

        void som(String nome, float vol, float tom) {
            toca(nome.contains("_") ? nome : "clash_" + nome, boom != null ? boom : point, vol, tom);
        }

        void diz(String chave, float s, Object... o) {
            aviso = tr(chave, o);
            avisoAte = agora + s;
        }

        String nome(int l) {
            Entity e = de(l);
            return e == null ? "?" : e.getDisplayName().getString();
        }

        String golpe(int l) {
            if (poder[l] < 0) {
                return "";
            }
            int i = 0;
            for (Power p : Powers.all()) {
                if (i++ == poder[l]) {
                    return p.abilityName(slot[l]).getString();
                }
            }
            for (Power p : Powers.innate()) {
                if (i++ == poder[l]) {
                    return p.abilityName(slot[l]).getString();
                }
            }
            return "";
        }
    }

    // The two powers grinding: one low sound and a higher one that comes in with the levels.
    private static final class Ronco extends AbstractTickableSoundInstance {
        private final Duel d;
        private final boolean alto;
        private float k;

        Ronco(Duel d, boolean alto) {
            super(evento("clash_ronco" + (alto ? "_alto" : "")), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            this.d = d;
            this.alto = alto;
            looping = true;
            delay = 0;
            volume = .01f;
            tick();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            boolean vai = d.fase == Clash.DISPUTA && DUELS.get(d.id) == d;
            k = Mth.approach(k, vai ? 1 : 0, vai ? .15f : .4f);
            if (!vai && k <= 0) {
                stop();
                return;
            }
            x = d.point.x;
            y = d.point.y;
            z = d.point.z;
            float a = Math.abs(d.xAgora);
            volume = Math.max(.001f, k * (alto ? Math.max(0, d.I - .3f) * .7f + .25f * a : .30f + .30f * d.I) * 1.4f);
            pitch = Mth.clamp((44 + 26 * d.I + 22 * a) / 44, .5f, 2);
        }
    }

    private static final Map<Integer, Duel> DUELS = new HashMap<>();
    // whose ki is broken: until when (ticks), and how long of it counts on the board
    private static final Map<Integer, double[]> KI = new HashMap<>();

    private ClashFx() {
    }

    static boolean handles(int kind) {
        return kind >= Clash.FIRST && kind <= Clash.LAST;
    }

    static boolean active() {
        return !DUELS.isEmpty();
    }

    public static void clear() {
        for (Duel d : DUELS.values()) {
            endCamera(d);
        }
        DUELS.clear();
        KI.clear();
        SkillAnimations.pinOnly(java.util.Set.of());
    }

    private static double now() {
        return ScreenFx.now();
    }

    private static float exp(float v) {
        return (float) Math.exp(v);
    }

    private static float su(float u) {
        u = Mth.clamp(u, 0, 1);
        return u * u * (3 - 2 * u);
    }

    private static float eo(float u, float n) {
        return 1 - (float) Math.pow(1 - Mth.clamp(u, 0, 1), n);
    }

    private static float mx(float a, float b, float k) {
        return a + (b - a) * k;
    }

    private static String tr(String k, Object... o) {
        return I18n.get("clash." + BattlegroundsMod.MODID + "." + k, o);
    }

    private static SoundEvent evento(String nome) {
        return SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, nome));
    }

    private static void toca(String nome, Vec3 onde, float vol, float tom) {
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(evento(nome), SoundSource.PLAYERS, vol, tom, SoundInstance.createUnseededRandom(), onde.x, onde.y, onde.z));
    }

    // The sound the winner's move ends with.
    private static String fim(int rgb) {
        return switch (rgb) {
            case 0x62C6FF, 0xFF4A3A -> "goku_kame_fim";
            case 0x7FD8FF -> "goku_genki_estoura_g";
            case 0x9FE4FF -> "goku_mini_estoura";
            case 0xB45CFF -> "vegeta_gg_fim";
            case 0xFFE066 -> "vegeta_ff_fim";
            case 0x6FA8FF -> "vegeta_bb_estoura";
            case 0xFF5A3C -> "freeza_nova_estoura";
            case 0xFF4A30 -> "freeza_bomba_estoura_g";
            case 0xFF7A20 -> "sasuke_kat_estoura";
            case 0xFF5A1E -> "sukuna_fuga_explode";
            case 0xFF6A10, 0xFF5020 -> "madara_katon_explode";
            case 0xB040FF -> "gojo_roxo_explode";
            case 0xC0141E -> "choso_nova_estoura";
            default -> null;
        };
    }

    // ---------- what the server says ----------

    static void receive(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        if (kind == Clash.KI) {
            if (a <= 0) {
                KI.remove(id);
            } else {
                KI.put(id, new double[] {now() + a, b});
            }
            return;
        }
        Duel d = DUELS.get(id);
        if (d == null) {
            if (kind != Clash.IDS && kind != Clash.INFO) {
                return;
            }
            d = new Duel(id, kind == Clash.INFO ? pos.lerp(dir, .5) : pos);
            DUELS.put(id, d);
        }
        d.updated = now();
        switch (kind) {
            case Clash.POINT -> {
                if ((int) b != d.fase && d.fase < 0) {
                    // came in late
                    fase(d, (int) b, a, d.quem, d.fraco, pos);
                }
                if (d.lock == null) {
                    d.lock = pos;
                }
                d.prev = d.point;
                d.point = pos;
                if (dir.lengthSqr() > 1.0E-6) {
                    d.axis = dir.normalize();
                }
                d.xAntes = d.xAgora;
                d.xAgora = a;
            }
            case Clash.INFO -> {
                d.a = pos;
                d.b = dir;
                if (d.fase < 0) {
                    d.longe = (float) pos.distanceTo(dir);
                    d.axis = dir.subtract(pos).normalize();
                }
                d.rgbA = (int) a;
                d.rgbB = (int) b;
                d.cores();
                d.frozen = c;
            }
            case Clash.IDS -> {
                d.feixeA = (int) pos.x;
                d.feixeB = (int) pos.y;
                d.bolaA = (float) dir.x;
                d.bolaB = (float) dir.y;
                d.aId = (int) a;
                d.bId = (int) b;
            }
            case Clash.NOMES -> {
                d.poder[0] = (int) pos.x;
                d.slot[0] = (int) pos.y;
                d.poder[1] = (int) dir.x;
                d.slot[1] = (int) dir.y;
                d.classes = (pos.z >= Clash.ULT ? 2 : 1) + (dir.z >= Clash.ULT ? 2 : 1);
            }
            case Clash.HUD -> {
                d.t = (float) pos.y;
                d.energia[0] = (float) pos.z;
                d.energia[1] = (float) dir.x;
                for (int l = 0; l < 2; l++) {
                    float s = (float) (l == 0 ? dir.y : dir.z);
                    d.sh[l] = s < 0 ? -1 : Math.max(s, d.sh[l]);
                }
                d.forca[0] = (int) a;
                d.forca[1] = (int) b;
                d.forte = (int) c;
            }
            case Clash.PRESS -> press(d, (int) a, (int) b);
            case Clash.FASE -> fase(d, (int) a, b, (int) dir.x, dir.y > .5, pos);
            case Clash.PEDRA -> {
                d.tremor = 1;
                d.onda(null, 14, 1);
                toca("clash_pedra", pos, 1.6f, 1);
                if (d.ato != null) {
                    d.ato.pedra(pos);
                }
            }
            case Clash.BOOM -> boom(d, pos, dir, a, (int) c);
            default -> {
            }
        }
    }

    private static void press(Duel d, int l, int o) {
        int me = d.lado() < 0 ? 1 : 0;
        switch (o) {
            case 0 -> d.soco[l & 1] = 1;
            case Disputa.CHEIO -> {
                if (l == me) {
                    d.diz("cheio", 1.2f);
                }
            }
            case Disputa.PREPARA -> {
                d.sh[l & 1] = 0;
                d.som("puxa", .9f, 1);
                if (l != me) {
                    d.diz(d.energia[me] >= 1 ? "responde" : "solta", .9f, d.nome(l));
                }
            }
            case Disputa.SOLTOU -> {
                d.tremor = Math.max(d.tremor, .42f);
                d.golpeou = d.agora;
                d.onda(null, 8, .7f);
                d.som("empurra", 1, 1);
            }
            case Disputa.ANULOU -> {
                d.sh[0] = d.sh[1] = -1;
                d.tremor = .7f;
                d.anel(chaoDe(d.ponto(1)), 1.6f, 19, 2, 0);
                d.onda(null, 16, 1);
                quadros(d, true, d.point);
                d.som("choque", .8f, 1);
                d.diz("anulou", 1.4f);
            }
            case Disputa.SUBIU -> {
                d.nivel = Mth.clamp(l, 0, 2);
                d.tremor = Math.max(d.tremor, .30f + .12f * l);
                d.anel(chaoDe(d.ponto(1)), 1.3f + .3f * l, 13 + 5 * l, 1.5f + .4f * l, 0);
                d.onda(null, 11 + 4 * l, .6f + .2f * l);
                d.som("nivel" + d.nivel, 1, 1);
            }
            default -> {
            }
        }
    }

    private static Vec3 chaoDe(Vec3 p) {
        return new Vec3(p.x, chao(p), p.z);
    }

    // The black and white frames of a hit, only near it.
    private static void quadros(Duel d, boolean escuroAntes, Vec3 onde) {
        if (d.perto(40)) {
            ScreenFx.impactFrame(escuroAntes ? new int[] {2, 0} : new int[] {0, 2}, 1, 0x99CCFF, onde, 0);
        }
    }

    private static void fase(Duel d, int fase, float x, int quem, boolean fraco, Vec3 pos) {
        if (d.lock == null) {
            d.lock = pos;
            d.point = d.prev = pos;
        }
        int antes = d.fase;
        d.fase = fase;
        d.faseAt = now();
        d.quem = quem;
        d.fraco = fraco;
        if (antes < 0) {
            d.piso = chao(pos);
            d.ato = UltCena.clash(d);
        }
        switch (fase) {
            case Clash.ENCONTRO -> {
                d.tremor = .5f;
                quadros(d, true, pos);
                d.som("choque", 1.3f, 1);
                d.plano(Plano.ENCONTRO, true);
            }
            case Clash.DISPUTA -> {
                Minecraft mc = Minecraft.getInstance();
                mc.getSoundManager().play(d.ronco = new Ronco(d, false));
                mc.getSoundManager().play(d.alto = new Ronco(d, true));
                d.plano(d.torto() ? Plano.PERTO : Plano.OMBRO, false);
            }
            case Clash.SEGURA -> {
                d.sh[0] = d.sh[1] = -1;
                d.som("suga", 1, 1);
                d.plano(quem == 0 || d.torto() ? Plano.PERTO : Plano.APERTO, true);
            }
            case Clash.CORRE -> {
                d.tremor = .5f;
                d.som("rasga", 1, 1);
                if (!d.torto()) {
                    d.plano(Plano.CORRE, true);
                }
            }
            case Clash.DESINT -> {
                d.tremor = .25f;
                d.som("cala", 1, 1);
                d.plano(Plano.ROSTO, true);
                posa(d, "clash.desintegra");
            }
            case Clash.ARRASTA -> {
                d.tremor = .9f;
                d.onda(null, 9, .8f);
                d.som("pega", 1, 1);
                d.plano(Plano.ARRASTO, true);
                if (antes == Clash.DESINT) {
                    quadros(d, true, pos);
                } else {
                    posa(d, "clash.arrasto");
                }
            }
            case Clash.FIM -> d.plano(d.fraco || d.falls(quem > 0 ? 1 : 0) ? Plano.VENCEDOR : Plano.PERDEDOR, true);
            case Clash.NADA -> {
                // sent to one of them alone (they skipped the end) or to everyone (it is over)
                d.solto = true;
                d.fimAt = now();
                endCamera(d);
                if (d.ato != null) {
                    d.ato.larga(d.boom == null ? .2f : 3);
                }
            }
            default -> {
            }
        }
    }

    // The loser stops holding their own move and takes this one.
    private static void posa(Duel d, String pose) {
        prende();
        LivingEntity e = d.corpo();
        if (e != null) {
            SkillAnimations.play(e.getId(), pose, false);
        }
    }

    private static void boom(Duel d, Vec3 pos, Vec3 dir, float size, int quem) {
        d.quem = quem;
        d.boom = pos;
        d.ground = dir.x;
        d.chaoBoom = pos.y - dir.x < 5;
        Vec3 way = new Vec3(dir.y, 0, dir.z);
        d.way = way.lengthSqr() < .01 ? d.reto() : way.normalize();
        d.size = size;
        d.tremor = 1;
        d.fase = Clash.EXPLODE;
        d.faseAt = now();
        d.perdedor(1);
        if (d.ato != null) {
            d.ato.explode();
        }
        quadros(d, false, pos);
        if (d.chaoBoom) {
            d.anel(new Vec3(pos.x, d.ground, pos.z), 2.6f, size * 3.2f, 2.2f + size * .1f, .12f);
        }
        d.ondas.clear();
        d.onda(pos, size * 4, 1);
        d.plano(Plano.EXPLODE, true);
        String fim = fim(quem < 0 ? d.rgbB : d.rgbA);
        if (fim != null) {
            toca(fim, pos, 1.5f, 1);
        }
        toca("clash_estouro", pos, 2, 1);
        if (d.perto(40)) {
            ScreenFx.radialBlur(pos, .45f, 10);
        }
        if (quem != 0 && !d.fraco) {
            // the pose of who fell comes from the server (Clash.perde), after the hit that would cut it
            prende();
        }
    }

    // The two stay in their attack's pose while it lasts; whoever lost lets it go when the power gets to them.
    private static void prende() {
        java.util.Set<Integer> held = new java.util.HashSet<>();
        for (Duel d : DUELS.values()) {
            for (int l = 0; l < 2; l++) {
                int id = l == 0 ? d.aId : d.bId;
                boolean perde = d.quem != 0 && d.quem > 0 == (l == 1);
                if (id >= 0 && d.fase >= 0 && (d.fase < Clash.DESINT || !perde && d.quem != 0 && d.fase <= Clash.EXPLODE)) {
                    held.add(id);
                }
            }
        }
        SkillAnimations.pinOnly(held);
    }

    // The player at this screen is in a clash still going (held in place by the server, Freeze): their flight must not
    // fly them meanwhile.
    public static boolean inMine() {
        for (Duel d : DUELS.values()) {
            if (d.meu() && !d.solto && (d.boom == null || d.quem == d.lado())) {
                return true;
            }
        }
        return false;
    }

    // ---------- the beams of the two ----------

    private static int feixe(Duel d, int id) {
        return id == 0 ? -1 : id == d.feixeA ? 0 : id == d.feixeB ? 1 : -1;
    }

    // Where this beam ends on the screen: the point, which rises as the ki grows. Null = it is in no clash.
    static Vec3 ponta(int id, float partial) {
        for (Duel d : DUELS.values()) {
            if (feixe(d, id) >= 0 && d.choca()) {
                return d.ponto(partial);
            }
        }
        return null;
    }

    // How many times its own thickness this beam has now.
    public static float grossura(int id) {
        for (Duel d : DUELS.values()) {
            int l = feixe(d, id);
            if (l < 0 || !d.choca()) {
                continue;
            }
            float m = l == 0 ? d.x : -d.x, s = d.sh[l], q = d.q(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
            float pre = s < 0 ? 0 : s < .32f ? -.38f * su(s / .32f) : .95f * exp(-(s - .32f) * 3);
            boolean fuga = d.fase >= Clash.CORRE, ganha = d.quem != 0 && d.quem > 0 == (l == 0);
            float ve = ganha && fuga ? 1.5f : d.quem == 0 ? 1 : d.fase == Clash.CORRE ? .35f : fuga ? 0 : 1;
            float so = d.fase == Clash.SEGURA ? mx(1, .5f, su(q / .3f)) : 1;
            return (.82f + .62f * d.I) * (1 + .22f * m + .10f * d.soco[l] + pre) * so * ve;
        }
        return 1;
    }

    // ---------- the balls the clients fly on their own (AttackClock) ----------

    // A clash holding a ball the clients fly is going on.
    static boolean holding() {
        for (Duel d : DUELS.values()) {
            if (!d.over() && d.frozen > 0) {
                return true;
            }
        }
        return false;
    }

    // The clash holding what is at p (a ball the clients fly), or -1.
    static int heldAt(Vec3 p) {
        for (Duel d : DUELS.values()) {
            if (!d.over() && d.frozen > 0 && d.lock != null && p.distanceTo(d.lock) < d.frozen + 2.5) {
                return d.id;
            }
        }
        return -1;
    }

    // How far the point moved since it locked: a held ball moves with it.
    static Vec3 shift(int id, float partial) {
        Duel d = DUELS.get(id);
        return d == null || d.lock == null ? Vec3.ZERO : d.prev.lerp(d.point, d.over() ? 1 : partial).subtract(d.lock);
    }

    // The clash is over, or the ball is the loser's and the server erased it already: the held ball goes.
    static boolean over(int id) {
        Duel d = DUELS.get(id);
        return d == null || d.over() || d.fase >= Clash.DESINT && d.quem != 0 && (d.quem > 0 ? d.bolaA : d.bolaB) <= 0;
    }

    // ---------- every client tick ----------

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            if (!DUELS.isEmpty() || !KI.isEmpty()) {
                clear();
            }
            return;
        }
        double now = now();
        KI.values().removeIf(k -> k[0] <= now);
        Iterator<Duel> it = DUELS.values().iterator();
        while (it.hasNext()) {
            Duel d = it.next();
            if (d.fimAt < 0 && now - d.updated > 30) {
                // the server stopped talking about it (out of range, say)
                fase(d, Clash.NADA, 0, d.quem, d.fraco, d.point);
            }
            if (d.fimAt >= 0 && now - d.fimAt > 40) {
                endCamera(d);
                it.remove();
                continue;
            }
            d.anda(0);
            d.piso = chao(d.point);
            float treme = d.tremor * .55f + (d.fase == Clash.DISPUTA ? .02f + .07f * d.I * d.I : d.fase == Clash.CORRE ? .12f : d.fase == Clash.ARRASTA ? .10f : 0);
            if (treme > .01f && d.fimAt < 0) {
                if (d.meu()) {
                    ScreenShake.start(treme * 4, 4);
                } else if (d.perto(30)) {
                    ScreenShake.start(treme * 2, 4);
                }
            }
            int me = d.lado();
            // whoever lost gets up on their own view; erased, it is the death screen's turn
            boolean perdi = me != 0 && d.quem == -me && d.fase == Clash.FIM && (d.fraco || d.q(0) >= 1.5f);
            boolean cam = me != 0 && d.fase >= 0 && !d.solto && !perdi && (mc.player.isAlive() || !d.fraco);
            if (cam && !d.camera) {
                d.camera = true;
                CutsceneCamera.begin("clash");
            }
            if (cam) {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            } else {
                endCamera(d);
            }
        }
        prende();
    }

    private static void endCamera(Duel d) {
        if (d.camera) {
            d.camera = false;
            CutsceneCamera.end("clash");
        }
    }

    // The ground under p.
    private static double chao(Vec3 p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return p.y - 24;
        }
        var hit = mc.level.clip(new ClipContext(p, p.add(0, -24, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        return hit.getType() == HitResult.Type.MISS ? p.y - 24 : hit.getLocation().y;
    }

    // ---------- the older look (DbFx's pass, both the frame and the glow): only with the new one off ----------

    static void draw(double now, float partial) {
        for (Duel d : DUELS.values()) {
            d.anda(partial);
            if (d.ato != null || d.fase < 0) {
                continue;
            }
            if (DbFx.pass) {
                simulate(d, now + partial);
            }
            if (d.choca()) {
                sphere(d, now, partial);
            }
            bolts(d, now + partial);
            sparks(d, now + partial);
            // read once into a local: the JIT inlines this into DbFx.draw, where a re-read field once lost its null check
            Vec3 boomAt = d.boom;
            if (boomAt != null) {
                boom(d, boomAt, d.q(partial) * 20 + (d.fase == Clash.EXPLODE ? 0 : 99));
            }
        }
    }

    // The point: the bicolor sphere, its halo, the crown (queued once a frame, in the glow pass like KaiohFx).
    private static void sphere(Duel d, double now, float partial) {
        if (!DbFx.pass || !KiMesh.ready()) {
            return;
        }
        float time = (float) ((now - d.born) + partial) / 20f;
        float pulse = Math.max(d.soco[0], d.soco[1]);
        float R = d.raio() + 0.05f * Mth.sin(time * 23);
        Vector3f c = rel(d.ponto(partial));
        // local +z towards side A (the page's "lado do Goku"), so the seam sits across the axis
        Vector3f toA = new Vector3f((float) -d.axis.x, (float) -d.axis.y, (float) -d.axis.z);
        Quaternionf q = new Quaternionf().rotationTo(new Vector3f(0, 0, 1), toA);
        float bias = Mth.clamp(d.x * 0.7f + (d.fase >= Clash.CORRE ? d.quem * 0.8f : 0), -1.4f, 1.4f);

        KiMesh.P core = KiMesh.p(KiMesh.CLASH_CORE);
        core.time = time;
        core.pulse = pulse;
        core.phase = bias;
        core.color = d.colA;
        core.color2 = d.colB;
        core.solid = true;
        KiMesh.queue(KiMesh.Mesh.BALL, new Matrix4f().translation(c).rotate(q).scale(R), core, KiMesh.FRONT, 11);

        KiMesh.P halo = KiMesh.p(KiMesh.CLASH_HALO);
        halo.time = time;
        halo.phase = bias;
        halo.color = d.colA;
        halo.color2 = d.colB;
        halo.alpha = 1;
        KiMesh.queue(KiMesh.Mesh.HALO, new Matrix4f().translation(c).rotate(q).scale(R * 1.75f), halo, KiMesh.BACK, 12);

        KiMesh.P crown = KiMesh.p(KiMesh.CLASH_CROWN);
        crown.time = time;
        crown.life = 0.62f;
        crown.seed = d.seed;
        crown.phase = bias;
        crown.color = d.colA;
        crown.color2 = d.colB;
        KiMesh.queue(KiMesh.Mesh.BLAST, new Matrix4f().translation(c).rotate(q).rotateZ(time * 2.5f).scale(R * 1.9f, R * 1.9f, R * 0.45f), crown,
                KiMesh.BOTH, 15);
    }

    // New lightning and sparks (the page's timers: a bolt every 0.9-2.6 ticks, more on a press or a shove), and the
    // sparks' flight. Only once a frame.
    private static void simulate(Duel d, double t) {
        if (d.simAt < 0) {
            d.simAt = t;
            return;
        }
        double dt = Math.min(3, t - d.simAt);
        d.simAt = t;
        if (dt <= 0) {
            return;
        }
        for (Spark s : d.sparks) {
            double drag = Math.exp(-dt * 0.09);
            s.vel = new Vec3(s.vel.x * drag, s.vel.y * drag - 0.004 * dt, s.vel.z * drag);
            s.pos = s.pos.add(s.vel.scale(dt));
        }
        d.sparks.removeIf(s -> t - s.born > s.life);
        d.bolts.removeIf(b -> t - b.born > b.life);
        if (!d.choca()) {
            return;
        }
        Random r = d.rnd;
        float R = d.raio();
        boolean surge = d.sh[0] >= 0 || d.sh[1] >= 0;
        double heavy = (surge ? 2.2 : 1) * (1 + 0.6 * (d.soco[0] + d.soco[1]));
        Vec3 c = d.ponto(1);
        Vec3 toA = d.axis.scale(-1);
        Vec3 side = toA.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1.0E-4) {
            side = new Vec3(1, 0, 0);
        }
        side = side.normalize();
        Vec3 up = side.cross(toA).normalize();
        d.boltIn -= dt * heavy;
        int guard = 0;
        while (d.boltIn <= 0 && guard++ < 6) {
            d.boltIn += 0.36 + 0.7 * r.nextDouble();
            // mostly out to the sides, a little along the axis (the page: z squeezed to 0.7)
            Vec3 dir = side.scale(r.nextDouble() - 0.5).add(up.scale(r.nextDouble() * 0.9 - 0.25)).add(toA.scale((r.nextDouble() - 0.5) * 0.7));
            if (dir.lengthSqr() < 1.0E-4) {
                continue;
            }
            dir = dir.normalize();
            Vec3 start = c.add(dir.scale(R * 0.9));
            boolean sideA = dir.dot(toA) + d.x * 0.5 > 0;
            float[] col = sideA ? d.colA : d.colB;
            boolean ground = r.nextFloat() < 0.22f && c.y - d.piso < 9;
            Vec3 end = start.add(dir.scale(R * (1.4 + 2.6 * r.nextDouble())));
            if (ground) {
                Vec3 flat = new Vec3(dir.x, 0, dir.z);
                end = new Vec3(c.x, d.piso + 0.05, c.z).add(flat.scale(2 + 4 * r.nextDouble())).add(toA.scale((r.nextDouble() - 0.5) * 3));
            }
            Vec3[] pts = path(start, end, 0.34, r);
            float w = (float) (0.045 + 0.06 * r.nextDouble() * (surge ? 2.2 : 1));
            float life = (float) (1.6 + 3.6 * r.nextDouble());
            d.bolts.add(new Bolt(pts, w, col, t, life));
            if (r.nextFloat() < 0.55f) {
                Vec3 s2 = pts[8 + r.nextInt(14)];
                Vec3 d2 = dir.add(new Vec3(r.nextDouble() - 0.5, r.nextDouble() - 0.5, r.nextDouble() - 0.5)).normalize();
                d.bolts.add(new Bolt(path(s2, s2.add(d2.scale(0.8 + 1.6 * r.nextDouble())), 0.4, r), (float) (0.025 + 0.025 * r.nextDouble()), col, t,
                        (float) (1.2 + 2 * r.nextDouble())));
            }
            if (ground) {
                Vec3 g0 = pts[pts.length - 1];
                for (int i = 0; i < 6; i++) {
                    Vec3 v = new Vec3(r.nextDouble() - 0.5, 0.6 + r.nextDouble(), r.nextDouble() - 0.5).normalize().scale((4 + 5 * r.nextDouble()) / 20);
                    d.sparks.add(new Spark(g0.add(0, 0.1, 0), v, 0.1f + 0.12f * r.nextFloat(), col, t, 8 + 10 * r.nextFloat()));
                }
            }
        }
        // sparks: one every 0.12 ticks on the page; a third of that here keeps it light
        d.sparkIn -= dt * heavy;
        guard = 0;
        while (d.sparkIn <= 0 && guard++ < 24 && d.sparks.size() < 260) {
            d.sparkIn += 0.36;
            Vec3 dir = side.scale(r.nextDouble() - 0.5).add(up.scale(r.nextDouble() - 0.4)).add(toA.scale((r.nextDouble() - 0.5) * 0.5));
            if (dir.lengthSqr() < 1.0E-4) {
                continue;
            }
            dir = dir.normalize();
            float[] col = r.nextFloat() < 0.5f ? (dir.dot(toA) + d.x * 0.5 > 0 ? d.colA : d.colB) : WHITE;
            double speed = (5 + 12 * r.nextDouble()) / 20;
            d.sparks.add(new Spark(c.add(dir.scale(R * 0.95)), dir.scale(speed), 0.06f + 0.14f * r.nextFloat() * r.nextFloat(), col, t,
                    8 + 14 * r.nextFloat()));
        }
    }

    // The fractal way from a to b (the page's path): each level splits the stretches and pushes the middle aside, less
    // at each level. 33 points.
    private static Vec3[] path(Vec3 a, Vec3 b, double rough, Random r) {
        List<Vec3> p = new ArrayList<>(List.of(a, b));
        double len = a.distanceTo(b);
        for (int lvl = 0; lvl < 5; lvl++) {
            List<Vec3> q = new ArrayList<>();
            q.add(p.get(0));
            double amp = len * rough * Math.pow(0.55, lvl);
            for (int i = 0; i < p.size() - 1; i++) {
                Vec3 mid = p.get(i).add(p.get(i + 1)).scale(0.5)
                        .add((r.nextDouble() - 0.5) * amp, (r.nextDouble() - 0.5) * amp, (r.nextDouble() - 0.5) * amp);
                q.add(mid);
                q.add(p.get(i + 1));
            }
            p = q;
        }
        return p.toArray(new Vec3[0]);
    }

    // Each bolt: a white-hot core thinning to the tip, its color around it, flickering out over its short life.
    private static void bolts(Duel d, double t) {
        for (Bolt b : d.bolts) {
            float k = (float) ((t - b.born) / b.life);
            if (k >= 1) {
                continue;
            }
            float flick = d.rnd.nextFloat() < 0.3f ? 0.65f : 1f;
            float op = (float) Math.pow(1 - k, 0.6) * flick;
            float[] hot = FxDraw.mix(b.col, WHITE, 0.55f);
            int n = b.pts.length;
            Vector3f prev = rel(b.pts[0]);
            for (int i = 1; i < n; i++) {
                Vector3f cur = rel(b.pts[i]);
                float u = i / (float) (n - 1);
                float tip = DbFx.smooth(u / 0.08f) * (1 - DbFx.smooth((u - 0.75f) / 0.25f) * 0.7f);
                float w = b.w * (1 - 0.75f * u);
                DbFx.rib(prev, cur, w * 1.6f, FxDraw.BEAM, 0.85f, hot, op * tip, true);
                DbFx.rib(prev, cur, w * 6, FxDraw.BEAM, 0.05f, b.col, op * tip * 0.3f, true);
                DbFx.rib(prev, cur, w * 1.2f, FxDraw.BEAM, 0.85f, hot, op * tip, false);
                prev = cur;
            }
        }
    }

    // Each spark: a short streak along its flight, its own size, speed and life.
    private static void sparks(Duel d, double t) {
        for (Spark s : d.sparks) {
            float k = (float) ((t - s.born) / s.life);
            if (k >= 1) {
                continue;
            }
            float op = (1 - k) * (1 - k);
            Vector3f p = rel(s.pos);
            Vector3f tail = rel(s.pos.subtract(s.vel.scale(2.2)));
            DbFx.rib(tail, p, s.size, FxDraw.STREAK, 0.9f, s.col, op, true);
            DbFx.bb(p, s.size * 3, 0, FxDraw.SOFT, 0.5f, FxDraw.mix(s.col, WHITE, 0.5f), op * 0.6f, true);
        }
    }

    // On top of the blast itself (the server's KI_BOOM, the approved one): the flash where the two energies let go and
    // the shock ring running out over the ground.
    private static void boom(Duel d, Vec3 boomAt, float age) {
        if (!DbFx.pass || !KiMesh.ready()) {
            return;
        }
        float size = d.size * 0.6f;
        Vector3f c = rel(boomAt);
        float tp = age / 20f;
        if (tp < 0.3f) {
            KiMesh.P fl = KiMesh.p(KiMesh.FLASH);
            fl.color = d.quem > 0 ? FxDraw.mix(d.colA, WHITE, 0.6f) : d.quem < 0 ? FxDraw.mix(d.colB, WHITE, 0.6f) : WHITE;
            fl.alpha = 1 - tp / 0.3f;
            KiMesh.queue(KiMesh.Mesh.FLASH, KiMesh.sphere(c, (0.5f + 3 * Mth.sqrt(tp / 0.3f)) * size * 0.6f), fl, KiMesh.FRONT, 16);
        }
        if (tp < 0.9f && d.chaoBoom) {
            float k = tp / 0.9f;
            KiMesh.P rg = KiMesh.p(28);
            rg.time = tp;
            rg.ringR = (0.6f + 13 * DbFx.easeOut(k)) * 1.2f;
            rg.w = 0.7f;
            rg.alpha = 1 - DbFx.smooth((k - 0.35f) / 0.65f);
            rg.smoke = 0;
            rg.glow = true;
            Vector3f g = new Vector3f(c.x, (float) (d.ground - DbFx.cam.y) + 0.04f, c.z);
            KiMesh.queue(KiMesh.Mesh.QUAD, KiMesh.flat(g, rg.ringR + rg.w * 1.6f + 1), rg, KiMesh.BOTH, 6);
        }
    }

    // ---------- the camera (only for the two) ----------

    private static Duel filmado() {
        for (Duel d : DUELS.values()) {
            if (d.camera) {
                return d;
            }
        }
        return null;
    }

    public static boolean cutscene() {
        return filmado() != null;
    }

    // The field of view of the shot on the screen, 0 = none of ours.
    public static float fov() {
        Duel d = filmado();
        return d == null || d.vP == null ? 0 : d.vF;
    }

    // One shot of the page, seen from the player's own side: they are always on the left. ref + side * x + up * y + ahead * z.
    private record Quadro(Vec3 z, float m) {
        Vec3 em(Vec3 ref, double x, double y, double z) {
            x *= m;
            return ref.add(x * this.z.z + z * this.z.x, y, -x * this.z.x + z * this.z.z);
        }
    }

    public static FaceCutscene.Shot shot(float partial) {
        Duel d = filmado();
        Minecraft mc = Minecraft.getInstance();
        if (d == null || mc.level == null) {
            return null;
        }
        d.anda(partial);
        double em = now() + partial;
        if (d.fase == Clash.DISPUTA) {
            d.dirige(em);
        }
        float q = Math.max(0, (float) (em - d.planoAt) / 20);
        if (d.ladoDe != d.planoAt) {
            // a new shot: from the side (and the height) where fewest blocks stand between the eye and what it films
            d.ladoDe = d.planoAt;
            int melhor = 99;
            float lado = 1, sobe = 0;
            for (float[] o : JEITOS) {
                d.espelho = o[0];
                d.sobe = o[1];
                Vec3[] v = enquadra(d, partial, q, em);
                int n = tapa(mc, v[1], v[0]);
                if (n < melhor) {
                    melhor = n;
                    lado = o[0];
                    sobe = o[1];
                }
            }
            d.espelho = lado;
            d.sobe = sobe;
        }
        Vec3[] pq = enquadra(d, partial, q, em);
        Vec3 P = pq[0], Q = pq[1];
        float f = d.vFov;
        if (!d.corte && d.deP != null) {
            float u = su(q / .42f);
            if (u < 1) {
                P = d.deP.lerp(P, u);
                Q = d.deQ.lerp(Q, u);
                f = mx(d.deF, f, u);
            }
        }
        if (d.fase == Clash.DISPUTA) {
            f += 9 * exp(-(d.agora - d.golpeou) * 3.5f) - 5 * d.zoom;
        }
        P = fora(mc, Q, P);
        d.vP = P;
        d.vQ = Q;
        d.vF = f;
        Vec3 dir = Q.subtract(P);
        float yaw = (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90;
        float pitch = (float) (-Mth.atan2(dir.y, dir.horizontalDistance()) * Mth.RAD_TO_DEG);
        return new FaceCutscene.Shot(P, yaw, pitch);
    }

    // the side of the fight (1 = the preview's) and how much higher the eye goes
    private static final float[][] JEITOS = {{1, 0}, {-1, 0}, {1, .9f}, {-1, .9f}, {1, 2}, {-1, 2}};

    // How many of a handful of lines from the eye to round what it films are cut by a block.
    private static int tapa(Minecraft mc, Vec3 olha, Vec3 pos) {
        Vec3 dir = olha.subtract(pos), l = new Vec3(-dir.z, 0, dir.x).normalize();
        double longe = dir.length();
        int n = 0;
        for (double[] o : new double[][] {{0, 0}, {.22, 0}, {-.22, 0}, {0, -.16}, {.22, -.16}, {-.22, -.16}}) {
            // stops short of the end: what it films may stand against a wall
            Vec3 ate = pos.add(dir.scale(Math.min(1, 14 / longe) * .8)).add(l.scale(o[0] * Math.min(longe, 14))).add(0, o[1] * Math.min(longe, 6), 0);
            if (mc.level.clip(new ClipContext(pos, ate, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player)).getType() != HitResult.Type.MISS) {
                n += o[0] == 0 ? 2 : 1;
            }
        }
        return n;
    }

    private static Vec3[] enquadra(Duel d, float partial, float q, double em) {
        int me = d.lado() < 0 ? -1 : 1, w = d.quem * me;
        float I = d.I, S = Mth.clamp(d.longe / 30, .62f, 1.4f), B = d.size, s = w < 0 ? -1 : 1, f;
        // an ult is thicker: the eye stays out of it
        double L = d.classes > 2 ? 1.4 : 1;
        Quadro k = new Quadro((d.boom != null && d.quem != 0 ? d.way.scale(s) : d.reto().scale(me)), d.espelho);
        Vec3 eu = d.pes(me > 0, partial), ele = d.pes(me < 0, partial), p = d.ponto(partial), perde = d.perdedor(partial);
        double y0 = d.torto() ? p.y - 2 : Math.min(eu.y, ele.y);
        Vec3 pc = new Vec3(p.x, y0, p.z);
        // with a ball in it, or one of them up in the air, the eye goes up to where the point is
        boolean alto = d.bolaA > 0 || d.bolaB > 0 || Math.abs(p.y - y0 - 1.6) > 2;
        double py = p.y - y0;
        Vec3 P, Q;
        switch (d.plano) {
            case ENCONTRO -> {
                float u = eo((q - .55f) / .5f, 3);
                P = k.em(pc, -mx(10, 16.5f, u) * S, mx(.8f, 2.1f, u), -mx(2.4f, 3.5f, u) * S);
                Q = k.em(pc, 0, ve(mx(2, 2.6f, u), py, alto ? .6 : 0), 0);
                f = mx(56, 66, u);
            }
            case OMBRO -> {
                double z = p.subtract(eu).dot(k.z);
                P = k.em(eu, -3, 2.7, -5.2 - .5 * I);
                Q = k.em(eu, .6, ve(1.5, p.y - eu.y, alto ? .55 : 0), mx(11, (float) z, .55f));
                f = 60;
            }
            case LADO -> {
                Vec3 m = eu.lerp(ele, .5);
                m = new Vec3(m.x, y0, m.z);
                double z = p.subtract(m).dot(k.z);
                P = k.em(m, (-16.5 + .4 * q) * S, 1.2 + .3 * q, (-5 + 1.7 * q) * S);
                Q = k.em(m, 0, ve(2.9, py, alto ? .5 : 0), z * .45);
                f = 72;
            }
            case PERTO -> {
                double a = -2.35 + .22 * q;
                P = k.em(pc, Math.sin(a) * 15.5 * S, 1 + .3 * q, Math.cos(a) * 15.5 * S);
                Q = p.add(0, 1.3, 0);
                f = 60;
            }
            case FIO_A -> {
                P = k.em(eu, -4.2, .75, -3.6 + .1 * q);
                Q = k.em(eu, .4, ve(1.9, p.y - eu.y, alto ? .5 : 0), mx(2, (float) p.subtract(eu).dot(k.z), .7f));
                f = 64;
            }
            case FIO_B -> {
                P = k.em(ele, -4.4, .75, 3.8 - .1 * q);
                Q = k.em(ele, .4, ve(1.9, p.y - ele.y, alto ? .5 : 0), mx(-2, (float) p.subtract(ele).dot(k.z), .7f));
                f = 64;
            }
            case APERTO -> {
                Vec3 alvo = perde == null ? pc : perde;
                P = k.em(pc, (-6.2 + q) * L, 1.4 * L, -s * 4.5 * L);
                Q = new Vec3(mx((float) (alvo.x - p.x), 0, .5f) + p.x, y0 + ve(1.6, py, alto ? .8 : .5), mx((float) (alvo.z - p.z), 0, .5f) + p.z);
                f = mx(58, 46, su(q / .6f));
            }
            case CORRE -> {
                P = k.em(pc, -7.5 * L, 2.3 * L + (alto ? py * .5 : 0), -s * 7 * L);
                Q = k.em(pc, 0, ve(1.8, py, alto ? .6 : 0), s * 3);
                f = 78;
            }
            case ARRASTO -> {
                Vec3 c = perde == null ? pc : perde;
                P = k.em(c, (-7 + .3 * q) * L, (1.5 + .4 * q) * L, s * (1.6 - 3.4 * q));
                Q = k.em(c, .4, 1.6, s * 2);
                f = 74;
            }
            case ROSTO -> {
                Vec3 c = perde == null ? pc : perde;
                P = k.em(c, -1.5 + .25 * q, 1.75 - .05 * q, -s * (2.9 - .55 * q));
                Q = k.em(c, .05, 1.42, 0);
                f = 46;
            }
            case SILHUETA -> {
                Vec3 c = perde == null ? pc : perde;
                P = k.em(c, -1.35 + .3 * q, .75 + .08 * q, s * (3.7 - .28 * q));
                Q = k.em(c, .15, 1.15, -s);
                f = 60;
            }
            case PERDEDOR -> {
                Vec3 c = perde == null ? pc : perde;
                P = k.em(c, -3 + .25 * q, 1 + .12 * q, -s * (3.3 - .15 * q));
                Q = k.em(c, .3, .75, s * .3);
                f = 58;
            }
            case EXPLODE -> {
                Vec3 c = d.boom == null ? pc : new Vec3(d.boom.x, d.chaoBoom ? d.ground : d.boom.y - 1, d.boom.z);
                float u = eo(q / 2.4f, 2);
                P = k.em(c, -B * (1.5 + .75 * u), 1 + 4.2 * u, -s * B * (1.05 + .3 * u));
                Q = k.em(c, B * .1, B * (.80 - .22 * u), s * B * .12);
                f = 76 - 6 * u;
            }
            default -> {
                Vec3 c = w > 0 ? eu : ele;
                float u = su(q / 3.5f);
                if (w == 0 || d.falls(w * me > 0 ? 0 : 1)) {
                    P = k.em(pc, -24 * S, 9 + .4 * q, -15 * S);
                    Q = pc.add(0, 1, 0);
                    f = 60;
                } else {
                    P = k.em(c, -1.9 - .5 * u, 1.1 + 1.7 * u, -s * (3.1 + 1.2 * u));
                    Q = k.em(c, 1, 1.7, s * 14);
                    f = 56;
                }
            }
        }
        d.vFov = f;
        return new Vec3[] {P.add(0, d.sobe, 0), Q};
    }

    private static double ve(double a, double b, double k) {
        return a + (b - a) * k;
    }

    // Never inside a wall nor under the ground: pulled in to the first block between what it looks at and the shot.
    private static Vec3 fora(Minecraft mc, Vec3 olha, Vec3 pos) {
        Vec3 sobe = pos.add(0, 2.5, 0);
        var baixo = mc.level.clip(new ClipContext(sobe, pos.add(0, -.45, 0), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
        if (baixo.getType() != HitResult.Type.MISS && !baixo.isInside()) {
            pos = new Vec3(pos.x, baixo.getLocation().y + .45, pos.z);
        }
        var hit = mc.level.clip(new ClipContext(olha, pos, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != HitResult.Type.MISS && !hit.isInside()) {
            Vec3 back = pos.subtract(olha);
            double l = back.length(), ate = hit.getLocation().distanceTo(olha) - .4;
            if (ate > 1.5) {
                return olha.add(back.scale(ate / l));
            }
        }
        return pos;
    }

    // ---------- the board (only on the screen of the two) ----------

    public static void renderGui(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        Duel d = null;
        for (Duel o : DUELS.values()) {
            if (o.meu() && o.fase >= 0 && !o.solto) {
                d = o;
            }
        }
        double[] ki = KI.get(mc.player.getId());
        if (d == null) {
            if (ki != null && mc.player.isAlive()) {
                LutaArte.clashAviso(g, tr("ki", segundos(ki)));
            }
            return;
        }
        float partial = delta.getGameTimeDeltaPartialTick(false), q = d.q(partial);
        if (d.fase == Clash.DESINT && d.camera && q > T_DES - .4f) {
            // the light takes the whole screen before the last hit
            float a = .95f * su((q - T_DES + .4f) / .36f) * (FxConfig.on(FxConfig.IMPACT_FRAMES) ? 1 : .35f);
            g.fill(0, 0, g.guiWidth(), g.guiHeight(), (int) (a * 255) << 24 | 0xFFFAF0);
        }
        int me = d.lado() < 0 ? 1 : 0, ou = 1 - me;
        float x = d.x * (me == 0 ? 1 : -1);
        String aviso = "";
        if (d.fase == Clash.DISPUTA) {
            String tecla = Keybinds.lastAbility().getTranslatedKeyMessage().getString().toUpperCase(java.util.Locale.ROOT);
            LutaArte.clash(g, new LutaArte.Clash(d.nome(me), d.golpe(me), d.forca[me], me == 0 ? d.rgbA : d.rgbB, d.nome(ou), d.golpe(ou), d.forca[ou],
                    me == 0 ? d.rgbB : d.rgbA, x, 6 + 10 * d.I + 6 * (d.soco[0] + d.soco[1]), tecla, d.soco[me] > .45f, d.sh[me] >= 0 ? 1 : d.energia[me],
                    tr("aperta"), "Shift", tr("tudo"), su(q / .25f)));
            aviso = d.agora < d.avisoAte ? d.aviso
                    : d.forte == ou + 1 ? tr("aguenta", d.forca[ou] - d.forca[me], Math.round(100 * (1 - .6f * su(d.t / 5.2f))))
                    : d.t < 1.8f ? tr("press", tecla) : Math.abs(x) > .62f ? tr(x < 0 ? "engolindo" : "falta") : "";
        } else if (d.fase == Clash.FIM && d.quem != 0 && !d.fraco) {
            double[] dele = KI.get(d.quem > 0 ? d.bId : d.aId);
            if (dele != null) {
                aviso = d.quem == d.lado() ? tr("ki_dele", d.nome(ou), segundos(dele)) : tr("ki", segundos(dele));
            }
        }
        if (!aviso.isEmpty()) {
            LutaArte.clashAviso(g, aviso);
        }
    }

    private static int segundos(double[] ki) {
        return Mth.ceil(Math.min(ki[0] - now(), ki[1]) / 20);
    }
}
