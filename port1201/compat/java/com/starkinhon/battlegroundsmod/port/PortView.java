package com.starkinhon.battlegroundsmod.port;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;

// Port 1.20.1: na 1.21 a pose de quem desenha uma entidade é "mundo menos câmera" e a rotação da câmera fica no
// modelView global; no 1.20.1 a rotação da câmera vem DENTRO da pose (PoseStack do LevelRenderer). Nosso código que lê
// a pose de um corpo pra pôr algo no mundo (olhos, rastro da espada, regeneração, queimadura...) recebia a pose girada
// e o ponto saía na frente/do lado. Durante o renderEntity guardamos a inversa da rotação base e unrotate(...) a tira,
// devolvendo a pose do jeito da 1.21. Fora do renderEntity (GUI, primeira pessoa, nossos estágios) não faz nada.
public final class PortView {
    private PortView() {
    }

    private static int depth;
    private static final Matrix4f INV = new Matrix4f();
    private static final Matrix3f INV3 = new Matrix3f();

    public static void enter(PoseStack base) {
        // Sempre da pose de agora: se um renderEntity anterior deste quadro foi cancelado sem RETURN, o depth sobra, mas a
        // rotação (que muda entre o passe de sombra do Oculus e o principal) tem que ser a deste.
        depth++;
        INV.set(base.last().pose()).setTranslation(0, 0, 0).invert();
        INV3.set(base.last().normal()).invert();
    }

    public static void exit() {
        if (depth > 0) {
            depth--;
        }
    }

    // Começo de cada quadro e de cada estágio nosso: nunca estamos dentro de um renderEntity. Sem isto, um renderEntity
    // que não chega no RETURN (outro mod cancela no HEAD, ou uma exceção pega mais acima) deixava depth preso em 1 pra
    // sempre, com a rotação daquele quadro: asas e efeitos do Aizen grudados na tela até fechar o jogo (Stark 2026-12-09,
    // depois do Fragor/Shift+V, modpack com Oculus/Embeddium/entityculling).
    public static void reset() {
        depth = 0;
    }

    public static boolean active() {
        return depth > 0;
    }

    public static Vector3f unrotate(Vector3f v) {
        if (depth > 0) {
            INV.transformDirection(v);
        }
        return v;
    }

    public static Vector3f unrotateNormal(Vector3f n) {
        if (depth > 0) {
            INV3.transform(n);
        }
        return n;
    }

    public static Matrix4f unrotate(Matrix4f m) {
        if (depth > 0) {
            m.mulLocal(INV);
        }
        return m;
    }

    // Cópia sem a rotação (ou a mesma matriz fora do desenho de entidades): pras filas de malhas desenhadas depois.
    public static Matrix4f unrotated(Matrix4f m) {
        return depth > 0 ? new Matrix4f(m).mulLocal(INV) : m;
    }

    public static Matrix3f unrotate(Matrix3f m) {
        if (depth > 0) {
            m.mulLocal(INV3);
        }
        return m;
    }
}
