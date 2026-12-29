// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// The moon night over a Gear 5 Luffy's fight (Stark 2026-12-29: "enquanto o luffy g5 estiver ativo e lutando, o céu fica assim"):
// the sky of the Joy Boy's second fight, for as long as he fights. It is the world the ults paint over (UltCena.noiteG5), so when
// one of them ends the moon is still there. There is only one at a time, whoever it belongs to.
final class AtoLuaG5 extends UltAto {
    // seconds to come and to go, and how dark the ground gets (the page's is .80: here they still have to see each other)
    static final float VEM = 3.4f, VAI = 3.2f, ESCURO = .60f;
    static final float TAMANHO = (float) Math.toRadians(11.5);
    // how long after the last word about the fight it still holds
    private static final double SEGURA = .5;

    private int quem;
    private double visto, antes = -1;
    // how far it has come (0 to 1)
    private float k;
    private Vec3 meio;
    private Vec3 lua;
    // the boss's second fight is starting: the night is that scene's
    private G5Lua cena;

    AtoLuaG5(int dono, Vec3 onde, Vec3 lua, double agora) {
        super("luag5", dono, onde, agora - INI - 2);
        quem = dono;
        meio = onde;
        this.lua = lua;
        visto = agora;
        bloom = .34f;
        v.set("uAmb", .20f, .34f, .62f).set("uCorL", .30f, .68f, 1.1f).set("uFogE", .012f, .06f, .20f).set("uDes", .1f).set("uBr", .5f).set("uAlc", 150)
                .set("uLd", (float) lua.x, (float) lua.y, (float) lua.z).set("uClr", 0).set("uCorL2", 0, 0, 0).set("uLuz2", 0).set("uOndaC", 0, 0, 0).set("uPeso", 0).set("uVulto", 0, 0, 0, 0).set("uVultoT", 0);
    }

    // The moon is behind the fight for whoever is watching: past him, or ahead of his own eyes.
    static Vec3 rumoDaLua(Entity dono) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 d = dono.position().subtract(mc.gameRenderer.getMainCamera().getPosition());
        if (dono == mc.player || d.horizontalDistanceSqr() < 9) {
            d = Vec3.directionFromRotation(0, mc.gameRenderer.getMainCamera().getYRot());
        }
        double alto = Math.toRadians(27), l = d.horizontalDistance();
        return new Vec3(d.x / l * Math.cos(alto), Math.sin(alto), d.z / l * Math.cos(alto));
    }

    float quanta() {
        float[] u = v.all("uLu");
        return u == null ? 0 : u[1];
    }

    // He is still at it (or another Gear 5 took the fight over).
    void luta(Entity e, double agora) {
        if (e.getId() != quem && agora - visto < SEGURA) {
            return;
        }
        quem = e.getId();
        visto = agora;
    }

    void cena(G5Lua g, double agora) {
        cena = g;
        quem = g.dono;
        visto = agora;
        lua = g.rumoLua();
        v.set("uLd", (float) lua.x, (float) lua.y, (float) lua.z);
    }

    private boolean vivo(double agora) {
        return agora - visto < SEGURA && agora >= visto - 1;
    }

    @Override
    Entity entidade() {
        return Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(quem);
    }

    @Override
    void tempo(double agora) {
        super.tempo(agora);
        float dt = antes < 0 ? 0 : cl((float) (agora - antes), 0, .1f);
        antes = agora;
        k = vivo(agora) ? Math.min(1, k + dt / VEM) : Math.max(0, k - dt / VAI);
    }

    @Override
    void quadro(double agora) {
        Entity e = entidade();
        if (e != null) {
            meio = e.position();
            if (meio.distanceToSqr(ancora) > 56 * 56) {
                muda(meio);
            }
        }
        if (cena != null) {
            if (cena.manda()) {
                k = Math.max(k * .999f, (float) cena.quantaNoite());
                Vec3 o = cena.olho();
                if (ancora.distanceToSqr(o) > 9) {
                    muda(o);
                }
                meio = o;
                cena.noite(this, lua);
                return;
            }
            cena = null;
        }
        v.set("uClr", 0).set("uVulto", 0, 0, 0, 0).set("uVultoT", 0);
        float no = su(k / .75f), lu = su((k - .22f) / .6f);
        v.set("uLu", lu, no, TAMANHO, su((k - .10f) / .35f)).set("uCri", su((k - .35f) / .65f));
        v.set("uDark", ESCURO * no).set("uLuz", .62f * lu).set("uSombF", 0).set("uOndaF", 0).set("uCinza", 0).set("uVento", 0).set("uLuz2", 0);
        v.set("uBola", (float) lua.x * 70, 1.6f + (float) lua.y * 70, (float) lua.z * 70);
    }

    @Override
    void pesa(float w) {
        v.set("uPeso", w);
    }

    @Override
    boolean cortado() {
        return antes >= 0 && !vivo(antes);
    }

    @Override
    boolean acabou() {
        return k <= 0 && cortado();
    }

    @Override
    float peso() {
        return su(k * 6);
    }

    @Override
    float fim() {
        return 1.0e7f;
    }

    @Override
    Vec3 centro() {
        return meio;
    }

    @Override
    boolean semCamera() {
        return true;
    }

    @Override
    boolean minha(String skill) {
        return true;
    }

    @Override
    boolean cobre(String skill) {
        return false;
    }

    @Override
    void camera(Lente c, float nivel) {
    }
}
