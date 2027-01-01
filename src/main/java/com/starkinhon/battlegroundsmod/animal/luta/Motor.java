// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.animal.luta;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

import org.mozilla.javascript.BaseFunction;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;
import org.mozilla.javascript.Undefined;

// Runs the remade mobs' fights exactly as the preview has them: souls_mobs/lutas.js is the preview's own code (tools/mobs/remake
// /previa), lowered by exporta.js, inside Rhino (Mozilla's JavaScript engine in Java, META-INF/RHINO-LICENSE.txt). It has no
// access to Java: it only sees the functions Luta gives it. One scope for the server, used by its thread only.
final class Motor {
    interface F {
        Object chama(Object[] a);
    }

    private static CompletableFuture<Scriptable> escopo;

    private Motor() {
    }

    static Context entra() {
        Context c = Context.enter();
        c.setLanguageVersion(Context.VERSION_ES6);
        return c;
    }

    // Compiled away from the server thread as soon as a server starts (about a second): the first fight never waits for it.
    static synchronized void prepara() {
        if (escopo == null) {
            escopo = CompletableFuture.supplyAsync(Motor::carrega);
        }
    }

    private static Scriptable carrega() {
        try (Context c = entra()) {
            Scriptable s = c.initSafeStandardObjects();
            c.evaluateString(s, new String(Fichas.recurso("lutas.js"), StandardCharsets.UTF_8), "lutas.js", 1, null);
            return s;
        }
    }

    static Scriptable escopo() {
        prepara();
        return escopo.join();
    }

    static boolean pronto() {
        prepara();
        return escopo.isDone();
    }

    static BaseFunction f(F f) {
        return new BaseFunction() {
            @Override
            public Object call(Context c, Scriptable s, Scriptable self, Object[] a) {
                Object o = f.chama(a);
                return o == null ? Undefined.instance : o;
            }
        };
    }

    static double num(Object o) {
        return o instanceof Number n ? n.doubleValue() : Context.toNumber(o);
    }

    static double num(Scriptable o, String k) {
        Object v = ScriptableObject.getProperty(o, k);
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        return v == null || v == Scriptable.NOT_FOUND || v == Undefined.instance ? 0 : Context.toNumber(v);
    }

    static boolean sim(Scriptable o, String k) {
        Object v = ScriptableObject.getProperty(o, k);
        return v != Scriptable.NOT_FOUND && Context.toBoolean(v);
    }

    static Scriptable obj(Scriptable o, String k) {
        return ScriptableObject.getProperty(o, k) instanceof Scriptable s && !(s instanceof Undefined) ? s : null;
    }

    static void poe(Scriptable o, String k, Object v) {
        ScriptableObject.putProperty(o, k, v);
    }
}
