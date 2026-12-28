// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// The character on the left page of the Livro das Almas: the skin's boxes in flat projection, the same arithmetic as the
// approved web preview. It does not touch the game's PlayerModel (shared with every player, CPM and Iris hook into it).
public final class Boneco {
    // degrees: right arm x y z, left arm x y z, right leg x z, left leg x z, head y
    private static final Map<String, float[]> POSES = Map.of(
            "cruzado", new float[] {50, 44, 0, 44, -46, 0, -4, 5, 4, 5, 0},
            "sinal", new float[] {146, -34, 0, 6, 0, 7, -3, 4, 3, 4, 0},
            "aberto", new float[] {14, 0, 38, 14, 0, 38, -6, 10, 6, 10, 0},
            "palma", new float[] {88, -14, 0, -4, 0, 8, -8, 4, 8, 4, 0},
            "guarda", new float[] {62, 16, 0, 76, -34, 0, -16, 6, 16, 6, 0},
            "costas", new float[] {-28, 0, 8, -28, 0, 8, 0, 2, 0, 2, 0},
            "golpe", new float[] {96, 4, 0, -46, 0, 16, 38, 3, -34, 6, 0});
    private static final float[] LUZ = {1, .9f, .78f, .66f, .5f};

    // A face on the page: corner, the two sides, the piece of skin, its shade, and whether it is the outer layer.
    public record Face(float x, float y, float ex, float ey, float fx, float fy, int u, int v, int w, int h, float luz, boolean fora) {
    }

    private record Parte(int n, float[] c, float[] t, float[] p, int[] uv, int[] o) {
    }

    private interface Gira {
        float[] v(float[] v);
    }

    private Boneco() {
    }

    public static float[] pose(String nome) {
        return POSES.get(nome);
    }

    public static float[] mistura(float[] a, float[] b, float t) {
        float[] o = new float[a.length];
        for (int i = 0; i < a.length; i++) {
            o[i] = Mth.lerp(t, a[i], b[i]);
        }
        return o;
    }

    private static float[] x(float[] v, float a) {
        float c = Mth.cos(a), s = Mth.sin(a);
        return new float[] {v[0], v[1] * c + v[2] * s, -v[1] * s + v[2] * c};
    }

    private static float[] y(float[] v, float a) {
        float c = Mth.cos(a), s = Mth.sin(a);
        return new float[] {v[0] * c + v[2] * s, v[1], -v[0] * s + v[2] * c};
    }

    private static float[] z(float[] v, float a) {
        float c = Mth.cos(a), s = Mth.sin(a);
        return new float[] {v[0] * c - v[1] * s, v[0] * s + v[1] * c, v[2]};
    }

    // Every visible face, back to front, standing on (X, Y), esc units per skin pixel. resp 0..1 = breath.
    public static List<Face> faces(boolean slim, float X, float Y, float esc, float yaw, float[] q, float resp) {
        float w = slim ? 3 : 4, ya = yaw * Mth.DEG_TO_RAD, pit = -5 * Mth.DEG_TO_RAD, R = Mth.DEG_TO_RAD;
        Parte[] ps = {
                new Parte(0, new float[] {-2, 6, 0}, new float[] {4, 12, 4}, new float[] {-2, 12, 0}, new int[] {0, 16}, new int[] {0, 32}),
                new Parte(1, new float[] {2, 6, 0}, new float[] {4, 12, 4}, new float[] {2, 12, 0}, new int[] {16, 48}, new int[] {0, 48}),
                new Parte(2, new float[] {0, 18, 0}, new float[] {8, 12, 4}, new float[] {0, 12, 0}, new int[] {16, 16}, new int[] {16, 32}),
                new Parte(3, new float[] {-4 - w / 2, 18, 0}, new float[] {w, 12, 4}, new float[] {-5, 22, 0}, new int[] {40, 16}, new int[] {40, 32}),
                new Parte(4, new float[] {4 + w / 2, 18, 0}, new float[] {w, 12, 4}, new float[] {5, 22, 0}, new int[] {32, 48}, new int[] {48, 48}),
                new Parte(5, new float[] {0, 28, 0}, new float[] {8, 8, 8}, new float[] {0, 24, 0}, new int[] {0, 0}, new int[] {32, 0})};
        List<Object[]> lista = new ArrayList<>();
        for (Parte p : ps) {
            Gira rot = switch (p.n) {
                case 0 -> v -> z(x(v, q[6] * R), -q[7] * R);
                case 1 -> v -> z(x(v, q[8] * R), q[9] * R);
                case 3 -> v -> z(y(x(v, q[0] * R + (resp - .5f) * .05f), q[1] * R), -q[2] * R);
                case 4 -> v -> z(y(x(v, q[3] * R + (resp - .5f) * .05f), q[4] * R), q[5] * R);
                case 5 -> v -> y(v, q[10] * R);
                default -> v -> v;
            };
            float sobe = p.n < 2 ? 0 : resp * .35f;
            Gira mundo = v -> {
                float[] r = rot.v(new float[] {v[0] - p.p[0], v[1] - p.p[1], v[2] - p.p[2]});
                return x(y(new float[] {r[0] + p.p[0], r[1] + p.p[1] + sobe, r[2] + p.p[2]}, ya), pit);
            };
            Gira eixo = v -> x(y(rot.v(v), ya), pit);
            lista.add(new Object[] {p, mundo, eixo, mundo.v(p.c)[2] + (p.n == 5 ? 1 : 0)});
        }
        lista.sort((a, b) -> Float.compare((float) a[3], (float) b[3]));
        List<Face> out = new ArrayList<>();
        for (Object[] it : lista) {
            Parte p = (Parte) it[0];
            Gira mundo = (Gira) it[1], eixo = (Gira) it[2];
            for (int camada = 0; camada < 2; camada++) {
                float inf = camada == 0 ? 0 : p.n == 5 ? .5f : .27f;
                int u = camada == 0 ? p.uv[0] : p.o[0], v = camada == 0 ? p.uv[1] : p.o[1];
                int bw = (int) p.t[0], bh = (int) p.t[1], bd = (int) p.t[2];
                float W = bw / 2f + inf, H = bh / 2f + inf, P = bd / 2f + inf;
                float[][][] f = {
                        {{-W, H, P}, {2 * W, 0, 0}, {0, -2 * H, 0}, {0, 0, 1}, {u + bd, v + bd, bw, bh}},
                        {{-W, H, -P}, {0, 0, 2 * P}, {0, -2 * H, 0}, {-1, 0, 0}, {u, v + bd, bd, bh}},
                        {{W, H, P}, {0, 0, -2 * P}, {0, -2 * H, 0}, {1, 0, 0}, {u + bd + bw, v + bd, bd, bh}},
                        {{W, H, -P}, {-2 * W, 0, 0}, {0, -2 * H, 0}, {0, 0, -1}, {u + 2 * bd + bw, v + bd, bw, bh}},
                        {{-W, H, -P}, {2 * W, 0, 0}, {0, 0, 2 * P}, {0, 1, 0}, {u + bd, v, bw, bd}},
                        {{-W, -H, -P}, {2 * W, 0, 0}, {0, 0, 2 * P}, {0, -1, 0}, {u + bd + bw, v, bw, bd}}};
                for (float[][] c : f) {
                    float[] n = eixo.v(c[3]);
                    if (n[2] <= .01f) {
                        continue;
                    }
                    float l = Mth.clamp(.62f + n[1] * .34f + n[2] * .3f - n[0] * .12f, 0, 1);
                    float luz = LUZ[l > .93f ? 0 : l > .82f ? 1 : l > .7f ? 2 : l > .55f ? 3 : 4];
                    float[] a = mundo.v(new float[] {c[0][0] + p.c[0], c[0][1] + p.c[1], c[0][2] + p.c[2]}), e = eixo.v(c[1]), g = eixo.v(c[2]);
                    out.add(new Face(X + a[0] * esc, Y - a[1] * esc, e[0] * esc, -e[1] * esc, g[0] * esc, -g[1] * esc,
                            (int) c[4][0], (int) c[4][1], (int) c[4][2], (int) c[4][3], luz, camada == 1));
                }
            }
        }
        return out;
    }

    public static void desenha(Pincel p, ResourceLocation pele, List<Face> faces) {
        List<Pincel.Ponta> q = new ArrayList<>(faces.size() * 4);
        for (Face f : faces) {
            int c = Pincel.cor(Pincel.mist(0, 0xFFFFFF, f.luz), 1);
            // a hair past its edges, so no seam shows between two faces
            float a = .03f / f.w, b = .03f / f.h, x = f.x - f.ex * a - f.fx * b, y = f.y - f.ey * a - f.fy * b;
            float ex = f.ex * (1 + 2 * a), ey = f.ey * (1 + 2 * a), fx = f.fx * (1 + 2 * b), fy = f.fy * (1 + 2 * b);
            float u0 = f.u / 64f, v0 = f.v / 64f, u1 = (f.u + f.w) / 64f, v1 = (f.v + f.h) / 64f;
            q.add(new Pincel.Ponta(x, y, u0, v0, c));
            q.add(new Pincel.Ponta(x + fx, y + fy, u0, v1, c));
            q.add(new Pincel.Ponta(x + ex + fx, y + ey + fy, u1, v1, c));
            q.add(new Pincel.Ponta(x + ex, y + ey, u1, v0, c));
        }
        p.imagens(pele, q);
    }

    // The cells of a w x h grid (one cell = 2 units) the body covers, for the fire that is born on it.
    public static boolean[] mascara(List<Face> faces, int w, int h) {
        boolean[] m = new boolean[w * h];
        for (Face f : faces) {
            float det = f.ex * f.fy - f.ey * f.fx;
            if (f.fora || Math.abs(det) < 1e-3f) {
                continue;
            }
            float x0 = f.x + Math.min(0, f.ex) + Math.min(0, f.fx), x1 = f.x + Math.max(0, f.ex) + Math.max(0, f.fx);
            float y0 = f.y + Math.min(0, f.ey) + Math.min(0, f.fy), y1 = f.y + Math.max(0, f.ey) + Math.max(0, f.fy);
            for (int j = Math.max(0, (int) (y0 / 2)); j <= Math.min(h - 1, (int) (y1 / 2)); j++) {
                for (int i = Math.max(0, (int) (x0 / 2)); i <= Math.min(w - 1, (int) (x1 / 2)); i++) {
                    float dx = i * 2 + 1 - f.x, dy = j * 2 + 1 - f.y;
                    float s = (dx * f.fy - dy * f.fx) / det, t = (f.ex * dy - f.ey * dx) / det;
                    if (s >= 0 && s <= 1 && t >= 0 && t <= 1) {
                        m[j * w + i] = true;
                    }
                }
            }
        }
        return m;
    }
}
