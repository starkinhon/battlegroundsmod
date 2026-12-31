"""Compares the land of planeta.py with what the game makes (NamekTerrain.java): python3 tools/mundo/confere_namek.py. Needs javac."""
import os, subprocess, sys, tempfile
from collections import Counter
import planeta
AQUI = os.path.dirname(os.path.abspath(__file__)); J = os.path.join(AQUI, '../../src/main/java'); P = 'com/starkinhon/battlegroundsmod/world/'
MAIN = '''package com.starkinhon.battlegroundsmod.world;
public class Despeja { public static void main(String[] a) throws Exception { int n = 10; byte[] o = new byte[256 * NamekTerrain.TALL];
 try (var s = new java.io.BufferedOutputStream(new java.io.FileOutputStream(a[0]))) { long t = System.nanoTime(); for (int i = -n; i < n; i++) for (int k = -n; k < n; k++) { NamekTerrain.chunk(i * 16, k * 16, o); s.write(o); } System.out.println((System.nanoTime() - t) / 1e6 / (4 * n * n) + " ms per chunk"); } } }'''
IDS = {planeta.GR: 1, planeta.SD: 2, planeta.RK: 3, planeta.RL: 4, 'minecraft:white_terracotta': 5, planeta.LEAF: 6, 'minecraft:stripped_birch_log[axis=y]': 7, 'minecraft:water[level=0]': 8, 'minecraft:short_grass': 9}
with tempfile.TemporaryDirectory() as t:
    os.makedirs(t + '/' + P); open(t + '/' + P + 'Despeja.java', 'w').write(MAIN)
    subprocess.run(['javac', '-d', t, t + '/' + P + 'Despeja.java', J + '/' + P + 'NamekTerrain.java', J + '/' + P + 'LandNoise.java'], check=True)
    subprocess.run(['java', '-cp', t, 'com.starkinhon.battlegroundsmod.world.Despeja', t + '/o'], check=True); o = open(t + '/o', 'rb').read()
v, _ = planeta.planeta(casas=False); b = v.b; T = 192; erro = Counter(); onde = {}; n = 0
for i in range(20):
    for k in range(20):
        for x in range(16):
            for z in range(16):
                p = ((i * 20 + k) * 256 + x * 16 + z) * T; X, Z = i * 16 - 160 + x, k * 16 - 160 + z
                if max(abs(X), abs(Z)) > 140: continue                      # the page's square ends at 170: things near its edge are missing there
                for y in range(-12, 110):
                    s = b.get((X, y, Z)); s = None if s == 'minecraft:air' else s; j = o[p + y + 24]; n += 1
                    if s is not None and s.endswith('miolo'): continue      # rock the page does not draw (under it, nothing at all)
                    if IDS.get(s, 0) != j and not (s is None and j in (2, 3, 4, 5)): erro[(s, j)] += 1; onde.setdefault((s, j), (X, y, Z))
print(n, 'blocks,', sum(erro.values()), 'different'); [print(c, e, onde[e]) for e, c in erro.most_common(12)]
