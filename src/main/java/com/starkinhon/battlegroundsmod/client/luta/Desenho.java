// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.luta;

import com.starkinhon.battlegroundsmod.animal.db.DbCreature;
import com.starkinhon.battlegroundsmod.animal.luta.Corpo;
import com.starkinhon.battlegroundsmod.animal.luta.Fichas.Ficha;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

// One remade mob as this client sees it: its body, and what the fight last said of it (LutaCliente), between two ticks.
final class Desenho {
    // flags of the message (luta_mod.js, escreve)
    static final int OCULTO = 1, SUMIU = 2, MORTO = 4, CHIFRE = 8, SEM_ARMA = 16, BRILHA = 32, BRECHA = 64, ALFA = 128;
    static final int X = 0, Y = 1, Z = 2, CT = 3, VEL = 4, MX = 5, MZ = 6, OLHA = 7, YAW = 8, AVISO = 9, SOME = 10, ESC = 11, N = 12;

    final DbCreature e;
    final Ficha f;
    final Corpo corpo;
    final int modelo;
    final MobMalha malha;
    // the fight it is in, or null
    Cena cena;
    final float[] antes = new float[N], agora = new float[N];
    int flags, ser = -1;
    private double ultimo = -1;
    private float voa;
    float yaw, esc, aviso, some;
    boolean alfa;
    private int passos;

    private Desenho(DbCreature e) {
        this.e = e;
        f = e.ficha();
        modelo = e.modelo();
        corpo = new Corpo(f, modelo);
        malha = MobMalha.de(f.modelo(modelo).nome());
        corpo.pisou = this::pisou;
        voa = e.isNoGravity() || e.luta != null ? 0 : f.voa;
        yaw = -e.yBodyRot * Mth.DEG_TO_RAD;
    }

    static Desenho de(DbCreature e) {
        if (e.desenho instanceof Desenho d && d.modelo == e.modelo()) {
            return d;
        }
        Desenho d = new Desenho(e);
        if (e.desenho instanceof Desenho a) {
            d.cena = a.cena;
        }
        e.desenho = d;
        return d;
    }

    private int clip(String nome) {
        for (int i = 0; i < f.clips.length; i++) {
            if (f.clips[i].nome().equals(nome)) {
                return i;
            }
        }
        return -1;
    }

    // Once a tick: what the fight says now. q: the N numbers; extra: bones turned by the fight itself.
    void chega(float[] q, int clip, int ser, float mistura, int flags, float coice, float tx, float tz, float[] extra, boolean primeira) {
        System.arraycopy(primeira ? q : agora, 0, antes, 0, N);
        System.arraycopy(q, 0, agora, 0, N);
        this.flags = flags;
        float dx = agora[X] - antes[X], dz = agora[Z] - antes[Z];
        if (dx * dx + dz * dz > 9) {
            // it is somewhere else, not on its way there
            System.arraycopy(q, 0, antes, 0, 3);
        }
        double ox = cena.ox, oy = cena.oy, oz = cena.oz;
        e.setPos(ox + agora[X], oy + agora[Y], oz + agora[Z]);
        e.xo = e.xOld = ox + antes[X];
        e.yo = e.yOld = oy + antes[Y];
        e.zo = e.zOld = oz + antes[Z];
        e.yRotO = e.yBodyRotO = e.yHeadRotO = -antes[YAW] * Mth.RAD_TO_DEG;
        e.setYRot(e.yRotO + Mth.wrapDegrees(-agora[YAW] * Mth.RAD_TO_DEG - e.yRotO));
        e.yBodyRot = e.yHeadRot = e.getYRot();
        corpo.semArma = (flags & SEM_ARMA) != 0;
        corpo.chifre = (flags & CHIFRE) != 0 ? 1 : 0;
        corpo.morto = (flags & MORTO) != 0;
        corpo.extra = extra;
        float t = Math.max(0, q[CT] - 0.05f);
        if (ser != this.ser) {
            this.ser = ser;
            corpo.toca(clip, mistura);
            corpo.ct = t;
        } else if (Math.abs(corpo.ct - t) > 0.09f) {
            corpo.ct = t;
        }
        if (coice > corpo.coice + 0.1f) {
            corpo.coice = coice;
        }
        if (tx != 0 || tz != 0) {
            corpo.tranco(tx, tz);
        }
    }

    void sai() {
        cena = null;
        ser = -1;
        flags = 0;
        aviso = some = 0;
        corpo.extra = new float[0];
        corpo.semArma = false;
        corpo.chifre = 0;
        if (corpo.clip >= 0 && e.isAlive()) {
            corpo.toca(-1, 0.25f);
        }
    }

    boolean oculto() {
        return cena != null && (flags & (OCULTO | SUMIU)) != 0 || some > 0.99f;
    }

    // Before it is drawn: brings the body to this instant. Gives how far above the entity it stands.
    float quadro(float parte) {
        double agr = e.level().getGameTime() + (double) parte;
        float dt = ultimo < 0 ? 0.01f : (float) Mth.clamp((agr - ultimo) / 20, 0, 0.12);
        ultimo = agr;
        Corpo c = corpo;
        float alvo = 0;
        if (cena != null) {
            c.vel = Mth.lerp(parte, antes[VEL], agora[VEL]);
            c.movX = Mth.lerp(parte, antes[MX], agora[MX]);
            c.movZ = Mth.lerp(parte, antes[MZ], agora[MZ]);
            c.olha = vira(antes[OLHA], agora[OLHA], parte);
            yaw = vira(antes[YAW], agora[YAW], parte);
            aviso = Mth.lerp(parte, antes[AVISO], agora[AVISO]);
            some = Mth.lerp(parte, antes[SOME], agora[SOME]);
            esc = Mth.lerp(parte, antes[ESC], agora[ESC]);
            alfa = (flags & ALFA) != 0;
        } else {
            alfa = e.alfa();
            esc = e.escalaLuta();
            yaw = -Mth.rotLerp(parte, e.yBodyRotO, e.yBodyRot) * Mth.DEG_TO_RAD;
            double dx = (e.getX() - e.xo) * 20 / esc, dz = (e.getZ() - e.zo) * 20 / esc;
            float k = 1 - (float) Math.exp(-dt * 9), s = Mth.sin(yaw), q = Mth.cos(yaw);
            c.movX += ((float) (dx * q - dz * s) - c.movX) * k;
            c.movZ += ((float) (dx * s + dz * q) - c.movZ) * k;
            c.vel = Math.min((float) Math.hypot(c.movX, c.movZ), 12);
            c.olha = Mth.wrapDegrees(-Mth.rotLerp(parte, e.yHeadRotO, e.yHeadRot) + Mth.rotLerp(parte, e.yBodyRotO, e.yBodyRot)) * Mth.DEG_TO_RAD;
            if (e.isDeadOrDying()) {
                // it died with no fight to say how
                c.morto = true;
                int m = clip("morte");
                if (m >= 0 && c.clip != m) {
                    c.toca(m, 0.1f);
                }
                some = Mth.clamp((e.queda + parte - 30) / 20, 0, 1);
            } else if (!e.isNoGravity()) {
                alvo = f.voa * esc;
            }
        }
        voa += (alvo - voa) * (1 - (float) Math.exp(-dt * 5));
        c.yaw = yaw;
        if (dt > 0) {
            c.passa(dt);
        }
        return voa;
    }

    static float vira(float a, float b, float t) {
        float d = (b - a) % Mth.TWO_PI;
        if (d > Mth.PI) {
            d -= Mth.TWO_PI;
        } else if (d < -Mth.PI) {
            d += Mth.TWO_PI;
        }
        return a + d * t;
    }

    // A foot on the ground: the heavy ones are heard.
    private void pisou() {
        float peso = f.raio * esc;
        if (peso < 0.5f && (++passos & 1) == 0 || e.isSilent() || e.distanceToSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()) > 24 * 24) {
            return;
        }
        BlockPos p = e.getOnPos();
        BlockState b = e.level().getBlockState(p);
        if (b.isAir()) {
            return;
        }
        var s = b.getSoundType(e.level(), p, e);
        e.level().playLocalSound(e.getX(), e.getY(), e.getZ(), s.getStepSound(), SoundSource.HOSTILE, Math.min(0.12f + peso * 0.35f, 0.9f),
                s.getPitch() * Mth.clamp(1.15f - peso * 0.3f, 0.5f, 1.1f), false);
    }
}
