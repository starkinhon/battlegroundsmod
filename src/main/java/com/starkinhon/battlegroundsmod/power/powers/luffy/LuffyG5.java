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
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// Gear 5 as a form of its own (Stark 2026-12-29, the approved page forja/luffy-g5-kit): another move on every key. Z Dawn
// Pistol (the arm bends by itself to wherever the target is), X Dawn Kraken Gatling, C Dawn Cymbal, Shift+Z Dawn Rocket,
// Shift+X Star Gun, Shift+C Okaeshi. Each runs on its page's clock; the client draws it (client/fx/ult/G5Cena), here is only
// what happens. His rule for it not to be a machine gun: a long recharge, and 2 seconds between one skill and any other.
public final class LuffyG5 {
    public static final int Z = 0, X = 1, C = 2, SZ = 3, SX = 4, SC = 5;
    // what a move tells its scene (LUFFY_G5_MARCA)
    public static final int BATE = 0, PERDE = 1, PARA = 2;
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
            SubNet.send(level, SubNet.LUFFY_G5_VAI, caster.getId(), pes, dir, qual, alvo == null ? -1 : alvo.getId(), variante);
            solta = Freeze.holdLookFree(caster, ate);
            SubCommon.busy(caster, ate);
            espera(ate);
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

    // Nothing of the last round stays with it (LuffyMoves.forget).
    static void forget(LivingEntity caster) {
        ESPERAM.remove(caster);
    }
}
