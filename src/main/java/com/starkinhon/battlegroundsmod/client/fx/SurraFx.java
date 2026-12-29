// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.client.CutsceneCamera;
import com.starkinhon.battlegroundsmod.client.FaceCutscene;
import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.client.ShoulderCam;
import com.starkinhon.battlegroundsmod.client.SkillAnimations;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.gojo.Surra;
import com.starkinhon.battlegroundsmod.power.powers.gojo.SurraLugares;
import com.starkinhon.battlegroundsmod.power.powers.gojo.SurraRumo;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

// Gojo's B on each screen (power/powers/gojo/Surra tells the moments). From the first punch on it runs the approved preview's
// own clock: both bodies are put, every frame, where the preview has them, so fists and faces meet; the blows' sounds, shake
// and flashes come on the very frame they land, and the two in it get the cinema camera (Stark 2026-12-29: it comes in when
// the target takes the first punch, never before and never on a miss). The world's effects are fx/ult/AtoSurra.
public final class SurraFx {
    private static final float TC = SurraLugares.CHUTE, B_ATE = TC + (SurraRumo.VOO - 1) / 2f, FOV = 50;
    // the camera of the preview, from the first punch: tick, turn round them, height of the look, distance
    private static final float[][] CAM = {{-1, -1.55f, .07f, 4.5f}, {8, -1.66f, .06f, 3.9f}, {16.5f, -1.52f, .1f, 4}, {20, -1.42f, .74f, 4}, {27, -1.3f, .8f, 3.8f},
            {32.5f, -1.42f, .42f, 4}, {37, -1.62f, -.02f, 4.4f}, {43, -1.6f, -.12f, 4.8f}, {51, -1.55f, -.14f, 4.8f}, {54, -1.62f, -.1f, 5.4f},
            {60, -2.45f, .06f, 6.6f}, {67, -2.78f, .15f, 6.2f}, {80, -2.72f, .13f, 5.4f}, {100, -2.5f, .08f, 5}};
    // the ticks it takes to come in, and to go back when it is cut
    private static final float ENTRA = 4, VOLTA = 4, NUCA = 1.4f;

    private static final Map<Integer, Luta> LUTAS = new HashMap<>();

    public static final class Luta {
        public final int caster, target;
        public SurraRumo rumo;
        // moments, in ticks of ScreenFx.now (-1 = not yet)
        public double palma = -1, puxa = -1, golpe = -1, corte = -1;
        public boolean acabou;
        // the furrow: from where to where on the rails, how high the ground is there, whether the body does hit it
        public float z0 = SurraLugares.B_Z[(int) (SurraLugares.CAI * 2)], z1 = SurraLugares.B_Z[(int) (B_ATE * 2)], chao0;
        public boolean levanta = true;
        private float pousa = SurraLugares.CAI;
        private Vec3 deA, deB;
        private int bateu;
        private boolean pousou, juntou;
        private double fundo = Double.NaN, visto = -1;

        private Luta(int caster, int target, SurraRumo rumo) {
            this.caster = caster;
            this.target = target;
            this.rumo = rumo;
        }

        public float relogio(double tick) {
            return SurraRumo.relogio((float) Math.max(0, tick - golpe));
        }

        // When the body meets the ground (sooner on a hill or a wall, later over a drop).
        public float cai() {
            return pousa;
        }

        // The hips of the one hit, as the act wants them.
        public Vector3f alvo(Function<Vec3, Vector3f> onde) {
            Entity e = entidade(target);
            return onde.apply(e == null ? rumo.em(8, 0) : e.getPosition(parcial()));
        }

        private void voa(List<Float> nums) {
            float[] v = new float[SurraRumo.VOO * 2];
            for (int i = 0; i < v.length && i < nums.size(); i++) {
                v[i] = nums.get(i);
            }
            rumo.voo = v;
            int n = SurraRumo.VOO - 1, em = -1;
            z1 = v[n * 2];
            for (int i = 1; i <= n; i++) {
                // on the ground: it goes on at the same height or up, after having come down
                if (TC + i / 2f >= SurraLugares.CAI - .6f && v[i * 2 + 1] >= v[i * 2 - 1] - .02f || i == n) {
                    em = i;
                    break;
                }
            }
            pousa = Math.max(SurraLugares.CAI, TC + em / 2f);
            z0 = v[em * 2];
            chao0 = v[em * 2 + 1];
            levanta = z1 - z0 > 1.5f;
        }
    }

    private SurraFx() {
    }

    // ---------- what the server tells ----------

    public static void receive(ModPayloads.Surra p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        double now = ScreenFx.now();
        Luta l = LUTAS.get(p.caster());
        if (l != null && l.target != p.target()) {
            l = null;
        }
        switch (p.kind()) {
            case Surra.PALMA -> {
                l = new Luta(p.caster(), p.target(), new SurraRumo(p.zero(), p.frente(), 99, 1));
                l.palma = now;
                nova(l);
            }
            case Surra.PUXA -> {
                if (l != null) {
                    l.puxa = now;
                    l.rumo = new SurraRumo(p.zero(), p.frente(), 99, 1);
                }
            }
            case Surra.GOLPE -> {
                SurraRumo rumo = new SurraRumo(p.zero(), p.frente(), p.nums().size() > 0 ? p.nums().get(0) : 99, p.nums().size() > 1 ? p.nums().get(1) : 1);
                if (l == null || l.golpe >= 0 || l.corte >= 0) {
                    l = new Luta(p.caster(), p.target(), rumo);
                    nova(l);
                }
                l.rumo = rumo;
                l.golpe = now;
                Entity a = level.getEntity(l.caster), b = level.getEntity(l.target);
                l.deA = a == null ? rumo.bate(0) : a.getPosition(parcial());
                l.deB = b == null ? rumo.apanha(0) : b.getPosition(parcial());
                SkillAnimations.play(l.caster, "gojo.surra", false);
                SkillAnimations.play(l.target, "gojo.surra_alvo", false);
                Cinema.entra(l);
            }
            case Surra.VOO -> {
                if (l != null) {
                    l.voa(p.nums());
                }
            }
            default -> {
                if (l != null && l.corte < 0) {
                    l.corte = now;
                }
            }
        }
    }

    private static void nova(Luta l) {
        Luta velha = LUTAS.put(l.caster, l);
        if (velha != null) {
            velha.acabou = true;
        }
        UltCena.surra(l);
    }

    public static void clear() {
        LUTAS.values().forEach(l -> l.acabou = true);
        LUTAS.clear();
        Cinema.sai();
    }

    // ---------- small things ----------

    private static float parcial() {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    private static Entity entidade(int id) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? null : level.getEntity(id);
    }

    private static float su(float x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static boolean solto(Luta l, boolean bate, float a) {
        return l.golpe < 0 || l.corte >= 0 || a >= (bate ? SurraLugares.SOLTA : B_ATE);
    }

    // ---------- every frame ----------

    public static void onFrame(RenderFrameEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (LUTAS.isEmpty() || mc.level == null || mc.isPaused()) {
            return;
        }
        double now = ScreenFx.now() + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (Iterator<Luta> it = LUTAS.values().iterator(); it.hasNext();) {
            Luta l = it.next();
            Entity ea = mc.level.getEntity(l.caster), eb = mc.level.getEntity(l.target);
            float t = (float) (now - l.golpe), a = l.golpe < 0 ? -1 : SurraRumo.relogio(Math.max(0, t));
            boolean velha = l.golpe < 0 ? now - Math.max(l.palma, l.puxa) > 60 : t > SurraRumo.real(SurraLugares.FIM) + 30;
            if (velha || l.corte >= 0 && now - l.corte > 30 || now < Math.max(l.palma, l.golpe) - 2) {
                l.acabou = true;
                it.remove();
                continue;
            }
            if (l.golpe < 0 || l.corte >= 0) {
                continue;
            }
            double dt = l.visto < 0 ? 0 : Mth.clamp(now - l.visto, 0, 4);
            l.visto = now;
            float k = su(t / 2);
            int parado = SurraRumo.parado(t);
            if (ea != null && !solto(l, true, a)) {
                poe(ea, l.deA.lerp(l.rumo.bate(a), k), SurraRumo.giro(l.rumo.frente));
            }
            if (eb != null && !solto(l, false, a)) {
                Vec3 p = l.rumo.apanha(a);
                if (a > SurraLugares.CAI + 1) {
                    // it goes down into the furrow as it opens under it
                    double y = Double.isNaN(l.fundo) ? p.y : Math.min(p.y, l.fundo);
                    l.fundo = Math.max(y - .5 * dt, Math.min(p.y, chao(mc.level, new Vec3(p.x, y, p.z))));
                    p = new Vec3(p.x, l.fundo, p.z);
                }
                if (parado >= 0 && SurraLugares.FORCA[parado] > .7f) {
                    double treme = Math.sin(System.nanoTime() / 1.0e6 * .09) * .02 * SurraLugares.FORCA[parado];
                    p = p.add(l.rumo.frente.z * treme, 0, -l.rumo.frente.x * treme);
                }
                poe(eb, l.deB.lerp(p, k), SurraRumo.giro(l.rumo.frente.scale(-1)));
                if (eb instanceof LivingEntity b) {
                    // twelve hits in a row would keep it painted red from start to end
                    b.hurtTime = 0;
                }
            }
            golpes(mc, l, a, ea);
        }
        Cinema.quadro(now);
    }

    // Exactly there, on this frame and the ones between ticks.
    private static void poe(Entity e, Vec3 p, float yaw) {
        e.setPos(p.x, p.y, p.z);
        e.xo = e.xOld = p.x;
        e.yo = e.yOld = p.y;
        e.zo = e.zOld = p.z;
        e.setDeltaMovement(Vec3.ZERO);
        e.fallDistance = 0;
        boolean eu = e == Minecraft.getInstance().player;
        if (!eu || Cinema.minha()) {
            e.setYRot(yaw);
            e.yRotO = yaw;
            e.setXRot(0);
            e.xRotO = 0;
        }
        if (e instanceof LivingEntity b) {
            b.yBodyRot = b.yBodyRotO = yaw;
            b.yHeadRot = b.yHeadRotO = yaw;
        }
    }

    private static double chao(ClientLevel level, Vec3 p) {
        Vec3 de = p.add(0, .6, 0);
        HitResult hit = level.clip(new ClipContext(de, de.add(0, -8, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS ? p.y - 8 : hit.getLocation().y;
    }

    // ---------- the blows ----------

    private static void golpes(Minecraft mc, Luta l, float a, Entity ea) {
        while (l.bateu < SurraLugares.HORA.length && a >= SurraLugares.HORA[l.bateu]) {
            int i = l.bateu++;
            float h = SurraLugares.HORA[i], k = SurraLugares.FORCA[i];
            float[] o = SurraLugares.ONDE[i];
            Vec3 p = l.rumo.em(o[2] + l.rumo.volta(h), o[1] + l.rumo.desceBate(h));
            if (a - h > 6) {
                // came into view late: nothing of what is long gone
                continue;
            }
            if (i < 10) {
                som(mc, p, i == 4 ? ModSounds.VEGETA_IP_SOCO.get() : i % 2 == 0 && i < 4 || i == 9 ? ModSounds.TODO_SOCO.get() : ModSounds.INO_CORPO_SOCO.get(), .55f + .3f * k);
                treme(mc, l, p, .3f * k, 4);
            } else if (i == 10) {
                som(mc, p, ModSounds.VEGETA_IP_SOCO.get(), 1);
                som(mc, p, ModSounds.GOJO_AZUL_LANCA.get(), .6f);
                treme(mc, l, p, .6f, 6);
            } else {
                som(mc, p, ModSounds.SAITAMA_C_CHUTE.get(), 1);
                som(mc, p, ModSounds.GOJO_AZUL_SOLTA.get(), .7f);
                treme(mc, l, p, 1.4f, 10);
                if (perto(mc, p, 48)) {
                    ScreenFx.flash(0xDFF0FF, .55f, 5);
                    ScreenFx.impactFrame(new int[] {0, 2, 1}, 1, 0x1E6BFF, p, 0);
                    ScreenFx.radialBlur(p, .9f, 9);
                }
            }
            if (!UltCena.on()) {
                simples(mc.level, p, l.rumo.frente, k, i);
            }
        }
        if (!l.juntou && a >= TC - 7) {
            l.juntou = true;
            som(mc, l.rumo.bate(a).add(0, 1, 0), ModSounds.GOJO_AZUL_JUNTA.get(), .5f);
        }
        if (!l.pousou && a >= l.pousa) {
            l.pousou = true;
            Vec3 p = l.rumo.em(l.z0, l.chao0);
            if (a - l.pousa < 6) {
                som(mc, p, ModSounds.GOJO_FLASH_IMPACTO.get(), .9f);
                treme(mc, l, p, .7f, 8);
            }
        }
        if (!UltCena.on() && a > l.pousa && a < TC + 16) {
            Vec3 p = l.rumo.apanha(a);
            for (int i = 0; i < 2; i++) {
                sopra(mc.level, ParticleTypes.CAMPFIRE_COSY_SMOKE, p, .8, new Vec3(0, .06, 0), .05);
            }
        }
    }

    // On simple effects (or under a shader pack): the game's own particles stand in for the scene.
    private static void simples(ClientLevel level, Vec3 p, Vec3 frente, float k, int i) {
        int n = Math.round(5 + 8 * k);
        for (int j = 0; j < n; j++) {
            sopra(level, ParticleTypes.CRIT, p, .1, frente.scale(.25 * k), .35 * k);
            if (i > 9) {
                sopra(level, ParticleTypes.SOUL_FIRE_FLAME, p, .15, frente.scale(.12 * k), .12 * k);
            }
        }
        if (i == 11) {
            for (int j = 0; j < 40; j++) {
                Vec3 q = p.add(frente.scale(level.random.nextDouble() * 9));
                sopra(level, ParticleTypes.CLOUD, q, .9, frente.scale(.35), .12);
            }
        }
    }

    private static void sopra(ClientLevel level, ParticleOptions tipo, Vec3 p, double area, Vec3 v, double solta) {
        var r = level.random;
        level.addParticle(tipo, p.x + r.nextGaussian() * area, p.y + r.nextGaussian() * area, p.z + r.nextGaussian() * area,
                v.x + r.nextGaussian() * solta, v.y + r.nextGaussian() * solta, v.z + r.nextGaussian() * solta);
    }

    private static void som(Minecraft mc, Vec3 p, SoundEvent som, float volume) {
        mc.level.playLocalSound(p.x, p.y, p.z, som, SoundSource.PLAYERS, volume, .96f + mc.level.random.nextFloat() * .08f, false);
    }

    private static boolean perto(Minecraft mc, Vec3 p, double raio) {
        return mc.gameRenderer.getMainCamera().getPosition().distanceTo(p) < raio;
    }

    private static void treme(Minecraft mc, Luta l, Vec3 p, float forca, int dura) {
        double d = mc.gameRenderer.getMainCamera().getPosition().distanceTo(p);
        float k = (float) Mth.clamp((40 - d) / 28, 0, 1);
        if (k > 0) {
            ScreenShake.start(forca * k, dura);
        }
    }

    // Whoever is on the rails doesn't walk.
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (LUTAS.isEmpty()) {
            return;
        }
        int eu = event.getEntity().getId();
        double now = ScreenFx.now();
        for (Luta l : LUTAS.values()) {
            if (l.golpe < 0 || eu != l.caster && eu != l.target || solto(l, eu == l.caster, l.relogio(now))) {
                continue;
            }
            var input = event.getInput();
            input.leftImpulse = 0;
            input.forwardImpulse = 0;
            input.up = input.down = input.left = input.right = false;
            input.jumping = false;
            input.shiftKeyDown = false;
        }
    }

    // ---------- the cinema camera ----------

    public static boolean cinema() {
        return Cinema.minha();
    }

    public static void tick() {
        Cinema.tick();
    }

    public static FaceCutscene.Shot shot(float partial) {
        return Cinema.shot(ScreenFx.now() + partial, partial);
    }

    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (Cinema.minha()) {
            event.setFOV(Mth.lerp(Cinema.peso, event.getFOV(), FOV));
        }
    }

    // For Gojo and for whoever takes the beating, never for who watches. It comes in on the first punch, goes back to Gojo's
    // shoulder as he is free again, and to the other one's as they slide to a stop; at once when it is cut.
    private static final class Cinema {
        private static Luta luta;
        private static boolean bate;
        private static double entrou, saindo;
        private static float peso, lado = 1;
        private static double folga = 1;
        private static Vec3 deOnde, praOnde;

        private static boolean minha() {
            return luta != null;
        }

        static void entra(Luta l) {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer p = mc.player;
            if (p == null || p.getId() != l.caster && p.getId() != l.target || !FxConfig.get(FxConfig.ULT_CAMERA) || CutsceneCamera.anyOpen()) {
                return;
            }
            Camera c = mc.gameRenderer.getMainCamera();
            deOnde = c.getPosition();
            praOnde = deOnde.add(new Vec3(c.getLookVector()).scale(5));
            if (mc.options.getCameraType() == CameraType.FIRST_PERSON) {
                // never from inside his own head
                deOnde = deOnde.subtract(new Vec3(c.getLookVector()).scale(NUCA));
            }
            CutsceneCamera.begin("surra");
            luta = l;
            bate = p.getId() == l.caster;
            entrou = ScreenFx.now();
            saindo = -1;
            peso = 0;
            folga = 1;
            // the side with more room (the preview's when both have it)
            lado = 1;
            double a = livre(1), b = livre(-1);
            if (b > a + .1) {
                lado = -1;
            }
        }

        static void sai() {
            if (luta != null) {
                luta = null;
                CutsceneCamera.end("surra");
            }
        }

        static void tick() {
            if (luta == null) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer p = mc.player;
            if (p == null || !p.isAlive() || luta.acabou || saindo >= 0 && ScreenFx.now() - saindo > duraSaida()) {
                sai();
                return;
            }
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }

        private static float duraSaida() {
            return luta.corte >= 0 ? VOLTA : bate ? 6 : 7;
        }

        static void quadro(double now) {
            if (luta == null) {
                return;
            }
            if (saindo < 0) {
                float a = luta.relogio(now);
                if (luta.corte >= 0) {
                    saindo = luta.corte;
                } else if (bate && a >= SurraLugares.SOLTA - 6 || !bate && a >= SurraLugares.CAI + 6) {
                    saindo = now;
                }
            }
            float dentro = su((float) (now - entrou) / ENTRA), fora = saindo < 0 ? 0 : su((float) (now - saindo) / duraSaida());
            peso = dentro * (1 - fora);
        }

        // ---------- the shot ----------

        // Goes through every key without stopping on any.
        private static float[] curva(float t) {
            int i = 0;
            while (i < CAM.length - 2 && CAM[i + 1][0] <= t) {
                i++;
            }
            float[] a = CAM[i], b = CAM[i + 1], z = i > 0 ? CAM[i - 1] : null, w = i + 2 < CAM.length ? CAM[i + 2] : null, o = new float[3];
            float dt = b[0] - a[0], u = Mth.clamp((t - a[0]) / dt, 0, 1), q = u * u, c = q * u;
            for (int j = 1; j < 4; j++) {
                float m0 = z == null ? 0 : (b[j] - z[j]) / (b[0] - z[0]) * dt, m1 = w == null ? 0 : (w[j] - a[j]) / (w[0] - a[0]) * dt;
                o[j - 1] = (2 * c - 3 * q + 1) * a[j] + (c - 2 * q + u) * m0 + (3 * q - 2 * c) * b[j] + (c - q) * m1;
            }
            return o;
        }

        private static Vec3 foco(float a) {
            float z = 0, y = 0;
            SurraRumo r = luta.rumo;
            for (float e : new float[] {-3, -1.5f, 0, 1.5f, 3}) {
                float t = Mth.clamp(a + e, 0, SurraLugares.FIM), u = Mth.clamp(1 - (a + e - TC - 1) / 2, 0, 1) * .5f;
                z += Mth.lerp(u, r.zBate(t), r.zApanha(t));
                y += Mth.lerp(u, r.quadrilBate(t), r.quadrilApanha(t));
            }
            return r.em(z / 5, y / 5 + .25f);
        }

        private static Vec3 pra(float[] c, float lado) {
            // the preview's: x to its side, z the way he hits
            double x = Math.sin(c[0]) * Math.cos(c[1]) * lado, y = Math.sin(c[1]), z = Math.cos(c[0]) * Math.cos(c[1]);
            Vec3 f = luta.rumo.frente;
            return new Vec3(x * f.z + z * f.x, y, -x * f.x + z * f.z);
        }

        private static double distancia(float a, float[] c) {
            var janela = Minecraft.getInstance().getWindow();
            double tg = Math.tan(FOV * Math.PI / 360) * janela.getWidth() / Math.max(1, janela.getHeight());
            double cabe = (Math.abs(luta.rumo.zBate(a) - luta.rumo.zApanha(a)) / 2 + 1.15) / tg, w = 1 - su((a - TC - .5f) / 1.5f);
            return w > 0 ? Mth.lerp(w, c[2], Math.max(c[2], cabe)) : c[2];
        }

        // How much of the way from the two to the camera is free, 0 to 1.
        private static double livre(Vec3 foco, Vec3 dir, double d) {
            Minecraft mc = Minecraft.getInstance();
            double k = 1;
            Vec3 lado = new Vec3(-dir.z, 0, dir.x).scale(.25);
            for (int i = -1; i <= 1; i++) {
                Vec3 de = foco.add(lado.scale(i));
                HitResult hit = mc.level.clip(new ClipContext(de, de.add(dir.scale(d + .3)), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
                if (hit.getType() != HitResult.Type.MISS) {
                    k = Math.min(k, Math.max(0, hit.getLocation().distanceTo(de) - .3) / d);
                }
            }
            return k;
        }

        private static double livre(float lado) {
            double soma = 0;
            for (float a : new float[] {4, 20, 35, 50}) {
                float[] c = curva(a);
                soma += livre(foco(a), pra(c, lado), c[2]);
            }
            return soma;
        }

        private static Vec3 daqui(LocalPlayer p, float partial, Vec3 olhar) {
            Vec3 olho = p.getEyePosition(partial);
            if (CutsceneCamera.savedType() == CameraType.FIRST_PERSON) {
                return olho.subtract(olhar.scale(NUCA));
            }
            Vec3 at = olho.subtract(olhar.scale(ShoulderCam.enabled() ? 3 : 4));
            if (ShoulderCam.enabled()) {
                double s = FxConfig.get(FxConfig.COMBAT_CAMERA_LEFT) ? -.75 : .75;
                at = at.add(new Vec3(-olhar.z, 0, olhar.x).normalize().scale(s)).add(0, .25, 0);
            }
            HitResult hit = Minecraft.getInstance().level.clip(new ClipContext(olho, at, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p));
            return hit.getType() == HitResult.Type.MISS ? at : hit.getLocation().lerp(olho, .15);
        }

        static FaceCutscene.Shot shot(double now, float partial) {
            LocalPlayer p = Minecraft.getInstance().player;
            if (luta == null || p == null) {
                return null;
            }
            // cut: it leaves from the last place it was at
            float a = luta.relogio(luta.corte >= 0 ? Math.min(now, luta.corte) : now);
            float[] c = curva(a);
            Vec3 foco = foco(a), dir = pra(c, lado);
            double d = distancia(a, c), quer = livre(foco, dir, d);
            folga = quer < folga ? quer : folga + (quer - folga) * .08;
            Vec3 at = foco.add(dir.scale(d * folga));
            double piso = luta.rumo.zero.y + .35;
            if (at.y < piso && livre(new Vec3(at.x, piso, at.z), new Vec3(0, -1, 0), .3) < 1) {
                at = new Vec3(at.x, piso, at.z);
            }
            Vec3 olha = foco;
            float dentro = su((float) (now - entrou) / ENTRA);
            if (dentro < 1) {
                at = deOnde.lerp(at, dentro);
                olha = praOnde.lerp(olha, dentro);
            }
            Vec3 way = olha.subtract(at);
            float yaw = (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90, pitch = (float) (-Mth.atan2(way.y, way.horizontalDistance()) * Mth.RAD_TO_DEG);
            if (saindo >= 0) {
                float k = su((float) (now - saindo) / duraSaida()), y = p.getViewYRot(partial), x = p.getViewXRot(partial);
                Vec3 dele = daqui(p, partial, Vec3.directionFromRotation(x, y));
                at = at.lerp(dele, k).add(0, bate || luta.corte >= 0 ? 0 : Math.sin(Math.PI * k) * 3, 0);
                // the way back is over the ground, never through it
                Vec3 olho = p.getEyePosition(partial);
                HitResult hit = Minecraft.getInstance().level.clip(new ClipContext(olho, at, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p));
                if (hit.getType() != HitResult.Type.MISS) {
                    at = at.lerp(hit.getLocation().lerp(olho, .15), su(k * 2 - .4f));
                }
                yaw += Mth.wrapDegrees(y - yaw) * k;
                pitch = Mth.lerp(k, pitch, x);
            }
            return new FaceCutscene.Shot(at, yaw, pitch);
        }
    }
}
