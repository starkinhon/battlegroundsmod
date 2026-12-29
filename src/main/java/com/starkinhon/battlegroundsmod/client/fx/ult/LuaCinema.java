// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;

import com.starkinhon.battlegroundsmod.client.CutsceneCamera;
import com.starkinhon.battlegroundsmod.client.FaceCutscene;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Lua;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent;

// The view of whoever beat the Joy Boy boss goes up to the moon by itself (Stark 2026-12-29: "a camera do jogador foca na
// lua"), closes in on it while he goes by, and is theirs again the moment he dives, for good:
// nothing takes it back when the foot lands (2026-12-29: "a camera ja solta, e n volta mais"). Down in a cave or under a roof it cuts
// to over the ground instead of going through the rock.
public final class LuaCinema {
    private static final String CHAVE = "lua_joy_boy";
    // what it takes to go from their view to the moon and back, and how close it gets
    private static final double FOV = 27.5, VOLTA = .5;

    private static G5Lua cena;
    // their own view, from their eyes and turned the way they looked
    private static Vec3 sobra = Vec3.ZERO;
    private static float yaw0, pitch0;
    private static boolean corte;
    private static ClientLevel mundo;

    private LuaCinema() {
    }

    static void comeca(G5Lua g) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || g.paraQuem() != p.getId() || CutsceneCamera.anyOpen() || cena != null) {
            return;
        }
        Camera c = mc.gameRenderer.getMainCamera();
        Vec3 olho = p.getEyePosition();
        yaw0 = c.getYRot();
        pitch0 = c.getXRot();
        sobra = c.isDetached() ? c.getPosition().subtract(olho).yRot(yaw0 * Mth.DEG_TO_RAD) : Vec3.ZERO;
        corte = g.olho().y - olho.y > 5;
        cena = g;
        CutsceneCamera.begin(CHAVE);
    }

    public static boolean active() {
        return cena != null;
    }

    // It is up there: their own body is out of it.
    static boolean dentro() {
        if (cena == null) {
            return false;
        }
        // (a view that is theirs starts inside their own head: the camera counts as detached from the first frame)
        return sobra == Vec3.ZERO || quanto(tempo(G5Cena.parcial)) > .55;
    }

    // It left the ground.
    static boolean subiu() {
        return cena != null && quanto(tempo(G5Cena.parcial)) > .55;
    }

    private static double tempo(float partial) {
        return tempo(cena, partial);
    }

    private static double tempo(G5Lua g, float partial) {
        return g.ini + (ScreenFx.now() + partial - g.nasc) / 20;
    }

    private static double quanto(double t) {
        double f = G5Lua.foco(t);
        if (cena.ficou() >= 0) {
            f *= 1 - su((t - cena.ficou()) / VOLTA);
        }
        return f;
    }

    private static void acaba() {
        cena = null;
        CutsceneCamera.end(CHAVE);
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (mc.level != mundo) {
            // off to another dimension: nothing of the old one goes along, their view least of all
            mundo = mc.level;
            if (cena != null) {
                acaba();
            }
            G5Cena.clear();
            UltCena.clear();
        }
        if (cena == null) {
            return;
        }
        double t = p == null ? 0 : tempo(0);
        if (p == null || mc.level == null || !p.isAlive() || p.getId() != cena.paraQuem() || !G5Cena.vive(cena) || cena.corta >= 0
                || t > Lua.MERGE + VOLTA || cena.ficou() >= 0 && t > cena.ficou() + VOLTA) {
            acaba();
            return;
        }
        double f = quanto(t);
        mc.options.setCameraType(f > .02 || sobra != Vec3.ZERO ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
        mc.options.hideGui = f > .02 && t < Lua.MERGE + .25 || CutsceneCamera.savedHideGui();
    }

    public static FaceCutscene.Shot shot(float partial) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (cena == null || p == null) {
            return null;
        }
        double t = tempo(partial), f = quanto(t);
        boolean voltando = t > Lua.MERGE || cena.ficou() >= 0;
        // on the way back it is the view they have now: he is right in front of it
        float y0 = voltando ? p.getViewYRot(partial) : yaw0, x0 = voltando ? p.getViewXRot(partial) : pitch0;
        Vec3 deles = p.getEyePosition(partial).add(sobra.yRot(-y0 * Mth.DEG_TO_RAD));
        Vec3 lua = cena.rumoLua();
        float yl = (float) (Mth.atan2(lua.z, lua.x) * Mth.RAD_TO_DEG) - 90, xl = (float) -Math.toDegrees(Lua.ELEV);
        double g = voltando ? f : su((t - 9.0) / 1.9);
        Vec3 onde = corte ? (f > .3 ? cena.olho() : deles) : deles.lerp(cena.olho(), f);
        if (corte) {
            // both ends of the cut already look up
            g = voltando ? f > .3 ? 1 : 0 : su((t - 8.95) / .8);
        }
        return new FaceCutscene.Shot(onde, y0 + (float) (Mth.wrapDegrees(yl - y0) * g), (float) mx(x0, xl, g));
    }

    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (cena != null) {
            event.setFOV(mx(event.getFOV(), FOV, quanto(tempo((float) event.getPartialTick()))));
        }
    }
}
