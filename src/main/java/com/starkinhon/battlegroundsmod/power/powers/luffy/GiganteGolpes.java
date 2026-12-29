// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy;

import java.util.List;
import java.util.Set;
import java.util.HashSet;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5.Golpe;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The Giant's own keys (forja/luffy-g5-kit, golpes/fist_of_freedom.js and on): Z Fist of Freedom, C Nawatobi, V Dawn Thor Rifle,
// Shift+V Bajrang Gun. As in LuffyG5, each runs on
// its page's clock and here is only what happens.
final class GiganteGolpes {
    private GiganteGolpes() {
    }

    static void usa(Golpe g, Runnable acabou) {
        switch (g.qual) {
            case LuffyG5.GZ -> freedom(g, acabou);
            case LuffyG5.GC -> nawatobi(g, acabou);
            case LuffyG5.GV -> rifle(g, acabou);
            case LuffyG5.GSV -> bajrang(g, acabou);
            default -> acabou.run();
        }
    }

    // ---------- the scene's frame on this side ----------

    record Quadro(Vec3 pes, double yaw) {
        static Quadro de(Vec3 pes, Vec3 frente) {
            return new Quadro(pes, Math.atan2(frente.x, frente.z));
        }

        Vec3 fora(V3 p) {
            return p.clone().giraY(yaw).add(V3.of(pes)).mc();
        }

        Vec3 vira(V3 d) {
            return d.clone().giraY(yaw).mc();
        }

        V3 dentro(Vec3 p) {
            return V3.of(p.subtract(pes)).giraY(-yaw);
        }
    }

    // Where he is aiming: who is ahead, or the ground his look is on. Never closer than perto nor farther than longe.
    private static Vec3 mira(Golpe g, double perto, double longe) {
        LivingEntity caster = g.caster;
        g.alvo = LuffyMoves.front(caster, longe);
        Vec3 p = g.alvo != null ? g.alvo.position() : Kaminari.aim(g.level, caster, g.pes, caster.getEyePosition(), caster.getLookAngle(), longe + 20);
        return alcance(g, p, perto, longe);
    }

    // brought to where he reaches, on the ground there
    private static Vec3 alcance(Golpe g, Vec3 p, double perto, double longe) {
        Vec3 d = new Vec3(p.x - g.pes.x, 0, p.z - g.pes.z);
        double l = d.length();
        d = l < .1 ? SubCommon.flat(g.caster.getLookAngle()) : d.scale(1 / l);
        Vec3 q = g.pes.add(d.scale(Math.clamp(l, perto, longe)));
        return Kaminari.floor(g.level, new Vec3(q.x, Math.max(p.y, g.pes.y - 20) + 1.5, q.z), g.pes.y);
    }

    private static Vec3 frente(Golpe g, Vec3 p) {
        Vec3 d = new Vec3(p.x - g.pes.x, 0, p.z - g.pes.z);
        return d.lengthSqr() < .01 ? SubCommon.flat(g.caster.getLookAngle()) : d.normalize();
    }

    private static LivingEntity perto(Golpe g, Vec3 p, double r) {
        LivingEntity best = null;
        double d = r;
        for (LivingEntity e : Kaminari.column(g.level, p, r, g.caster)) {
            double q = Math.hypot(e.getX() - p.x, e.getZ() - p.z) - (e == g.alvo ? 1.5 : 0);
            if (q < d) {
                d = q;
                best = e;
            }
        }
        return best;
    }

    // everyone round a hit but who already took it whole: less the farther
    private static void volta(Golpe g, Vec3 p, double r, float dano, double empurra, LivingEntity menos) {
        for (LivingEntity e : Kaminari.column(g.level, p, r, g.caster)) {
            if (e == menos) {
                continue;
            }
            Vec3 out = new Vec3(e.getX() - p.x, 0, e.getZ() - p.z);
            double k = 1 - .5 * Math.min(1, out.length() / r);
            LuffyMoves.hit(g.caster, e, (float) (dano * k), 25);
            LuffyMoves.launch(g.level, g.caster, e, (out.lengthSqr() < .01 ? new Vec3(0, 0, 1) : out.normalize()).scale(empurra * k).add(0, .5 + .4 * k, 0));
        }
    }

    // ---------- Z: Gomu Gomu no Fist of Freedom ----------

    private static final float FREEDOM_CAI = 58f, FREEDOM_PETE = 32f, FREEDOM_BEIRA = 36f;

    private static int tk(double t) {
        return (int) Math.round((t - Freedom.INI) * 20);
    }

    private static void freedom(Golpe g, Runnable acabou) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        Vec3[] so = {mira(g, 11, 46)};
        Vec3 frente = frente(g, so[0]);
        Quadro q = Quadro.de(g.pes, frente);
        int nasce = tk(Freedom.NASCE), trava = tk(Freedom.TRAVA), bate = tk(Freedom.BATE), pete = tk(Freedom.PETE);
        g.vai(frente, 0, pete + 10);
        LivingEntity[] pego = {null};
        V3[] onde = {null};
        g.som(Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA, .6f);
        Tasks.add(age -> {
            if (age < trava ? g.quebrou() : g.morreu()) {
                acabou.run();
                return true;
            }
            if (age == 4) {
                g.som(Luffy.body(caster), ModSounds.LUFFY_BAJRANG_SOLTA, .9f);
            }
            if (age == tk(Freedom.DESCE) - 1) {
                g.som(so[0].add(0, 12, 0), ModSounds.LUFFY_GEAR_DESCE, .9f);
            }
            if (age == nasce - 1 && g.vivo(g.alvo)) {
                // it is born where they are by now
                so[0] = alcance(g, g.alvo.position(), 9, 50);
            }
            if (age >= nasce - 1 && age < trava) {
                // the shadow goes after them, slower than who runs, and stops just before the blow
                if (age >= nasce && g.vivo(g.alvo)) {
                    Vec3 p = alcance(g, g.alvo.position(), 9, 50), d = new Vec3(p.x - so[0].x, 0, p.z - so[0].z);
                    double l = d.length(), v = Math.min(Freedom.SEGUE / 20, l * .36);
                    if (l > .01) {
                        Vec3 n = so[0].add(d.scale(v / l));
                        so[0] = Kaminari.floor(level, new Vec3(n.x, Math.max(n.y, p.y) + 1.5, n.z), n.y);
                    }
                }
                g.rastro(age + 1, V3.of(so[0]), new V3(0, -1, 0));
            }
            if (age == bate) {
                Vec3 p = so[0];
                onde[0] = q.dentro(p);
                LivingEntity e = perto(g, p, 4.6);
                pego[0] = e;
                g.marca(LuffyG5.BATE, e == null ? -1 : e.getId(), (Freedom.BATE - Freedom.INI) * 20, V3.of(p), V3.of(frente));
                g.som(p, ModSounds.LUFFY_BAJRANG_ACERTA, 1);
                g.som(p, ModSounds.LUFFY_MERGULHO_ACERTA, .8f);
                if (e != null) {
                    com.starkinhon.battlegroundsmod.combat.Defense.breakGuard(e, caster);
                    LuffyMoves.hit(caster, e, FREEDOM_CAI, pete - bate + 20);
                    // stuck on the knuckles, all the way to his face
                    Freeze.hold(e, pete - bate, a -> q.fora(Freedom.grudado(Freedom.BATE + a / 20.0, onde[0])));
                }
                volta(g, p, 9, FREEDOM_BEIRA, 1.5, e);
                LuffyMoves.rubber(caster, level, p, 1.2);
                if (BlockRules.canBreak(level)) {
                    Ruin.bowl(level, p.x, p.z, 5.4, 3.2, 3, 0, Ruin.opts().rim(.2).base(Math.floor(p.y) - 1));
                    RuinNet.debris(level, p.add(0, 1, 0), 7, 14, .16, 90, 1.2);
                }
                RuinNet.quake(level, p, .6, false, 0xFFE0A0);
            }
            if (age == tk(Freedom.PERTO) - 2) {
                g.som(Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA, .5f);
            }
            boolean errou = age > bate && pego[0] == null;
            if (age == pete && g.vivo(pego[0])) {
                LivingEntity e = pego[0];
                g.marca(LuffyG5.SOLTA, e.getId(), pete, V3.of(e.position()), V3.of(frente));
                g.som(e.position(), ModSounds.LUFFY_BATE_FORTE, 1);
                LuffyG5.acerta(g, e, FREEDOM_PETE, 40, 0);
                Freeze.freeOwn(e);
                Vec3 vai = q.vira(new V3(46, 0, 92).norm()).scale(3.4).add(0, 1.15, 0);
                LuffyMoves.launch(level, caster, e, vai);
                RuinNet.quake(level, Luffy.body(caster), .16, false, 0xFFFFFF);
            }
            if (age >= (errou ? tk(Freedom.ERROU) + 4 : pete + 9)) {
                g.livra();
                acabou.run();
                return true;
            }
            return false;
        });
    }

    // ---------- C: Gomu Gomu no Nawatobi ----------

    private static final float CORDA_JOGA = 12f, CORDA_VOLTA = 6f, CORDA_CAI = 44f, CORDA_BEIRA = 30f;
    private static final double CORDA_ALCANCE = 17;

    private static int ck(double t) {
        return (int) Math.round((t - Corda.INI) * 20);
    }

    // The rope is them: slaps them up from below, grabs them in the air, jumps rope with them and breaks the ground with
    // them. A slap that misses ends it.
    private static void nawatobi(Golpe g, Runnable acabou) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        Vec3 p = mira(g, 9, CORDA_ALCANCE), frente = frente(g, p);
        Quadro q = Quadro.de(g.pes, frente);
        double k = Math.clamp((Gigante.room(level, g.pes) + 2) / Corda.TETO, .1, 1);
        Corda c = new Corda(k, q.dentro(p));
        int joga = ck(Corda.JOGA), cai = ck(Corda.CAI), larga = ck(Corda.LARGA) + 6;
        g.vai(frente, (float) k, joga + 12, larga);
        g.som(Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA, .6f);
        LivingEntity[] pego = {null};
        Runnable[] solta = {() -> {
        }};
        Tasks.add(age -> {
            if (age <= joga ? g.quebrou() : g.morreu()) {
                solta[0].run();
                acabou.run();
                return true;
            }
            if (age == joga) {
                LivingEntity e = perto(g, p, 3.6);
                if (e != null && Math.abs(e.getY() - p.y) > 9) {
                    e = null;
                }
                pego[0] = e;
                if (e != null) {
                    c.alvo.copy(q.dentro(e.position()));
                    c.alvo.y = q.dentro(Kaminari.floor(level, e.position().add(0, 1.5, 0), e.getY())).y;
                }
                g.marca(LuffyG5.BATE, e == null ? -1 : e.getId(), (Corda.JOGA - Corda.INI) * 20, V3.of(q.fora(c.alvo)), V3.of(frente));
                g.som(p, ModSounds.LUFFY_PALMA_ACERTA, .9f);
                LuffyMoves.rubber(caster, level, p, .5);
                if (e != null) {
                    com.starkinhon.battlegroundsmod.combat.Defense.breakGuard(e, caster);
                    LuffyMoves.hit(caster, e, CORDA_JOGA, cai - joga + 30);
                    int chato = (int) Math.round((Corda.CAI + Corda.CHATO - Corda.JOGA) * 20);
                    solta[0] = Freeze.hold(e, chato, a -> q.fora(c.onde(Corda.JOGA + a / 20.0)));
                    // from here he is in the air with them
                    SubCommon.busy(caster, larga - joga);
                    g.leva(larga - joga, a -> q.fora(new V3(0, c.pula(Corda.JOGA + a / 20.0), 0)));
                }
            }
            LivingEntity e = pego[0];
            if (age > joga && e == null) {
                if (age < ck(Corda.ERROU)) {
                    return false;
                }
                g.livra();
                acabou.run();
                return true;
            }
            if (e == null) {
                return false;
            }
            caster.resetFallDistance();
            e.resetFallDistance();
            caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).noFallTicks = 60;
            if (age == ck(Corda.SALTA)) {
                g.som(g.pes, ModSounds.LUFFY_JET_SOLTA, .8f);
                LuffyMoves.rubber(caster, level, g.pes, .6);
            }
            if (age == ck(Corda.PEGA)) {
                g.som(e.position(), ModSounds.LUFFY_BATE_MOLA, .9f);
            }
            for (int i = 0; i < Corda.N; i++) {
                if (age == ck(Corda.passo(i) + .15) && g.vivo(e)) {
                    g.som(Luffy.body(caster), i % 2 == 0 ? ModSounds.LUFFY_BATE_MOLA : ModSounds.LUFFY_PALMA_SOLTA, .5f + .08f * i);
                    LuffyMoves.hit(caster, e, CORDA_VOLTA, 0);
                }
            }
            if (age == ck(Corda.SOLTA)) {
                g.som(Luffy.body(caster), ModSounds.LUFFY_BAJRANG_SOLTA, .9f);
            }
            if (age == cai) {
                Vec3 o = q.fora(c.alvo);
                boolean quebra = BlockRules.canBreak(level);
                c.fundo = quebra ? Gigante.fundo(level, o, 3) : 0;
                g.marca(LuffyG5.LUGAR, c.fundo, cai, V3.of(o), V3.of(frente));
                g.som(o, ModSounds.LUFFY_BAJRANG_ACERTA, 1);
                g.som(o, ModSounds.LUFFY_MERGULHO_ACERTA, .8f);
                if (g.vivo(e)) {
                    LuffyMoves.hit(caster, e, CORDA_CAI, 45);
                }
                volta(g, o, 10, CORDA_BEIRA, 1.6, e);
                LuffyMoves.rubber(caster, level, o, 1.2);
                if (quebra) {
                    Ruin.bowl(level, o.x, o.z, 6.6, Math.max(1, c.fundo), 3, 0, Ruin.opts().rim(.2).base(Math.floor(o.y) - 1));
                    RuinNet.debris(level, o.add(0, 1, 0), 7, 16, .16, 90, 1.2);
                }
                RuinNet.quake(level, o, .7, false, 0xFFE0A0);
            }
            if (age == larga) {
                g.livra();
                acabou.run();
                return true;
            }
            return false;
        });
    }

    // ---------- V: Gomu Gomu no Dawn Thor Rifle ----------

    private static final float RIFLE_SOCO = 130f, RIFLE_LINHA = 60f, RIFLE_FIM = 70f, RIFLE_FIM_BEIRA = 36f;

    private static int vk(double t) {
        return (int) Math.round((t - Rifle.INI) * 20);
    }

    // who the fist finds first on a straight line ahead
    private static LivingEntity naLinha(Golpe g, Vec3 frente) {
        LivingEntity best = null;
        double d = Rifle.LONGE + 2;
        for (LivingEntity e : Kaminari.column(g.level, g.pes, Rifle.LONGE + 2, g.caster)) {
            Vec3 p = e.position().subtract(g.pes);
            double z = p.x * frente.x + p.z * frente.z, x = Math.abs(p.x * frente.z - p.z * frente.x) - e.getBbWidth() * .5;
            if (z > 4 && z < d && x < 3 && Math.abs(p.y) < 14) {
                d = z;
                best = e;
            }
        }
        return best;
    }

    // Three bolts wring his arm, everything goes quiet, and the punch stops on whoever is ahead: the lightning goes on
    // through them like a bullet, 86 blocks in a straight line.
    private static void rifle(Golpe g, Runnable acabou) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        g.alvo = LuffyMoves.front(caster, Rifle.LONGE);
        Vec3[] frente = {g.alvo != null ? frente(g, g.alvo.position()) : SubCommon.flat(caster.getLookAngle())};
        boolean bot = !(caster instanceof net.minecraft.world.entity.player.Player), quebra = BlockRules.canBreak(level);
        int trava = vk(Rifle.TRAVA), solta = vk(Rifle.SOLTA), bate = vk(Rifle.BATE), fura = vk(Rifle.FURA), chega = vk(Rifle.CHEGA), larga = vk(Rifle.LARGA) + 9;
        g.vai(frente[0], 0, larga, larga);
        LivingEntity[] pego = {null};
        // where the fist stops, and the ground at the end of the line
        Vec3[] onde = {null, null};
        Set<LivingEntity> foi = new HashSet<>();
        Tasks.add(age -> {
            if (age <= solta ? g.quebrou() : g.morreu()) {
                acabou.run();
                return true;
            }
            if (bot && age < trava && g.vivo(g.alvo)) {
                Kaminari.turn(caster, g.alvo, 30);
            }
            if (age == 5) {
                g.som(g.pes.add(0, 40, 0), ModSounds.LUFFY_RAIO_ACERTA, .4f);
            }
            for (double q : new double[] {Rifle.CAIU, Rifle.CAI2, Rifle.CAI3}) {
                if (age == vk(q) - 1) {
                    g.som(Luffy.body(caster).add(0, 6, 0), ModSounds.LUFFY_RAIO_PEGA, q == Rifle.CAIU ? .7f : q == Rifle.CAI2 ? .85f : 1);
                }
            }
            if (age == vk(Rifle.TORCE)) {
                g.som(Luffy.body(caster), ModSounds.LUFFY_FUSEN_ENCHE, .8f);
            }
            if (age == trava) {
                frente[0] = SubCommon.flat(caster.getLookAngle());
            }
            if (age == trava || age == solta - 1) {
                // the way is chosen for good; how far the fist goes, only when it goes
                LivingEntity e = naLinha(g, frente[0]);
                pego[0] = e;
                Vec3 p = e == null ? g.pes.add(frente[0].scale(Rifle.PADRAO)) : e.position();
                double y = e == null ? Kaminari.floor(level, p.add(0, 9, 0), g.pes.y).y : e.getY();
                onde[0] = new Vec3(p.x, y, p.z);
                g.marca(LuffyG5.LUGAR, e == null ? -1 : e.getId(), age, V3.of(onde[0]), V3.of(frente[0]));
            }
            if (age == solta - 2) {
                g.som(Luffy.body(caster), ModSounds.LUFFY_BAJRANG_SOLTA, 1);
            }
            if (age == bate) {
                LivingEntity e = pego[0];
                Vec3 p = onde[0];
                if (!g.vivo(e) || e.position().distanceTo(p) > 4.2) {
                    // gone in the last moment
                    e = null;
                    for (LivingEntity o : Kaminari.column(level, p, 3, caster)) {
                        if (Math.abs(o.getY() - p.y) < 5) {
                            e = o;
                        }
                    }
                }
                pego[0] = e;
                if (e != null) {
                    onde[0] = p = e.position();
                    foi.add(e);
                    com.starkinhon.battlegroundsmod.combat.Defense.breakGuard(e, caster);
                    LuffyMoves.hit(caster, e, RIFLE_SOCO, vk(Rifle.TOMBA) - bate + 2);
                    Vec3 aqui = p;
                    Freeze.hold(e, vk(Rifle.TOMBA) - bate, a -> aqui);
                }
                g.marca(LuffyG5.BATE, e == null ? -1 : e.getId(), age, V3.of(p), V3.of(frente[0]));
                g.som(p, ModSounds.LUFFY_RAIO_ACERTA, 1);
                g.som(p, ModSounds.LUFFY_BATE_FORTE, 1);
                LuffyMoves.rubber(caster, level, p, .8);
                RuinNet.quake(level, p, .5, false, 0xFFE070);
            }
            if (age == fura - 1) {
                // the ground at the end: never a cliff up nor down from where they stood
                Vec3 p = onde[0], q = p.add(frente[0].scale(Rifle.LINHA));
                onde[1] = new Vec3(q.x, Math.clamp(Kaminari.floor(level, q.add(0, 12, 0), p.y).y, p.y - 14, p.y + 12), q.z);
                g.marca(LuffyG5.SOLTA, 0, fura, V3.of(onde[1]), V3.of(frente[0]));
                g.som(p, ModSounds.LUFFY_RAIO_PEGA, 1);
                g.som(p, ModSounds.LUFFY_BAJRANG_SOLTA, 1);
                if (quebra) {
                    abreVala(g, onde[0], onde[1], frente[0], pego[0] != null);
                }
            }
            if (age >= fura && age <= chega + 1) {
                double a = Rifle.bala(Rifle.INI + (age - 1) / 20.0, 0), b = Rifle.bala(Rifle.INI + age / 20.0, 0);
                linha(g, onde[0], onde[1], frente[0], age == fura ? 0 : a, b, foi);
            }
            if (age == chega) {
                fimDaLinha(g, onde[1], quebra, foi);
            }
            for (int i = 0; i < 6; i++) {
                if (age == chega + 3 + i * 2) {
                    g.som(onde[0].lerp(onde[1], .15 + i * .14), ModSounds.LUFFY_RAIO_ACERTA, .55f);
                }
            }
            if (age >= larga) {
                g.livra();
                acabou.run();
                return true;
            }
            return false;
        });
    }

    // The furrow, in pieces so it follows the ground, and cut through whatever stands higher (houses, a hill).
    private static void abreVala(Golpe g, Vec3 de, Vec3 fim, Vec3 frente, boolean alguem) {
        ServerLevel level = g.level;
        Set<Long> feito = new HashSet<>();
        if (alguem) {
            // they are left standing on a bit of ground of their own
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    if (x * x + z * z < 4) {
                        feito.add(net.minecraft.core.BlockPos.asLong(net.minecraft.util.Mth.floor(de.x) + x, 0, net.minecraft.util.Mth.floor(de.z) + z));
                    }
                }
            }
        }
        double a = Math.hypot(de.x - g.pes.x, de.z - g.pes.z), ini = Math.max(-13, 3 - a), passo = (Rifle.LINHA - ini) / 11;
        for (int i = 0; i < 11; i++) {
            double z0 = ini + passo * i, z1 = z0 + passo, m = (z0 + z1) / 2, r = Rifle.vala(m, 0);
            Vec3 A = de.lerp(fim, Math.max(0, z0) / Rifle.LINHA), B = de.lerp(fim, z1 / Rifle.LINHA), c = de.add(frente.scale(m));
            if (z0 < 0) {
                A = de.add(frente.scale(z0));
            }
            double linha = net.minecraft.util.Mth.lerp(Math.max(0, m) / Rifle.LINHA, de.y, fim.y), chao = Math.min(linha, Kaminari.floor(level, new Vec3(c.x, linha + 1, c.z), linha).y);
            Ruin.trench(level, A, B, r, .8 + r * .62, 1, Math.max(0, (int) (m / Rifle.LINHA * 5)), Ruin.opts().base(Math.floor(chao) - 1).scorch(.6).lip(1.6).seed(11 + i).done(feito));
        }
        RuinNet.debrisLine(level, de.add(frente.scale(4)).add(0, 1, 0), fim.add(0, 1, 0), 150, 16);
    }

    // whoever the bullet goes through between a and b blocks past the fist
    private static void linha(Golpe g, Vec3 de, Vec3 fim, Vec3 frente, double a, double b, Set<LivingEntity> foi) {
        for (LivingEntity e : Kaminari.column(g.level, de.lerp(fim, (a + b) / 2 / Rifle.LINHA), (b - a) / 2 + 9, g.caster)) {
            Vec3 p = e.position().subtract(de);
            double z = p.x * frente.x + p.z * frente.z, x = p.x * frente.z - p.z * frente.x, y = net.minecraft.util.Mth.lerp(Math.clamp(z / Rifle.LINHA, 0, 1), de.y, fim.y);
            if (z < a - 1 || z > b + 1 || Math.abs(x) > Rifle.vala(z, 0) + .5 || e.getY() > y + 9 || e.getY() + e.getBbHeight() < y - 5 || !foi.add(e)) {
                continue;
            }
            LuffyMoves.hit(g.caster, e, RIFLE_LINHA, 30);
            // out of the furrow, to the side they were on
            Vec3 lado = new Vec3(frente.z, 0, -frente.x).scale(x < 0 ? -1 : 1);
            LuffyMoves.launch(g.level, g.caster, e, lado.scale(1.1).add(frente.scale(.9)).add(0, .9, 0));
        }
    }

    private static void fimDaLinha(Golpe g, Vec3 p, boolean quebra, Set<LivingEntity> foi) {
        ServerLevel level = g.level;
        g.som(p, ModSounds.LUFFY_RAIO_ACERTA, 1);
        g.som(p, ModSounds.LUFFY_BAJRANG_ACERTA, 1);
        g.som(p, ModSounds.LUFFY_MERGULHO_ACERTA, .9f);
        for (LivingEntity e : Kaminari.column(level, p, Rifle.BURACO + 2, g.caster)) {
            if (!foi.add(e)) {
                continue;
            }
            Vec3 out = new Vec3(e.getX() - p.x, 0, e.getZ() - p.z);
            double k = Math.min(1, out.length() / (Rifle.BURACO + 2));
            LuffyMoves.hit(g.caster, e, (float) (RIFLE_FIM + (RIFLE_FIM_BEIRA - RIFLE_FIM) * k), 30);
            LuffyMoves.launch(level, g.caster, e, (out.lengthSqr() < .01 ? new Vec3(0, 0, 1) : out.normalize()).scale(2 - .8 * k).add(0, 1.3 - .5 * k, 0));
        }
        if (quebra) {
            Ruin.bowl(level, p.x, p.z, Rifle.BURACO, Rifle.FUNDO, 6, 0, Ruin.opts().rim(.16).scorch(.34).base(Math.floor(p.y) - 1));
            RuinNet.debris(level, p.add(0, 1, 0), 15, 28, .25, 150, 1.5);
        }
        RuinNet.quake(level, p, 1, false, 0xFFE070);
    }

    // ---------- Shift+V: Gomu Gomu no Bajrang Gun ----------

    private static final float BAJRANG_CHEIO = 190f, BAJRANG_PUNHO = 120f, BAJRANG_BEIRA = 45f;
    private static final double BAJRANG_VENTO = 15;

    private static int bk(double t) {
        return (int) Math.round((t - Bajrang.INI) * 20);
    }

    // He jumps up where nobody reaches him, the fist fills until it covers the sky, and comes down with him behind it. Then
    // there is no air left: he falls his own size and the Gear 5 is over. Only before the jump can it be stopped.
    private static void bajrang(Golpe g, Runnable acabou) {
        LivingEntity caster = g.caster;
        ServerLevel level = g.level;
        Vec3[] p = {mira(g, Bajrang.PERTO, Bajrang.LONGE)}, frente = {frente(g, p[0])};
        Quadro[] q = {Quadro.de(g.pes, frente[0])};
        double k = Math.clamp((Gigante.room(level, g.pes) - 4) / Bajrang.ALTO, .15, 1);
        boolean quebra = BlockRules.canBreak(level);
        int sobe = bk(Bajrang.SOBE), enche = bk(Bajrang.ENCHE), desce = bk(Bajrang.DESCE), bate = bk(Bajrang.BATE), volta = bk(Bajrang.VOLTA), cai = bk(Bajrang.CAI), fim = cai + 20;
        double[] fundo = {0};
        LivingEntity[] pego = {null};
        g.vai(frente[0], (float) k, sobe + 2, fim);
        g.som(Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA, .7f);
        Tasks.add(age -> {
            if (age < sobe ? g.quebrou() : g.morreu()) {
                acabou.run();
                return true;
            }
            if (age == sobe - 1) {
                // from here on there is no way back
                Gigante.voa(caster, level, fim);
                SubCommon.busy(caster, fim - sobe);
                g.leva(fim - sobe + 2, a -> q[0].fora(Bajrang.voo(Bajrang.INI + (sobe - 1 + a) / 20.0, k)));
                g.som(g.pes, ModSounds.LUFFY_JET_SOLTA, 1);
                LuffyMoves.rubber(caster, level, g.pes, 1);
            }
            if (age >= sobe) {
                caster.resetFallDistance();
                caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).noFallTicks = 60;
            }
            if (age == sobe + 2) {
                g.som(Luffy.body(caster), ModSounds.LUFFY_BAJRANG_SOLTA, .9f);
            }
            if (age == enche) {
                // the shadow is born where they are now, and stays there
                if (g.vivo(g.alvo)) {
                    p[0] = alcance(g, g.alvo.position(), Bajrang.PERTO, Bajrang.LONGE);
                    frente[0] = frente(g, p[0]);
                    q[0] = Quadro.de(g.pes, frente[0]);
                }
                fundo[0] = quebra ? Gigante.fundo(level, p[0], (int) Bajrang.FUNDO) : 0;
                g.marca(LuffyG5.LUGAR, fundo[0], age, V3.of(p[0]), V3.of(frente[0]));
                g.som(Luffy.body(caster), ModSounds.LUFFY_FUSEN_ENCHE, 1);
                g.som(p[0].add(0, 6, 0), ModSounds.LUFFY_FUSEN_ENCHE, .7f);
            }
            if (age == desce - 1) {
                g.som(p[0].add(0, 30, 0), ModSounds.LUFFY_GEAR_DESCE, 1);
            }
            if (age == bate) {
                pego[0] = esmaga(g, p[0], frente[0], fundo[0], quebra, volta - bate);
            }
            if (age == bate + 2) {
                g.som(p[0], ModSounds.LUFFY_GATLING_NIKA_FIM, .8f);
            }
            if (age == bk(Bajrang.MURCHA)) {
                g.som(Luffy.body(caster), ModSounds.LUFFY_GEAR_DESCE, .9f);
            }
            if (age == volta) {
                Gigante.encolhe(caster, level);
            }
            if (age == cai) {
                g.som(g.pes, ModSounds.LUFFY_MERGULHO_VOLTA, .8f);
                Gigante.esgota(caster, level);
            }
            if (age >= fim) {
                g.livra();
                acabou.run();
                return true;
            }
            return false;
        });
    }

    // The fist is down. Gives back who was right in the middle of it.
    private static LivingEntity esmaga(Golpe g, Vec3 p, Vec3 frente, double fundo, boolean quebra, int preso) {
        ServerLevel level = g.level;
        LivingEntity caster = g.caster, meio = null;
        g.som(p, ModSounds.LUFFY_BAJRANG_ACERTA, 1);
        g.som(p, ModSounds.LUFFY_MERGULHO_ACERTA, 1);
        double perto = 6;
        List<LivingEntity> todos = Kaminari.column(level, p, Bajrang.LARGO + BAJRANG_VENTO + 4, caster);
        for (LivingEntity e : todos) {
            double r = Math.hypot(e.getX() - p.x, e.getZ() - p.z) - (e == g.alvo ? 3 : 0);
            if (r < perto) {
                perto = r;
                meio = e;
            }
        }
        Set<LivingEntity> foi = new HashSet<>();
        for (LivingEntity e : todos) {
            Vec3 d = new Vec3(e.getX() - p.x, 0, e.getZ() - p.z);
            double u = Math.abs(d.x * frente.x + d.z * frente.z) - Bajrang.COMPRIDO, w = Math.abs(d.x * frente.z - d.z * frente.x) - Bajrang.LARGO, fora = Math.max(u, w);
            if (fora > BAJRANG_VENTO) {
                continue;
            }
            foi.add(e);
            com.starkinhon.battlegroundsmod.combat.Defense.breakGuard(e, caster);
            if (fora < 0) {
                // under it: into the bottom of the hole until the fist is gone
                double k = Math.min(1, d.length() / Bajrang.LARGO);
                LuffyMoves.hit(caster, e, (float) (BAJRANG_CHEIO + (BAJRANG_PUNHO - BAJRANG_CHEIO) * k), preso + 14);
                int ate = e == meio ? preso + 12 : preso - 6;
                double chao = fundo > 0 ? p.y - Math.max(0, Bajrang.marca(d.x * frente.z - d.z * frente.x, d.x * frente.x + d.z * frente.z, .5, 1, fundo)) + .6 : e.getY();
                Vec3 baixo = new Vec3(e.getX(), Math.min(e.getY(), chao), e.getZ());
                // never into the bedrock: the depth was measured only under the middle of the fist
                Vec3 aqui = Freeze.overBedrock(e, baixo, Math.max(1, e.getY() - baixo.y));
                Freeze.hold(e, ate, a -> aqui);
                if (e == meio) {
                    g.marca(LuffyG5.BATE, e.getId(), (Bajrang.BATE - Bajrang.INI) * 20, V3.of(aqui), V3.of(frente));
                }
            } else {
                double k = 1 - .6 * fora / BAJRANG_VENTO;
                LuffyMoves.hit(caster, e, (float) (BAJRANG_BEIRA * k), 25);
                LuffyMoves.launch(level, caster, e, d.normalize().scale(2.6 * k).add(0, 1.2 * k, 0));
            }
        }
        LuffyMoves.rubber(caster, level, p, 2);
        LuffyMoves.reverb(level, caster, p, Bajrang.LARGO + BAJRANG_VENTO + 16, 10f, foi);
        if (fundo > 0) {
            Ruin.stamp(level, p.x, p.z, frente.x, frente.z, 46, (u, v, n, h) -> Bajrang.marca(v, u, n, h, fundo), 3, Ruin.opts().base(Math.floor(p.y) - 1).scorch(.36).seed(21));
            for (int i = 0; i < 4; i++) {
                Vec3 lado = frente.yRot((float) (Math.PI / 2 * i + .6));
                RuinNet.debris(level, p.add(lado.scale(28)).add(0, 2, 0), 12, 30, .15, 60, 1.7);
            }
        }
        RuinNet.quake(level, p, 1.2, false, 0xFFE0A0);
        return meio;
    }
}
