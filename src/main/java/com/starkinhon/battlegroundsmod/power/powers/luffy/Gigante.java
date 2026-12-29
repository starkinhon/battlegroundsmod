// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5.Golpe;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// The Giant, B inside the Gear 5 (Stark 2026-12-29; it had been taken out on 11-30 for being too strong, so it is short,
// spends the rest of the Gear 5, is a bigger target and walks slower). He jumps into the clouds, they close over him, three
// bolts show his shadow, and he comes down on whoever he chose with his whole body behind the foot. Then a few seconds five
// times his size, with four moves of his own, and he deflates and the Gear 5 is over.
public final class Gigante {
    // how long he is a Giant after the stomp (Stark 2026-12-29: 20 s, was 12; the Joy Boy boss keeps 12 where he has no second fight)
    private static final int DURA = 400, DURA_BOSS = 240;
    // least room over a player for it
    private static final double BAIXO = 24;
    private static final double LONGE = 260, PERTO = 5.5;
    public static final double CRATERA = 19, FUNDO = 8;
    private static final float PISAO = 110f, BEIRA = 40f;
    // flat on the ground under the foot this long
    static final int CHATO = 37;
    // sinks, or the ring of who he chose
    public static final int MIRA = 0, TRAVOU = 1;

    private static final int[] TECLAS = {0, 1, 2, PowerData.SLOT_ULT, PowerData.SLOT_SHIFT, PowerData.SLOT_SHIFT + 1, PowerData.SLOT_SHIFT + 2, PowerData.SLOT_SHIFT_ULT};
    private static final ResourceLocation TAMANHO = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "luffy_gigante");

    static final class Run {
        // the ticks (of the world) when he deflates; 0 = still coming down
        long ate;
        boolean armored, over, golpe;
        // what his keys still had to wait for when he became the Giant, and since when
        int[] esperavam;
        long desde;
    }

    static final Map<LivingEntity, Run> RUNS = new WeakHashMap<>();

    private Gigante() {
    }

    // ---------- what the rest of the mod asks ----------

    static int dura(LivingEntity who) {
        return Luffy.usesGearOn(who) || Luffy.semFim(who) ? DURA : DURA_BOSS;
    }

    // He is the Giant (or on his way to it).
    public static boolean is(LivingEntity who) {
        return !RUNS.isEmpty() && RUNS.containsKey(who);
    }

    // Ticks he still has as the Giant; 0 = he isn't one, or he is still coming down.
    public static long falta(LivingEntity who) {
        Run r = RUNS.isEmpty() ? null : RUNS.get(who);
        return r == null || r.ate == 0 || r.over ? 0 : Math.max(0, r.ate - who.level().getGameTime());
    }

    // Inside the clouds and until the foot is down, nothing stuns him.
    public static boolean armored(LivingEntity who) {
        Run r = RUNS.isEmpty() ? null : RUNS.get(who);
        return r != null && r.armored;
    }

    public static void forget(LivingEntity caster) {
        if (RUNS.remove(caster) != null) {
            cresce(caster, false);
        }
    }

    public static void clear() {
        RUNS.clear();
    }

    // ---------- his size ----------

    static void cresce(LivingEntity e, boolean on) {
        muda(e, Attributes.SCALE, Subida.GIGA - 1, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, on);
        muda(e, Attributes.STEP_HEIGHT, 2, AttributeModifier.Operation.ADD_VALUE, on);
        muda(e, Attributes.JUMP_STRENGTH, .3, AttributeModifier.Operation.ADD_VALUE, on);
        muda(e, Attributes.MOVEMENT_SPEED, -.2, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, on);
    }

    // (transient: it never outlives the session)
    private static void muda(LivingEntity e, Holder<Attribute> qual, double quanto, AttributeModifier.Operation como, boolean on) {
        var a = e.getAttribute(qual);
        if (a == null) {
            return;
        }
        a.removeModifier(TAMANHO);
        if (on) {
            a.addTransientModifier(new AttributeModifier(TAMANHO, quanto, como));
        }
    }

    // How high there is room to go over foot, ALTO at most.
    static double room(ServerLevel level, Vec3 foot) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = 2; y <= Subida.ALTO + 10; y++) {
            p.set(foot.x, foot.y + y, foot.z);
            BlockState s = level.getBlockState(p);
            if (!s.is(BlockTags.LOGS) && !(s.getBlock() instanceof LeavesBlock) && !s.getCollisionShape(level, p).isEmpty()) {
                return Math.min(Subida.ALTO, y - 10);
            }
        }
        return Subida.ALTO;
    }

    // ---------- B: up, the storm, and the stomp ----------

    static boolean use(LivingEntity caster, ServerLevel level) {
        if (RUNS.containsKey(caster)) {
            return false;
        }
        Vec3 pes = caster.position();
        double alto = room(level, pes);
        if (alto < BAIXO) {
            SubCommon.warn(caster, "luffy.gigante_teto");
            return false;
        }
        Golpe g = new Golpe(caster, level, LuffyG5.GB);
        g.alvo = LuffyMoves.front(caster, 40);
        LivingEntity alvo = g.alvo;
        Subida v = new Subida(pes, SubCommon.flat(caster.getLookAngle()), alto);
        Run run = new Run();
        RUNS.put(caster, run);
        LuffyMoves.haki(caster, 2);
        // the Gear 5's own clock is now this one's
        int total = Subida.ANDA + dura(caster);
        Luffy.g5Ate(caster, level, total, 400);
        boolean bot = !(caster instanceof Player), quebra = BlockRules.canBreak(level);
        g.vai(v.frente, (float) alto, Subida.ANDA, Subida.ANDA, age -> v.onde(Subida.INI + age / 20.0));
        ArrayDeque<Vec3> track = new ArrayDeque<>();
        LivingEntity[] pisado = {null};
        Tasks.add(age -> {
            boolean gone = !caster.isAlive() || caster.isRemoved() || !g.guard.power().equals(caster.getData(ModAttachments.POWER).power);
            if (run.over || gone || !run.armored && g.guard.broken()) {
                corta(g, run, gone);
                return true;
            }
            PowerData data = caster.getData(ModAttachments.POWER);
            data.noFallTicks = Math.max(data.noFallTicks, 200);
            caster.resetFallDistance();
            sobe(g, age);
            if (age == 17) {
                run.armored = true;
                cresce(caster, true);
            }
            if (age >= 14 && age <= Subida.TRAVA && (age % 2 == 0 || age == Subida.TRAVA)) {
                if (bot && alvo != null && alvo.isAlive()) {
                    Kaminari.turn(caster, alvo, 30);
                    track.addLast(alvo.position());
                    if (track.size() > 4) {
                        track.removeFirst();
                    }
                }
                Vec3 p = bot ? Kaminari.lead(level, alvo, track, pes, caster) : Kaminari.aim(level, caster, pes, caster.getEyePosition(), caster.getLookAngle(), LONGE);
                boolean trava = age == Subida.TRAVA;
                if (trava) {
                    p = Kaminari.help(caster, level, p);
                }
                Vec3 d = p.subtract(v.poleiro());
                d = new Vec3(d.x, 0, d.z);
                Vec3 rumo = d.lengthSqr() < 9 ? v.frente : d.normalize();
                int fundo = quebra ? fundo(level, p, (int) FUNDO) : 0;
                v.mira(p, rumo, p.y - fundo);
                SubNet.send(level, SubNet.LUFFY_G5_MARCA, caster.getId(), p, rumo, LuffyG5.LUGAR, trava ? fundo > 0 ? 2 + fundo : TRAVOU : MIRA, age);
            }
            if (age == Subida.PISOU) {
                pisado[0] = pisa(g, v, quebra);
            }
            if (age == Subida.PISOU + CHATO && pisado[0] != null && pisado[0].isAlive()) {
                // unsticks from the ground, and off they go
                LuffyMoves.launch(level, caster, pisado[0], v.rumo.scale(1.5).add(0, 1.3, 0));
            }
            if (age < Subida.ANDA) {
                return false;
            }
            run.armored = false;
            run.ate = level.getGameTime() + dura(caster);
            Freeze.freeOwn(caster);
            assenta(caster, level, v.fica());
            g.livra();
            limpa(caster, level, run);
            reina(caster, level, run, g.guard.power());
            return true;
        }, () -> corta(g, run, false));
        return true;
    }

    // the sounds of the way up, the storm and the way down
    private static void sobe(Golpe g, int age) {
        Vec3 c = Luffy.body(g.caster);
        switch (age) {
            case 2 -> g.som(c, ModSounds.LUFFY_BATE_MOLA, .5f);
            case 7 -> {
                g.som(g.pes, ModSounds.LUFFY_JET_SOLTA, 1);
                LuffyMoves.rubber(g.caster, g.level, g.pes, .6);
            }
            case 15 -> g.som(g.pes.add(0, 40, 0), ModSounds.LUFFY_PALMA_SOLTA, .6f);
            case 47, 91 -> g.som(g.pes.add(0, 60, 0), ModSounds.LUFFY_RAIO_ACERTA, age == 47 ? .6f : .9f);
            case 69 -> g.som(g.pes.add(0, 60, 0), ModSounds.LUFFY_RAIO_PEGA, .9f);
            case 110 -> g.som(g.pes.add(0, 50, 0), ModSounds.LUFFY_PALMA_SOLTA, 1);
            case 117 -> g.som(g.pes.add(0, 40, 0), ModSounds.LUFFY_BAJRANG_SOLTA, .9f);
            default -> {
            }
        }
    }

    // How far down the ground there gives way (bedrock and the like stop it).
    static int fundo(ServerLevel level, Vec3 p, int ate) {
        BlockPos b = BlockPos.containing(p.x, p.y - .1, p.z);
        for (int i = 0; i < ate; i++) {
            BlockState s = level.getBlockState(b.below(i));
            if (b.getY() - i <= level.getMinBuildHeight() || !s.isAir() && (BlockRules.keeps(s) || s.getDestroySpeed(level, b.below(i)) < 0)) {
                return i;
            }
        }
        return ate;
    }

    // The foot is down. Gives back who is flat under it.
    static LivingEntity pisa(Golpe g, Subida v, boolean quebra) {
        LivingEntity caster = g.caster, chato = null;
        ServerLevel level = g.level;
        Vec3 p = v.alvo;
        g.som(p, ModSounds.LUFFY_BAJRANG_ACERTA, 1);
        g.som(p, ModSounds.LUFFY_MERGULHO_ACERTA, .9f);
        Set<LivingEntity> foi = new HashSet<>();
        double perto = PERTO;
        for (LivingEntity e : Kaminari.column(level, p, PERTO, caster)) {
            double r = Math.hypot(e.getX() - p.x, e.getZ() - p.z);
            if (r < perto && Math.abs(e.getY() - p.y) < 9) {
                perto = r;
                chato = e;
            }
        }
        for (LivingEntity e : Kaminari.column(level, p, CRATERA + 3, caster)) {
            double r = Math.hypot(e.getX() - p.x, e.getZ() - p.z), k = Mth.clamp((r - PERTO) / (CRATERA + 3 - PERTO), 0, 1);
            foi.add(e);
            Defense.breakGuard(e, caster);
            LuffyMoves.hit(caster, e, (float) Mth.lerp(k, PISAO, BEIRA), e == chato ? 60 : 30);
            if (e == chato) {
                Vec3 aqui = Freeze.overBedrock(e, new Vec3(p.x, v.solo, p.z), Math.max(1, p.y - v.solo));
                Freeze.hold(e, CHATO, a -> aqui);
                SubNet.send(level, SubNet.LUFFY_G5_MARCA, caster.getId(), p, v.rumo, LuffyG5.BATE, e.getId(), Subida.PISOU);
                continue;
            }
            Vec3 out = new Vec3(e.getX() - p.x, 0, e.getZ() - p.z);
            out = out.lengthSqr() < .25 ? v.rumo : out.normalize();
            LuffyMoves.launch(level, caster, e, out.scale(2.3 - .9 * k).add(0, 1.4 - .5 * k, 0));
        }
        LuffyMoves.rubber(caster, level, p, 1.8);
        LuffyMoves.reverb(level, caster, p, CRATERA + 16, 10f, foi);
        SubNet.send(level, SubNet.LUFFY_DENT, 0, p, Vec3.ZERO, 14, 160, 1);
        if (quebra) {
            Ruin.bowl(level, p.x, p.z, CRATERA, Math.max(1, p.y - v.solo), 6, 0, Ruin.opts().rim(.22).base(Math.floor(p.y) - 1));
            RuinNet.debris(level, p.add(0, 1, 0), 14, 26, .2, 150, 1.4);
        }
        return chato;
    }

    // He stands there for real now: on whatever ground there is.
    static void assenta(LivingEntity caster, ServerLevel level, Vec3 p) {
        AABB caixa = caster.getDimensions(caster.getPose()).makeBoundingBox(p);
        for (int i = 0; i < 24 && !level.noCollision(caster, caixa.move(0, i * .5, 0).deflate(.01)); i++) {
            abre(caster, level, caixa.move(0, i * .5, 0));
            if (level.noCollision(caster, caixa.move(0, i * .5, 0).deflate(.01))) {
                p = p.add(0, i * .5, 0);
                break;
            }
            if (i == 23) {
                p = p.add(0, 12, 0);
            }
        }
        caster.teleportTo(p.x, p.y, p.z);
        caster.setDeltaMovement(Vec3.ZERO);
        caster.hurtMarked = true;
    }

    // What stands in the way of somebody that size goes (nothing under his feet, nothing with things inside).
    private static void abre(LivingEntity caster, ServerLevel level, AABB caixa) {
        if (!BlockRules.canBreak(level)) {
            return;
        }
        int n = 0;
        Vec3 frente = SubCommon.flat(caster.getLookAngle());
        for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(caixa.minX, caixa.minY + 1.6, caixa.minZ), BlockPos.containing(caixa.maxX, caixa.maxY, caixa.maxZ))) {
            BlockState s = level.getBlockState(q);
            if (s.isAir() || s.getCollisionShape(level, q).isEmpty() || BlockRules.keeps(s) || s.getDestroySpeed(level, q) < 0) {
                continue;
            }
            Vec3 vai = frente.scale(.3 + .5 * SubCommon.RANDOM.nextDouble()).add((SubCommon.RANDOM.nextDouble() - .5) * .3, .2 + .3 * SubCommon.RANDOM.nextDouble(), (SubCommon.RANDOM.nextDouble() - .5) * .3);
            if (SubCommon.RANDOM.nextFloat() > .3f || !BlocosVoando.tear(level, q.immutable(), s, vai)) {
                BlockRules.air(level, q.immutable());
            }
            if (++n > 220) {
                return;
            }
        }
    }

    // ---------- his few seconds ----------

    static void reina(LivingEntity caster, ServerLevel level, Run run, String power) {
        Vec3[] antes = {caster.position()};
        double[] andou = {0};
        Tasks.add(age -> {
            if (run.over || RUNS.get(caster) != run) {
                return true;
            }
            if (!caster.isAlive() || caster.isRemoved() || !power.equals(caster.getData(ModAttachments.POWER).power)) {
                acaba(caster, run);
                return true;
            }
            PowerData data = caster.getData(ModAttachments.POWER);
            data.noFallTicks = Math.max(data.noFallTicks, 60);
            if (!run.golpe) {
                if (age % 2 == 0) {
                    abre(caster, level, caster.getBoundingBox().inflate(.4, 0, .4));
                }
                // the ground feels each of his steps
                Vec3 p = caster.position();
                andou[0] += Math.min(1.5, Math.hypot(p.x - antes[0].x, p.z - antes[0].z));
                antes[0] = p;
                if (andou[0] > 6.4 && caster.onGround()) {
                    andou[0] = 0;
                    LuffyMoves.rubber(caster, level, p, .35);
                    com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound.loose(level, p, ModSounds.LUFFY_MERGULHO_ACERTA, .35f, 1.1f);
                    RuinNet.quake(level, p, .16, false, 0xFFFFFF);
                }
            }
            if (level.getGameTime() < run.ate || run.golpe || data.busyTicks > 0) {
                return false;
            }
            murcha(caster, level, run, power);
            return true;
        }, () -> acaba(caster, run));
    }

    // Out of air: he goes round like a balloon let go, lands sitting, and the Gear 5 is over with it. (Only the scene flies:
    // for the game he stays where he was, so his camera does too.)
    static void murcha(LivingEntity caster, ServerLevel level, Run run, String power) {
        Golpe g = new Golpe(caster, level, LuffyG5.GFIM);
        double teto = Math.max(1, Math.min(15, room(level, g.pes)));
        Vec3 frente = SubCommon.flat(caster.getLookAngle());
        int fim = (int) Math.round(Subida.VOA * 20);
        cresce(caster, false);
        devolve(caster, level, run);
        Luffy.g5Ate(caster, level, fim, 100);
        g.vai(frente, (float) teto, fim + 20, 0, age -> g.pes);
        g.som(Luffy.body(caster), ModSounds.LUFFY_GEAR_DESCE, 1);
        Tasks.add(age -> {
            boolean gone = !caster.isAlive() || caster.isRemoved() || !power.equals(caster.getData(ModAttachments.POWER).power);
            if (gone) {
                acaba(caster, run);
                return true;
            }
            caster.resetFallDistance();
            if (age == fim) {
                g.som(g.pes, ModSounds.LUFFY_MERGULHO_VOLTA, .8f);
                acaba(caster, run);
                Luffy.starve(caster, level);
            }
            if (age >= fim + 20) {
                g.livra();
                return true;
            }
            return false;
        }, () -> acaba(caster, run));
    }

    static void acaba(LivingEntity caster, Run run) {
        run.over = true;
        run.armored = false;
        RUNS.remove(caster, run);
        cresce(caster, false);
    }

    // Cut on the way up, or dead: he falls his own size, and the Gear 5 goes on with what it had... spent.
    private static void corta(Golpe g, Run run, boolean gone) {
        boolean tava = !run.over;
        acaba(g.caster, run);
        Freeze.freeOwn(g.caster);
        SubNet.send(g.level, SubNet.LUFFY_G5_CORTA, g.caster.getId(), g.caster.position(), Vec3.ZERO, LuffyG5.GB, 0, 0);
        PowerData data = g.caster.getData(ModAttachments.POWER);
        data.noFallTicks = Math.max(data.noFallTicks, 200);
        if (tava && !gone) {
            // the try costs him the rest of it too, but not at once
            Luffy.g5Ate(g.caster, g.level, dura(g.caster), 0);
            data.busyTicks = 0;
        }
    }

    // ---------- his keys ----------

    // The Giant's keys are other moves: what the Gear 5's still had to wait doesn't hold them, and comes back after.
    static void limpa(LivingEntity caster, ServerLevel level, Run run) {
        PowerData data = caster.getData(ModAttachments.POWER);
        run.esperavam = data.cooldowns.clone();
        run.desde = level.getGameTime();
        for (int s : TECLAS) {
            data.cooldowns[s] = 0;
        }
        LuffyG5.espera(caster, level, -20);
    }

    private static void devolve(LivingEntity caster, ServerLevel level, Run run) {
        if (run.esperavam == null) {
            return;
        }
        PowerData data = caster.getData(ModAttachments.POWER);
        int foi = (int) (level.getGameTime() - run.desde);
        for (int s : TECLAS) {
            data.cooldowns[s] = Math.max(0, run.esperavam[s] - foi);
        }
        run.esperavam = null;
        LuffyG5.espera(caster, level, 0);
    }

    // ---------- the Bajrang Gun spends all that is left of him ----------

    // off the ground: nothing stops him any more, and the Gear 5 lasts until he falls
    static void voa(LivingEntity caster, ServerLevel level, int ate) {
        Run run = RUNS.get(caster);
        if (run != null) {
            run.armored = true;
            Luffy.g5Ate(caster, level, ate, 100);
        }
    }

    // out of air, his own size again
    static void encolhe(LivingEntity caster, ServerLevel level) {
        Run run = RUNS.get(caster);
        if (run != null) {
            run.armored = false;
            cresce(caster, false);
            devolve(caster, level, run);
        }
    }

    // back on the ground: it is over, and so is the Gear 5
    static void esgota(LivingEntity caster, ServerLevel level) {
        Run run = RUNS.get(caster);
        if (run != null) {
            acaba(caster, run);
            Luffy.starve(caster, level);
        }
    }

    static boolean usa(LivingEntity caster, ServerLevel level, int tecla) {
        Run run = RUNS.get(caster);
        if (run == null || run.ate == 0 || run.over || run.golpe || !LuffyG5.pode(caster, level)) {
            return false;
        }
        if (!(caster instanceof net.minecraft.world.entity.player.Player)) {
            // a boss with no plan has no Shift and no idea that X is dead here: the big fist is how he ends it
            int quer = LuffyG5.pedido(caster);
            tecla = quer >= 0 ? quer : run.ate - level.getGameTime() < 110 ? LuffyG5.SV : tecla == LuffyG5.X ? LuffyG5.Z : tecla;
        }
        int qual = switch (tecla) {
            case LuffyG5.Z -> LuffyG5.GZ;
            case LuffyG5.C -> LuffyG5.GC;
            case LuffyG5.V -> LuffyG5.GV;
            case LuffyG5.SV -> LuffyG5.GSV;
            default -> -1;
        };
        if (qual < 0) {
            return false;
        }
        LuffyMoves.haki(caster, 2);
        Golpe g = new Golpe(caster, level, qual);
        run.golpe = true;
        GiganteGolpes.usa(g, () -> run.golpe = false);
        return true;
    }
}
