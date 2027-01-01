// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.animal.luta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.Function;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.animal.db.DbCreature;
import com.starkinhon.battlegroundsmod.combat.AirFight;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.combat.Melee;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.universe.Flight;
import com.starkinhon.battlegroundsmod.world.Loaded;

import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;

// A fight between a band of the remade mobs and whoever is around it. The moves, the turns, the tricks and the effects are
// the preview's own code (LutaMod, tools/mobs/remake/mod/luta_mod.js) run by Motor; here is the part only the game knows: the
// ground and the walls, who is there, what a blow does to a player with tier and guard, and what goes out to the clients.
// The fight thinks in flat space around an origin: x and z in blocks, heights above the ground under each one.
public final class Luta {
    // what a blow of the preview (out of 100 of life) is worth in the mod, before the tiers
    private static final float DANO = 4f;
    private static final double VE = 30, LARGA = 44, MOSTRA = 72;
    private static final double DEGRAU = 1.3;
    private static final int FIM_SEM_ALVO = 90;

    private static final class Alvo {
        final LivingEntity e;
        final Scriptable j;
        Vec3 antes;
        double x, z, y, base, vida;
        double vx, vz;
        double lento, trava, areia;
        Runnable solta;
        int cliques, cliqueAte;

        Alvo(LivingEntity e, Scriptable j) {
            this.e = e;
            this.j = j;
            antes = e.position();
        }
    }

    final int id;
    final ServerLevel level;
    final int ox, oy, oz;
    private final Scriptable js;
    final List<Lutador> membros = new ArrayList<>();
    private final Map<Integer, Alvo> alvos = new HashMap<>();
    private final Set<Integer> viu = new HashSet<>();
    private final Long2DoubleOpenHashMap chaos = new Long2DoubleOpenHashMap();
    private final String tipo;
    private final boolean alfa;
    private int semAlvo;
    private double refY;
    private boolean rodando;
    boolean acabou;
    // how many of the band fell to a blow (not run away): the end of a band pays extra
    int vencidos, fugiram;
    Integer tier;
    // a band of the world, not a mission's
    final boolean doMundo;
    Vec3 ultimoLugar;
    ServerPlayer ultimo;

    Luta(int id, List<DbCreature> grupo, LivingEntity alvo) {
        this.id = id;
        DbCreature um = grupo.get(0);
        level = (ServerLevel) um.level();
        ox = Mth.floor(um.getX());
        oy = Mth.floor(um.getY());
        oz = Mth.floor(um.getZ());
        alfa = um.alfa();
        String t = um.ficha().nome;
        for (DbCreature e : grupo) {
            // the puppet fights for its master
            if (e.ficha().nome.equals("marionetista")) {
                t = "marionetista";
            }
        }
        tipo = t;
        tier = com.starkinhon.battlegroundsmod.power.Progression.tierOf(um);
        ultimoLugar = um.position();
        doMundo = !com.starkinhon.battlegroundsmod.universe.MissionMobs.kept(um);
        refY = um.getY() - oy;
        try (Context c = Motor.entra()) {
            Scriptable s = Motor.escopo();
            js = c.newObject(s, "LutaMod", new Object[] {ponte(c, s)});
            poeAlvos(c, s, alvo);
            Scriptable fila = c.newArray(s, 0);
            int i = 0;
            for (DbCreature e : grupo) {
                fila.put(i++, fila, entrada(c, s, e));
            }
            rodando = true;
            chama(c, "abre", tipo, alfa, fila);
        } finally {
            rodando = false;
        }
    }

    private Object chama(Context c, String nome, Object... a) {
        return ((Function) ScriptableObject.getProperty(js, nome)).call(c, Motor.escopo(), js, a);
    }

    // ---------- what the fight's code can ask of the game ----------

    private Scriptable ponte(Context c, Scriptable s) {
        Scriptable p = c.newObject(s);
        Motor.poe(p, "duro", Motor.f(a -> {
            som(SoundEvents.SHIELD_BLOCK, Motor.num(a[0]), Motor.num(a[2]), 0.5f, 1.25f);
            return null;
        }));
        Motor.poe(p, "fala", Motor.f(a -> {
            Alvo v = alvos.get((int) Motor.num(a[1]));
            if (v != null && v.e instanceof ServerPlayer pl) {
                String t = Context.toString(a[0]);
                pl.displayClientMessage(Component.translatableWithFallback(chave(t), t), true);
            }
            return null;
        }));
        Motor.poe(p, "ossos", Motor.f(a -> {
            Fichas.Ficha f = Fichas.doNome(Context.toString(a[0]));
            Fichas.Modelo mo = f.modelo(a.length > 1 ? (int) Motor.num(a[1]) : 0);
            try (Context k = Motor.entra()) {
                Scriptable o = k.newObject(s);
                for (int i = 0; i < mo.ossos().length; i++) {
                    float[] q = mo.p()[i];
                    Motor.poe(o, mo.ossos()[i], k.newArray(s, new Object[] {(double) q[0], (double) q[1], (double) q[2]}));
                }
                return o;
            }
        }));
        Motor.poe(p, "nasce", Motor.f(a -> nasce(Context.toString(a[0]), Motor.num(a[1]), Motor.num(a[2]), Context.toBoolean(a[3]),
                Context.toBoolean(a[5]), s)));
        Motor.poe(p, "treme", Motor.f(a -> {
            float k = (float) Motor.num(a[0]);
            double x = ox + Motor.num(a[1]), z = oz + Motor.num(a[2]);
            for (Alvo v : alvos.values()) {
                if (v.e instanceof ServerPlayer pl) {
                    double d = Math.hypot(pl.getX() - x, pl.getZ() - z);
                    float q = k * (float) Mth.clamp(1.3 - d / 16, 0, 1);
                    if (q > 0.08f) {
                        Melee.tremor(pl, Math.min(q * 1.6f, 1.6f), 6);
                    }
                }
            }
            return null;
        }));
        Motor.poe(p, "fere", Motor.f(a -> fere((int) Motor.num(a[0]), a[1], (float) Motor.num(a[2]), Motor.num(a[3]), Motor.num(a[4]), Motor.num(a[5]),
                Motor.num(a[6]))));
        Motor.poe(p, "morreu", Motor.f(a -> {
            Lutador l = de(a[0]);
            if (l != null) {
                l.vida = 0;
                vencidos++;
                ultimoLugar = l.e.position();
                if (!l.apanhando) {
                    cai(l);
                }
            }
            return null;
        }));
        Motor.poe(p, "chao", Motor.f(a -> (Object) chaoDe(Motor.num(a[0]), Motor.num(a[1]), Motor.num(a[2]))));
        return p;
    }

    // tools/mobs/remake/mod/textos.py writes the language files by the same rule
    private static String chave(String t) {
        String s = java.text.Normalizer.normalize(t.toLowerCase(java.util.Locale.ROOT), java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
        return "luta.soulsbattlegrounds." + s;
    }

    private BlockState piso;

    // The dust and the clods are of the ground they fight on.
    private void corDoChao(Context c) {
        BlockPos p = BlockPos.containing(ultimoLugar.x, oy + refY - 0.2, ultimoLugar.z);
        for (Alvo v : alvos.values()) {
            p = BlockPos.containing(v.e.getX(), oy + v.base - 0.2, v.e.getZ());
            break;
        }
        if (!Loaded.at(level, p)) {
            return;
        }
        BlockState b = level.getBlockState(p);
        if (b.isAir() || b == piso) {
            return;
        }
        piso = b;
        int cor = b.getMapColor(level, p).col;
        if (cor == 0) {
            return;
        }
        if (!b.getFluidState().isEmpty()) {
            chama(c, "chaoCor", 0xd8ecf8, 0x5aa0d8, 0x9ad0f4, 0x3a78b8);
        } else if (b.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK) || b.is(net.minecraft.world.level.block.Blocks.MOSS_BLOCK)) {
            chama(c, "chaoCor", 0xc8ac80, 0x8a6040, cor, 0x6a4628);
        } else {
            chama(c, "chaoCor", mistura(cor, 0xffffff, 0.38f), cor, mistura(cor, 0xffffff, 0.16f), mistura(cor, 0, 0.3f));
        }
    }

    private static int mistura(int a, int b, float k) {
        int o = 0;
        for (int i = 0; i < 24; i += 8) {
            o |= Math.round((a >> i & 255) + ((b >> i & 255) - (a >> i & 255)) * k) << i;
        }
        return o;
    }

    private Lutador de(Object corpo) {
        if (corpo instanceof Scriptable c && !(corpo instanceof org.mozilla.javascript.Undefined)) {
            for (Lutador l : membros) {
                if (l.corpo == c) {
                    return l;
                }
            }
        }
        return null;
    }

    private Scriptable entrada(Context c, Scriptable s, DbCreature e) {
        Lutador l = new Lutador(this, e);
        membros.add(l);
        e.luta = l;
        e.getNavigation().stop();
        l.x = e.getX() - ox;
        l.z = e.getZ() - oz;
        double y = e.getY() - oy, g = chao(l.x, l.z, y, 24);
        l.base = Double.isNaN(g) ? y : g;
        l.posto = e.position();
        Scriptable corpo = c.newObject(s);
        int eid = e.getId();
        Motor.poe(corpo, "id", Motor.f(a -> (Object) (double) eid));
        Motor.poe(corpo, "liga", Motor.f(a -> {
            l.m = (Scriptable) a[0];
            return null;
        }));
        Motor.poe(corpo, "ponto", Motor.f(a -> {
            double[] q = l.ponto(Context.toString(a[0]), (float) Motor.num(a[1]), (float) Motor.num(a[2]), (float) Motor.num(a[3]), (int) Motor.num(a[4]),
                    (float) Motor.num(a[5]), Motor.num(a[6]), Motor.num(a[7]), Motor.num(a[8]), Motor.num(a[9]));
            try (Context k = Motor.entra()) {
                return k.newArray(s, new Object[] {q[0], q[1], q[2]});
            }
        }));
        l.corpo = corpo;
        Scriptable o = c.newObject(s);
        Motor.poe(o, "tipo", l.f.nome);
        Motor.poe(o, "x", l.x);
        Motor.poe(o, "z", l.z);
        Motor.poe(o, "yaw", (double) (-e.getYRot() * Mth.DEG_TO_RAD));
        Motor.poe(o, "chefe", e.chefe());
        Motor.poe(o, "modelo", (double) e.modelo());
        Motor.poe(o, "base", l.base);
        Motor.poe(o, "alto", l.f.voa > 0 ? Math.max(0, y - l.base) : 0.0);
        Motor.poe(o, "ferido", (double) (e.getHealth() / e.getMaxHealth()));
        Motor.poe(o, "brava", e.getLastHurtByMob() != null);
        Motor.poe(o, "P", corpo);
        return o;
    }

    private Object nasce(String nome, double x, double z, boolean chefe, boolean meio, Scriptable s) {
        String eid = Fichas.id(nome);
        var tp = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, eid));
        double g = chao(x, z, refY, 8);
        if (Double.isNaN(g) || !(tp.create(level) instanceof DbCreature e)) {
            return null;
        }
        e.moveTo(ox + x, oy + g, oz + z, 0, 0);
        e.forma(level.random.nextInt(e.ficha().modelos.length), chefe, alfa);
        if (!membros.isEmpty()) {
            e.grupo(membros.get(0).e.grupo());
        }
        level.addFreshEntity(e);
        if (!membros.isEmpty()) {
            com.starkinhon.battlegroundsmod.universe.JujutsuActivities.born(membros.get(0).e, e);
        }
        try (Context c = Motor.entra()) {
            Scriptable o = entrada(c, s, e);
            e.luta.invocado = meio;
            return o;
        }
    }

    // A blow that reached someone. The guard, the dodge, the tier and the rest are Combat's.
    private boolean fere(int alvo, Object corpo, float dano, double vx, double vy, double vz, double y) {
        Alvo v = alvos.get(alvo);
        Lutador l = de(corpo);
        if (l == null) {
            // a blast or a thing left on the ground: it is on the account of whoever is still up
            for (Lutador o : membros) {
                if (!o.e.isRemoved() && (l == null || o.e.isAlive())) {
                    l = o;
                }
            }
        }
        if (v == null || l == null || !v.e.isAlive() || AirFight.dodging(v.e) || Intangible.is(v.e)) {
            return false;
        }
        double ay = v.e.getY() - oy;
        if (!Double.isNaN(y) && (ay > y + l.e.getBbHeight() + 1.1 || ay + v.e.getBbHeight() < y - 1.2)) {
            return false;
        }
        int cool = v.e.invulnerableTime;
        v.e.invulnerableTime = 0;
        boolean foi = Combat.hurt(l.e, v.e, dano * DANO);
        if (!foi) {
            v.e.invulnerableTime = cool;
            return false;
        }
        if (v.solta == null) {
            double k = Math.hypot(vx, vz);
            Combat.push(v.e, new Vec3(vx, 0, vz), Math.min(k * 0.055, 0.9), Mth.clamp(vy * 0.065, -0.5, 0.75));
        }
        if (v.e instanceof ServerPlayer pl) {
            Melee.tremor(pl, 0.5f, 5);
        }
        return true;
    }

    // ---------- blows they take ----------

    // Someone hit it: the fight says how much of it goes in (a shell, a guard, an opening that doubles it).
    float apanha(Lutador l, DamageSource source, float dano) {
        l.golpe = source;
        if (rodando || l.m == null || acabou) {
            return dano;
        }
        Entity de = source.getEntity();
        Alvo v = null;
        if (de instanceof LivingEntity vivo) {
            v = alvos.get(vivo.getId());
            if (v == null && podeLutar(vivo, true)) {
                try (Context c = Motor.entra()) {
                    v = entra(c, Motor.escopo(), vivo);
                }
            }
            if (vivo instanceof ServerPlayer pl) {
                ultimo = pl;
            }
        }
        double an = de != null ? Math.atan2(l.e.getX() - de.getX(), l.e.getZ() - de.getZ()) : Motor.num(l.m, "yaw") + Math.PI;
        float max = l.e.getMaxHealth();
        double k = Motor.num(l.m, "max") / max;
        boolean forte = Combat.technique() || dano > max * 0.14f;
        boolean exp = source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) || Combat.technique() && dano > max * 0.3f;
        double foi;
        l.apanhando = true;
        rodando = true;
        try (Context c = Motor.entra()) {
            foi = Motor.num(chama(c, "apanha", l.m, dano * k, an, forte, exp, v == null ? org.mozilla.javascript.Undefined.instance : v.j));
        } catch (RuntimeException e) {
            falhou(e);
            return dano;
        } finally {
            rodando = false;
            l.apanhando = false;
        }
        if (l.morto()) {
            return Float.MAX_VALUE;
        }
        // it is not down until the fight says so (some get up once)
        return (float) Mth.clamp(foi / k, 0, Math.max(0, l.e.getHealth() - 0.5f));
    }

    private void cai(Lutador l) {
        if (!l.e.isAlive()) {
            return;
        }
        DamageSource s = l.golpe != null ? l.golpe : level.damageSources().generic();
        l.e.setHealth(0);
        l.e.die(s);
    }

    // It died by something the fight did not decide.
    void morreu(Lutador l) {
        if (rodando || l.m == null || l.morto()) {
            return;
        }
        l.apanhando = true;
        rodando = true;
        try (Context c = Motor.entra()) {
            chama(c, "acaba", l.m);
        } catch (RuntimeException e) {
            falhou(e);
        } finally {
            rodando = false;
            l.apanhando = false;
        }
    }

    // A click of someone in this fight: shakes off a grip, sends a shot back, breaks what can be broken.
    private void clique(LivingEntity quem) {
        Alvo v = alvos.get(quem.getId());
        if (v == null || rodando || acabou) {
            return;
        }
        rodando = true;
        try (Context c = Motor.entra()) {
            if (v.solta != null) {
                v.cliques++;
                if (v.cliques >= 4) {
                    Motor.poe(v.j, "esq", 0.34);
                    v.cliques = 0;
                }
            }
            chama(c, "soco", v.j, false);
        } catch (RuntimeException e) {
            falhou(e);
        } finally {
            rodando = false;
        }
    }

    // ---------- the ground ----------

    // Height of the ground of a column near y (origin-relative), at most fundo blocks under it; NaN when there is a wall there.
    private double chao(double x, double z, double y, int fundo) {
        int bx = Mth.floor(ox + x), bz = Mth.floor(oz + z);
        if (!Loaded.at(level, bx, bz)) {
            return Double.NaN;
        }
        double teto = oy + y + DEGRAU;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int de = Mth.floor(teto), ate = Math.max(de - fundo - 2, level.getMinBuildHeight());
        double fx = ox + x - bx, fz = oz + z - bz;
        for (int by = de; by >= ate; by--) {
            BlockState b = level.getBlockState(p.set(bx, by, bz));
            if (b.isAir()) {
                continue;
            }
            VoxelShape v = b.getCollisionShape(level, p);
            if (!v.isEmpty()) {
                double topo = v.max(net.minecraft.core.Direction.Axis.Y, Mth.clamp(fx, 0.01, 0.99), Mth.clamp(fz, 0.01, 0.99));
                if (topo > 0) {
                    return by + topo > teto + 1.0E-4 ? Double.NaN : by + topo - oy;
                }
            }
            if (!b.getFluidState().isEmpty() && level.getFluidState(p.above()).isEmpty()) {
                // in water they wade up to the knee, then they stay on top
                double agua = by + b.getFluidState().getHeight(level, p) - 0.35;
                for (int k = 1; k < 2; k++) {
                    VoxelShape w = level.getBlockState(p.set(bx, by - k, bz)).getCollisionShape(level, p);
                    if (!w.isEmpty()) {
                        return by - k + w.max(net.minecraft.core.Direction.Axis.Y) - oy;
                    }
                }
                return agua - oy;
            }
        }
        return y - fundo;
    }

    // The same for the effects, kept for the tick.
    private double chaoDe(double x, double z, double base) {
        double y = Double.isNaN(base) ? refY : base;
        long k = BlockPos.asLong(Mth.floor(x * 2), Mth.floor(y / 3), Mth.floor(z * 2));
        double g = chaos.getOrDefault(k, Double.NaN);
        if (Double.isNaN(g)) {
            g = chao(x, z, y + 1.2, 5);
            if (Double.isNaN(g) || g < y - 5) {
                g = y;
            }
            chaos.put(k, g);
        }
        return g;
    }

    private boolean cabe(Lutador l, double x, double y, double z) {
        double r = Math.min(l.e.getBbWidth() * 0.5, 0.45), h = Math.min(l.e.getBbHeight(), 1.9);
        return level.noCollision(l.e, new AABB(ox + x - r, oy + y + 0.15, oz + z - r, ox + x + r, oy + y + h, oz + z + r));
    }

    // Takes it where the fight wants it, as far as the world lets it go.
    private void anda(Lutador l) {
        Scriptable m = l.m;
        double x = Motor.num(m, "x"), z = Motor.num(m, "z"), y = Motor.num(m, "y"), alto = Motor.num(m, "alto");
        boolean livre = Motor.sim(m, "gruda") || Motor.sim(m, "oculto"), bateu = false;
        double dx = x - l.x, dz = z - l.z, d = Math.hypot(dx, dz);
        boolean salto = d > 2.5 && !Motor.sim(m, "corre") && !Motor.sim(m, "voo");
        double pe = y + Math.max(0, alto) * 0.7;
        if (livre || salto) {
            double g = chao(x, z, l.base + y + 1.5, 16);
            if (!Double.isNaN(g) && (livre || cabe(l, x, g + y, z))) {
                l.x = x;
                l.z = z;
                l.base = g;
                l.suave = 0;
            } else if (!livre) {
                bateu = true;
            }
        } else if (d > 1.0E-5) {
            int n = Math.max(1, Mth.ceil(d / 0.4));
            for (int i = 0; i < n && !bateu; i++) {
                if (!passo(l, l.x + dx / n, l.z + dz / n, pe)) {
                    bateu = true;
                    // along the wall, if one of the two ways is open
                    if (!passo(l, l.x + dx / n, l.z, pe)) {
                        passo(l, l.x, l.z + dz / n, pe);
                    }
                }
            }
        }
        if (l.f.voa > 0 && !livre) {
            double g = chao(l.x, l.z, l.base + pe, 14);
            double b = Double.isNaN(g) ? l.base : piso(l, g);
            if (Math.abs(b - l.base) > 0.05) {
                l.suave += l.base - b;
                l.base = b;
            }
        }
        // the ground went away from under it
        if (l.queda > 0) {
            y += l.queda;
            Motor.poe(m, "y", y);
            if (Motor.num(m, "gr") <= 0) {
                Motor.poe(m, "gr", 20.0);
            }
            l.queda = 0;
        }
        Motor.poe(m, "x", l.x);
        Motor.poe(m, "z", l.z);
        Motor.poe(m, "base", l.base);
        Motor.poe(m, "bateu", bateu && d > 0.02 ? 1.0 : 0.0);
        l.suave *= alto > 1 ? 0.85 : 0.55;
        double ey = oy + l.base + y + alto + l.suave;
        DbCreature e = l.e;
        float yaw = Mth.wrapDegrees((float) (-Motor.num(m, "yaw") * Mth.RAD_TO_DEG));
        e.setPos(ox + l.x, ey, oz + l.z);
        e.setYRot(yaw);
        e.setXRot(0);
        e.yBodyRot = yaw;
        e.yHeadRot = yaw;
        e.setDeltaMovement(Vec3.ZERO);
        e.fallDistance = 0;
        e.setOnGround(y <= 0.01 && alto <= 0.01);
        l.posto = e.position();
    }

    // What flies keeps to the floor of who it fights, not to the land far under a tower, a bridge or a cliff (the paper cranes
    // sank sixty blocks down from the Angel's Tower).
    private double piso(Lutador l, double g) {
        double perto = 40 * 40, b = g;
        for (Alvo v : alvos.values()) {
            double d = Mth.square(v.x - l.x) + Mth.square(v.z - l.z);
            if (d < perto) {
                perto = d;
                b = v.base > g + 3 ? v.base : g;
            }
        }
        return b;
    }

    private boolean passo(Lutador l, double x, double z, double pe) {
        double g = chao(x, z, l.base + pe, 14);
        if (l.f.voa > 0 && !Double.isNaN(g)) {
            g = piso(l, g);
        }
        if (Double.isNaN(g) || !cabe(l, x, Math.max(g, l.base + pe), z)) {
            return false;
        }
        if (g < l.base - DEGRAU && l.f.voa <= 0) {
            l.queda += l.base - g;
        } else {
            l.suave += l.base - g;
        }
        l.x = x;
        l.z = z;
        l.base = g;
        return true;
    }

    // What others did to its body since the last tick: thrown, held, carried away.
    private void empurroes(Lutador l) {
        Scriptable m = l.m;
        DbCreature e = l.e;
        Vec3 p = e.position(), v = e.getDeltaMovement();
        if (p.distanceToSqr(l.posto) > 0.0025) {
            l.x = p.x - ox;
            l.z = p.z - oz;
            double g = chao(l.x, l.z, p.y - oy, 30);
            l.base = Double.isNaN(g) ? p.y - oy : g;
            l.suave = 0;
            Motor.poe(m, "x", l.x);
            Motor.poe(m, "z", l.z);
            double alto = Motor.num(m, "alto");
            Motor.poe(m, "y", Math.max(0, p.y - oy - l.base - Math.max(0, alto)));
            Motor.poe(m, "vy", 0.0);
        }
        if (v.lengthSqr() > 9.0E-4) {
            double k = 11 * (1 - e.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE) * 0.7);
            Motor.poe(m, "kx", Mth.clamp(Motor.num(m, "kx") * 0.4 + v.x * k, -24, 24));
            Motor.poe(m, "kz", Mth.clamp(Motor.num(m, "kz") * 0.4 + v.z * k, -24, 24));
            if (v.y > 0.15) {
                Motor.poe(m, "y", Math.max(0.02, Motor.num(m, "y")));
                Motor.poe(m, "vy", Math.min(v.y * 15, 22));
                if (Motor.num(m, "gr") <= 0) {
                    Motor.poe(m, "gr", 20.0);
                }
            }
            e.setDeltaMovement(Vec3.ZERO);
        }
        Motor.poe(m, "parado", Stun.real(e) || Freeze.isFrozen(e) ? 1.0 : 0.0);
        if (e.getHealth() != l.vida && e.isAlive() && !l.morto()) {
            Motor.poe(m, "vida", Motor.num(m, "max") * e.getHealth() / e.getMaxHealth());
        }
    }

    // ---------- who they fight ----------

    private boolean podeLutar(LivingEntity e, boolean bateu) {
        if (!e.isAlive() || e.isSpectator() || e.level() != level || e instanceof Player p && p.isCreative()) {
            return false;
        }
        for (Lutador l : membros) {
            if (l.e == e) {
                return false;
            }
        }
        DbCreature um = membros.isEmpty() ? null : membros.get(0).e;
        LivingEntity dono = um == null ? null : com.starkinhon.battlegroundsmod.power.powers.makima.Puppets.ownerOf(um);
        if (dono != null) {
            return e != dono && (e == um.getTarget() || bateu);
        }
        if (um != null && com.starkinhon.battlegroundsmod.universe.NarutoActivities.ally(um)) {
            return !com.starkinhon.battlegroundsmod.universe.NarutoActivities.isAllyOf(um, e) && (e == um.getTarget() || bateu);
        }
        if (um != null && (!um.podeMirar(e) || um.isAlliedTo(e))) {
            return false;
        }
        return e instanceof Player || bateu;
    }

    private Alvo entra(Context c, Scriptable s, LivingEntity e) {
        Scriptable j = (Scriptable) ((Function) ScriptableObject.getProperty(s, "Jogador")).call(c, s, s, new Object[0]);
        Motor.poe(j, "id", (double) e.getId());
        Alvo v = new Alvo(e, j);
        alvos.put(e.getId(), v);
        le(v);
        lista(c, s);
        return v;
    }

    private void lista(Context c, Scriptable s) {
        Motor.poe(js, "js", c.newArray(s, alvos.values().stream().map(v -> (Object) v.j).toArray()));
    }

    private void poeAlvos(Context c, Scriptable s, LivingEntity um) {
        boolean mudou = false;
        for (Iterator<Alvo> it = alvos.values().iterator(); it.hasNext();) {
            Alvo v = it.next();
            if (!podeLutar(v.e, true) || longe(v.e) > LARGA) {
                solta(v);
                Motor.poe(v.j, "morto", 1.0);
                Motor.poe(v.j, "preso", null);
                it.remove();
                mudou = true;
            }
        }
        if (mudou) {
            lista(c, s);
        }
        if (um != null && !alvos.containsKey(um.getId())) {
            entra(c, s, um);
        }
        for (ServerPlayer p : level.players()) {
            if (!alvos.containsKey(p.getId()) && longe(p) < VE * 0.6 && !alvos.isEmpty() && podeLutar(p, false)) {
                entra(c, s, p);
            }
        }
    }

    private double longe(Entity e) {
        double d = 1.0E9;
        for (Lutador l : membros) {
            if (l.e.isAlive()) {
                d = Math.min(d, l.e.distanceToSqr(e));
            }
        }
        return membros.isEmpty() ? Math.sqrt(e.distanceToSqr(ox, oy, oz)) : Math.sqrt(d);
    }

    // Where they are now, in the fight's terms.
    private void le(Alvo v) {
        LivingEntity e = v.e;
        Vec3 p = e.position();
        v.x = p.x - ox;
        v.z = p.z - oz;
        double y = p.y - oy, g = chao(v.x, v.z, y + 0.2, 40);
        v.base = Double.isNaN(g) ? y : g;
        v.y = Math.max(0, y - v.base);
        if (v.y < 0.06) {
            v.y = 0;
        }
        v.vx = (p.x - v.antes.x) * 20;
        v.vz = (p.z - v.antes.z) * 20;
        boolean rapido = Math.hypot(v.vx, v.vz) > 9 || AirFight.dodging(e);
        v.antes = p;
        Scriptable j = v.j;
        double yaw = -e.getYRot() * Mth.DEG_TO_RAD;
        Motor.poe(j, "x", v.x);
        Motor.poe(j, "z", v.z);
        Motor.poe(j, "y", v.y);
        Motor.poe(j, "vx", v.vx);
        Motor.poe(j, "vz", v.vz);
        Motor.poe(j, "vy", 0.0);
        Motor.poe(j, "base", v.base);
        Motor.poe(j, "yaw", yaw);
        Motor.poe(j, "cy", yaw + Math.PI);
        Motor.poe(j, "vel", Math.hypot(v.vx, v.vz));
        v.vida = 100 * e.getHealth() / e.getMaxHealth();
        Motor.poe(j, "vida", v.vida);
        if (Math.hypot(v.vx, v.vz) > 1) {
            double k = Math.hypot(v.vx, v.vz);
            Motor.poe(j, "ix", v.vx / k);
            Motor.poe(j, "iz", v.vz / k);
        }
        if (rapido && v.solta == null) {
            Motor.poe(j, "esq", Math.max(Motor.num(j, "esq"), 0.08));
        }
        v.lento = Motor.num(j, "lento");
        v.trava = Motor.num(j, "trava");
        v.areia = Motor.num(j, "areia");
    }

    // What the fight did to them: pushed, pulled, held, slowed, blinded.
    private void escreve(Alvo v) {
        Scriptable j = v.j;
        LivingEntity e = v.e;
        double x = Motor.num(j, "x"), z = Motor.num(j, "z"), y = Motor.num(j, "y");
        Scriptable preso = Motor.obj(j, "preso");
        if (preso != null && v.solta == null && !Freeze.isFrozen(e)) {
            v.cliques = 0;
            v.solta = Freeze.holdLookFree(e, 200, age -> new Vec3(ox + Motor.num(v.j, "x"), oy + v.base + Motor.num(v.j, "y"), oz + Motor.num(v.j, "z")));
        } else if (preso == null) {
            solta(v);
        }
        if (v.solta == null) {
            Vec3 mais = Vec3.ZERO;
            double dx = x - v.x, dz = z - v.z;
            if (dx * dx + dz * dz > 1.0E-4) {
                mais = mais.add(Mth.clamp(dx, -1.2, 1.2) * 0.6, 0, Mth.clamp(dz, -1.2, 1.2) * 0.6);
            }
            double vx = Motor.num(j, "vx"), vz = Motor.num(j, "vz"), vy = Motor.num(j, "vy");
            if (Math.abs(vx - v.vx) > 0.5 || Math.abs(vz - v.vz) > 0.5) {
                mais = mais.add(vx * 0.05, 0, vz * 0.05);
            }
            if (vy != 0) {
                mais = mais.add(0, Mth.clamp(vy * 0.065, -0.5, 0.8), 0);
            }
            if (Motor.obj(j, "vento") instanceof Scriptable w) {
                mais = mais.add(Motor.num(w.get(0, w)) * 0.02, 0, Motor.num(w.get(1, w)) * 0.02);
            }
            if (mais.lengthSqr() > 1.0E-5) {
                if (e instanceof ServerPlayer pl && Flight.flying(pl)) {
                    if (mais.length() > 0.2) {
                        Combat.push(e, mais, mais.length(), 0);
                    }
                } else {
                    e.setDeltaMovement(e.getDeltaMovement().add(mais));
                    e.hurtMarked = true;
                }
            }
        }
        double vida = Motor.num(j, "vida");
        if (vida < v.vida - 0.05) {
            // drained a little at a time
            Lutador l = null;
            for (Lutador o : membros) {
                if (o.e.isAlive() && (l == null || o.m == preso)) {
                    l = o;
                }
            }
            if (l != null) {
                Combat.hurtQuiet(l.e, e, (float) (v.vida - vida) * DANO);
            }
        }
        double t = Motor.num(j, "lento");
        if (t > v.lento + 0.01) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, (int) (t * 20), 1, false, false));
        }
        t = Motor.num(j, "trava");
        if (t > v.trava + 0.01) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, (int) (t * 20), 5, false, false));
        }
        t = Motor.num(j, "areia");
        if (t > v.areia + 0.01) {
            e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, (int) (t * 20) + 10, 0, false, false));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, (int) (t * 20), 1, false, false));
        }
    }

    private static void solta(Alvo v) {
        if (v.solta != null) {
            v.solta.run();
            v.solta = null;
        }
    }

    // ---------- the tick ----------

    void tick() {
        try (Context c = Motor.entra()) {
            Scriptable s = Motor.escopo();
            chaos.clear();
            rodando = true;
            for (Iterator<Lutador> it = membros.iterator(); it.hasNext();) {
                Lutador l = it.next();
                if (l.m == null) {
                    it.remove();
                    l.e.luta = null;
                } else if (l.e.isRemoved()) {
                    chama(c, "apaga", l.m);
                    it.remove();
                } else {
                    empurroes(l);
                }
            }
            poeAlvos(c, s, null);
            for (Alvo v : alvos.values()) {
                le(v);
            }
            double soma = 0;
            for (Alvo v : alvos.values()) {
                soma += v.base;
            }
            if (!alvos.isEmpty()) {
                refY = soma / alvos.size();
            }
            if (level.getGameTime() % 10 == 0 || piso == null) {
                corDoChao(c);
            }
            Object passo = 0.025;
            chama(c, "passa", passo);
            chama(c, "passa", passo);
            int vivos = 0;
            for (int i = 0; i < membros.size(); i++) {
                Lutador l = membros.get(i);
                anda(l);
                l.vida = l.e.getHealth();
                if (Motor.sim(l.m, "sumiu")) {
                    if (l.e.isAlive()) {
                        // it ran away
                        if (!l.invocado) {
                            fugiram++;
                        }
                        l.e.discard();
                    } else {
                        l.e.remove(Entity.RemovalReason.KILLED);
                    }
                    continue;
                }
                vivos++;
                Scriptable j = Motor.obj(l.m, "J");
                Alvo v = j == null ? null : alvos.get((int) Motor.num(j, "id"));
                if (l.e.isAlive()) {
                    l.e.setTarget(v == null ? null : v.e);
                }
            }
            for (Alvo v : alvos.values()) {
                escreve(v);
            }
            manda(c, s);
            semAlvo = alvos.isEmpty() ? semAlvo + 1 : 0;
            if (vivos == 0) {
                fecha(true);
            } else if (semAlvo > FIM_SEM_ALVO) {
                fecha(false);
            }
        } catch (RuntimeException e) {
            falhou(e);
        } finally {
            rodando = false;
        }
    }

    private void falhou(RuntimeException e) {
        BattlegroundsMod.LOGGER.error("Mob fight of {} failed", tipo, e);
        fecha(false);
    }

    void fecha(boolean vencida) {
        if (acabou) {
            return;
        }
        acabou = true;
        for (Alvo v : alvos.values()) {
            solta(v);
        }
        for (Lutador l : membros) {
            l.e.luta = null;
            if (l.e.isRemoved()) {
                continue;
            }
            if (l.invocado) {
                l.e.discard();
            } else if (l.e.isAlive()) {
                l.e.setTarget(null);
                l.e.setHealth(l.e.getMaxHealth());
                if (l.f.voa <= 0) {
                    l.e.setPos(l.e.getX(), oy + l.base, l.e.getZ());
                }
            } else {
                l.e.remove(Entity.RemovalReason.KILLED);
            }
        }
        ModPayloads.LutaTick fim = new ModPayloads.LutaTick(id, new byte[0]);
        for (ServerPlayer p : level.players()) {
            if (viu.contains(p.getId())) {
                PacketDistributor.sendToPlayer(p, fim);
            }
        }
        if (vencida && vencidos > 0) {
            Lutas.venceu(this);
        }
    }

    java.util.Collection<ServerPlayer> gente() {
        List<ServerPlayer> l = new ArrayList<>();
        for (Alvo v : alvos.values()) {
            if (v.e instanceof ServerPlayer p) {
                l.add(p);
            }
        }
        return l;
    }

    String tipo() {
        return tipo;
    }

    boolean alfa() {
        return alfa;
    }

    // ---------- what goes out ----------

    private FriendlyByteBuf saida;
    private Scriptable caneta;

    private static int curto(double x, int k) {
        return Mth.clamp((int) Math.round(x * k), -32768, 32767);
    }

    private Scriptable caneta(Context c, Scriptable s) {
        if (caneta == null) {
            caneta = c.newObject(s);
            Motor.poe(caneta, "v", Motor.f(a -> {
                saida.writeVarInt((int) Motor.num(a[0]));
                return null;
            }));
            Motor.poe(caneta, "b", Motor.f(a -> {
                saida.writeByte((int) Motor.num(a[0]));
                return null;
            }));
            Motor.poe(caneta, "h", Motor.f(a -> {
                saida.writeShort(curto(Motor.num(a[0]), 256));
                return null;
            }));
            Motor.poe(caneta, "g", Motor.f(a -> {
                saida.writeShort(curto(Motor.num(a[0]), 1000));
                return null;
            }));
            Motor.poe(caneta, "c", Motor.f(a -> {
                saida.writeMedium((int) Motor.num(a[0]));
                return null;
            }));
            Motor.poe(caneta, "o", Motor.f(a -> {
                Lutador l = de(a[0]);
                Vec3 p = l == null ? Vec3.ZERO : l.e.position().subtract(ox, oy, oz);
                saida.writeShort(curto(p.x, 256));
                saida.writeShort(curto(p.y, 256));
                saida.writeShort(curto(p.z, 256));
                return null;
            }));
        }
        return caneta;
    }

    private void manda(Context c, Scriptable s) {
        List<ServerPlayer> perto = new ArrayList<>();
        boolean novo = false;
        for (ServerPlayer p : level.players()) {
            if (longe(p) < MOSTRA || p.distanceToSqr(ox, oy, oz) < 40 * 40) {
                perto.add(p);
                novo |= viu.add(p.getId());
            } else {
                viu.remove(p.getId());
            }
        }
        saida = new FriendlyByteBuf(Unpooled.buffer(512));
        saida.writeInt(ox);
        saida.writeInt(oy);
        saida.writeInt(oz);
        ((Function) ScriptableObject.getProperty(s, "escreve")).call(c, s, s, new Object[] {js, caneta(c, s), novo});
        byte[] b = new byte[saida.readableBytes()];
        saida.readBytes(b);
        ModPayloads.LutaTick m = new ModPayloads.LutaTick(id, b);
        for (ServerPlayer p : perto) {
            PacketDistributor.sendToPlayer(p, m);
        }
    }

    private void som(net.minecraft.sounds.SoundEvent som, double x, double z, float volume, float tom) {
        level.playSound(null, ox + x, oy + refY + 1, oz + z, som, SoundSource.HOSTILE, volume, tom * (0.94f + level.random.nextFloat() * 0.12f));
    }

    static void clicou(List<Luta> lutas, LivingEntity quem) {
        for (Luta l : lutas) {
            l.clique(quem);
        }
    }

    boolean temAlvo(LivingEntity e) {
        return alvos.containsKey(e.getId());
    }
}
