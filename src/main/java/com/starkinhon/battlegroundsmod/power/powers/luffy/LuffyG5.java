// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.IntFunction;
import java.util.function.Supplier;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.BossOrder;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Caminho;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Estrela;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Foguete;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Punho;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Quica;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.network.PacketDistributor;

// Gear 5 as a form of its own (Stark 2026-12-29, the approved page forja/luffy-g5-kit): another move on every key. Z Dawn
// Pistol (the arm bends by itself to wherever the target is), X Dawn Kraken Gatling, C Dawn Cymbal, Shift+Z Dawn Rocket,
// Shift+X Star Gun, Shift+C Okaeshi. Each runs on its page's clock; the client draws it (client/fx/ult/G5Cena), here is only
// what happens. His rule for it not to be a machine gun: a long recharge on each key. (The 2 seconds
// between one skill and any other are gone for players: his call, 2026-12-29.)
public final class LuffyG5 {
    public static final int Z = 0, X = 1, C = 2, SZ = 3, SX = 4, SC = 5;
    // the Giant's: the transformation, the end of it, and his own four keys (Gigante)
    // (the V: only the Giant asks for these two; the Gear 5's own V is the Kaminari)
    public static final int V = 12, SV = 13;
    public static final int GB = 6, GFIM = 7, GZ = 8, GC = 9, GV = 10, GSV = 11;
    // the Joy Boy boss beaten the first time (VindaLua)
    public static final int GLUA = 14;
    // what a move tells its scene (LUFFY_G5_MARCA)
    public static final int BATE = 0, PERDE = 1, PARA = 2, LUGAR = 3, DENOVO = 4, JOGA = 5, SOLTA = 6, PAREDE = 7;
    // the moon: whose view goes up to it, and from where; and he is not coming down after all
    public static final int LUA = 8, FICOU = 9;
    // + which tentacle, + 100 when it slaps a shot away
    public static final int TENTACULO = 10;
    private static final int[] SLOT = {0, 1, 2, PowerData.SLOT_SHIFT, PowerData.SLOT_SHIFT + 1, PowerData.SLOT_SHIFT + 2, -1, -1, 0, 2, PowerData.SLOT_ULT, PowerData.SLOT_SHIFT_ULT};
    // The old Gear 5 had 18 s on each of its three keys. There are six now, so each one waits longer.
    private static final int[] RECARGA = {480, 520, 520, 520, 560, 440, 0, 0, 100, 120, 0, 0, 0, 0, 0};
    // bots and bosses only: ticks between one move and the next
    private static final int ESPERA = 40;
    private static final String PLANO = "g5:";
    // bots and bosses have no key recharge here: when they may use the next one
    private static final Map<LivingEntity, Long> ESPERAM = new WeakHashMap<>();

    private LuffyG5() {
    }

    // ---------- the keys ----------

    public static boolean sz(LivingEntity caster, ServerLevel level) {
        return usa(caster, level, SZ);
    }

    public static boolean sx(LivingEntity caster, ServerLevel level) {
        return usa(caster, level, SX);
    }

    public static boolean sc(LivingEntity caster, ServerLevel level) {
        return usa(caster, level, SC);
    }

    // Shift+V: only the Giant has one
    public static boolean sv(LivingEntity caster, ServerLevel level) {
        if (!Gigante.is(caster)) {
            SubCommon.warn(caster, "luffy.so_gigante");
            return false;
        }
        return Gigante.usa(caster, level, SV);
    }

    static boolean usa(LivingEntity caster, ServerLevel level, int golpe) {
        if (!Luffy.g5(caster)) {
            return false;
        }
        if (Gigante.is(caster)) {
            return Gigante.usa(caster, level, golpe);
        }
        if (!pode(caster, level)) {
            return false;
        }
        if (!(caster instanceof Player)) {
            // The Joy Boy boss says which one he wants (JoyBoyTactics). Whoever has no plan only knows three keys: the Rocket
            // and the Star Gun come out of them now and then, the Okaeshi never (it needs a blow to answer).
            int quer = pedido(caster);
            golpe = quer >= Z && quer <= SC ? quer : golpe < C && level.random.nextFloat() < .45f ? golpe + SZ : golpe;
        }
        LuffyMoves.haki(caster, 2);
        Golpe g = new Golpe(caster, level, golpe);
        switch (golpe) {
            case Z -> pistol(g);
            case X -> kraken(g);
            case C -> cymbal(g);
            case SZ -> rocket(g);
            case SX -> star(g);
            default -> okaeshi(g);
        }
        return true;
    }

    // The order for one of these moves, whatever the key it goes off with.
    public static BossOrder.Order ordem(int golpe) {
        return new BossOrder.Order(false, 0, PLANO + golpe, false);
    }

    static int pedido(LivingEntity caster) {
        BossOrder.Order o = BossOrder.take(caster);
        return o == null || o.plan() == null || !o.plan().startsWith(PLANO) ? -1 : Integer.parseInt(o.plan().substring(PLANO.length()));
    }

    // Bosses: the last move and the wait after it are over.
    public static boolean pode(LivingEntity caster, ServerLevel level) {
        Long ate = ESPERAM.get(caster);
        return ate == null || ate <= level.getGameTime();
    }

    // A player only waits for the move itself (busy) and each key's own recharge. Who has no recharge, a bot or a boss, still
    // stops 2 seconds after each one (ticks = what is left of it).
    static void espera(LivingEntity caster, ServerLevel level, int ticks) {
        if (!(caster instanceof Player)) {
            ESPERAM.put(caster, level.getGameTime() + ticks + ESPERA);
        }
    }

    // ---------- one move going on ----------

    static final class Golpe {
        final LivingEntity caster;
        final ServerLevel level;
        final int qual;
        final Vec3 pes;
        final SubCommon.Guard guard;
        LivingEntity alvo;
        private Runnable solta = () -> {
        };
        private boolean livre;

        Golpe(LivingEntity caster, ServerLevel level, int qual) {
            this.caster = caster;
            this.level = level;
            this.qual = qual;
            pes = caster.position();
            guard = SubCommon.guard(caster);
        }

        // It starts: everyone sees it, he is held for the move (at most "ate" ticks) and the keys wait.
        void vai(Vec3 dir, float variante, int ate) {
            vai(dir, variante, ate, ate);
        }

        // dura = how long it usually takes, for the keys' wait
        void vai(Vec3 dir, float variante, int ate, int dura) {
            vai(dir, variante, ate, dura, null);
        }

        // onde = where he is on each tick, for a move that carries him (his own client flies him there: G5Cena.onPlayerTick)
        void vai(Vec3 dir, float variante, int ate, int dura, IntFunction<Vec3> onde) {
            SubNet.send(level, SubNet.LUFFY_G5_VAI, caster.getId(), pes, dir, qual, alvo == null ? -1 : alvo.getId(), variante);
            solta = onde == null ? Freeze.holdLookFree(caster, ate) : Freeze.holdDriven(caster, ate, onde, 40);
            SubCommon.busy(caster, ate);
            espera(dura);
            if (caster instanceof Player && RECARGA[qual] > 0) {
                DbCommon.cooldown(caster, SLOT[qual], RECARGA[qual]);
            }
        }

        private void espera(int ticks) {
            LuffyG5.espera(caster, level, ticks);
        }

        // from now on the move carries him
        void leva(int ticks, IntFunction<Vec3> onde) {
            solta.run();
            solta = Freeze.holdDriven(caster, ticks, onde, 40);
        }

        // he can move again
        void livra() {
            if (!livre) {
                livre = true;
                espera(0);
                solta.run();
                caster.getData(ModAttachments.POWER).busyTicks = 0;
            }
        }

        // cut short: dead, out of the power, stunned out of it
        boolean quebrou() {
            if (!guard.broken()) {
                return false;
            }
            solta.run();
            SubNet.send(level, SubNet.LUFFY_G5_CORTA, caster.getId(), caster.position(), Vec3.ZERO, qual, 0, 0);
            return true;
        }

        // past the point where a stun stops him: only death does
        boolean morreu() {
            return (!caster.isAlive() || caster.isRemoved()) && quebrou();
        }

        void rastro(int i, V3 p, V3 d) {
            SubNet.send(level, SubNet.LUFFY_G5_RASTRO, caster.getId(), p.mc(), d.mc(), i, 0, 0);
        }

        void marca(int que, double n, double ticks, V3 p, V3 d) {
            SubNet.send(level, SubNet.LUFFY_G5_MARCA, caster.getId(), p.mc(), d.mc(), que, (float) n, (float) ticks);
        }

        void som(Vec3 at, Supplier<SoundEvent> s, float vol) {
            MoveSound.loose(level, at, s, vol, 1);
        }

        boolean vivo(LivingEntity e) {
            return e != null && e.isAlive() && !e.isRemoved() && e.level() == level;
        }
    }

    // The blow lands: the hurt, the stun, a moment stopped on the fist.
    static void acerta(Golpe g, LivingEntity e, float dano, int stun, int para) {
        LuffyMoves.hit(g.caster, e, dano, stun);
        if (para > 0) {
            Freeze.hold(e, para);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(e, new ModPayloads.Hitstop(e.getId(), para));
        }
    }

    private static Vec3 meio(LivingEntity e) {
        return e.position().add(0, e.getBbHeight() * .75, 0);
    }

    private static Vec3 ate(LivingEntity caster, Vec3 p) {
        Vec3 d = p.subtract(caster.position());
        d = new Vec3(d.x, 0, d.z);
        return d.lengthSqr() < 1.0E-4 ? SubCommon.flat(caster.getLookAngle()) : d.normalize();
    }

    // ---------- Z: Dawn Pistol ----------

    // A dash: further in one tick than anybody runs.
    private static final double DASH = 1.05;

    private static void pistol(Golpe g) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        g.alvo = LuffyMoves.front(caster, 30);
        Vec3 look = caster.getLookAngle();
        Vec3 frente = g.alvo != null ? ate(caster, g.alvo.position()) : SubCommon.flat(look);
        g.vai(g.alvo != null ? frente : look, 0, 60);
        MoveSound.own(level, Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA);
        Caminho c = new Caminho(level);
        double yaw = Math.atan2(frente.x, frente.z);
        V3 ini = new V3(-.36, 1.38, .8).giraY(yaw).add(V3.of(g.pes));
        Punho[] f = {null};
        Vec3[] antes = {null};
        int[] fim = {-1, 0};
        Tasks.add(age -> {
            if (g.quebrou()) {
                return true;
            }
            boolean ha = g.vivo(g.alvo);
            if (age == 2) {
                MoveSound.own(level, Luffy.body(caster), ModSounds.LUFFY_BAJRANG_SOLTA);
            }
            if (age == 9) {
                g.som(Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA, .6f);
            }
            if (age == 5) {
                V3 d = ha ? V3.of(meio(g.alvo)).sub(ini) : V3.of(look);
                f[0] = new Punho(c, ini, d);
                g.rastro(6, f[0].p, f[0].d);
            }
            if (age >= 6 && fim[0] < 0) {
                // one tick ahead of the clock, so the scene always has where it is going
                Punho p = f[0];
                Vec3 alvo = ha ? g.alvo.position() : null;
                double fugiu = alvo != null && antes[0] != null ? alvo.distanceTo(antes[0]) : 0;
                antes[0] = alvo;
                if (fugiu > DASH && p.perde < 0 && p.p.dist(V3.of(alvo)) < 7 + fugiu) {
                    p.perde = p.passos();
                    g.marca(PERDE, 1, age, p.p, p.d);
                }
                boolean tinha = p.perde >= 0;
                V3 m = ha ? V3.of(meio(g.alvo)) : null;
                LivingEntity pego = null;
                for (int i = 0; i < Punho.PASSOS && !p.acabou; i++) {
                    p.passo(m, 22);
                    if (m == null && p.perde < 0) {
                        List<LivingEntity> l = Combat.inRadius(level, p.p.mc(), .9, caster);
                        if (!l.isEmpty()) {
                            pego = l.get(0);
                            p.bate = p.passos();
                            p.acabou = true;
                        }
                    }
                }
                double agora = 6 + p.passos() / (double) Punho.PASSOS;
                if (p.perde >= 0 && !tinha) {
                    g.marca(PERDE, 0, 6 + p.perde / (double) Punho.PASSOS, p.p, p.d);
                }
                if (!p.acabou) {
                    g.rastro(age + 1, p.p, p.d);
                } else {
                    fim[0] = age;
                    boolean bateu = p.bate >= 0;
                    if (pego != null) {
                        g.alvo = pego;
                    }
                    double larga = agora + (bateu ? 2.6 : 6.8), reco = larga + 20 * G5Conta.cl(p.comp / 95, .2, .42);
                    fim[1] = (int) Math.ceil(reco);
                    g.marca(bateu ? BATE : PARA, bateu ? g.alvo.getId() : -1, agora, p.p, p.d);
                    if (bateu) {
                        g.som(p.p.mc(), ModSounds.LUFFY_BAJRANG_ACERTA, 1);
                        LivingEntity e = g.alvo;
                        Vec3 dir = SubCommon.flat(p.d.mc());
                        acerta(g, e, 72f, 36, 4);
                        LuffyMoves.rubber(caster, level, e.position(), .8);
                        Tasks.later(4, () -> {
                            if (e.isAlive()) {
                                LuffyMoves.launch(level, caster, e, dir.scale(1.25).add(0, .55, 0));
                            }
                        });
                    } else {
                        g.som(p.p.mc(), ModSounds.LUFFY_GEAR_DESCE, .8f);
                        Tasks.later(8, () -> g.som(Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA, .6f));
                    }
                }
            }
            if (fim[0] >= 0 && age >= fim[1]) {
                g.livra();
                return true;
            }
            return false;
        });
    }

    // ---------- X: Dawn Kraken Gatling ----------

    // the page's blows: which tentacle, whether it looks behind him first, and when (seconds since they burst out)
    private static final double[][] BATES = {{0, 0, 0}, {4, 0, .10}, {6, 1, .16}, {1, 0, .21}, {5, 0, .33}, {7, 1, .40}, {0, 0, .45}, {4, 0, .57}, {6, 1, .63}, {1, 0, .70},
            {5, 0, .78}, {7, 1, .84}, {0, 0, .90}, {4, 0, 1.02}, {6, 1, 1.07}, {1, 0, 1.13}, {5, 0, 1.20}, {7, 1, 1.25}};
    private static final double KRAKEN_SAI = 5.2, KRAKEN_VARRE = 36.4, KRAKEN_ALCANCE = 9, KRAKEN_VOLTA = 7.2;

    private static void kraken(Golpe g) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        g.alvo = LuffyMoves.front(caster, KRAKEN_ALCANCE);
        Vec3 frente = g.alvo != null ? ate(caster, g.alvo.position()) : SubCommon.flat(caster.getLookAngle());
        g.vai(frente, 0, 48);
        MoveSound.own(level, Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA);
        int[] som = {0};
        Map<LivingEntity, Float> deve = new java.util.LinkedHashMap<>();
        java.util.Set<LivingEntity> apanhou = new java.util.HashSet<>();
        int gira = 34, varre = (int) Math.round(KRAKEN_VARRE);
        Tasks.add(age -> {
            if (g.quebrou()) {
                MoveSound.release(level, som[0]);
                return true;
            }
            Vec3 c = caster.position().add(0, 1.3, 0);
            if (age == 6) {
                som[0] = MoveSound.held(level, c, ModSounds.LUFFY_GATLING_NIKA, 1);
            }
            // each blow picks who it goes for a moment before it lands, so the arm has time to stretch
            for (int i = 0; i < BATES.length; i++) {
                double t = KRAKEN_SAI + 2 + BATES[i][2] * 20;
                if (age != (int) Math.round(t) - 3) {
                    continue;
                }
                boolean tras = BATES[i][1] > 0;
                LivingEntity e = escolhe(g, frente, tras, i);
                Vec3 p = e != null ? Combat.center(e) : c.add(frente.scale(tras ? -5 : 5.5)).add(frente.yRot((i % 5 - 2) * .35f).scale(.8)).add(0, (i % 3) * .4 - .4, 0);
                g.marca(TENTACULO + (int) BATES[i][0], e == null ? -1 : e.getId(), t, V3.of(p), V3.of(p.subtract(c).normalize()));
                if (e == null) {
                    continue;
                }
                Tasks.later(3, () -> {
                    if (g.guard.broken() || !e.isAlive()) {
                        return;
                    }
                    deve.merge(e, 2.4f, Float::sum);
                    apanhou.add(e);
                    int agora = (int) Math.round(t);
                    // the last blows let go of them in time to jump over the sweep
                    Stun.apply(e, Math.max(1, Math.min(8, gira - 2 - agora)));
                    e.setDeltaMovement(ate(caster, e.position()).scale(.03).add(0, Math.min(0, e.getDeltaMovement().y), 0));
                    e.hurtMarked = true;
                });
            }
            if (age >= 6 && age < gira) {
                rebate(g, c, age);
            }
            // the small blows are paid every 4 ticks (as the Gatling's: a tier's shield eats them one by one)
            if (age % 4 == 3 || age == varre) {
                deve.forEach((e, d) -> {
                    if (e.isAlive()) {
                        LuffyMoves.hit(caster, e, d, 0);
                    }
                });
                deve.clear();
            }
            if (age == gira) {
                MoveSound.release(level, som[0]);
                g.som(c, ModSounds.LUFFY_PALMA_SOLTA, .7f);
            }
            if (age == varre) {
                g.som(c, ModSounds.LUFFY_GATLING_NIKA_FIM, 1);
                LuffyMoves.rubber(caster, level, caster.position(), 1);
                for (LivingEntity e : Combat.inRadius(level, c, KRAKEN_VOLTA + 1, caster)) {
                    Vec3 d = ate(caster, e.position());
                    // low: who is off the ground lets it pass under
                    if (Math.hypot(e.getX() - c.x, e.getZ() - c.z) > KRAKEN_VOLTA || e.getY() > caster.getY() + .9 || e.getY() + e.getBbHeight() < caster.getY() + .3) {
                        continue;
                    }
                    g.marca(BATE, e.getId(), KRAKEN_VARRE, V3.of(e.position()), V3.of(d));
                    acerta(g, e, 40f, 36, 2);
                    Vec3 vai = d.add(d.yRot((float) (Math.PI / 2)).scale(.32)).normalize();
                    Tasks.later(2, () -> {
                        if (e.isAlive()) {
                            LuffyMoves.launch(level, caster, e, vai.scale(1.3).add(0, .5, 0));
                        }
                    });
                }
            }
            if (age == 46) {
                g.som(c, ModSounds.LUFFY_BATE_MOLA, .7f);
                g.livra();
                return true;
            }
            return false;
        });
    }

    // Whoever is on that side of him; nobody there, the other side. They take turns.
    private static LivingEntity escolhe(Golpe g, Vec3 frente, boolean tras, int vez) {
        List<LivingEntity> la = new java.util.ArrayList<>(), ca = new java.util.ArrayList<>();
        for (LivingEntity e : Combat.inRadius(g.level, g.caster.position().add(0, 1.3, 0), KRAKEN_ALCANCE, g.caster)) {
            boolean atras = e.position().subtract(g.caster.position()).dot(frente) < 0;
            (atras == tras ? la : ca).add(e);
        }
        List<LivingEntity> l = la.isEmpty() ? ca : la;
        return l.isEmpty() ? null : l.get(vez % l.size());
    }

    // A shot that comes near is slapped back where it came from.
    private static void rebate(Golpe g, Vec3 c, int age) {
        for (Projectile p : g.level.getEntitiesOfClass(Projectile.class, new AABB(c, c).inflate(6))) {
            Vec3 v = p.getDeltaMovement(), ate = c.subtract(p.position());
            if (p.getOwner() == g.caster || p.getPersistentData().getBoolean("luffy_g5") || v.dot(ate) <= 0 || ate.length() - v.length() * 2 > 3.4) {
                continue;
            }
            p.getPersistentData().putBoolean("luffy_g5", true);
            Vec3 onde = p.position().add(v.length() * 2 > ate.length() ? ate.scale(.4) : v.scale(1.5));
            Vec3 volta = v.scale(-1).normalize().add(0, .12, 0).normalize();
            g.marca(TENTACULO + 100 + (age % 2 == 0 ? 3 : 2), p.getId(), age + 1.5, V3.of(onde), V3.of(volta));
            g.som(onde, ModSounds.LUFFY_BATE_MOLA, .7f);
            // sent back in the act: at two ticks away an arrow would already be in him
            p.setPos(onde);
            p.setDeltaMovement(volta.scale(Math.max(1, v.length() * 1.25)));
            p.hurtMarked = true;
            p.setOwner(g.caster);
        }
    }

    // ---------- C: Dawn Cymbal ----------

    private static final double PRATO_VEL = 2.2, PRATO_LONGE = 48;
    // how far it reaches somebody, and how much the palms may shift on each tick while they close
    private static final double PALMA_LONGE = 25, PALMA_SEGUE = .5;
    private static final int POSTO = 7, FECHA = 13, NO_DEDO = 29, ESPERA_C = 30;
    // who has somebody flattened on his finger, and the key that did it
    private static final Map<LivingEntity, Prato> PRATOS = new WeakHashMap<>();

    private static final class Prato {
        int slot = -1;
        boolean pronto, denovo;
    }

    // PowerLogic.tryUse: the key that started it is the one that throws the disc.
    public static void bind(LivingEntity caster, int slot) {
        Prato p = PRATOS.get(caster);
        if (p != null && p.slot < 0) {
            p.slot = slot;
        }
    }

    // PowerLogic.tryUse, before anything else: the same key again.
    public static boolean press(LivingEntity caster, int slot) {
        Prato p = PRATOS.get(caster);
        if (p == null || p.slot >= 0 && p.slot != slot) {
            return false;
        }
        p.denovo |= p.pronto;
        return true;
    }

    // Is this key waiting for its second press (PressAgain)?
    public static boolean frisbee(LivingEntity caster) {
        Prato p = PRATOS.get(caster);
        return p != null && p.pronto && !p.denovo;
    }

    private static void cymbal(Golpe g) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        g.alvo = LuffyMoves.front(caster, PALMA_LONGE);
        Vec3 frente = g.alvo != null ? ate(caster, g.alvo.position()) : SubCommon.flat(caster.getLookAngle());
        g.vai(frente, 0, 110, 40);
        Prato prato = new Prato();
        PRATOS.put(caster, prato);
        Vec3[] onde = {SubCommon.ground(level, g.pes.add(frente.scale(9)))};
        LivingEntity[] disco = {null};
        Runnable[] larga = {null};
        // where the disc is, for whoever is in it
        Vec3[] centro = {null};
        int[] joga = {-1};
        // where the target was a tick ago; null once it got away
        Vec3[] antes = {null};
        Tasks.add(age -> {
            if (joga[0] < 0 && g.quebrou()) {
                PRATOS.remove(caster, prato);
                if (larga[0] != null) {
                    larga[0].run();
                }
                return true;
            }
            if (age == 2) {
                g.som(Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA, .7f);
            }
            if (age == POSTO) {
                if (g.vivo(g.alvo) && g.alvo.position().distanceTo(caster.position()) < PALMA_LONGE + 4) {
                    onde[0] = antes[0] = g.alvo.position();
                }
                g.marca(LUGAR, 0, 7.2, V3.of(onde[0]), V3.of(frente));
            }
            if (age > POSTO && age < FECHA && antes[0] != null) {
                // while they close they still go after it, slower than a dash: that is the way out
                Vec3 p = g.vivo(g.alvo) ? g.alvo.position() : null;
                if (p == null || p.distanceTo(antes[0]) > DASH) {
                    antes[0] = null;
                } else {
                    antes[0] = p;
                    Vec3 falta = p.subtract(onde[0]);
                    double l = falta.length();
                    if (l > .01) {
                        onde[0] = onde[0].add(falta.scale(Math.min(1, PALMA_SEGUE / l)));
                        g.marca(LUGAR, 1, age, V3.of(onde[0]), V3.of(frente));
                    }
                }
            }
            if (age == 10) {
                g.som(onde[0], ModSounds.LUFFY_PALMA_SOLTA, .8f);
            }
            if (age == FECHA) {
                Vec3 eixo = ate(caster, onde[0]), lado = new Vec3(eixo.z, 0, -eixo.x);
                LivingEntity melhor = null;
                double perto = 99;
                for (LivingEntity e : Combat.inRadius(level, onde[0].add(0, 1.5, 0), 5.5, caster)) {
                    Vec3 d = e.position().subtract(onde[0]);
                    double folga = e.getBbWidth() * .5;
                    if (Math.abs(d.dot(lado)) > 4.8 + folga || Math.abs(d.dot(eixo)) > 1.6 + folga || d.y > 3.6 || d.y + e.getBbHeight() < -.2) {
                        continue;
                    }
                    Defense.breakGuard(e, caster);
                    acerta(g, e, 46f, 36, 0);
                    double q = e == g.alvo ? -1 : d.lengthSqr();
                    if (e.isAlive() && e.getBbHeight() < 3.2 && e.getBbWidth() < 1.8 && q < perto) {
                        perto = q;
                        melhor = e;
                    }
                }
                for (LivingEntity e : Combat.inRadius(level, onde[0].add(0, 1.5, 0), 5.5, caster)) {
                    if (e != melhor && Stun.is(e)) {
                        LuffyMoves.launch(level, caster, e, e.position().subtract(onde[0]).multiply(1, 0, 1).normalize().scale(.6).add(0, .6, 0));
                    }
                }
                g.som(onde[0], ModSounds.LUFFY_PALMA_ACERTA, 1);
                LuffyMoves.rubber(caster, level, onde[0], 1);
                g.marca(melhor == null ? PERDE : BATE, melhor == null ? -1 : melhor.getId(), 12.8, V3.of(onde[0]), V3.of(eixo));
                if (melhor == null) {
                    PRATOS.remove(caster, prato);
                    Tasks.later(8, g::livra);
                    return true;
                }
                LivingEntity e = disco[0] = melhor;
                double meio = e.getBbHeight() * .5;
                centro[0] = onde[0].add(0, 1.75, 0);
                larga[0] = Freeze.hold(e, 160, a -> centro[0].add(0, -meio, 0));
                Stun.apply(e, 60);
            }
            if (disco[0] == null) {
                return false;
            }
            if (!g.vivo(disco[0])) {
                // it died in there
                PRATOS.remove(caster, prato);
                larga[0].run();
                g.marca(SOLTA, 1, age, V3.of(centro[0]), V3.of(frente));
                g.livra();
                return true;
            }
            if (joga[0] < 0) {
                Vec3 dedo = caster.position().add(new Vec3(-.8, 0, .3).yRot((float) Math.atan2(frente.x, frente.z))).add(0, 2.65, 0);
                double k = G5Conta.su((age - 26) / 3.0);
                centro[0] = onde[0].add(0, 1.75, 0).lerp(dedo, k).add(0, 1.5 * Math.sin(k * Math.PI), 0);
                if (age == 22) {
                    g.som(onde[0], ModSounds.LUFFY_BATE_MOLA, .8f);
                    prato.pronto = true;
                }
                if (!(caster instanceof Player) && age == NO_DEDO + 8) {
                    prato.denovo = true;
                }
                if (prato.denovo && age >= NO_DEDO + 1) {
                    prato.pronto = false;
                    joga[0] = age + 4;
                    g.marca(DENOVO, 0, age, V3.of(centro[0]), V3.of(frente));
                    Stun.apply(disco[0], 60);
                } else if (age >= NO_DEDO + ESPERA_C) {
                    // he didn't throw: it pops open by itself
                    PRATOS.remove(caster, prato);
                    Vec3 chao = SubCommon.ground(level, caster.position().add(frente.scale(2.2)));
                    solta(g, disco[0], larga[0], chao, age);
                    g.livra();
                    return true;
                }
                return false;
            }
            if (age == joga[0] - 1) {
                g.som(Luffy.body(caster), ModSounds.LUFFY_JET_SOLTA, .8f);
            }
            if (age == joga[0]) {
                PRATOS.remove(caster, prato);
                voa(g, disco[0], larga[0], centro, age);
                Tasks.later(6, g::livra);
                return true;
            }
            return false;
        });
    }

    // The flattened one comes back: on their feet, dizzy.
    private static void solta(Golpe g, LivingEntity e, Runnable larga, Vec3 chao, double quando) {
        g.marca(SOLTA, 0, quando, V3.of(chao), V3.of(SubCommon.flat(g.caster.getLookAngle())));
        larga.run();
        g.som(chao, ModSounds.LUFFY_FUSEN_DEVOLVE, .8f);
        if (e.isAlive()) {
            Freeze.place(e, chao, e.getYRot(), 0);
            e.setDeltaMovement(Vec3.ZERO);
            e.resetFallDistance();
            Stun.apply(e, 16);
        }
    }

    // The frisbee: it slices thin walls and sticks in the first thick thing.
    private static void voa(Golpe g, LivingEntity e, Runnable larga, Vec3[] centro, int age0) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        Vec3 olho = caster.getEyePosition(), look = caster.getLookAngle(), chato = SubCommon.flat(look);
        Vec3 de = caster.position().add(new Vec3(-.5, 1.55, 1.3).yRot((float) Math.atan2(chato.x, chato.z)));
        Vec3 dir = Combat.raycastPoint(caster, PRATO_LONGE).subtract(de);
        dir = dir.dot(look) < 3 ? look : dir.normalize();
        boolean quebra = BlockRules.canBreak(level);
        double longe = PRATO_LONGE, seguida = 0, total = 0;
        boolean fincou = false;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (double s = .25; s < PRATO_LONGE; s += .25) {
            Vec3 q = de.add(dir.scale(s));
            p.set(Mth.floor(q.x), Mth.floor(q.y), Mth.floor(q.z));
            BlockState st = level.getBlockState(p);
            boolean duro = !st.getCollisionShape(level, p).isEmpty();
            seguida = duro ? seguida + .25 : 0;
            total += duro ? .25 : 0;
            if (duro && (!quebra || BlockRules.keeps(st) || st.getDestroySpeed(level, p) < 0) || seguida > 2.4 || total > 9) {
                longe = Math.max(1, s - seguida - .1);
                fincou = true;
                break;
            }
        }
        Vec3 fim = de.add(dir.scale(longe)), vai = dir;
        double dist = longe, passos = dist / PRATO_VEL;
        boolean parede = fincou;
        g.marca(JOGA, parede ? dist : -dist, age0, V3.of(fim), V3.of(vai));
        java.util.Set<LivingEntity> passou = new java.util.HashSet<>(List.of(e));
        int chega = (int) Math.ceil(passos), abre = chega + 12;
        boolean[] cortou = {false};
        Tasks.addSystem(a -> {
            if (!g.vivo(e)) {
                larga.run();
                return true;
            }
            if (a <= chega) {
                double s0 = Math.min(dist, Math.max(0, a - 1) * PRATO_VEL), s1 = Math.min(dist, a * PRATO_VEL);
                Vec3 x = de.add(vai.scale(s0)), y = de.add(vai.scale(s1));
                centro[0] = y;
                if (quebra && fatia(level, x, y, vai) && !cortou[0]) {
                    cortou[0] = true;
                    g.som(y, ModSounds.LUFFY_JET_ACERTA, .8f);
                }
                for (LivingEntity o : Combat.alongLine(level, x, y, 1.5, caster)) {
                    if (passou.add(o)) {
                        acerta(g, o, 24f, 26, 1);
                        LuffyMoves.launch(level, caster, o, vai.multiply(1, 0, 1).normalize().scale(.9).add(0, .5, 0));
                    }
                }
            }
            if (a == chega) {
                if (parede) {
                    g.som(fim, ModSounds.LUFFY_BATE_FORTE, .9f);
                }
                Tasks.later(1, () -> g.som(fim, ModSounds.LUFFY_BATE_MOLA, .8f));
                LuffyMoves.hit(caster, e, 30f, 36);
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(e, new ModPayloads.Hitstop(e.getId(), 2));
                if (quebra && parede) {
                    BlocosVoando.crater(level, fim, 1.4, .5, 6);
                }
            }
            if (a >= abre) {
                Vec3 pe = fim.subtract(vai.multiply(1, 0, 1).normalize().scale(.9));
                Vec3 chao = SubCommon.ground(level, pe);
                // up a wall it falls from there; near the ground it is just put on it
                solta(g, e, larga, chao.y < pe.y - 3 ? pe.add(0, -1.2, 0) : chao, age0 + a);
                return true;
            }
            return false;
        });
    }

    // the slice it opens: as wide as the disc, one block high
    private static boolean fatia(ServerLevel level, Vec3 a, Vec3 b, Vec3 dir) {
        boolean sim = false;
        Vec3 lado = new Vec3(dir.z, 0, -dir.x).normalize();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (double s = 0; s <= 1; s += .2) {
            for (double l = -1.35; l <= 1.36; l += .45) {
                Vec3 q = a.lerp(b, s).add(lado.scale(l));
                p.set(Mth.floor(q.x), Mth.floor(q.y), Mth.floor(q.z));
                BlockState st = level.getBlockState(p);
                if (st.isAir() || BlockRules.dissolve(level, p, st) || BlockRules.keeps(st)
                        || st.getDestroySpeed(level, p) < 0) {
                    continue;
                }
                sim |= !st.getCollisionShape(level, p).isEmpty();
                Vec3 v = lado.scale(Math.signum(l) * (.15 + .25 * SubCommon.RANDOM.nextDouble())).add(dir.scale(.35 * SubCommon.RANDOM.nextDouble())).add(0, .15 + .3 * SubCommon.RANDOM.nextDouble(), 0);
                if (!(SubCommon.RANDOM.nextFloat() < .45f && BlocosVoando.tear(level, p.immutable(), st, v))) {
                    BlockRules.air(level, p);
                }
            }
        }
        return sim;
    }

    // ---------- Shift+Z: Dawn Rocket ----------

    private static final double FOGUETE_LONGE = 44, FOGUETE_SEM = 30;

    // His arms grab what is ahead on both sides, pull him back and shoot him. With the way open he bends towards the target;
    // with something in between he is a bullet: straight through all of it.
    private static void rocket(Golpe g) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        g.alvo = LuffyMoves.front(caster, FOGUETE_LONGE);
        Vec3 look = caster.getLookAngle();
        Vec3 frente = g.alvo != null ? ate(caster, g.alvo.position()) : SubCommon.flat(look);
        Caminho c = new Caminho(level);
        double tras = 0;
        for (double s = .5; s <= Foguete.TRAS + .6; s += .25) {
            Vec3 q = g.pes.subtract(frente.scale(s));
            if (c.duro(q.x, q.y + .3, q.z) || c.duro(q.x, q.y + 1.4, q.z)) {
                break;
            }
            tras = Math.min(Foguete.TRAS, Math.max(0, s - .6));
        }
        Foguete f = new Foguete(V3.of(g.pes), V3.of(frente), tras);
        g.vai(frente, (float) tras, 130, 44, age -> f.pes(age).mc());
        MoveSound.own(level, Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA);
        PowerData data = caster.getData(ModAttachments.POWER);
        boolean quebra = BlockRules.canBreak(level);
        Racha racha = new Racha(level);
        int[] som = {0}, paredes = {0};
        // the way is open; it is inside something; how far it had gone at the last wall
        boolean[] aberto = {true}, dentro = {false};
        double[] ultima = {-9};
        Vec3[] antes = {null};
        List<List<V3>> via = new java.util.ArrayList<>();
        java.util.Set<LivingEntity> passou = new java.util.HashSet<>();
        Tasks.add(age -> {
            data.noFallTicks = Math.max(data.noFallTicks, 60);
            if (age < Foguete.LANCA ? g.quebrou() : g.morreu()) {
                MoveSound.release(level, som[0]);
                return true;
            }
            if (age == Foguete.PEGA) {
                som[0] = MoveSound.held(level, Luffy.body(caster), ModSounds.LUFFY_FUSEN_ENCHE, .8f);
            }
            boolean ha = g.vivo(g.alvo) && g.alvo.position().distanceTo(g.pes) < FOGUETE_LONGE + 20;
            if (age == Foguete.LANCA - 1) {
                V3 p = f.inicio(), m = ha ? barriga(g.alvo) : null;
                V3 d = m != null ? m.clone().sub(p).norm() : V3.of(look).y(G5Conta.cl(look.y, -.05, .8)).norm();
                f.trilha.add(new Foguete.No(p, d));
                aberto[0] = livre(c, p.clone().add(0, .35, 0), m != null ? m.clone().add(0, .35, 0) : p.clone().mais(d, FOGUETE_SEM));
                g.rastro(Foguete.LANCA, p, d);
            }
            if (age == Foguete.LANCA) {
                MoveSound.release(level, som[0]);
                g.som(f.inicio().mc(), ModSounds.LUFFY_BATE_MOLA, 1);
                g.som(f.inicio().mc(), ModSounds.LUFFY_JET_SOLTA, .7f);
            }
            if (age >= Foguete.LANCA && f.chao == Foguete.NUNCA) {
                Vec3 alvo = ha ? g.alvo.position() : null;
                double fugiu = alvo != null && antes[0] != null ? alvo.distanceTo(antes[0]) : 0;
                antes[0] = alvo;
                boolean dash = fugiu > DASH && f.ultimo().p().dist(V3.of(alvo)) < 9 + fugiu, perdeu = dash;
                V3 m = ha ? barriga(g.alvo) : null, de = f.ultimo().p().clone();
                if (!quebra && m != null && !aberto[0] && (age - Foguete.LANCA) % 3 == 0) {
                    // nothing may be broken here: it goes round
                    via.clear();
                    List<V3> r = c.ve(de, m) ? null : c.rota(de, m);
                    if (r != null) {
                        via.add(r);
                    }
                }
                LivingEntity pego = null;
                for (int i = 0; i < Foguete.PASSOS && !perdeu && pego == null; i++) {
                    Foguete.No n = f.passo(via.isEmpty() ? m : c.mira(f.ultimo().p(), via.get(0)), via.isEmpty() ? 1 : 3);
                    V3 p = n.p();
                    // over the ground, never through it (a step lifts him)
                    if (c.duro(p.x, p.y - 1, p.z) && !c.duro(p.x, p.y, p.z) && !c.duro(p.x, p.y + 1, p.z)) {
                        p.y = Math.floor(p.y - 1) + 2.01;
                    }
                    boolean parede = c.duro(p) || c.duro(p.x, p.y + 1, p.z);
                    if (parede && (!quebra || eterno(level, p))) {
                        f.trilha.remove(f.trilha.size() - 1);
                        perdeu = true;
                        break;
                    }
                    aberto[0] &= !parede;
                    if (parede != dentro[0] && f.comp - ultima[0] > 1.6) {
                        ultima[0] = f.comp;
                        g.marca(PAREDE, paredes[0]++, Math.max(age, Foguete.LANCA + (f.passos() - 2) / (double) Foguete.PASSOS), p, n.d());
                        if (parede) {
                            g.som(p.mc(), ModSounds.LUFFY_MERGULHO_ACERTA, .9f);
                        }
                    }
                    dentro[0] = parede;
                    if (m != null) {
                        pego = p.dist(m) < 1.75 ? g.alvo : null;
                    } else {
                        List<LivingEntity> l = Combat.inRadius(level, p.mc(), 1.5, caster);
                        pego = l.isEmpty() ? null : l.get(0);
                    }
                    perdeu |= f.comp > (m != null ? 80 : FOGUETE_SEM);
                }
                V3 p = f.ultimo().p(), d = f.ultimo().d();
                if (quebra && !aberto[0]) {
                    racha.passa(de, p, d, m == null ? 99 : p.dist(m));
                    c.esquece();
                }
                for (LivingEntity o : Combat.alongLine(level, de.mc(), p.mc(), 1.6, caster)) {
                    if (o != g.alvo && o != pego && passou.add(o)) {
                        acerta(g, o, 22f, 26, 1);
                        Vec3 reto = SubCommon.flat(d.mc()), lado = new Vec3(reto.z, 0, -reto.x);
                        LuffyMoves.launch(level, caster, o, reto.scale(.6).add(lado.scale(Math.signum(o.position().subtract(p.mc()).dot(lado)) * .7)).add(0, .5, 0));
                    }
                }
                double agora = Foguete.LANCA + f.passos() / (double) Foguete.PASSOS;
                if (pego != null && !perdeu) {
                    g.alvo = pego;
                    V3 a = V3.of(pego.position());
                    f.bateu(agora, a, solo(level, a), d);
                    g.marca(BATE, pego.getId(), agora, p, d);
                    g.marca(LUGAR, f.pouso.y - g.pes.y, f.chao, a, d);
                    barrigada(g, f, pego);
                } else if (perdeu) {
                    V3 q = p.clone(), r = V3.of(SubCommon.flat(d.mc()));
                    for (double s = 0; s < 6.9 && !c.duro(q.x + r.x, q.y - .5, q.z + r.z) && !c.duro(q.x + r.x, q.y + .5, q.z + r.z); s += .4) {
                        q.mais(r, .4);
                    }
                    q.y = solo(level, q.clone().add(0, -1, 0));
                    f.perdeu(agora, q, d);
                    g.marca(PERDE, dash ? 1 : 0, agora, p, d);
                    g.marca(LUGAR, 0, f.chao, q, d);
                    g.som(p.mc(), ModSounds.LUFFY_GEAR_DESCE, .7f);
                } else {
                    g.rastro(age + 1, p, d);
                }
                if (f.chao < Foguete.NUNCA) {
                    Tasks.later(2, racha::cai);
                }
            }
            if (age >= f.chao) {
                if (f.perde < Foguete.NUNCA) {
                    g.som(f.pouso.mc(), ModSounds.LUFFY_MERGULHO_VOLTA, .8f);
                }
                g.livra();
                return true;
            }
            return false;
        });
    }

    // The fist goes into the belly, comes out behind them stretched, and lets go.
    private static void barrigada(Golpe g, Foguete f, LivingEntity e) {
        Vec3 dir = f.rumo.mc(), a = f.alvo.mc();
        LuffyMoves.hit(g.caster, e, 68f, 40);
        Runnable larga = Freeze.hold(e, 7, age -> a.add(dir.scale(.55 * G5Conta.su(age / 1.6))).add(0, .25 * G5Conta.su(age / 1.6), 0));
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(e, new ModPayloads.Hitstop(e.getId(), 6));
        g.som(a, ModSounds.LUFFY_BAJRANG_ACERTA, 1);
        LuffyMoves.rubber(g.caster, g.level, a, .8);
        Tasks.later(6, () -> {
            larga.run();
            if (e.isAlive()) {
                g.som(a, ModSounds.LUFFY_BATE_MOLA, .9f);
                LuffyMoves.launch(g.level, g.caster, e, dir.scale(1.5).add(0, .5, 0));
                Tasks.later(18, () -> g.som(e.position(), ModSounds.LUFFY_MERGULHO_VOLTA, .6f));
            }
        });
    }

    private static V3 barriga(LivingEntity e) {
        return V3.of(e.position()).add(0, e.getBbHeight() * .62, 0);
    }

    private static double solo(ServerLevel level, V3 p) {
        Vec3 q = p.mc().add(0, .6, 0);
        var hit = level.clip(new ClipContext(q, q.add(0, -60, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS ? p.y : hit.getLocation().y;
    }

    // room for a body all the way
    private static boolean livre(Caminho c, V3 a, V3 b) {
        V3 d = b.clone().sub(a), l = new V3(d.z, 0, -d.x).norm();
        double n = d.len();
        d.norm();
        for (double s = 1; s < n - .8; s += .3) {
            for (double k = -.5; k <= .5; k += .5) {
                if (c.duro(a.x + d.x * s + l.x * k, a.y + d.y * s, a.z + d.z * s + l.z * k)) {
                    return false;
                }
            }
        }
        return true;
    }

    // bedrock, an arena's barrier: not even he
    private static boolean eterno(ServerLevel level, V3 p) {
        for (int y = 0; y <= 1; y++) {
            BlockPos b = BlockPos.containing(p.x, p.y + y, p.z);
            if (level.getBlockState(b).getDestroySpeed(level, b) < 0) {
                return true;
            }
        }
        return false;
    }

    // ---------- Shift+X: Star Gun ----------

    private static final double GANCHO = 14.4;

    // He spins like a top filling his arm, the fist catches fire and comes up from below: the target goes out of sight in the
    // sky, twinkles, and comes back head first. Only for whoever is close.
    private static void star(Golpe g) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        g.alvo = LuffyMoves.front(caster, 7.5);
        Vec3 frente = g.alvo != null ? ate(caster, g.alvo.position()) : SubCommon.flat(caster.getLookAngle());
        Caminho c = new Caminho(level);
        double quer = g.alvo == null ? 2.7 : G5Conta.cl(Math.hypot(g.alvo.getX() - g.pes.x, g.alvo.getZ() - g.pes.z) - 2.6, 0, 3), anda = 0;
        for (double s = .25; s <= quer + .5; s += .25) {
            Vec3 q = g.pes.add(frente.scale(s));
            if (c.duro(q.x, q.y + .3, q.z) || c.duro(q.x, q.y + 1.4, q.z)) {
                break;
            }
            anda = Math.min(quer, Math.max(0, s - .5));
        }
        double passo = anda;
        g.vai(frente, (float) passo, 40, 26, age -> g.pes.add(frente.scale(passo * G5Conta.su((age - 4) / 9.6))));
        MoveSound.own(level, Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA);
        int[] som = {0};
        Tasks.add(age -> {
            if (age < 14 && g.quebrou() || g.morreu()) {
                MoveSound.release(level, som[0]);
                return true;
            }
            if (age == 3) {
                som[0] = MoveSound.held(level, Luffy.body(caster), ModSounds.LUFFY_GEAR_DESCE, .6f);
            }
            if (age == 12) {
                g.som(Luffy.body(caster), ModSounds.LUFFY_JET_SOLTA, .8f);
            }
            if (age == 14) {
                MoveSound.release(level, som[0]);
                gancho(g, c, frente);
            }
            if (age == 25) {
                g.livra();
                return true;
            }
            return false;
        });
    }

    private static void gancho(Golpe g, Caminho c, Vec3 frente) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        Vec3 aqui = caster.position(), lado = new Vec3(frente.z, 0, -frente.x);
        List<LivingEntity> pegos = new java.util.ArrayList<>();
        for (LivingEntity e : Combat.inRadius(level, aqui.add(frente.scale(2)).add(0, 1.2, 0), 5, caster)) {
            Vec3 d = e.position().subtract(aqui);
            double z = d.dot(frente), folga = e.getBbWidth() * .5;
            if (z > -.4 && z < 4 + folga && Math.abs(d.dot(lado)) < 1.7 + folga && Math.abs(d.y) < 2.6) {
                pegos.add(e);
            }
        }
        LivingEntity um = pegos.contains(g.alvo) ? g.alvo : pegos.isEmpty() ? null : pegos.get(0);
        if (um == null) {
            g.marca(PERDE, 0, GANCHO, V3.of(aqui), V3.of(frente));
            g.som(aqui, ModSounds.LUFFY_GEAR_DESCE, .6f);
            return;
        }
        for (LivingEntity e : pegos) {
            Defense.breakGuard(e, caster);
            acerta(g, e, e == um ? 56f : 40f, 36, 3);
            if (e != um) {
                Tasks.later(3, () -> LuffyMoves.launch(level, caster, e, frente.scale(.5).add(0, 1, 0)));
            }
        }
        g.som(um.position(), ModSounds.LUFFY_BAJRANG_ACERTA, 1);
        Tasks.later(3, () -> g.som(um.position(), ModSounds.LUFFY_BATE_MOLA, .7f));
        LuffyMoves.rubber(caster, level, um.position(), .8);
        // the open sky over them, and where they come down: a clear column of it, further on if there is one
        V3 a = V3.of(um.position());
        double alto = teto(c, a, 29) - 2;
        V3 queda = null;
        for (double s : new double[] {5.6, 4, 2.4, 0}) {
            V3 q = a.clone().mais(V3.of(frente), s).mais(V3.of(lado), s > 0 ? -1.2 : 0);
            q.y = solo(level, q.clone().add(0, 3, 0));
            if (Math.abs(q.y - a.y) < 8 && teto(c, q, 14) >= 13) {
                queda = q;
                break;
            }
        }
        if (alto < 10 || queda == null || !um.isAlive() || um.getBbHeight() > 3.2 || um.getBbWidth() > 1.8) {
            // no sky to go to (or somebody too big for it): only thrown up
            g.marca(BATE, um.getId(), GANCHO, a, V3.of(frente));
            Tasks.later(3, () -> {
                if (um.isAlive()) {
                    LuffyMoves.launch(level, caster, um, frente.scale(.45).add(0, 1.25, 0));
                }
            });
            return;
        }
        g.marca(LUGAR, alto, GANCHO, queda, V3.of(frente));
        g.marca(BATE, um.getId(), GANCHO, a, V3.of(frente));
        ceu(g, um, new Estrela(a, queda, V3.of(frente), alto), frente);
    }

    // how much room there is over a point
    private static double teto(Caminho c, V3 p, double ate) {
        for (double y = 1.2; y < ate; y++) {
            if (c.duro(p.x, p.y + y, p.z)) {
                return y;
            }
        }
        return ate;
    }

    // Up, gone, and back into the ground.
    private static void ceu(Golpe g, LivingEntity e, Estrela voo, Vec3 frente) {
        ServerLevel level = g.level;
        int finca = (int) Math.round(Estrela.FINCA - GANCHO), sai = (int) Math.round(Estrela.SAI - GANCHO);
        Runnable larga = Freeze.hold(e, sai + 10, age -> voo.onde(GANCHO + age).mc());
        Stun.apply(e, sai + 6);
        Vec3 q = voo.queda.mc();
        Tasks.addSystem(age -> {
            if (!g.vivo(e)) {
                larga.run();
                g.marca(PERDE, 2, GANCHO + age, voo.queda, V3.of(frente));
                return true;
            }
            e.resetFallDistance();
            if (age == (int) Math.round(Estrela.BRILHA - GANCHO)) {
                g.som(voo.queda.mc(), ModSounds.LUFFY_BATE_MOLA, .4f);
            }
            if (age == finca) {
                g.som(q, ModSounds.LUFFY_BATE_FORTE, 1);
                LuffyMoves.hit(g.caster, e, 26f, sai - finca + 6);
                LuffyMoves.dent(g.caster, level, q, 1.5, 1.2, 10, 0);
                LuffyMoves.rubber(g.caster, level, q, .5);
            }
            if (age >= sai) {
                // out of the hole, on their feet
                larga.run();
                g.som(q, ModSounds.LUFFY_BATE_MOLA, .6f);
                Freeze.place(e, q.add(0, .1, 0), e.getYRot(), 0);
                e.setDeltaMovement(frente.scale(-.28).add(0, .42, 0));
                e.hurtMarked = true;
                return true;
            }
            return false;
        });
    }

    // ---------- Shift+C: Okaeshi ----------

    // how long the ground stays up waiting for a blow; from swallowing it to letting go, and to it landing
    private static final int JANELA = 30, COSPE = 7, VOLTA = 11;
    private static final Map<LivingEntity, Lencol> LENCOL = new WeakHashMap<>();

    // The ground he holds up in front of him, and what sank into it.
    private static final class Lencol {
        final Vec3 frente;
        LivingEntity dono;
        float soma;

        Lencol(Vec3 frente) {
            this.frente = frente;
        }

        boolean pega(LivingEntity caster, LivingEntity quem, Vec3 de) {
            Vec3 d = de.subtract(caster.position());
            d = new Vec3(d.x, 0, d.z);
            // whoever gets behind him gets him
            if (quem == null || quem == caster || !quem.isAlive() || d.lengthSqr() > .04 && d.normalize().dot(frente) < -.17) {
                return false;
            }
            if (dono == null) {
                dono = quem;
            }
            return true;
        }
    }

    // A blow on him while the ground is up: it goes into the ground (LivingIncomingDamageEvent, before the defenses).
    static boolean engole(LivingEntity caster, DamageSource de, float dano) {
        Lencol l = LENCOL.isEmpty() ? null : LENCOL.get(caster);
        if (l == null || !(de.getEntity() instanceof LivingEntity quem) || !l.pega(caster, quem, quem.position())) {
            return false;
        }
        l.soma += dano;
        return true;
    }

    // He pulls the ground up like a sheet; a blow from the front sinks into it, stretches it to his belly and goes back
    // bigger, and he goes with it: off a wall, off another, sitting on whoever threw it. No blow, no return.
    private static void okaeshi(Golpe g) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        g.alvo = LuffyMoves.front(caster, 20);
        Vec3 frente = g.alvo != null ? ate(caster, g.alvo.position()) : SubCommon.flat(caster.getLookAngle());
        g.vai(frente, 0, 90, 36);
        Lencol l = new Lencol(frente);
        // engoliu, acertou
        int[] em = {-1, -1};
        Quica[] vai = {null};
        LivingEntity[] pego = {null};
        Vec3[] estava = {null};
        Runnable[] larga = {() -> {
        }};
        Tasks.add(age -> {
            if (em[0] < 0 && l.dono == null ? g.quebrou() : g.morreu()) {
                LENCOL.remove(caster, l);
                larga[0].run();
                return true;
            }
            if (age == 2) {
                MoveSound.own(level, Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA);
                LENCOL.put(caster, l);
                // whoever is standing on it is tipped off
                for (LivingEntity e : Combat.inRadius(level, caster.position().add(frente.scale(3)), 2.6, caster)) {
                    if (e.position().subtract(caster.position()).dot(frente) > 0) {
                        e.setDeltaMovement(frente.scale(.75).add(0, .3, 0));
                        e.hurtMarked = true;
                    }
                }
            }
            if (em[0] < 0) {
                if (age >= 2) {
                    tiros(g, l);
                }
                if (l.dono != null) {
                    em[0] = age;
                    g.marca(JOGA, l.dono.getId(), age, V3.of(l.dono.position()), V3.of(frente));
                    MoveSound.own(level, Luffy.body(caster), ModSounds.LUFFY_FUSEN_ENCHE);
                } else if (age >= JANELA) {
                    if (LENCOL.remove(caster, l)) {
                        g.marca(PERDE, 0, age, V3.of(g.pes), V3.of(frente));
                    }
                    if (age >= JANELA + 6) {
                        g.livra();
                        return true;
                    }
                }
                return false;
            }
            int q = age - em[0];
            if (q < COSPE) {
                tiros(g, l);
            }
            if (q == COSPE) {
                LENCOL.remove(caster, l);
                estava[0] = l.dono.position();
                g.som(Luffy.body(caster), ModSounds.LUFFY_FUSEN_DEVOLVE, 1);
            }
            if (q == VOLTA) {
                LivingEntity e = l.dono;
                Vec3 p = e.position();
                // a dash in the last moment, or too far: it goes by
                if (!g.vivo(e) || p.distanceTo(estava[0]) > 4.5 || p.distanceTo(g.pes) > 45) {
                    g.marca(PERDE, 1, age, V3.of(estava[0]), V3.of(frente));
                    Tasks.later(6, g::livra);
                    return true;
                }
                pego[0] = e;
                em[1] = age;
                vai[0] = devolve(g, l, age, larga);
                if (vai[0] == null) {
                    Tasks.later(6, g::livra);
                    return true;
                }
                Quica v = vai[0];
                g.leva(32, a -> v.em(a).mc());
            }
            if (em[1] >= 0) {
                return embalo(g, vai[0], pego[0], age - em[1], larga[0]);
            }
            return false;
        });
    }

    // what is thrown at him goes in too
    private static void tiros(Golpe g, Lencol l) {
        Vec3 c = g.pes.add(l.frente.scale(2)).add(0, 1.6, 0);
        for (Projectile p : g.level.getEntitiesOfClass(Projectile.class, new AABB(c, c).inflate(3))) {
            if (p.getOwner() == g.caster || p.getDeltaMovement().lengthSqr() < .01 || p.getDeltaMovement().dot(l.frente) > 0
                    || !(p.getOwner() instanceof LivingEntity quem) || !l.pega(g.caster, quem, p.position())) {
                continue;
            }
            l.soma += 8;
            if (p instanceof ThrowableItemProjectile || p instanceof AbstractArrow && !(p instanceof ThrownTrident)) {
                p.discard();
            } else {
                p.setDeltaMovement(p.getDeltaMovement().scale(-1.6));
                p.setOwner(g.caster);
                p.hurtMarked = true;
            }
        }
    }

    // The blow lands on who gave it. Gives back his way there, or null when he has none.
    private static Quica devolve(Golpe g, Lencol l, int age, Runnable[] larga) {
        LivingEntity caster = g.caster, e = l.dono;
        ServerLevel level = g.level;
        Vec3 p = e.position(), dir = ate(caster, p);
        Caminho c = new Caminho(level);
        V3 d = V3.of(dir), onde = V3.of(p).mais(d, .8);
        if (c.duro(onde.x, onde.y + 1, onde.z)) {
            onde = V3.of(p);
        }
        onde.y = solo(level, onde);
        Quica v = p.y - onde.y > 8 || Math.abs(p.y - g.pes.y) > 9 || e.getBbHeight() > 3.2 || p.distanceTo(g.pes) < 3 ? null : quica(level, c, V3.of(g.pes), onde, d);
        if (v != null) {
            g.marca(PAREDE, 1, age, v.a, normal(v.a, c));
            g.marca(PAREDE, 2, age, v.b, normal(v.b, c));
            g.marca(LUGAR, 0, age, v.fica, d);
        }
        g.marca(BATE, e.getId(), age, v == null ? V3.of(p) : onde, d);
        g.som(p, ModSounds.LUFFY_BAJRANG_ACERTA, .8f);
        Defense.breakGuard(e, caster);
        acerta(g, e, Mth.clamp(l.soma * 2, 36, 110), 36, 2);
        LuffyMoves.rubber(caster, level, p, .6);
        if (v == null) {
            Tasks.later(2, () -> {
                if (e.isAlive()) {
                    LuffyMoves.launch(level, caster, e, dir.scale(2).add(0, .5, 0));
                }
            });
            return null;
        }
        // dizzy where the blow left them
        V3 de = V3.of(p), la = onde;
        larga[0] = Freeze.hold(e, (int) Quica.LARGA + 10, a -> {
            double k = G5Conta.cl(a / 6.0);
            return de.clone().lerp(la, G5Conta.eo(k)).add(0, 1.4 * k * (1 - k), 0).mc();
        });
        return v;
    }

    // Which walls there are to bounce off, one on each side; with none, the ground.
    private static Quica quica(ServerLevel level, Caminho c, V3 de, V3 onde, V3 d) {
        double L = de.dist(onde);
        V3 lado = new V3(d.z, 0, -d.x), fica = onde.clone().mais(d, -Math.min(4.8, L * .6));
        fica.y = solo(level, fica.clone().add(0, 1, 0));
        for (int vez = 0; vez < 2; vez++) {
            V3 a = parede(level, c, de.clone().lerp(onde, .58), lado, vez == 0), b = parede(level, c, de.clone().lerp(onde, .8), lado.clone().vezes(-1), vez == 0);
            if (vez == 1) {
                // no room at the sides: straight at them, along the ground
                a = de.clone().lerp(onde, .36);
                b = de.clone().lerp(onde, .7);
                a.y = solo(level, a.clone().add(0, 1, 0));
                b.y = solo(level, b.clone().add(0, 1, 0));
            }
            Quica v = new Quica(de, a, b, onde, fica);
            if (v.livre(c)) {
                return v;
            }
        }
        return null;
    }

    private static V3 parede(ServerLevel level, Caminho c, V3 p, V3 lado, boolean parede) {
        for (double s = 2; parede && s < 8.5; s += .25) {
            V3 q = p.clone().mais(lado, s).add(0, 3.4, 0);
            if (c.duro(q.x, q.y, q.z)) {
                if (s < 2.5) {
                    break;
                }
                return q.mais(lado, -.6);
            }
        }
        V3 q = p.clone().mais(lado, 3);
        q.y = solo(level, q.clone().add(0, 1, 0));
        return q;
    }

    // which way a place he bounces off throws him
    private static V3 normal(V3 p, Caminho c) {
        if (c.duro(p.x, p.y - .3, p.z)) {
            return new V3(0, 1, 0);
        }
        for (int i = 0; i < 16; i++) {
            V3 n = new V3(Math.sin(i * .3927), 0, Math.cos(i * .3927));
            if (c.duro(p.x + n.x * .95, p.y, p.z + n.z * .95)) {
                return n.vezes(-1);
            }
        }
        return new V3(0, 1, 0);
    }

    // The pinball: q = ticks since the blow went back. True when it is over.
    private static boolean embalo(Golpe g, Quica v, LivingEntity e, int q, Runnable larga) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        caster.resetFallDistance();
        if (q == 5 || q == 11) {
            Vec3 p = (q == 5 ? v.a : v.b).mc();
            g.som(p, ModSounds.LUFFY_BATE_MOLA, .8f);
            LuffyMoves.rubber(caster, level, p, .4);
        }
        if (q == 16) {
            Vec3 p = v.alvo.mc();
            g.som(p, ModSounds.LUFFY_MERGULHO_ACERTA, 1);
            LuffyMoves.dent(caster, level, p, 2.4, .7, 10, 0);
            LuffyMoves.rubber(caster, level, p, .8);
            for (LivingEntity o : Combat.inRadius(level, p.add(0, .8, 0), 2.6, caster)) {
                Defense.breakGuard(o, caster);
                acerta(g, o, o == e ? 34f : 24f, o == e ? 30 : 26, 0);
            }
        }
        if (q == 19) {
            g.som(v.alvo.mc(), ModSounds.LUFFY_BATE_MOLA, .8f);
        }
        if (q == 29) {
            larga.run();
        }
        if (q >= 31) {
            g.livra();
            return true;
        }
        return false;
    }

    // Nothing of the last round stays with it (LuffyMoves.forget).
    static void forget(LivingEntity caster) {
        ESPERAM.remove(caster);
        PRATOS.remove(caster);
        LENCOL.remove(caster);
    }
}
