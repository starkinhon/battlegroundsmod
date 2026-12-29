// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.HashMap;
import java.util.Map;

import com.starkinhon.battlegroundsmod.client.ShoulderSurfingUlt;
import com.starkinhon.battlegroundsmod.power.powers.luffy.Kaminari;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// Luffy's Kaminari (his V in Gear 5) as this client sees it: the clock of each one going on, from the server's few messages
// (Kaminari's phases), where its ring is, and how the rubber arm reaches. The scene (ult/AtoKaminari: clouds, lightning, sky)
// and his body (LuffyFx) both read it, so they never disagree. Whoever used it flies on their own client, along the same path
// the server holds them to, so going up is smooth. Seconds from the key everywhere, as the approved preview counts them
// (forja/luffy-kaminari/site/golpes/kaminari.js).
public final class KaminariFx {
    public static final String SKILL = Kaminari.SKILL;
    public static final float PULA = Kaminari.JUMP / 20f, TOPO = Kaminari.TOP / 20f, PEGA = Kaminari.GRAB / 20f, SOLTA = Kaminari.TEAR / 20f,
            MIRA = Kaminari.AIMING / 20f;
    private static final float NUNCA = 1.0e6f;
    // no word of the throw for this long: it is lost
    private static final float ESPERA = 7;

    public static final class Voo {
        public final int id;
        // ScreenFx's clock (ticks) when the key went down, where he stood, how high he goes
        final double start;
        public final Vec3 foot;
        public final float high;
        // where the ring is: as the server last said, and as shown (glides; his own client works it out every frame)
        private Vec3 said;
        public Vec3 ring;
        // seconds from the key when it leaves his hand, sticks in the ground, bursts, and he starts down
        public float joga = NUNCA, bate = NUNCA, bum = NUNCA, desce = NUNCA;
        public float cortado = -1, pousou = -1;
        // how much of the ring's wait had gone when he threw
        public float esperou;
        // his own: how far down he was looking as he started (the camera looks up at the clouds from there)
        public float olhava;
        private int tick = -1;
        private double visto = -1;
        // (LuffyFx: what of the old look already happened)
        int marcas;

        Voo(int id, double start, Vec3 foot, float high) {
            this.id = id;
            this.start = start;
            this.foot = foot;
            this.high = high;
        }

        public float s(double now) {
            return (float) ((now - start) / 20);
        }

        public boolean vivo() {
            return cortado < 0;
        }

        // The arm: straight up to the lightning, out to the ground as he throws, his own arm the rest of the time.
        // s = seconds from the key, ombro = his shoulder, mao = where his real hand is, all in the world.
        public Braco braco(float s, Vec3 pes, Vec3 ombro, Vec3 mao) {
            float l = 0, punho = 1;
            Vec3 curva = Vec3.ZERO;
            if (vivo()) {
                if (s > PEGA - .12f && s < SOLTA) {
                    l = 11 * su((s - PEGA + .12f) / .12f) * (1 - .22f * su((s - PEGA - .25f) / .25f));
                    punho = 2.6f;
                }
                if (s >= SOLTA && s < SOLTA + .16f) {
                    l = 8.6f * (1 - su((s - SOLTA) / .16f));
                    punho = 2.2f;
                }
                if (s >= MIRA - .25f && s <= joga) {
                    l = 4.3f * su((s - MIRA + .25f) / .3f) * (1 - .35f * su((s - joga + .2f) / .18f));
                    punho = 1.7f;
                    curva = new Vec3(Math.sin(s * 19) * .05, 0, 0);
                }
                if (s > joga && s < bate + .5f) {
                    float a = (s - joga) / .1f, b = (s - bate + .06f) / .4f;
                    l = 15 * su(a) * (1 - su(b));
                    punho = 2.4f;
                    curva = new Vec3(Math.sin(s * 46) * .8, Math.cos(s * 39) * .6, 0).scale(su(b * 2) * (1 - su(b)));
                }
            }
            if (s > PEGA && s < SOLTA) {
                curva = new Vec3(Math.sin(s * 71), 0, Math.cos(s * 57)).scale(.6);
            }
            Vec3 vai;
            if (s > PEGA - .2f && s < SOLTA + .2f) {
                vai = new Vec3((pes.x - ombro.x) * .06, 1, (pes.z - ombro.z) * .06).normalize();
            } else if (s > joga && ring != null) {
                vai = ring.subtract(ombro).normalize();
            } else {
                Vec3 d = mao.subtract(ombro);
                vai = d.lengthSqr() < 1.0e-6 ? new Vec3(0, -1, 0) : d.normalize();
            }
            boolean estica = l > 1.1f;
            return new Braco(estica, estica ? ombro.add(vai.scale(l)) : mao, vai, l, punho, (float) curva.length() * (Math.sin(s * 46) < 0 ? -1 : 1));
        }

        // How tall he is drawn: a spring before the jump, stretched on the way up, and it shakes at every jolt.
        public float altura(float s) {
            if (!vivo()) {
                return 1;
            }
            float a = 1;
            if (s > 0 && s < PULA) {
                a = 1 - .3f * su(s / .22f);
            } else if (s < TOPO && s >= PULA) {
                a = 1 + .55f * (float) Math.exp(-Math.pow((s - PULA - .1) / .22, 2));
            }
            a += mola(s, TOPO - .1f, -.2f, 17, 5) + mola(s, PEGA, .24f, 40, 6) + mola(s, SOLTA, .22f, 24, 6) + mola(s, joga, .22f, 26, 6);
            return pousou < 0 ? a : a + mola(s, pousou, -.42f, 19, 4.6f);
        }

        // The huge foot in front while he aims (manga), and the other one as he throws: 0 to 1.
        public float peEsquerdo(float s) {
            return vivo() ? su((s - MIRA + .1f) / .4f) * (1 - su((s - joga - .05f) / .2f)) : 0;
        }

        public float peDireito(float s) {
            return vivo() ? su((s - joga) / .06f) * (1 - su((s - joga - .3f) / .4f)) : 0;
        }

        // How much the ring has closed (0 to 1).
        public float fecha(float s) {
            float espera = cl((Math.min(s, joga - .2f) - MIRA) / 3);
            return joga == NUNCA ? espera : espera + (1 - espera) * su((s - joga + .2f) / .2f);
        }
    }

    // estica: the rubber arm is out (else his own arm shows); mao: where the fist is; vai: which way; punho: how big.
    public record Braco(boolean estica, Vec3 mao, Vec3 vai, float comprido, float punho, float onda) {
    }

    private static final Map<Integer, Voo> VOOS = new HashMap<>();
    private static double feito;

    private KaminariFx() {
    }

    private static float cl(float x) {
        return Mth.clamp(x, 0, 1);
    }

    private static float su(float x) {
        x = cl(x);
        return x * x * (3 - 2 * x);
    }

    private static float mola(float s, float de, float forca, float vel, float morre) {
        return s > de ? forca * (float) (Math.sin((s - de) * vel) * Math.exp(-(s - de) * morre)) : 0;
    }

    static boolean active() {
        return !VOOS.isEmpty();
    }

    static void clear() {
        VOOS.clear();
    }

    // The one this person is in the middle of (until he is on his feet again), or null.
    public static Voo de(int id) {
        return VOOS.get(id);
    }

    // SubNet.LUFFY_RAIO.
    static Voo receive(int id, Vec3 pos, Vec3 dir, float a, int fase) {
        double now = ScreenFx.now();
        Voo v = VOOS.get(id);
        if (fase == Kaminari.GO) {
            v = new Voo(id, now, pos, a);
            Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(id);
            if (e != null) {
                v.tick = e.tickCount;
            }
            VOOS.put(id, v);
            if (e == Minecraft.getInstance().player && e != null) {
                olha = dir.horizontalDistance();
                v.olhava = Mth.clamp(e.getXRot(), -30, 45);
            }
            return v;
        }
        if (v == null) {
            return null;
        }
        switch (fase) {
            case Kaminari.RINGED -> {
                v.said = pos;
                if (v.ring == null) {
                    v.ring = pos;
                }
            }
            case Kaminari.THROWN -> {
                float s = v.s(now);
                v.said = pos;
                v.ring = v.ring == null ? pos : v.ring;
                v.esperou = Math.max(0, s - MIRA);
                v.joga = s + a / 20;
                v.bate = v.joga + Kaminari.FLIGHT / 20f;
                v.bum = v.bate + Kaminari.STUCK / 20f;
                v.desce = v.bum + Kaminari.LAUGH / 20f;
            }
            case Kaminari.CUT -> v.cortado = v.s(now);
            case Kaminari.LANDED -> v.pousou = v.s(now);
            default -> {
            }
        }
        return v;
    }

    // Every frame, before anything of it is drawn: the ring glides, and what is over goes.
    public static void quadro(double now, float partial) {
        if (VOOS.isEmpty() || now == feito) {
            return;
        }
        feito = now;
        ClientLevel level = Minecraft.getInstance().level;
        LocalPlayer eu = Minecraft.getInstance().player;
        VOOS.values().removeIf(v -> {
            float s = v.s(now);
            return level == null || s < -1 || v.cortado >= 0 && s > v.cortado + 1.6f || v.pousou >= 0 && s > v.pousou + 1.2f
                    || s > (v.joga == NUNCA ? MIRA + ESPERA : v.bum + 9);
        });
        for (Voo v : VOOS.values()) {
            float dt = v.visto < 0 ? 0 : (float) Mth.clamp((now - v.visto) / 20, 0, .2), s = v.s(now);
            v.visto = now;
            if (v.joga != NUNCA) {
                // thrown: it goes where the server said (the light help may have moved it)
                v.ring = s > v.joga ? v.said : v.ring.lerp(v.said, 1 - Math.exp(-dt * 26));
            } else if (eu != null && v.id == eu.getId()) {
                if (s > MIRA - .2f) {
                    v.ring = Kaminari.aim(level, eu, v.foot, eu.getEyePosition(partial), eu.getViewVector(partial));
                }
            } else if (v.said != null) {
                v.ring = v.ring.lerp(v.said, 1 - Math.exp(-dt * 14));
            }
        }
    }

    // ---------- his own client flies him ----------

    // how far on the ground who he was looking at stood (0 = nobody): his view comes down to there as he gets the bolt
    private static double olha;
    private static float desceu;

    private static Voo meu() {
        LocalPlayer p = Minecraft.getInstance().player;
        Voo v = p == null || VOOS.isEmpty() ? null : VOOS.get(p.getId());
        return v != null && v.vivo() && v.tick >= 0 && p.isAlive() && !p.isPassenger() && idade(v, p) < v.desce * 20 ? v : null;
    }

    private static int idade(Voo v, LocalPlayer p) {
        return Math.max(0, p.tickCount - v.tick);
    }

    // Before he moves this tick: on the path, as the server's anchor (Kaminari.use), like CravadaRenderer.onPlayerTick.
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof LocalPlayer player) || VOOS.isEmpty()) {
            return;
        }
        Voo v = meu();
        if (v == null) {
            return;
        }
        double s = idade(v, player) / 20.0;
        Vec3 at = v.foot.add(0, Kaminari.height(v.high, s, v.bum), 0);
        if (v.joga != NUNCA) {
            Vec3 d = new Vec3(v.said.x - v.foot.x, 0, v.said.z - v.foot.z);
            at = at.add((d.lengthSqr() < 1.0E-4 ? Vec3.ZERO : d.normalize()).scale(-Kaminari.kick(s, v.joga)));
        }
        player.setPos(at.x, at.y, at.z);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
    }

    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (VOOS.isEmpty() || meu() == null) {
            return;
        }
        var input = event.getInput();
        input.leftImpulse = 0;
        input.forwardImpulse = 0;
        input.up = input.down = input.left = input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;
    }

    // From up there the fight is far below: as he tears the lightning off, his view comes down to it by itself, once,
    // on top of whatever the mouse is doing. Somebody already looking further down keeps their own view.
    public static void onFrame(RenderFrameEvent.Pre event) {
        if (VOOS.isEmpty()) {
            desceu = 0;
            return;
        }
        Voo v = meu();
        LocalPlayer p = Minecraft.getInstance().player;
        if (v == null || Minecraft.getInstance().isPaused()) {
            return;
        }
        float s = v.s(ScreenFx.now() + event.getPartialTick().getGameTimeDeltaPartialTick(false)), k = su((s - SOLTA + .05f) / .5f);
        if (k <= 0) {
            desceu = 0;
            return;
        }
        if (s < v.joga) {
            // with Shoulder Surfing the ring goes where its camera looks, even with that camera let loose from the player
            float[] ombro = ShoulderSurfingUlt.view();
            if (ombro != null) {
                float x = Mth.clamp(ombro[0], -90, 90) - p.getXRot(), y = Mth.wrapDegrees(ombro[1] - p.getYRot());
                p.setXRot(p.getXRot() + x);
                p.xRotO += x;
                p.setYRot(p.getYRot() + y);
                p.yRotO += y;
            }
        }
        if (k <= desceu) {
            return;
        }
        float quer = (float) (Mth.atan2(v.high, olha > 6 ? olha : 40) * Mth.RAD_TO_DEG), passo = (k - desceu) / Math.max(.001f, 1 - desceu);
        desceu = k;
        float[] ombro = ShoulderSurfingUlt.view();
        float vira = (quer - (ombro == null ? p.getXRot() : ombro[0])) * Math.min(1, passo);
        if (vira > 0) {
            p.setXRot(p.getXRot() + vira);
            p.xRotO += vira;
            if (ombro != null) {
                ShoulderSurfingUlt.pitch(ombro[0] + vira);
            }
        }
    }
}
