// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client.anim;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

// A animação que o editor está mexendo, no mesmo formato do arquivo do mod (assets/soulsbattlegrounds/animations):
// por parte, canais rot/pos/scale com chaves {tempo em segundos, x y z nos eixos do Blockbench, suave ou linear}.
// Amostra igual ao KeyframeAnimation (linear ou Catmull-Rom; antes da 1a chave segura a 1a, depois da última a última).
final class AnimDoc {
    static final String[] BONES = {"head", "body", "rightarm", "leftarm", "rightleg", "leftleg"};
    static final String[] NOMES = {"Head", "Body", "Right Arm", "Left Arm", "Right Leg", "Left Leg"};
    static final String[] PT = {"Cabeça", "Tronco", "Braço dir.", "Braço esq.", "Perna dir.", "Perna esq."};
    static final String[] TARGETS = {"rotation", "position", "scale"};
    // Onde cada parte fica de pé (SkillAnimations.standStill).
    static final float[][] PIVO = {{0, 0, 0}, {0, 0, 0}, {-5, 2, 0}, {5, 2, 0}, {-1.9f, 12, 0}, {1.9f, 12, 0}};

    static final class Key {
        float t;
        float[] v;
        boolean smooth;

        Key(float t, float[] v, boolean smooth) {
            this.t = t;
            this.v = v;
            this.smooth = smooth;
        }
    }

    float length = 1;
    // o resto do arquivo (soltar, segueMira...) e canais que o editor não mexe (Item, a arma na mão): voltam iguais
    final JsonObject extra = new JsonObject();
    final List<JsonObject> outros = new ArrayList<>();
    // [parte][alvo] -> chaves em ordem de tempo
    @SuppressWarnings("unchecked")
    final List<Key>[][] keys = new List[BONES.length][TARGETS.length];

    AnimDoc() {
        for (int b = 0; b < BONES.length; b++) {
            for (int t = 0; t < TARGETS.length; t++) {
                keys[b][t] = new ArrayList<>();
            }
        }
    }

    int ticks() {
        return Math.max(1, Math.round(length * 20));
    }

    static int bone(String name) {
        String n = name.toLowerCase().replace(" ", "").replace("_", "");
        for (int i = 0; i < BONES.length; i++) {
            if (BONES[i].equals(n)) {
                return i;
            }
        }
        return -1;
    }

    // Arquivo do mod -> doc. simplificar: animação "assada" (chave a cada meio tick) vira poucas chaves, só onde o
    // movimento muda (erro máximo 1,2 grau / 0,3 px), pra dar pra editar; no jogo fica igual.
    static AnimDoc fromJson(JsonObject root, boolean simplificar) {
        AnimDoc d = new AnimDoc();
        float end = 0;
        for (Map.Entry<String, JsonElement> e : root.entrySet()) {
            if (!e.getKey().equals("animations") && !e.getKey().equals("length")) {
                d.extra.add(e.getKey(), e.getValue().deepCopy());
            }
        }
        for (JsonElement el : root.getAsJsonArray("animations")) {
            JsonObject ch = el.getAsJsonObject();
            int b = bone(ch.get("bone").getAsString());
            String tn = ch.get("target").getAsString();
            int t = "position".equals(tn) ? 1 : "scale".equals(tn) ? 2 : 0;
            List<Key> list = new ArrayList<>();
            for (JsonElement ke : ch.getAsJsonArray("keyframes")) {
                JsonObject k = ke.getAsJsonObject();
                JsonArray v = k.getAsJsonArray("target");
                list.add(new Key(k.get("timestamp").getAsFloat(), new float[] {v.get(0).getAsFloat(), v.get(1).getAsFloat(), v.get(2).getAsFloat()},
                        k.has("interpolation") && "catmullrom".equals(k.get("interpolation").getAsString())));
            }
            list.sort((x, y) -> Float.compare(x.t, y.t));
            if (list.isEmpty()) {
                continue;
            }
            end = Math.max(end, list.get(list.size() - 1).t);
            if (b < 0) {
                d.outros.add(ch.deepCopy());
                continue;
            }
            float span = list.get(list.size() - 1).t - list.get(0).t;
            if (simplificar && list.size() > Math.max(6, span * 10)) {
                list = simplify(list, t == 0 ? 1.2f : t == 1 ? 0.3f : 0.02f);
            }
            float zero = t == 2 ? 1 : 0;
            boolean parado = true;
            for (Key k : list) {
                for (float c : k.v) {
                    parado &= Math.abs(c - zero) < 1e-3f;
                }
            }
            if (!parado) {
                d.keys[b][t] = list;
            }
        }
        d.length = root.has("length") ? root.get("length").getAsFloat() : Math.max(end, 0.05f);
        return d;
    }

    JsonObject toJson() {
        JsonObject out = new JsonObject();
        out.addProperty("length", round(length, 4));
        for (Map.Entry<String, JsonElement> e : extra.entrySet()) {
            out.add(e.getKey(), e.getValue().deepCopy());
        }
        JsonArray anims = new JsonArray();
        for (int b = 0; b < BONES.length; b++) {
            for (int t = 0; t < TARGETS.length; t++) {
                List<Key> list = keys[b][t];
                if (list.isEmpty()) {
                    continue;
                }
                JsonObject ch = new JsonObject();
                ch.addProperty("bone", NOMES[b]);
                ch.addProperty("target", TARGETS[t]);
                JsonArray ks = new JsonArray();
                for (Key k : list) {
                    JsonObject o = new JsonObject();
                    o.addProperty("timestamp", round(k.t, 4));
                    JsonArray v = new JsonArray();
                    for (float c : k.v) {
                        v.add(round(c, 3));
                    }
                    o.add("target", v);
                    o.addProperty("interpolation", k.smooth ? "catmullrom" : "linear");
                    ks.add(o);
                }
                ch.add("keyframes", ks);
                anims.add(ch);
            }
        }
        for (JsonObject o : outros) {
            anims.add(o.deepCopy());
        }
        out.add("animations", anims);
        return out;
    }

    AnimDoc copy() {
        return fromJson(toJson(), false);
    }

    static AnimDoc parse(String json) {
        return fromJson(JsonParser.parseString(json).getAsJsonObject(), false);
    }

    // Nova do zero: parada de pé, mesma duração e mesmas marcas (soltar, segueMira) da original, pra casar com o
    // tempo da skill no servidor.
    static AnimDoc blank(AnimDoc original) {
        AnimDoc d = new AnimDoc();
        if (original != null) {
            d.length = original.length;
            for (Map.Entry<String, JsonElement> e : original.extra.entrySet()) {
                d.extra.add(e.getKey(), e.getValue().deepCopy());
            }
        }
        return d;
    }

    private static double round(float v, int casas) {
        double m = Math.pow(10, casas);
        return Math.round(v * m) / m;
    }

    // ------------------------------------------------------------------ amostragem (igual KeyframeAnimation.sample)

    float[] sample(int b, int t, float s) {
        List<Key> list = keys[b][t];
        if (list.isEmpty()) {
            return t == 2 ? new float[] {1, 1, 1} : new float[] {0, 0, 0};
        }
        if (s <= list.get(0).t) {
            return list.get(0).v.clone();
        }
        int last = list.size() - 1;
        if (s >= list.get(last).t) {
            return list.get(last).v.clone();
        }
        int i = 0;
        while (i < last - 1 && list.get(i + 1).t <= s) {
            i++;
        }
        Key a = list.get(i), c = list.get(i + 1);
        float u = (s - a.t) / Math.max(1.0E-4f, c.t - a.t);
        float[] out = new float[3];
        if (c.smooth) {
            Key k0 = list.get(Math.max(0, i - 1)), k3 = list.get(Math.min(last, i + 2));
            for (int j = 0; j < 3; j++) {
                out[j] = catmull(u, k0.v[j], a.v[j], c.v[j], k3.v[j]);
            }
        } else {
            for (int j = 0; j < 3; j++) {
                out[j] = a.v[j] + (c.v[j] - a.v[j]) * u;
            }
        }
        return out;
    }

    private static float catmull(float u, float a, float b, float c, float d) {
        return 0.5f * (2 * b + (c - a) * u + (2 * a - 5 * b + 4 * c - d) * u * u + (3 * b - a - 3 * c + d) * u * u * u);
    }

    // ------------------------------------------------------------------ edição

    static int keyAt(List<Key> list, float s) {
        for (int i = 0; i < list.size(); i++) {
            if (Math.abs(list.get(i).t - s) < 1.0E-3f) {
                return i;
            }
        }
        return -1;
    }

    void setKey(int b, int t, float s, float[] v) {
        List<Key> list = keys[b][t];
        int i = keyAt(list, s);
        if (i >= 0) {
            list.get(i).v = v;
        } else {
            // chave nova pega o jeito (suave/linear) da que vem depois, pra não mudar a curva do resto
            boolean smooth = false;
            for (Key k : list) {
                if (k.t > s) {
                    smooth = k.smooth;
                    break;
                }
            }
            list.add(new Key(s, v, smooth));
            list.sort((x, y) -> Float.compare(x.t, y.t));
        }
    }

    boolean hasKey(int b, float s) {
        for (int t = 0; t < TARGETS.length; t++) {
            if (keyAt(keys[b][t], s) >= 0) {
                return true;
            }
        }
        return false;
    }

    void deleteKey(int b, float s) {
        for (int t = 0; t < TARGETS.length; t++) {
            int i = keyAt(keys[b][t], s);
            if (i >= 0) {
                keys[b][t].remove(i);
            }
        }
    }

    // troca linear <-> suave das chaves desta parte neste tempo; devolve o novo estado (null: não tinha chave)
    Boolean toggleSmooth(int b, float s) {
        Boolean novo = null;
        for (int t = 0; t < TARGETS.length; t++) {
            int i = keyAt(keys[b][t], s);
            if (i >= 0) {
                Key k = keys[b][t].get(i);
                if (novo == null) {
                    novo = !k.smooth;
                }
                k.smooth = novo;
            }
        }
        return novo;
    }

    boolean smoothAt(int b, float s) {
        for (int t = 0; t < TARGETS.length; t++) {
            int i = keyAt(keys[b][t], s);
            if (i >= 0) {
                return keys[b][t].get(i).smooth;
            }
        }
        return false;
    }

    // Arrasta as chaves desta parte de um tick pro outro (não passa por cima de chave que já existe lá).
    boolean moveKeys(int b, int deTick, int praTick) {
        float de = deTick / 20f, pra = praTick / 20f;
        for (int t = 0; t < TARGETS.length; t++) {
            if (keyAt(keys[b][t], pra) >= 0 && keyAt(keys[b][t], de) >= 0) {
                return false;
            }
        }
        for (int t = 0; t < TARGETS.length; t++) {
            int i = keyAt(keys[b][t], de);
            if (i >= 0) {
                keys[b][t].get(i).t = pra;
                keys[b][t].sort((x, y) -> Float.compare(x.t, y.t));
            }
        }
        return true;
    }

    // Ticks (arredondados) onde esta parte tem chave, com o tipo: 1 rotação, 2 posição, 4 escala.
    Map<Integer, Integer> keyTicks(int b) {
        Map<Integer, Integer> m = new LinkedHashMap<>();
        for (int t = 0; t < TARGETS.length; t++) {
            for (Key k : keys[b][t]) {
                m.merge(Math.round(k.t * 20), 1 << t, (x, y) -> x | y);
            }
        }
        return m;
    }

    // ------------------------------------------------------------------ Douglas-Peucker

    private static List<Key> simplify(List<Key> list, float tol) {
        int n = list.size();
        boolean[] keep = new boolean[n];
        keep[0] = keep[n - 1] = true;
        ArrayList<int[]> stack = new ArrayList<>();
        stack.add(new int[] {0, n - 1});
        while (!stack.isEmpty()) {
            int[] seg = stack.remove(stack.size() - 1);
            int a = seg[0], b = seg[1];
            float worst = -1;
            int wi = -1;
            for (int i = a + 1; i < b; i++) {
                float u = (list.get(i).t - list.get(a).t) / Math.max(1.0E-6f, list.get(b).t - list.get(a).t);
                float e = 0;
                for (int c = 0; c < 3; c++) {
                    float lerp = list.get(a).v[c] + (list.get(b).v[c] - list.get(a).v[c]) * u;
                    e = Math.max(e, Math.abs(lerp - list.get(i).v[c]));
                }
                if (e > worst) {
                    worst = e;
                    wi = i;
                }
            }
            if (worst > tol) {
                keep[wi] = true;
                stack.add(new int[] {a, wi});
                stack.add(new int[] {wi, b});
            }
        }
        List<Key> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (keep[i]) {
                out.add(new Key(list.get(i).t, list.get(i).v, false));
            }
        }
        return out;
    }
}
