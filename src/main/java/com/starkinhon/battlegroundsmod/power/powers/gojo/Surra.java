// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gojo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Capture;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Glide;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.network.PacketDistributor;

// Gojo's B (asked by Stark 2026-12-29, after his fight with Miguel): a beating at close range. The enemy in reach: he
// steps in and starts right away; farther (up to ALCANCE): the Blue in his palm pulls it onto his fist first. Ten punches,
// an uppercut with the Blue on the knuckles that lifts both, and the big kick that sends it some thirty blocks along the
// ground. Places and times come from the approved preview (SurraLugares, SurraRumo); each client plays the very same clock
// from the first punch on (client/fx/SurraFx), with the cinema camera for the two in it.
public final class Surra {
    public static final int COOLDOWN = 500;
    private static final int COOLDOWN_ERRO = 200;
    // in reach = he starts without the Blue
    private static final double PERTO = 4;
    private static final double ALCANCE = 12;
    private static final double VIEW_DISTANCE = 160;
    // the ten punches and the uppercut (46 together), then the kick
    private static final float[] DANO = {4, 3.5f, 4, 3.5f, 5.5f, 3, 3, 3.5f, 4, 4.5f, 7.5f};
    private static final float DANO_CHUTE = 40;
    // how far apart the two stand on the first punch
    private static final double VAO = 0.9;
    // the one hit can slip away (Ctrl 2x) while both are up, before the kick
    private static final float FOGE_DE = 38.5f, FOGE_ATE = SurraLugares.CHUTE - 3;
    private static final int HOLD = 170;
    // The tunnel through whatever the kicked one meets (Stark 2026-12-29: 3x the body's own hole): half its width, how many
    // times the rest of the flight it runs, and how far the blow goes on through open air before it dies.
    private static final double TUNEL = 5.1;
    private static final int TUNEL_VEZES = 3, TUNEL_VAZIO = 6;

    // payload kinds
    public static final int PALMA = 0, PUXA = 1, GOLPE = 2, VOO = 3, CORTA = 4, ESCAPOU = 5;

    // The beating someone is taking right now, by who takes it.
    private static final Map<LivingEntity, Luta> APANHANDO = new HashMap<>();

    private Surra() {
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        LivingEntity target = SubCommon.aimed(caster, ALCANCE);
        if (target == null) {
            target = SubCommon.aimedLoose(caster, 4.5, 0.5, e -> caster.hasLineOfSight(e));
        }
        if (target == null) {
            target = SubCommon.aimedLoose(caster, ALCANCE, 0.9, e -> caster.hasLineOfSight(e));
        }
        if (target == null || !Combat.isTarget(target, caster) || !Capture.canGrab(caster, target)) {
            SubCommon.warn(caster, "strongest.surra_sem_alvo", (int) ALCANCE);
            return false;
        }
        Vec3 gap = target.position().subtract(caster.position());
        Luta luta = new Luta(caster, target, level);
        if (Math.hypot(gap.x, gap.z) <= PERTO && Math.abs(gap.y) <= 1.2) {
            luta.perto();
        } else {
            luta.longe();
        }
        return true;
    }

    // Ctrl 2x of whoever is taking it: out of the beating while both are in the air. True when the key press was used here.
    public static boolean foge(ServerPlayer player) {
        Luta luta = APANHANDO.get(player);
        return luta != null && luta.foge(player);
    }

    // Whether Ctrl 2x would get this player out right now.
    public static boolean podeFugir(ServerPlayer player) {
        Luta luta = APANHANDO.get(player);
        return luta != null && luta.aberta();
    }

    public static void clear() {
        APANHANDO.clear();
    }

    private static final class Luta {
        final LivingEntity caster;
        final LivingEntity target;
        final ServerLevel level;
        final SubCommon.Guard guard;
        Vec3 frente;
        // where each one is kept until the first punch
        Vec3 cp;
        Vec3 tp;
        Runnable soltaA;
        Runnable soltaB;
        SurraRumo rumo;
        // server tick of the first punch, how many blows went in, and what is over
        long inicio = -1;
        int golpes;
        boolean chutou;
        boolean avisou;
        boolean soltouA;
        boolean fim;
        // damage kept for the kick, so whoever would fall in the middle falls with the kick (never less, never more)
        float guardado;
        int bateu;

        Luta(LivingEntity caster, LivingEntity target, ServerLevel level) {
            this.caster = caster;
            this.target = target;
            this.level = level;
            this.guard = SubCommon.guard(caster);
            Vec3 d = SubCommon.flat(target.position().subtract(caster.position()));
            this.frente = d.lengthSqr() < 1.0E-4 ? SubCommon.flat(caster.getLookAngle()).normalize() : d.normalize();
            this.cp = caster.position();
            this.tp = target.position();
            this.bateu = caster.getLastHurtByMobTimestamp();
        }

        void envia(int kind, float... nums) {
            List<Float> list = new ArrayList<>(nums.length);
            for (float n : nums) {
                list.add(n);
            }
            Vec3 zero = rumo != null ? rumo.zero : caster.position();
            PacketDistributor.sendToPlayersNear(level, null, zero.x, zero.y, zero.z, VIEW_DISTANCE,
                    new ModPayloads.Surra(kind, caster.getId(), target.getId(), zero, frente, list));
        }

        boolean sumiu() {
            return !target.isAlive() || target.isRemoved() || target.level() != caster.level();
        }

        // Missed, blocked, or cut before the first punch: everyone goes on from where they are.
        boolean errou() {
            fim = true;
            solta();
            SubCommon.pose(caster, "");
            if (soltaB != null) {
                SubCommon.pose(target, "");
            }
            envia(CORTA);
            // set after the full one, which PowerLogic puts on when the key is accepted
            com.starkinhon.battlegroundsmod.power.SkillSwap.capCooldown(caster, "strongest", PowerData.SLOT_EXTRA, COOLDOWN_ERRO);
            if (caster instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.power.PowerLogic.sync(player);
            }
            return true;
        }

        void solta() {
            if (soltaA != null) {
                soltaA.run();
            }
            if (soltaB != null) {
                soltaB.run();
            }
        }

        // ---------- the way in ----------

        // In reach: the step and the first punch. The target is still free: whoever gets out of the way is not hit.
        void perto() {
            Vec3 from = caster.position();
            SubCommon.busy(caster, SurraLugares.PERTO + 3);
            SubCommon.pose(caster, "gojo.surra_perto");
            soltaA = Freeze.holdLookFree(caster, SurraLugares.PERTO + 4, a -> cp);
            float z0 = SurraLugares.PERTO_Z[0], z1 = SurraLugares.PERTO_Z[SurraLugares.PERTO * 2];
            Tasks.add(age -> {
                if (guard.broken() || sumiu()) {
                    return errou();
                }
                SubCommon.busy(caster, 3);
                Vec3 d = SubCommon.flat(target.position().subtract(caster.position()));
                if (age < SurraLugares.PERTO && d.lengthSqr() > 0.2) {
                    frente = d.normalize();
                }
                face(caster, target.position());
                float k = (SurraRumo.le(SurraLugares.PERTO_Z, Math.min(age + 1, SurraLugares.PERTO)) - z0) / (z1 - z0);
                Vec3 alvo = target.position().subtract(frente.scale(VAO));
                // never farther than a step and a half: a target that ran is missed, not chased
                Vec3 passo = alvo.subtract(from);
                if (passo.length() > PERTO + 0.6) {
                    passo = passo.normalize().scale(PERTO + 0.6);
                }
                Vec3 vai = from.add(passo.x * k, 0, passo.z * k);
                double floor = floorBelow(level, vai.add(0, 0.6, 0));
                double y = caster.onGround() || Math.abs(floor - from.y) <= 1.1 ? Mth.clamp(floor, from.y - 1.1, from.y + 1.1) : from.y;
                vai = new Vec3(vai.x, y, vai.z);
                if (level.noCollision(caster, caster.getBoundingBox().move(vai.subtract(caster.position())).deflate(0.05))) {
                    cp = vai;
                }
                if (age < SurraLugares.PERTO) {
                    return false;
                }
                Vec3 g = target.position().subtract(caster.position());
                if (Math.hypot(g.x, g.z) > 2.6 || Math.abs(g.y) > 1.6 || !Capture.canGrab(caster, target)) {
                    return errou();
                }
                return primeiro();
            }, this::cancelou);
        }

        // Far: the palm opens, the Blue takes the target and it comes onto the fist.
        void longe() {
            SubCommon.busy(caster, SurraLugares.LONGE + 3);
            SubCommon.pose(caster, "gojo.surra_longe");
            envia(PALMA);
            MoveSound.own(level, caster.position().add(0, 1.3, 0), ModSounds.GOJO_AZUL_JUNTA);
            Vec3 from = caster.position();
            soltaA = Freeze.holdLookFree(caster, SurraLugares.LONGE + 4, a -> cp);
            Vec3[] start = {null};
            float a0 = SurraLugares.LONGE_A_Z[0];
            int p = SurraLugares.PUXA;
            float b0 = SurraRumo.le(SurraLugares.LONGE_B_Z, p), b1 = SurraRumo.le(SurraLugares.LONGE_B_Z, SurraLugares.LONGE);
            float h0 = SurraRumo.le(SurraLugares.LONGE_B_H, p);
            Tasks.add(age -> {
                if (guard.broken() || sumiu()) {
                    return errou();
                }
                SubCommon.busy(caster, 3);
                face(caster, target.position());
                if (age < p) {
                    Vec3 d = SubCommon.flat(target.position().subtract(from));
                    if (d.lengthSqr() > 0.2) {
                        frente = d.normalize();
                    }
                    return false;
                }
                if (age == p) {
                    if (target.position().distanceTo(from) > ALCANCE + 3 || !caster.hasLineOfSight(target) || !Capture.canGrab(caster, target)) {
                        return errou();
                    }
                    // here, not on the first punch: whoever is held by the pull can't keep a guard up
                    if (Defense.blockGrab(target, caster)) {
                        return errou();
                    }
                    start[0] = target.position();
                    tp = start[0];
                    Capture.take(target);
                    Capture.grabbed(target, caster, SurraLugares.LONGE - p + 4);
                    soltaB = Freeze.hold(target, SurraLugares.LONGE - p + 6, a -> tp);
                    Freeze.face(target, yaw(frente.scale(-1)), 0);
                    SubCommon.pose(target, "gojo.surra_puxado");
                    MoveSound.own(level, target.position(), ModSounds.GOJO_FLASH_PUXA);
                    envia(PUXA);
                }
                cp = from.add(frente.scale(SurraRumo.le(SurraLugares.LONGE_A_Z, age + 1) - a0));
                float k = Mth.clamp((SurraRumo.le(SurraLugares.LONGE_B_Z, age + 1) - b0) / (b1 - b0), 0, 1);
                Vec3 end = from.add(frente.scale(SurraRumo.le(SurraLugares.LONGE_A_Z, SurraLugares.LONGE) - a0 + VAO));
                float salto = Math.max(0, SurraRumo.le(SurraLugares.LONGE_B_H, age + 1) - Mth.lerp(k, h0, SurraRumo.EM_PE));
                tp = start[0].lerp(end, k).add(0, k >= 1 ? 0 : salto, 0);
                if (age < SurraLugares.LONGE) {
                    return false;
                }
                return primeiro();
            }, this::cancelou);
        }

        // ---------- the beating ----------

        // The first punch lands: from here on both are on the preview's rails. True = over (blocked).
        boolean primeiro() {
            if (Defense.blockGrab(target, caster)) {
                return errou();
            }
            fim = false;
            Vec3 zero = new Vec3(target.getX(), caster.getY(), target.getZ()).subtract(frente.scale(SurraRumo.le(SurraLugares.B_Z, 0)));
            rumo = new SurraRumo(zero, frente, limite(zero), alto(zero));
            Runnable antesA = soltaA, antesB = soltaB;
            Capture.take(target);
            Capture.grabbed(target, caster, (int) SurraRumo.real(SurraLugares.CHUTE));
            inicio = level.getGameTime();
            soltaA = Freeze.holdDriven(caster, HOLD, a -> rumo.bate(agora()), 14);
            soltaB = Freeze.holdDriven(target, HOLD, a -> onde(), 14);
            if (antesA != null) {
                antesA.run();
            }
            if (antesB != null) {
                antesB.run();
            }
            Glide.turn(caster, yaw(frente), 0);
            Glide.turn(target, yaw(frente.scale(-1)), 0);
            Stun.apply(target, 30);
            APANHANDO.put(target, this);
            envia(GOLPE, rumo.limite, rumo.alto);
            Tasks.add(age -> bate(), this::cancelou);
            // The one hit is carried to the end of the slide by a task of its own, whatever happens to Gojo after the kick.
            Tasks.addSystem(age -> leva());
            return true;
        }

        float agora() {
            return inicio < 0 ? 0 : SurraRumo.relogio(level.getGameTime() - inicio);
        }

        // Where the one hit is now: on the rails, and once it slides on the ground, down into the furrow opening under it.
        double fundo = Double.NaN;

        Vec3 onde() {
            float a = agora();
            Vec3 p = rumo.apanha(a);
            if (rumo.voo == null || a < SurraLugares.CAI + 1) {
                return p;
            }
            double y = Double.isNaN(fundo) ? p.y : Math.min(p.y, fundo);
            fundo = Math.max(y - 0.5, Math.min(p.y, floorBelow(level, new Vec3(p.x, y - 0.4, p.z))));
            return new Vec3(p.x, fundo, p.z);
        }

        // How far the target can be pushed before a wall stops it (both are then pulled back by what is missing).
        float limite(Vec3 zero) {
            double w = target.getBbWidth() / 2, h = target.getBbHeight();
            for (float z = 1; z < 2.6f; z += 0.1f) {
                Vec3 p = zero.add(frente.scale(z));
                if (!level.noCollision(target, new AABB(p.x - w, p.y + 0.6, p.z - w, p.x + w, p.y + h, p.z + w))) {
                    return Math.max(0.5f, z - 0.1f);
                }
            }
            return 99;
        }

        // How much of the leap fits under the ceiling (1 = all of it).
        float alto(Vec3 zero) {
            double top = Math.max(caster.getBbHeight(), target.getBbHeight()), room = 6;
            for (float z = 0; z <= 2; z += 0.5f) {
                Vec3 p = zero.add(frente.scale(z)).add(0, 1, 0);
                var hit = level.clip(new ClipContext(p, p.add(0, 6, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
                if (hit.getType() != HitResult.Type.MISS) {
                    room = Math.min(room, hit.getLocation().y - zero.y);
                }
            }
            return Mth.clamp((float) ((room - top - 0.1) / 2.52), 0, 1);
        }

        boolean cortado() {
            if (guard.broken() || !chutou && sumiu()) {
                return true;
            }
            // someone else coming in on Gojo cuts it (Stark's fight is one against one only while nobody helps)
            LivingEntity by = caster.getLastHurtByMob();
            return !chutou && caster instanceof Player && by != null && by != target && (by instanceof Player || by instanceof SoulBoss)
                    && caster.getLastHurtByMobTimestamp() > bateu && caster.getLastHurtByMobTimestamp() >= caster.tickCount - 1;
        }

        // Gojo's side, every tick until he is standing again.
        boolean bate() {
            if (fim) {
                return true;
            }
            if (cortado()) {
                corta(CORTA);
                return true;
            }
            float a = agora();
            SubCommon.busy(caster, 3);
            if (!chutou && (level.getGameTime() - inicio) % 10 == 5) {
                Stun.apply(target, 30);
            }
            while (golpes < DANO.length && a >= SurraLugares.HORA[golpes]) {
                fere(DANO[golpes++]);
                if (sumiu()) {
                    corta(CORTA);
                    return true;
                }
            }
            if (!avisou && a >= FOGE_DE && target instanceof ServerPlayer player && com.starkinhon.battlegroundsmod.movement.Movement.teleportReady(player)) {
                avisou = true;
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.soulsbattlegrounds.strongest.surra_foge"), true);
            }
            if (!chutou && a >= SurraLugares.CHUTE) {
                chuta();
            }
            if (a >= SurraLugares.SOLTA) {
                soltaGojo();
                return true;
            }
            return false;
        }

        // A blow that could finish it is kept for the kick: whoever falls, falls with it.
        void fere(float dano) {
            if (guardado > 0 || target.getHealth() + target.getAbsorptionAmount() <= dano * 3) {
                guardado += dano;
                return;
            }
            Combat.hurt(caster, target, dano);
        }

        void cobra() {
            if (guardado > 0 && target.isAlive()) {
                float dano = guardado;
                guardado = 0;
                target.invulnerableTime = 0;
                Combat.hurt(caster, target, dano);
            }
        }

        void chuta() {
            chutou = true;
            golpes = DANO.length + 1;
            APANHANDO.remove(target, this);
            rumo.voo = voo();
            envia(VOO, rumo.voo);
            int resto = (int) Math.ceil(SurraRumo.real(SurraLugares.LEVANTA + 8) - SurraRumo.real(SurraLugares.CHUTE));
            Stun.apply(target, resto);
            if (guardado > 0 || target.getHealth() + target.getAbsorptionAmount() <= DANO_CHUTE * 3) {
                guardado += DANO_CHUTE;    // paid when it hits the ground (leva)
            } else {
                Combat.hurt(caster, target, DANO_CHUTE);
            }
        }

        void soltaGojo() {
            if (soltouA) {
                return;
            }
            soltouA = true;
            if (soltaA != null) {
                soltaA.run();
            }
            desprende(caster);
        }

        // ---------- the one hit ----------

        boolean leva() {
            if (fim) {
                return true;
            }
            if (!chutou) {
                return false;
            }
            if (sumiu()) {
                fim = true;
                solta();
                desprende(caster);
                return true;
            }
            float a = agora();
            Vec3 p = rumo.apanha(a);
            if (BlockRules.canBreak(level) && a < SurraLugares.CHUTE + 18) {
                // Whatever stands in its way is broken through.
                Vec3 q = rumo.apanha(a + 1).add(0, 1.1, 0);
                if (!level.noCollision(target, target.getBoundingBox().move(q.subtract(0, 0.6, 0).subtract(target.position())).inflate(0.4))) {
                    JjCommon.carve(level, q, 1.7, p.add(0, 1, 0).subtract(frente));
                    tunel(a);
                }
            }
            if (a >= SurraLugares.CAI && guardado > 0) {
                cobra();
            }
            if (a >= SurraLugares.CHUTE + (SurraRumo.VOO - 1) / 2f) {
                fim = soltouA;
                if (soltaB != null) {
                    soltaB.run();
                    soltaB = null;
                }
                desprende(target);
                return true;
            }
            return false;
        }

        // The flight, over the ground that is really there: z and y for each half tick of the clock from the kick on.
        float[] voo() {
            float[] v = new float[SurraRumo.VOO * 2];
            boolean fura = BlockRules.canBreak(level);
            float sobra = SurraRumo.le(SurraLugares.B_Z, SurraLugares.CHUTE) - rumo.zApanha(SurraLugares.CHUTE);
            float z = rumo.zApanha(SurraLugares.CHUTE), y = rumo.yApanha(SurraLugares.CHUTE);
            float chao = (float) (floorBelow(level, rumo.em(z, 0.4f)) - rumo.zero.y);
            float cai = 0;
            boolean parou = false;
            double w = target.getBbWidth() / 2, h = target.getBbHeight();
            Vec3 pouso = null;
            for (int i = 0; i < SurraRumo.VOO; i++) {
                float a = SurraLugares.CHUTE + i / 2f;
                if (i > 0) {
                    float querZ = SurraRumo.le(SurraLugares.B_Z, a) - sobra;
                    float querY = Math.max(0, SurraRumo.le(SurraLugares.B_H, a) - SurraRumo.EM_PE) * rumo.alto;
                    if (!parou) {
                        float novo = z;
                        for (float s = z; s < querZ + 0.24f; s += 0.25f) {
                            float at = Math.min(s, querZ);
                            Vec3 p = rumo.em(at, y);
                            if (!fura && !level.noCollision(target, new AABB(p.x - w, p.y + 0.7, p.z - w, p.x + w, p.y + Math.max(h, 1.2), p.z + w))) {
                                parou = true;
                                break;
                            }
                            novo = at;
                        }
                        z = novo;
                    }
                    float piso = (float) (floorBelow(level, rumo.em(z, Math.max(y, chao) - 0.4f)) - rumo.zero.y);
                    if (fura) {
                        // Inside a hill: looked at from inside the rock, the "ground" crept up a little at every step.
                        Vec3 peito = rumo.em(z, chao + 1.5f);
                        var bloco = net.minecraft.core.BlockPos.containing(peito);
                        if (!level.getBlockState(bloco).getCollisionShape(level, bloco).isEmpty()) {
                            piso = chao;
                        }
                    }
                    // up a step it climbs; a hill it goes through
                    chao = piso > chao + 1.1f ? (fura ? chao : piso) : piso;
                    if (querY > chao && !parou && a < SurraLugares.CAI) {
                        y = Math.max(querY, chao);
                    } else if (y > chao) {
                        cai += 0.09f;
                        y = Math.max(chao, y - cai);
                    } else {
                        y = chao;
                        cai = 0;
                    }
                    if (pouso == null && (a >= SurraLugares.CAI || parou) && y <= chao + 0.01f) {
                        pouso = rumo.em(z, y);
                    }
                }
                v[i * 2] = z;
                v[i * 2 + 1] = y;
            }
            Vec3 fundo = rumo.em(z, y);
            // (inside a hill there is no furrow: the tunnel is there, and the furrow would open on the top of the hill)
            if (pouso != null && pouso.distanceTo(fundo) > 1
                    && Ruin.ground(level, Mth.floor(pouso.x), Mth.floor(pouso.z)) <= pouso.y + 3) {
                // the furrow opens under it as it slides
                int espera = (int) Math.ceil(SurraRumo.real(SurraLugares.CAI) - SurraRumo.real(SurraLugares.CHUTE));
                Ruin.trench(level, pouso, fundo, 2.5, 2.5, 7, espera, Ruin.opts());
                Vec3 de = pouso;
                Tasks.addSystem(age -> {
                    if (age < espera) {
                        return false;
                    }
                    BlocosVoando.line(level, de, fundo.subtract(de), 60, 9);
                    return true;
                });
            }
            return v;
        }

        boolean abriu;

        // The wide tunnel, from where it met the wall: ahead of the body while it flies, then the blow goes on alone, narrower
        // and narrower, until it comes out on the other side or runs out.
        void tunel(float a) {
            if (abriu) {
                return;
            }
            abriu = true;
            int n = SurraRumo.VOO - 1;
            double zFim = rumo.voo[n * 2], de = rumo.zApanha(a);
            int comeco = Mth.floor(de), longe = (int) Math.ceil((zFim - de) * TUNEL_VEZES);
            Vec3 chao = rumo.em(0, rumo.voo[n * 2 + 1]);
            int[] ate = {0}, vazio = {0};
            boolean[] boca = {true};
            Tasks.addSystem(age -> {
                int ponta = Math.min(longe, Math.max(ate[0] + 3, (int) (rumo.zApanha(agora() + 1.5f) - de) + 5));
                for (; ate[0] < ponta; ate[0]++) {
                    double u = ate[0] / (double) Math.max(1, longe);
                    boolean corpo = comeco + ate[0] <= zFim + 1;
                    int tirou = fatia(rumo.em(comeco + ate[0], 0), chao.y, TUNEL * (1 - 0.45 * u * u), boca[0]);
                    boca[0] &= tirou == 0;
                    vazio[0] = tirou > 4 ? 0 : vazio[0] + 1;
                    if (!corpo && vazio[0] >= TUNEL_VAZIO) {
                        return true;
                    }
                }
                return ate[0] >= longe;
            });
        }

        // One slice of the tunnel (a block thick, across the flight), its floor the ground the body slides on. How many it took.
        private int fatia(Vec3 onde, double chao, double raio, boolean boca) {
            Vec3 lado = new Vec3(-frente.z, 0, frente.x);
            double meio = chao + raio * 0.7;
            int tirou = 0, voa = boca ? 12 : 2;
            java.util.Set<net.minecraft.core.BlockPos> visto = new java.util.HashSet<>();
            // half steps, so a tunnel dug at an angle to the grid leaves no blocks behind
            for (double v = -raio - 1; v <= raio + 1; v += 0.5) {
                for (double k = 0; k < 1; k += 0.5) {
                    Vec3 c = onde.add(lado.scale(v)).add(frente.scale(k));
                    for (int y = Mth.floor(chao + 0.01); y <= Mth.floor(meio + raio + 1); y++) {
                        net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(c.x, y, c.z);
                        double torto = (Ruin.noise(pos.getX() * 0.45, y * 0.45, pos.getZ() * 0.45, 31) - 0.5) * 1.6;
                        if (Math.hypot(v, y + 0.5 - meio) > raio + torto || !visto.add(pos) || level.getBlockState(pos).isAir()) {
                            continue;
                        }
                        // the first blocks jump back out of the mouth, the others get carried along
                        boolean solta = voa > 0 && (!boca || Math.floorMod(pos.hashCode(), 5) == 0);
                        voa -= solta ? 1 : 0;
                        JjCommon.breakAt(level, pos, boca ? onde.add(frente.scale(3)) : onde.subtract(frente), solta);
                        tirou++;
                        // sand and gravel over it go too, or the roof would come down and bury the one inside
                        net.minecraft.core.BlockPos.MutableBlockPos teto = pos.mutable().move(0, 1, 0);
                        for (int i = 0; i < 24 && y + 1.5 - meio > 0 && level.getBlockState(teto).getBlock() instanceof net.minecraft.world.level.block.FallingBlock; i++) {
                            JjCommon.breakAt(level, teto.immutable(), onde, false);
                            teto.move(0, 1, 0);
                        }
                    }
                }
            }
            return tirou;
        }

        // ---------- the ways out ----------

        boolean aberta() {
            float a = agora();
            return !fim && !chutou && a >= FOGE_DE && a <= FOGE_ATE;
        }

        boolean foge(ServerPlayer player) {
            if (!aberta()) {
                return false;
            }
            Vec3 at = null;
            for (double d : new double[] {5, 4, 6, 3}) {
                Vec3 p = rumo.em(rumo.zBate(agora()) - (float) d, 0);
                Vec3 feet = new Vec3(p.x, floorBelow(level, p.add(0, 0.5, 0)), p.z);
                if (Math.abs(feet.y - rumo.zero.y) < 6 && Combat.canStandAt(player, feet)) {
                    at = feet;
                    break;
                }
            }
            if (at == null) {
                return false;
            }
            corta(ESCAPOU);
            Vec3 olha = SubCommon.flat(caster.position().subtract(at));
            player.connection.teleport(at.x, at.y, at.z, yaw(olha), 0);
            player.setYHeadRot(yaw(olha));
            player.setDeltaMovement(Vec3.ZERO);
            player.resetFallDistance();
            player.removeEffect(com.starkinhon.battlegroundsmod.ModEffects.ATORDOADO);
            return true;
        }

        void corta(int kind) {
            fim = true;
            APANHANDO.remove(target, this);
            boolean voando = chutou && soltaB != null;
            if (voando) {
                // Already kicked: only Gojo's half ends here, the flight goes on.
                fim = false;
                soltaGojo();
                SubCommon.pose(caster, "");
                return;
            }
            solta();
            envia(kind);
            SubCommon.pose(caster, "");
            SubCommon.pose(target, "");
            for (LivingEntity e : new LivingEntity[] {caster, target}) {
                desprende(e);
                if (e.isAlive() && !e.onGround()) {
                    e.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, false, false));
                }
            }
            cobra();
        }

        void cancelou() {
            if (inicio < 0) {
                if (!fim) {
                    errou();
                }
            } else if (!fim && !soltouA) {
                corta(CORTA);
            }
        }

        // Out of whatever block the rails left them in.
        void desprende(LivingEntity e) {
            e.resetFallDistance();
            if (!e.isAlive() || level.noCollision(e, e.getBoundingBox().deflate(0.05))) {
                return;
            }
            Vec3 p = e.position();
            for (double up = 0.25; up <= 3; up += 0.25) {
                for (double back : new double[] {0, -0.6, 0.6}) {
                    Vec3 at = p.add(frente.x * back, up, frente.z * back);
                    if (level.noCollision(e, e.getBoundingBox().move(at.subtract(p)).deflate(0.05))) {
                        e.teleportTo(at.x, at.y, at.z);
                        return;
                    }
                }
            }
        }
    }

    // ---------- small things ----------

    private static float yaw(Vec3 d) {
        return SurraRumo.giro(d);
    }

    // Bosses turn to it; a player's own view is theirs until the first punch.
    private static void face(LivingEntity caster, Vec3 at) {
        if (caster instanceof Player) {
            return;
        }
        Vec3 d = at.subtract(caster.position());
        float yaw = yaw(d);
        caster.setYRot(yaw);
        caster.setYHeadRot(yaw);
        caster.yBodyRot = yaw;
    }

    // The top of the ground under a point, looking far down.
    private static double floorBelow(ServerLevel level, Vec3 at) {
        Vec3 from = at.add(0, 1, 0);
        var hit = level.clip(new ClipContext(from, from.add(0, -96, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        if (hit.getType() != HitResult.Type.MISS) {
            return hit.getLocation().y;
        }
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(at.x), Mth.floor(at.z));
    }
}
