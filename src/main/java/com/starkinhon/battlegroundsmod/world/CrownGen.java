package com.starkinhon.battlegroundsmod.world;

// The heads of leaves of the forests in the worlds with the new land (Stark 2026-12-31: the old trees, prettier and
// lighter). The same lens at the same place as the old cluster, but one closed body with a lumpy skin, made of the
// opaque "_cheia" leaves: the game draws only its outside, where the old one, full of holes, drew every leaf inside.
// The shade goes by where the leaf is (light on top and on the sun's side, dark under it), not leaf by leaf.
final class CrownGen {
    interface Put {
        void at(int x, int y, int z, byte t);
    }

    private CrownGen() {
    }

    static double lump(int x, int y, int z, int seed, double scale) {
        return DesertGen.valueNoise3(x, y, z, seed, scale);
    }

    // droop: how much the edge hangs (0 flat, 0.9 a wilted umbrella).
    static void head(Put w, double cx, double cy, double cz, double rx, double ry, double droop, int seed, byte light, byte leaf,
            byte dark) {
        rx *= 1.12;
        ry *= droop > 0.5 ? 0.95 : 1.3;
        double lit = droop > 0.5 ? 0.72 : 0.22;
        int nx = (int) Math.ceil(rx * 1.2), ny = (int) Math.ceil(ry * 1.2), low = ny + (int) Math.ceil(ry * droop * 1.3);
        int ox = (int) Math.round(cx), oy = (int) Math.round(cy), oz = (int) Math.round(cz);
        for (int x = ox - nx; x <= ox + nx; x++) {
            for (int z = oz - nx; z <= oz + nx; z++) {
                double ax = (x - cx) / rx, az = (z - cz) / rx, flat = ax * ax + az * az;
                if (flat > 1.4) {
                    continue;
                }
                for (int y = oy - low; y <= oy + ny; y++) {
                    double up = (y - cy) / ry + flat * droop, v = up < 0 ? up * 1.45 : up;
                    double q = Math.sqrt(flat + v * v);
                    double n = lump(x, y, z, seed, 2.6) - 0.5;
                    if (q > 0.95 + 0.42 * n) {
                        continue;
                    }
                    double sun = up + 0.35 * ax + 0.2 * az + 0.9 * n;
                    w.at(x, y, z, sun > lit ? light : sun < -0.28 ? dark : leaf);
                }
            }
        }
    }
}
