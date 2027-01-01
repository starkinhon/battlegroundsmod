// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.luta;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.animal.db.DbCreature;

import io.netty.buffer.Unpooled;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;

// One fight of the remade mobs as the server tells it, a message a tick (the format is luta_mod.js' escreve). What it says is
// shown from one tick to the next, so that everything moves smoothly; the effects run by themselves once they are born.
final class Cena {
    // numbers of an effect that can move: place, size, turn, opacity, three of the shape's own, how far along it is
    static final int ANDA = 14;

    static final class Folha {
        int forma, mas, est, c0, c1, dono;
        final float[] antes = new float[ANDA], agora = new float[ANDA];
        double nasce;
        float vida, cresce, sem, luz;
        boolean segue, brilho;
    }

    static final class Puf {
        double x, y, z;
        float vx, vy, vz, r, vida, cresce, t, g, gira, chao;
        int cor, tipo;
        float luz;
        boolean parado;
    }

    static final class Peca {
        int forma, cor, op;
        final float[] antes = new float[9], agora = new float[9];
        boolean mudou;
    }

    static final class Solta {
        final float[] antes = new float[7], agora = new float[7];
        boolean yxz, veio;
        Peca[] pecas;
        int bloco, ceu;
    }

    final int id;
    int ox, oy, oz;
    final ArrayDeque<byte[]> fila = new ArrayDeque<>();
    private final List<Desenho> mobs = new ArrayList<>();
    final Map<Integer, Folha> seguem = new HashMap<>();
    final List<Folha> folhas = new ArrayList<>();
    final List<Puf> pufs = new ArrayList<>();
    final Map<Integer, Solta> soltas = new HashMap<>();
    private final Map<Integer, Integer> tocou = new HashMap<>();
    boolean acabou;
    // ticks since something came, and ticks of this client
    private int calado, tique;

    Cena(int id) {
        this.id = id;
    }

    boolean vazia() {
        return acabou && folhas.isEmpty() && pufs.isEmpty();
    }

    void tique(ClientLevel level) {
        tique++;
        // what this tick does not move stays where it got to
        for (Folha f : seguem.values()) {
            System.arraycopy(f.agora, 0, f.antes, 0, ANDA);
        }
        for (Solta s : soltas.values()) {
            System.arraycopy(s.agora, 0, s.antes, 0, 7);
            for (Peca p : s.pecas) {
                if (p != null && p.mudou) {
                    System.arraycopy(p.agora, 0, p.antes, 0, 9);
                    p.mudou = false;
                }
            }
        }
        byte[] b = fila.poll();
        // behind: what came together is caught up with
        while (b != null && fila.size() > 2) {
            le(level, new FriendlyByteBuf(Unpooled.wrappedBuffer(b)));
            b = fila.poll();
        }
        if (b != null) {
            calado = 0;
            le(level, new FriendlyByteBuf(Unpooled.wrappedBuffer(b)));
        } else if (!acabou && ++calado > 40) {
            // too far to be told of it
            fim();
        }
        double agora = level.getGameTime();
        folhas.removeIf(f -> !f.segue && agora - f.nasce > f.vida * 20 + 1);
    }

    void fim() {
        if (acabou) {
            return;
        }
        acabou = true;
        for (Desenho d : mobs) {
            if (d.cena == this) {
                d.sai();
            }
        }
        mobs.clear();
        folhas.removeAll(seguem.values());
        seguem.clear();
        soltas.clear();
        fila.clear();
    }

    private static float h(FriendlyByteBuf b) {
        return b.readShort() / 256f;
    }

    private static float g(FriendlyByteBuf b) {
        return b.readShort() / 1000f;
    }

    private void le(ClientLevel level, FriendlyByteBuf b) {
        ox = b.readInt();
        oy = b.readInt();
        oz = b.readInt();
        for (int n = b.readVarInt(); n > 0; n--) {
            mob(level, b);
        }
        for (int n = b.readVarInt(); n > 0; n--) {
            folha(level, b);
        }
        for (int n = b.readVarInt(); n > 0; n--) {
            Folha f = seguem.get(b.readVarInt());
            anda(b, f == null ? new float[ANDA] : f.agora);
        }
        for (int n = b.readVarInt(); n > 0; n--) {
            Folha f = seguem.remove(b.readVarInt());
            if (f != null) {
                folhas.remove(f);
            }
        }
        for (int n = b.readVarInt(); n > 0; n--) {
            puf(level, b);
        }
        for (Solta s : soltas.values()) {
            s.veio = false;
        }
        for (int n = b.readVarInt(); n > 0; n--) {
            solta(level, b);
        }
        soltas.values().removeIf(s -> !s.veio);
    }

    private void mob(ClientLevel level, FriendlyByteBuf b) {
        int id = b.readVarInt();
        float[] q = new float[Desenho.N];
        q[Desenho.X] = h(b);
        q[Desenho.Y] = h(b);
        q[Desenho.Z] = h(b);
        int flags = b.readUnsignedByte(), clip = b.readUnsignedByte() - 1, ser = b.readUnsignedByte();
        float mistura = b.readUnsignedByte() / 100f;
        q[Desenho.CT] = h(b);
        q[Desenho.VEL] = h(b);
        q[Desenho.MX] = h(b);
        q[Desenho.MZ] = h(b);
        q[Desenho.OLHA] = g(b);
        q[Desenho.YAW] = g(b);
        q[Desenho.AVISO] = b.readUnsignedByte() / 255f;
        q[Desenho.SOME] = b.readUnsignedByte() / 255f;
        float coice = b.readUnsignedByte() / 200f, tx = h(b), tz = h(b);
        q[Desenho.ESC] = h(b);
        int n = b.readUnsignedByte();
        float[] extra = new float[n * 5];
        for (int i = 0; i < n; i++) {
            extra[i * 5] = b.readUnsignedByte();
            extra[i * 5 + 1] = h(b);
            extra[i * 5 + 2] = g(b);
            extra[i * 5 + 3] = g(b);
            extra[i * 5 + 4] = g(b);
        }
        if (!(level.getEntity(id) instanceof DbCreature e) || !e.novo()) {
            return;
        }
        Desenho d = Desenho.de(e);
        boolean primeira = d.cena != this;
        if (primeira) {
            d.cena = this;
            mobs.add(d);
        } else if (!mobs.contains(d)) {
            mobs.add(d);
        }
        d.chega(q, clip, ser, mistura, flags, coice, tx, tz, extra, primeira);
    }

    private static void anda(FriendlyByteBuf b, float[] q) {
        for (int i = 0; i < 6; i++) {
            q[i] = h(b);
        }
        for (int i = 6; i < 9; i++) {
            q[i] = g(b);
        }
        for (int i = 9; i < ANDA; i++) {
            q[i] = h(b);
        }
    }

    private void folha(ClientLevel level, FriendlyByteBuf b) {
        int id = b.readVarInt(), k = b.readUnsignedByte();
        Folha f = new Folha();
        f.forma = k & 15;
        f.mas = k >> 4;
        f.est = b.readUnsignedByte();
        f.c0 = b.readUnsignedMedium();
        f.c1 = b.readUnsignedMedium();
        anda(b, f.agora);
        float t = h(b);
        f.vida = h(b);
        f.cresce = h(b);
        f.sem = h(b);
        int o = b.readUnsignedByte();
        f.segue = (o & 1) != 0;
        f.brilho = (o & 2) != 0;
        f.dono = b.readVarInt();
        // it is shown from this tick on, one behind what the server has
        f.nasce = level.getGameTime() - t * 20.0 + 1;
        f.luz = claro(level, ox + f.agora[0], oy + f.agora[1], oz + f.agora[2]);
        Folha antes = f.segue ? seguem.put(id, f) : null;
        if (antes != null) {
            folhas.remove(antes);
            System.arraycopy(antes.agora, 0, f.antes, 0, ANDA);
        } else {
            System.arraycopy(f.agora, 0, f.antes, 0, ANDA);
            if (t < 0.11f) {
                Sons.nasceu(this, level, f);
            }
        }
        folhas.add(f);
    }

    private void puf(ClientLevel level, FriendlyByteBuf b) {
        Puf p = new Puf();
        p.x = ox + h(b);
        p.y = oy + h(b);
        p.z = oz + h(b);
        p.vx = h(b);
        p.vy = h(b);
        p.vz = h(b);
        p.r = h(b);
        p.cor = b.readUnsignedMedium();
        p.vida = h(b);
        p.cresce = h(b);
        p.tipo = b.readUnsignedByte();
        p.g = h(b);
        p.gira = (float) Math.random() * 6;
        if (pufs.size() < 900) {
            if ((p.tipo & 1) != 0) {
                p.chao = (float) chao(level, p.x, p.y, p.z);
            }
            p.luz = claro(level, p.x, p.y, p.z);
            pufs.add(p);
        }
    }

    private void solta(ClientLevel level, FriendlyByteBuf b) {
        int id = b.readVarInt(), n = b.readUnsignedByte();
        Solta s = soltas.get(id);
        boolean nova = s == null || s.pecas.length != n;
        if (nova) {
            s = new Solta();
            s.pecas = new Peca[n];
            soltas.put(id, s);
        }
        s.veio = true;
        s.yxz = b.readUnsignedByte() != 0;
        for (int i = 0; i < 7; i++) {
            s.agora[i] = i > 2 && i < 6 ? g(b) : h(b);
        }
        if (nova) {
            System.arraycopy(s.agora, 0, s.antes, 0, 7);
        }
        for (int k = b.readUnsignedByte(); k > 0; k--) {
            int i = b.readUnsignedByte();
            Peca p = i < n ? s.pecas[i] : null;
            boolean primeira = p == null;
            if (primeira) {
                p = new Peca();
                if (i < n) {
                    s.pecas[i] = p;
                }
            }
            p.forma = b.readUnsignedByte();
            p.cor = b.readUnsignedMedium();
            p.op = b.readUnsignedByte();
            for (int j = 0; j < 9; j++) {
                p.agora[j] = j > 2 && j < 6 ? g(b) : h(b);
            }
            p.mudou = true;
            if (primeira) {
                System.arraycopy(p.agora, 0, p.antes, 0, 9);
            }
        }
        int luz = LevelRenderer.getLightColor(level, BlockPos.containing(ox + s.agora[0], oy + s.agora[1] + 0.6, oz + s.agora[2]));
        if (luz == 0) {
            luz = LevelRenderer.getLightColor(level, BlockPos.containing(ox + s.agora[0], oy + s.agora[1] + 1.6, oz + s.agora[2]));
        }
        s.bloco = luz >> 4 & 15;
        s.ceu = luz >> 20 & 15;
    }

    // How lit a place is, 0 to 1, for the dust and the blades that have no light of their own.
    static float claro(ClientLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y + 0.5), Mth.floor(z));
        int luz = LevelRenderer.getLightColor(level, p);
        if (luz == 0) {
            luz = LevelRenderer.getLightColor(level, p.move(0, 1, 0));
        }
        float a = (luz >> 4 & 15) / 15f, c = (luz >> 20 & 15) / 15f * Mth.clamp((level.getSkyDarken(1) - 0.2f) / 0.8f * 0.85f + 0.15f, 0, 1);
        return 0.2f + 0.8f * Math.max(a * a * 0.4f + a * 0.6f, c);
    }

    private static double chao(ClientLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        for (int i = 0; i < 6; i++) {
            var v = level.getBlockState(p).getCollisionShape(level, p);
            if (!v.isEmpty()) {
                double topo = p.getY() + v.max(net.minecraft.core.Direction.Axis.Y);
                if (topo <= y + 0.6) {
                    return topo;
                }
            }
            p.move(0, -1, 0);
        }
        return y - 6;
    }

    // The same kind of sound not twice in the same instant.
    boolean podeTocar(int chave, int espera) {
        Integer q = tocou.get(chave);
        if (q != null && tique - q < espera) {
            return false;
        }
        tocou.put(chave, tique);
        return true;
    }

    // The dust and the splinters, a frame at a time.
    void passa(float dt) {
        for (Iterator<Puf> it = pufs.iterator(); it.hasNext();) {
            Puf p = it.next();
            if ((p.t += dt) >= p.vida) {
                it.remove();
                continue;
            }
            p.vy -= p.g * dt;
            if (p.g == 0) {
                float k = (float) Math.exp(-dt * 5);
                p.vx *= k;
                p.vy *= k;
                p.vz *= k;
            }
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.z += p.vz * dt;
            if ((p.tipo & 1) != 0) {
                if (p.y < p.chao + p.r / 2) {
                    p.y = p.chao + p.r / 2;
                    p.vy *= -0.35f;
                    p.vx *= 0.6f;
                    p.vz *= 0.6f;
                    p.parado = true;
                }
                if (!p.parado) {
                    p.gira += 7 * dt;
                }
            }
        }
    }

    Collection<Solta> pecas() {
        return soltas.values();
    }
}
