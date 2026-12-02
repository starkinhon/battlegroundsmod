package com.starkinhon.battlegroundsmod.client;

// The Caminho tab's night sky, painted pixel by pixel at the screen's real resolution (not the UI grid), so the
// nebula reads sharp: warped clouds, thin bright filaments, dark dust lanes, the three universe colors blending
// across, 1 px stars thicker inside the band and a soft vignette. Pure math (no Minecraft), so it can run off the
// render thread; PathTab turns the pixels into a texture.
final class PathSky {
    private PathSky() {
    }

    // w x h real pixels, k = real pixels per grid pixel, cx = the three column centers in grid pixels, rm = their
    // ramps (7 shades each). Returns ARGB pixels, transparent where there is nothing.
    static int[] paint(int w, int h, float k, float[] cx, int[][] rm) {
        int[] px = new int[w * h];
        float gw = w / k, gh = h / k;
        float[] rgb = new float[3];
        for (int y = 0; y < h; y++) {
            float gy = y / k;
            for (int x = 0; x < w; x++) {
                float gx = x / k;
                float yc = gh * 0.5f + (float) Math.sin(gx * 0.016f) * 14 + (float) Math.sin(gx * 0.043f + 1) * 6;
                float dy = (gy - yc) / 50f;
                float band = (float) Math.exp(-dy * dy);
                if (band < 0.015f) {
                    continue;
                }
                // warp the space so the clouds swirl instead of sitting on a grid
                float wx = gx + (fbm(gx / 70f, gy / 50f, 11, 3) - 0.5f) * 46;
                float wy = gy + (fbm(gx / 70f + 9.1f, gy / 50f + 3.7f, 12, 3) - 0.5f) * 30;
                float d = fbm(wx / 44f, wy / 26f, 5, 6);
                // thin bright strands where the noise crosses its middle
                float r = 1 - Math.abs(fbm(wx / 30f, wy / 18f, 7, 5) * 2 - 1);
                r = r * r;
                r = r * r * r;
                // dark dust lanes cutting across the band
                float dust = smooth(0.52f, 0.7f, fbm(wx / 38f + 4.2f, wy / 14f, 8, 5)) * smooth(0.25f, 0.9f, band);
                float cloud = smooth(0.32f, 0.78f, d);
                float a = band * (cloud * cloud * 0.5f + r * 0.36f * (0.35f + cloud)) * (1 - dust * 0.85f);
                if (a < 0.01f) {
                    continue;
                }
                // color: which two universes we are between, then a shade from the intensity
                float s;
                int u;
                if (gx < cx[1]) {
                    u = 0;
                    s = clamp((gx - cx[0]) / (cx[1] - cx[0]), 0, 1);
                } else {
                    u = 1;
                    s = clamp((gx - cx[1]) / (cx[2] - cx[1]), 0, 1);
                }
                s = s * s * (3 - 2 * s);
                float lit = clamp(cloud * 0.55f + r * 0.8f + band * 0.2f - dust * 0.4f, 0, 1) * 3.4f + 1.4f;
                int i0 = Math.min(5, (int) lit);
                float f = lit - i0;
                shade(rm[u], rm[u + 1], s, i0, f, rgb);
                put(px, w, x, y, rgb, Math.min(0.46f, a));
            }
        }
        stars(px, w, h, k, gw, gh);
        // vignette: top, bottom and the sides fall into the dark
        for (int y = 0; y < h; y++) {
            float v = Math.abs(y / k - gh / 2f) / (gh / 2f);
            float vy = smooth(0.55f, 1.05f, v) * 0.85f;
            for (int x = 0; x < w; x++) {
                float hx = Math.abs(x / k - gw / 2f) / (gw / 2f);
                float dark = Math.max(vy, smooth(0.7f, 1.1f, hx) * 0.55f);
                if (dark > 0.005f) {
                    over(px, y * w + x, 0, 0, 0, dark);
                }
            }
        }
        return px;
    }

    private static void stars(int[] px, int w, int h, float k, float gw, float gh) {
        float[] c = new float[3];
        int n = Math.round(gw * gh / 70f);
        for (int i = 0; i < n; i++) {
            float sx = hash(i, 1, 77) * w, sy = hash(i, 2, 77) * h;
            float yc = gh * 0.5f + (float) Math.sin(sx / k * 0.016f) * 14 + (float) Math.sin(sx / k * 0.043f + 1) * 6;
            float dy = (sy / k - yc) / 60f;
            float band = (float) Math.exp(-dy * dy);
            // fewer stars away from the band
            if (hash(i, 4, 77) > 0.3f + band * 0.7f) {
                continue;
            }
            float b = hash(i, 3, 77);
            b = b * b * b;
            float tint = hash(i, 5, 77);
            c[0] = tint < 0.3f ? 255 : tint > 0.8f ? 200 : 235;
            c[1] = tint < 0.3f ? 226 : 230;
            c[2] = tint < 0.3f ? 196 : 255;
            int x = (int) sx, y = (int) sy;
            dot(px, w, h, x, y, c, 0.18f + b * 0.82f);
            if (b > 0.35f) {
                float g = (b - 0.35f) * 0.9f;
                dot(px, w, h, x - 1, y, c, g);
                dot(px, w, h, x + 1, y, c, g);
                dot(px, w, h, x, y - 1, c, g);
                dot(px, w, h, x, y + 1, c, g);
            }
            if (b > 0.7f) {
                // the brightest get a short cross and a faint halo
                int arm = Math.max(2, Math.round(k * 1.2f));
                for (int j = 2; j <= arm; j++) {
                    float g = (b - 0.7f) * 1.4f * (1 - (j - 1f) / arm);
                    dot(px, w, h, x - j, y, c, g);
                    dot(px, w, h, x + j, y, c, g);
                    dot(px, w, h, x, y - j, c, g);
                    dot(px, w, h, x, y + j, c, g);
                }
                int r = Math.max(2, Math.round(k * 1.5f));
                for (int yy = -r; yy <= r; yy++) {
                    for (int xx = -r; xx <= r; xx++) {
                        float d = (float) Math.sqrt(xx * xx + yy * yy) / r;
                        if (d < 1 && d > 0.3f) {
                            dot(px, w, h, x + xx, y + yy, c, (1 - d) * (1 - d) * 0.18f);
                        }
                    }
                }
            }
        }
    }

    private static void dot(int[] px, int w, int h, int x, int y, float[] c, float a) {
        if (x >= 0 && y >= 0 && x < w && y < h) {
            put(px, w, x, y, c, a);
        }
    }

    // Shade i0 + f of the ramp blended from ra to rb by s.
    private static void shade(int[] ra, int[] rb, float s, int i0, float f, float[] o) {
        int i1 = Math.min(6, i0 + 1);
        for (int ch = 0; ch < 3; ch++) {
            int sh = 16 - ch * 8;
            float a = lerp((ra[i0] >> sh) & 0xFF, (ra[i1] >> sh) & 0xFF, f);
            float b = lerp((rb[i0] >> sh) & 0xFF, (rb[i1] >> sh) & 0xFF, f);
            o[ch] = lerp(a, b, s);
        }
    }

    // Color c with alpha a over the pixel (straight alpha, like Canvas).
    private static void put(int[] px, int w, int x, int y, float[] c, float a) {
        over(px, y * w + x, c[0], c[1], c[2], a);
    }

    private static void over(int[] px, int k, float r, float g, float b, float a) {
        if (a <= 0) {
            return;
        }
        a = Math.min(1, a);
        int d = px[k];
        float da = (d >>> 24) / 255f;
        float oa = a + da * (1 - a);
        if (oa <= 0) {
            return;
        }
        int rr = Math.round((r * a + ((d >> 16) & 0xFF) * da * (1 - a)) / oa);
        int gg = Math.round((g * a + ((d >> 8) & 0xFF) * da * (1 - a)) / oa);
        int bb = Math.round((b * a + (d & 0xFF) * da * (1 - a)) / oa);
        px[k] = Math.round(oa * 255) << 24 | Math.min(255, rr) << 16 | Math.min(255, gg) << 8 | Math.min(255, bb);
    }

    private static float fbm(float x, float y, int seed, int oct) {
        float sum = 0, amp = 0.5f, norm = 0;
        for (int o = 0; o < oct; o++) {
            sum += vnoise(x, y, seed + o * 31) * amp;
            norm += amp;
            amp *= 0.5f;
            // rotate a little each octave so the grid of the noise never lines up
            float nx = x * 1.6f - y * 1.2f, ny = x * 1.2f + y * 1.6f;
            x = nx + 17.3f;
            y = ny + 5.1f;
        }
        return sum / norm;
    }

    private static float vnoise(float x, float y, int s) {
        int xi = (int) Math.floor(x), yi = (int) Math.floor(y);
        float xf = x - xi, yf = y - yi;
        float u = xf * xf * xf * (xf * (xf * 6 - 15) + 10), v = yf * yf * yf * (yf * (yf * 6 - 15) + 10);
        float a = hash(xi, yi, s), b = hash(xi + 1, yi, s), c = hash(xi, yi + 1, s), d = hash(xi + 1, yi + 1, s);
        return a + (b - a) * u + (c - a) * v + (a - b - c + d) * u * v;
    }

    private static float hash(int x, int y, int s) {
        int h = x * 374761393 + y * 668265263 + s * 982451653;
        h = (h ^ (h >>> 13)) * 1274126177;
        h = h ^ (h >>> 16);
        return (h & 0x7FFFFFFF) / (float) 0x7FFFFFFF;
    }

    private static float smooth(float a, float b, float v) {
        float t = clamp((v - a) / (b - a), 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static float clamp(float v, float a, float b) {
        return Math.max(a, Math.min(b, v));
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
