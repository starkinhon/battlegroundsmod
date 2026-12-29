// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Caminho;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Punho;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// Gear 5 as a form of its own (Stark 2026-12-29, the approved page forja/luffy-g5-kit): another move on every key. Z Dawn
// Pistol (the arm bends by itself to wherever the target is), X Dawn Kraken Gatling, C Dawn Cymbal, Shift+Z Dawn Rocket,
// Shift+X Star Gun, Shift+C Okaeshi. Each runs on its page's clock; the client draws it (client/fx/ult/G5Cena), here is only
// what happens. His rule for it not to be a machine gun: a long recharge, and 2 seconds between one skill and any other.
public final class LuffyG5 {
    public static final int Z = 0, X = 1, C = 2, SZ = 3, SX = 4, SC = 5;
    // what a move tells its scene (LUFFY_G5_MARCA)
    public static final int BATE = 0, PERDE = 1, PARA = 2, LUGAR = 3, DENOVO = 4, JOGA = 5, SOLTA = 6;
    // + which tentacle, + 100 when it slaps a shot away
    public static final int TENTACULO = 10;
    private static final int[] SLOT = {0, 1, 2, PowerData.SLOT_SHIFT, PowerData.SLOT_SHIFT + 1, PowerData.SLOT_SHIFT + 2};
    // The old Gear 5 had 18 s on each of its three keys. There are six now, so each one waits longer.
    private static final int[] RECARGA = {480, 520, 520, 520, 560, 440};
    private static final int ESPERA = 40;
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

    static boolean usa(LivingEntity caster, ServerLevel level, int golpe) {
        if (!Luffy.g5(caster)) {
            return false;
        }
        Long ate = ESPERAM.get(caster);
        if (ate != null && ate > level.getGameTime()) {
            return false;
        }
        LuffyMoves.haki(caster, 2);
        Golpe g = new Golpe(caster, level, golpe);
        switch (golpe) {
            case Z -> pistol(g);
            case X -> kraken(g);
            case C -> cymbal(g);
            default -> {
                return false;
            }
        }
        return true;
    }

    // ---------- one move going on ----------

    private static final class Golpe {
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
            SubNet.send(level, SubNet.LUFFY_G5_VAI, caster.getId(), pes, dir, qual, alvo == null ? -1 : alvo.getId(), variante);
            solta = Freeze.holdLookFree(caster, ate);
            SubCommon.busy(caster, ate);
            espera(dura);
            if (caster instanceof Player) {
                DbCommon.cooldown(caster, SLOT[qual], RECARGA[qual]);
            }
        }

        // Stark: no skill within 2 seconds of the last one.
        private void espera(int ticks) {
            if (caster instanceof Player) {
                for (int s : new int[] {0, 1, 2, PowerData.SLOT_ULT, SLOT[SZ], SLOT[SX], SLOT[SC]}) {
                    DbCommon.cooldown(caster, s, ticks + ESPERA);
                }
            } else {
                ESPERAM.put(caster, level.getGameTime() + ticks + ESPERA);
            }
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
    private static void acerta(Golpe g, LivingEntity e, float dano, int stun, int para) {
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
                    com.starkinhon.battlegroundsmod.combat.Stun.apply(e, Math.max(1, Math.min(8, gira - 2 - agora)));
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
        g.alvo = LuffyMoves.front(caster, 16);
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
                // the palms stop here: from now on they only close
                if (g.vivo(g.alvo) && g.alvo.position().distanceTo(caster.position()) < 19) {
                    onde[0] = g.alvo.position();
                }
                g.marca(LUGAR, 0, 7.2, V3.of(onde[0]), V3.of(frente));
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
                    com.starkinhon.battlegroundsmod.combat.Defense.breakGuard(e, caster);
                    acerta(g, e, 46f, 36, 0);
                    double q = e == g.alvo ? -1 : d.lengthSqr();
                    if (e.isAlive() && e.getBbHeight() < 3.2 && e.getBbWidth() < 1.8 && q < perto) {
                        perto = q;
                        melhor = e;
                    }
                }
                for (LivingEntity e : Combat.inRadius(level, onde[0].add(0, 1.5, 0), 5.5, caster)) {
                    if (e != melhor && com.starkinhon.battlegroundsmod.combat.Stun.is(e)) {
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
                com.starkinhon.battlegroundsmod.combat.Stun.apply(e, 60);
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
                    com.starkinhon.battlegroundsmod.combat.Stun.apply(disco[0], 60);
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
            com.starkinhon.battlegroundsmod.combat.Stun.apply(e, 16);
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
        boolean quebra = com.starkinhon.battlegroundsmod.combat.BlockRules.canBreak(level);
        double longe = PRATO_LONGE, seguida = 0, total = 0;
        boolean fincou = false;
        net.minecraft.core.BlockPos.MutableBlockPos p = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (double s = .25; s < PRATO_LONGE; s += .25) {
            Vec3 q = de.add(dir.scale(s));
            p.set(net.minecraft.util.Mth.floor(q.x), net.minecraft.util.Mth.floor(q.y), net.minecraft.util.Mth.floor(q.z));
            net.minecraft.world.level.block.state.BlockState st = level.getBlockState(p);
            boolean duro = !st.getCollisionShape(level, p).isEmpty();
            seguida = duro ? seguida + .25 : 0;
            total += duro ? .25 : 0;
            if (duro && (!quebra || com.starkinhon.battlegroundsmod.combat.BlockRules.keeps(st) || st.getDestroySpeed(level, p) < 0) || seguida > 2.4 || total > 9) {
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
                    com.starkinhon.battlegroundsmod.combat.BlocosVoando.crater(level, fim, 1.4, .5, 6);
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
        net.minecraft.core.BlockPos.MutableBlockPos p = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (double s = 0; s <= 1; s += .2) {
            for (double l = -1.35; l <= 1.36; l += .45) {
                Vec3 q = a.lerp(b, s).add(lado.scale(l));
                p.set(net.minecraft.util.Mth.floor(q.x), net.minecraft.util.Mth.floor(q.y), net.minecraft.util.Mth.floor(q.z));
                net.minecraft.world.level.block.state.BlockState st = level.getBlockState(p);
                if (st.isAir() || com.starkinhon.battlegroundsmod.combat.BlockRules.dissolve(level, p, st) || com.starkinhon.battlegroundsmod.combat.BlockRules.keeps(st)
                        || st.getDestroySpeed(level, p) < 0) {
                    continue;
                }
                sim |= !st.getCollisionShape(level, p).isEmpty();
                Vec3 v = lado.scale(Math.signum(l) * (.15 + .25 * SubCommon.RANDOM.nextDouble())).add(dir.scale(.35 * SubCommon.RANDOM.nextDouble())).add(0, .15 + .3 * SubCommon.RANDOM.nextDouble(), 0);
                if (!(SubCommon.RANDOM.nextFloat() < .45f && com.starkinhon.battlegroundsmod.combat.BlocosVoando.tear(level, p.immutable(), st, v))) {
                    com.starkinhon.battlegroundsmod.combat.BlockRules.air(level, p);
                }
            }
        }
        return sim;
    }

    // Nothing of the last round stays with it (LuffyMoves.forget).
    static void forget(LivingEntity caster) {
        ESPERAM.remove(caster);
        PRATOS.remove(caster);
    }
}
