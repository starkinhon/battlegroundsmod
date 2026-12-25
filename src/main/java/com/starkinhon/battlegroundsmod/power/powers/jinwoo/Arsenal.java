// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

// What a Jinwoo keeps (saved with the player, kept on death): how many soldiers and mages, the souls he took with their
// names, the names he gave the eight, and his groups. A hundred souls at most, everything counted (Stark 2026-12-25).
public final class Arsenal {
    public static final int MOST = 100, GROUPS = 8, NAME = 24;

    private Arsenal() {
    }

    // {s, m, almas: [{u, t, n}], nomes: {igris: ...}, grupos: [{n, s, m, k, a: [u...]}], u: the next number}
    static CompoundTag of(LivingEntity e) {
        return e.getData(ModAttachments.ARSENAL);
    }

    static ListTag souls(CompoundTag t) {
        if (!t.contains("almas", Tag.TAG_LIST)) {
            t.put("almas", new ListTag());
        }
        return t.getList("almas", Tag.TAG_COMPOUND);
    }

    static ListTag groups(CompoundTag t) {
        if (!t.contains("grupos", Tag.TAG_LIST)) {
            t.put("grupos", new ListTag());
        }
        return t.getList("grupos", Tag.TAG_COMPOUND);
    }

    static int count(CompoundTag t) {
        return Sombras.NAMED.size() + t.getInt("s") + t.getInt("m") + souls(t).size();
    }

    static CompoundTag soul(CompoundTag t, int uid) {
        for (Tag q : souls(t)) {
            if (((CompoundTag) q).getInt("u") == uid) {
                return (CompoundTag) q;
            }
        }
        return null;
    }

    // One more of the troop. False: full.
    static boolean troop(LivingEntity e, boolean mage) {
        CompoundTag t = of(e);
        if (count(t) >= MOST) {
            return false;
        }
        t.putInt(mage ? "m" : "s", t.getInt(mage ? "m" : "s") + 1);
        e.setData(ModAttachments.ARSENAL, t);
        return true;
    }

    // A SubAlma or a divine soul, kept as who they were. Its number, or 0 when full.
    static int take(LivingEntity e, String type, String name) {
        CompoundTag t = of(e);
        if (count(t) >= MOST) {
            return 0;
        }
        int u = t.getInt("u") + 1;
        t.putInt("u", u);
        CompoundTag a = new CompoundTag();
        a.putInt("u", u);
        a.putString("t", type);
        a.putString("n", clean(name));
        souls(t).add(a);
        e.setData(ModAttachments.ARSENAL, t);
        return u;
    }

    static String clean(String s) {
        String o = net.minecraft.util.StringUtil.filterText(s).strip();
        return o.length() > NAME ? o.substring(0, NAME) : o;
    }

    static void rename(ServerPlayer p, int who, String name) {
        CompoundTag t = of(p);
        name = clean(name);
        if (who < 0 && -who <= Sombras.NAMED.size()) {
            CompoundTag n = t.getCompound("nomes");
            n.putString(Sombras.NAMED.get(-who - 1), name);
            t.put("nomes", n);
        } else if (soul(t, who) != null && !name.isEmpty()) {
            soul(t, who).putString("n", name);
        }
        p.setData(ModAttachments.ARSENAL, t);
        Sombras.renamed(p);
        sync(p, false);
    }

    // The only way he ever loses one.
    static void discard(ServerPlayer p, int who, int many) {
        CompoundTag t = of(p);
        if (who == -101 || who == -102) {
            String k = who == -101 ? "s" : "m";
            t.putInt(k, Math.max(0, t.getInt(k) - Math.max(1, many)));
        } else {
            CompoundTag a = soul(t, who);
            if (a != null) {
                souls(t).remove(a);
                Sombras.back(p, x -> x.uid == who);
            }
        }
        p.setData(ModAttachments.ARSENAL, t);
        sync(p, false);
    }

    // f: [place, 1 to erase, soldiers, mages, which of the eight (bits), the souls' numbers...]
    static void group(ServerPlayer p, float[] f, String name) {
        CompoundTag t = of(p);
        ListTag l = groups(t);
        int at = (int) f[0];
        if (f[1] > 0) {
            if (at >= 0 && at < l.size()) {
                l.remove(at);
            }
        } else if (f.length >= 5) {
            CompoundTag g = new CompoundTag();
            g.putString("n", clean(name));
            g.putInt("s", Math.clamp((int) f[2], 0, MOST));
            g.putInt("m", Math.clamp((int) f[3], 0, MOST));
            g.putInt("k", (int) f[4] & 255);
            List<Integer> a = new ArrayList<>();
            for (int i = 5; i < f.length && a.size() < MOST; i++) {
                if (soul(t, (int) f[i]) != null) {
                    a.add((int) f[i]);
                }
            }
            g.putIntArray("a", a);
            if (at >= 0 && at < l.size()) {
                l.set(at, g);
            } else if (l.size() < GROUPS) {
                l.add(g);
            }
        }
        p.setData(ModAttachments.ARSENAL, t);
        sync(p, false);
    }

    // To his own client: everything he has, who is out ("fora": numbers as in rename, how many of the troop) and how long the
    // beaten ones still rest.
    static void sync(ServerPlayer p, boolean open) {
        CompoundTag t = of(p).copy();
        Sombras.report(p, t);
        PacketDistributor.sendToPlayer(p, new ModPayloads.JwArsenal(t, open));
    }
}
