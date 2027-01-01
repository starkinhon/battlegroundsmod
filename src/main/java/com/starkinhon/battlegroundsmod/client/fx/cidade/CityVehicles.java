// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.cidade;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.GL11;

// The cars, trains and traffic lights of the new Shibuya, box by box as in the approved preview (tools/mundo/shibuya/pagina.html). A box:
// width, height, length, its middle (x, y, z), colour, and glow (0 lit by the world, 1 a lamp, 2 always as bright).
final class CityVehicles {
    private static final int GLASS = 0x16202c, BLACK = 0x15151a, HEAD = 0xfff2d0, TAIL = 0xff2222, PLATE = 0xe8e8e0;
    static final String[] NAMES = {"Position", "iN", "iC"}, EACH = {"iO", "iL"};
    static final int[] SIZES = {3, 3, 4}, EACH_SIZES = {4, 2};

    private static final int[][] FACES = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
    private static final int[][] CORNERS = {{-1, -1}, {1, -1}, {1, 1}, {-1, -1}, {1, 1}, {-1, 1}};

    // the cars by kind (FLEET: how often each is met), and their lengths
    static final int[] FLEET = {0, 0, 0, 0, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14};
    static final double[] LENGTH = new double[15];
    static final CityMesh[] CARS = new CityMesh[15];
    // front, middle and last car of the train above and of the one below
    static final CityMesh[] ABOVE = new CityMesh[3], BELOW = new CityMesh[3];
    // the road's light (green, amber, red) and the one for those on foot (walk, stop, about to stop)
    static final CityMesh[] ROAD = new CityMesh[3], FEET = new CityMesh[3];

    private final List<double[]> boxes = new ArrayList<>();

    private CityVehicles() {
    }

    static {
        int k = 0;
        CARS[k++] = sedan(0x1c1f26, true);
        CARS[k++] = sedan(0x1e6b45, true);
        for (int c : new int[] {0xe9e9ec, 0x9aa3ad, 0xb01f2c, 0x22406e}) {
            CARS[k++] = sedan(c, false);
        }
        for (int c : new int[] {0xf4d7dd, 0xbfe0d8, 0xf0e6c8, 0xe9e9ec}) {
            CARS[k++] = kei(c);
        }
        CARS[k++] = van(0xf2f2ee, 0x1e8a4a);
        CARS[k++] = van(0xf2f2ee, 0xe07a1e);
        CARS[k++] = van(0x2a4a8a, 0x2a4a8a);
        CARS[k++] = bus(0xc8283c);
        CARS[k] = bus(0x2a78b8);
        for (int i = 0; i < 15; i++) {
            LENGTH[i] = i >= 13 ? 10.4 : i >= 10 ? 6.6 : i >= 6 ? 3.6 : 4.8;
        }
        for (int i = 0; i < 3; i++) {
            ABOVE[i] = wagon(0x3fb54a, 1 - i, 5, 3.7, 1.1);
            BELOW[i] = wagon(0xf0b41e, 1 - i, 6.7, 3.9, 2);
            int off = 0x201818;
            ROAD[i] = new CityVehicles().b(2.1, .8, .4, 0, .4, .6, BLACK, 0)
                    .b(.5, .5, .1, -.62, .4, .82, i == 0 ? 0x20ffa0 : off, i == 0 ? 2 : 0)
                    .b(.5, .5, .1, 0, .4, .82, i == 1 ? 0xffc020 : off, i == 1 ? 2 : 0)
                    .b(.5, .5, .1, .62, .4, .82, i == 2 ? 0xff2a20 : off, i == 2 ? 2 : 0).mesh();
            FEET[i] = new CityVehicles().b(.7, 1.3, .4, 0, 0, .5, BLACK, 0)
                    .b(.45, .45, .1, 0, .3, .72, i == 1 ? 0xff2a20 : off, i == 1 ? 2 : 0)
                    .b(.45, .45, .1, 0, -.3, .72, i == 0 ? 0x20ffa0 : off, i == 0 ? 2 : 0).mesh();
        }
    }

    private CityVehicles b(double w, double h, double d, double x, double y, double z, int rgb, int glow) {
        boxes.add(new double[] {w, h, d, x, y, z, rgb, glow});
        return this;
    }

    private CityVehicles wheels(double w, double l) {
        for (int i = 0; i < 4; i++) {
            b(.35, .75, .75, (i % 2 == 0 ? -1 : 1) * w / 2, .38, (i < 2 ? 1 : -1) * l * .32, BLACK, 0);
        }
        return this;
    }

    private CityVehicles lamps(double w, double front, double back, double y) {
        return b(.42, .26, .08, -w * .34, y, front, HEAD, 1).b(.42, .26, .08, w * .34, y, front, HEAD, 1).b(.4, .26, .08, -w * .36, y, back, TAIL, 1)
                .b(.4, .26, .08, w * .36, y, back, TAIL, 1).b(.6, .2, .09, 0, .55, front, PLATE, 0).b(.6, .2, .09, 0, .55, back, PLATE, 0);
    }

    // a car looks to +z; about 2 blocks wide
    private static CityMesh sedan(int c, boolean taxi) {
        CityVehicles v = new CityVehicles().b(2, .75, 4.6, 0, .8, 0, c, 0).b(1.8, .7, 2.5, 0, 1.5, -.2, GLASS, 0).b(1.84, .1, 2.3, 0, 1.88, -.2, c, 0)
                .b(.12, .7, .2, .86, 1.5, -.2, c, 0).b(.12, .7, .2, -.86, 1.5, -.2, c, 0).wheels(2, 4.6).lamps(2, 2.3, -2.3, .85);
        if (taxi) {
            v.b(.8, .26, .36, 0, 2.06, -.1, 0xffd84a, 1).b(2.03, .22, 4.4, 0, .95, 0, 0xe8b820, 0);
        }
        return v.mesh();
    }

    private static CityMesh kei(int c) {
        return new CityVehicles().b(1.8, 1, 3.4, 0, .95, 0, c, 0).b(1.66, .75, 2.9, 0, 1.8, -.1, GLASS, 0).b(1.72, .12, 2.9, 0, 2.2, -.1, c, 0)
                .b(.1, .75, .3, .84, 1.8, -.2, c, 0).b(.1, .75, .3, -.84, 1.8, -.2, c, 0).wheels(1.8, 3.4).lamps(1.8, 1.7, -1.7, 1).mesh();
    }

    private static CityMesh van(int c, int stripe) {
        return new CityVehicles().b(2.1, 1.7, 1.7, 0, 1.3, 2.3, c, 0).b(1.9, .75, .1, 0, 1.65, 3.16, GLASS, 0).b(2.14, .65, .9, 0, 1.7, 2.4, GLASS, 0)
                .b(2.3, 2.5, 4.4, 0, 1.95, -.8, 0xf2f2ee, 0).b(2.33, .5, 4.3, 0, 2.1, -.8, stripe, 0).wheels(2.1, 6).lamps(2.1, 3.15, -3, .8).mesh();
    }

    private static CityMesh bus(int c) {
        CityVehicles v = new CityVehicles().b(2.6, 1.3, 10, 0, 1.05, 0, c, 0).b(2.54, 1.1, 9.8, 0, 2.2, 0, GLASS, 0).b(2.6, .45, 10, 0, 2.95, 0, 0xf4f2ea, 0);
        for (double z : new double[] {-3.4, -1.2, 1, 3.2}) {
            v.b(2.62, 1.1, .25, 0, 2.2, z, 0xf4f2ea, 0);
        }
        return v.b(1.7, .4, .1, 0, 2.95, 5, 0xffa030, 1).wheels(2.6, 9.4).lamps(2.6, 5, -5, .8).mesh();
    }

    // y 0 is the car's floor, level with the platform; w wide, h from floor to roof, under: from the floor down to the rail
    private static CityMesh wagon(int c, int end, double w, double h, double under) {
        int body = 0xc9ced4, dark = 0x18242e, lit = 0xffe8b8, grey = 0x70777e, door = 0xb4bac1;
        CityVehicles v = new CityVehicles().b(w, h + .7, 18.4, 0, h / 2 - .35, 0, body, 0).b(w + .04, .35, 18.42, 0, -.4, 0, c, 0)
                .b(w + .04, .35, 18.42, 0, h - .35, 0, c, 0).b(w - .7, .35, 17.6, 0, h + .15, 0, 0x8c9298, 0).b(w - 1.6, .5, 4, 0, h + .5, 0, 0x7c8288, 0)
                .b(w - 1.4, .5, 16, 0, -.9, 0, BLACK, 0);
        for (double z : new double[] {-6.2, 6.2}) {
            v.b(w - 1.8, Math.max(.1, under - 1), 3.6, 0, -(under + 1) / 2, z, BLACK, 0);
            v.b(w - 1.5, .8, .8, 0, -under + .4, z - 1.1, 0x2a2c30, 0).b(w - 1.5, .8, .8, 0, -under + .4, z + 1.1, 0x2a2c30, 0);
        }
        for (double z : new double[] {-6.9, -2.3, 2.3, 6.9}) {
            v.b(w + .05, 2.5, 1.9, 0, 1.25, z, door, 0).b(w + .09, 1.2, .7, 0, 1.65, z - .45, lit, 1).b(w + .09, 1.2, .7, 0, 1.65, z + .45, lit, 1)
                    .b(w + .1, 2.5, .07, 0, 1.25, z, dark, 0).b(w + .08, 2.6, .08, 0, 1.3, z - 1, grey, 0).b(w + .08, 2.6, .08, 0, 1.3, z + 1, grey, 0);
        }
        for (double z : new double[] {-4.6, 0, 4.6}) {
            v.b(w + .07, 1.2, 2.1, 0, 1.75, z, lit, 1).b(w + .09, 1.2, .08, 0, 1.75, z, grey, 0);
        }
        if (end == 0) {
            return v.b(w - 1.4, h - .5, .7, 0, h / 2, 9.4, BLACK, 0).mesh();
        }
        int lamp = end > 0 ? HEAD : TAIL;
        v.b(w - .6, 1.7, .1, 0, h - 1.6, 9.25 * end, dark, 0).b(w - .1, .7, .1, 0, .3, 9.25 * end, c, 0).b(1.6, .4, .12, 0, h - .45, 9.27 * end, lit, 1)
                .b(.6, .3, .14, -w / 2 + .7, .9, 9.27 * end, lamp, 1).b(.6, .3, .14, w / 2 - .7, .9, 9.27 * end, lamp, 1);
        if (end < 0) {
            v.b(w - 1.4, h - .5, .7, 0, h / 2, 9.4, BLACK, 0);
        }
        return v.mesh();
    }

    private CityMesh mesh() {
        float[] v = new float[boxes.size() * 36 * 10];
        int i = 0;
        for (double[] b : boxes) {
            int c = (int) b[6];
            for (int[] n : FACES) {
                for (int[] q : CORNERS) {
                    double x = n[0] != 0 ? n[0] : q[0], y = n[1] != 0 ? n[1] : n[0] != 0 ? q[0] : q[1], z = n[2] != 0 ? n[2] : q[1];
                    v[i++] = (float) (b[3] + x * b[0] / 2);
                    v[i++] = (float) (b[4] + y * b[1] / 2);
                    v[i++] = (float) (b[5] + z * b[2] / 2);
                    v[i++] = n[0];
                    v[i++] = n[1];
                    v[i++] = n[2];
                    v[i++] = (c >> 16 & 255) / 255f;
                    v[i++] = (c >> 8 & 255) / 255f;
                    v[i++] = (c & 255) / 255f;
                    v[i++] = (float) b[7];
                }
            }
        }
        return new CityMesh(GL11.GL_TRIANGLES, v, NAMES, SIZES, EACH, EACH_SIZES, true);
    }
}
