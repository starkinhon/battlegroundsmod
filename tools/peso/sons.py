#!/usr/bin/env python3
"""Baixa o peso dos .ogg do mod.

Uso, da raiz do repositorio:
  python3 tools/peso/sons.py                 reempacota sem perda o que ainda nao passou
  python3 tools/peso/sons.py --seco          so mede, nao grava
  python3 tools/peso/sons.py --com-perda     mede tambem a recodificacao dos q5/q6 pra q4 (nao grava)
  python3 tools/peso/sons.py --com-perda --aplica    e grava os que passam no limite
  python3 tools/peso/sons.py --confere PASTA_ANTIGA  compara a pasta de sons com outra copia dela
  Opcoes: --pasta DIR (outra pasta de sons), --cache DIR (padrao ~/.cache/peso-sons)

Precisa de git, cargo, java/javac 21, ffmpeg e do Gradle do projeto ja ter rodado uma vez (o jar do Minecraft sai de
build/moddev/artifacts; em outra copia do repositorio, aponte com MC_JAR=...). O --com-perda precisa de numpy.

Sem perda: o OptiVorbis refaz as tabelas de Huffman e tira os metadados; o audio decodificado e o mesmo bit a bit.
O OptiVorbis puro NAO serve: ele deixa tabelas sem uso com zero entradas, e o jorbis que o Minecraft usa quebra ao abrir
(ArrayIndexOutOfBounds em CodeBook.make_decode_tree). Aqui ele e compilado com uma entrada no minimo. Todo arquivo novo e
aberto com o proprio JOrbisAudioStream do jogo e so substitui o antigo se cada amostra, cada bloco de stream e a volta do
laco forem iguais.

Rodar de novo nao mexe no que ja passou: o arquivo pronto tem o campo vendor vazio, e e assim que ele e reconhecido.
Som novo entra com o ffmpeg de sempre e passa aqui depois. sounds/gauntlet fica de fora.
"""
import argparse
import os
import shutil
import subprocess
import sys
import tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[2]
SONS = RAIZ / 'src/main/resources/assets/soulsbattlegrounds/sounds'
FORA = ('gauntlet/',)
OV_REPO = 'https://github.com/OptiVorbis/OptiVorbis'
OV_REV = '1eef1dbabc4c77bf33d9fc87b982c99e76a9c128'
OV_ARQ = 'packages/optivorbis/src/vorbis/optimizer/setup_header_rewrite/codebook_truncation.rs'
# Limites do --com-perda (ver nmr()): conservadores de proposito
GANHO_MIN = 0.20
NMR_MEDIA = -10.0     # dB, ruido abaixo da mascara na media
QUADROS_MAX = 0.005   # fracao de quadros com alguma banda 1,5 dB ou mais acima da mascara
NIVEL_MAX = 0.1       # dB, LUFS e pico

JAVA = r'''
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.sounds.*;

public class ConfereOgg {
    record R(String fmt, int[] bits, ByteBuffer pcm, List<Integer> blocos, ByteBuffer laco) {}
    static R le(Path p) throws Exception {
        byte[] b = Files.readAllBytes(p);
        var l = new ArrayList<Float>();
        var bl = new ArrayList<Integer>();
        String fmt; ByteBuffer pcm;
        try (var s = new JOrbisAudioStream(new ByteArrayInputStream(b))) {
            fmt = s.getFormat().toString();
            int n = 0;
            while (s.readChunk(l::add)) { bl.add(l.size() - n); n = l.size(); }
        }
        try (var s = new JOrbisAudioStream(new ByteArrayInputStream(b))) { pcm = s.readAll(); }
        // laco em stream: passa do fim e volta, em blocos de 1 s como o motor de som
        int seg = 44100 * 2 * (fmt.contains("stereo") ? 2 : 1);
        var out = new ByteArrayOutputStream();
        try (var s = new LoopingAudioStream(JOrbisAudioStream::new, new ByteArrayInputStream(b))) {
            while (out.size() < pcm.remaining() * 2 + seg) {
                ByteBuffer q = s.read(seg); byte[] t = new byte[q.remaining()]; q.get(t);
                if (t.length == 0) break;
                out.write(t);
            }
        }
        int[] f = new int[l.size()];
        for (int i = 0; i < f.length; i++) f[i] = Float.floatToRawIntBits(l.get(i));
        return new R(fmt, f, pcm, bl, ByteBuffer.wrap(out.toByteArray()));
    }
    // pcm de saida : grava os float de cada .ogg da pasta em saida/<nome>.f32
    static void despeja(Path de, Path para) throws Exception {
        List<Path> fs;
        try (var w = Files.walk(de)) { fs = w.filter(p -> p.toString().endsWith(".ogg")).toList(); }
        for (Path p : fs) {
            int[] f = le(p).bits;
            ByteBuffer b = ByteBuffer.allocate(f.length * 4).order(ByteOrder.LITTLE_ENDIAN);
            for (int v : f) b.putInt(v);
            Path q = para.resolve(de.relativize(p) + ".f32");
            Files.createDirectories(q.getParent());
            Files.write(q, b.array());
        }
    }
    // antiga nova bits|forma : uma linha "RUIM\tarquivo\tmotivo" por diferenca
    public static void main(String[] a) throws Exception {
        if (a[2].equals("pcm")) { despeja(Path.of(a[0]), Path.of(a[1])); return; }
        Path A = Path.of(a[0]), B = Path.of(a[1]);
        boolean forma = a[2].equals("forma");
        List<Path> fs;
        try (var w = Files.walk(B)) { fs = w.filter(p -> p.toString().endsWith(".ogg")).sorted().toList(); }
        var ruins = Collections.synchronizedList(new ArrayList<String>());
        var tot = new java.util.concurrent.atomic.AtomicLong();
        fs.parallelStream().forEach(p -> {
            String n = B.relativize(p).toString();
            try {
                R x = le(A.resolve(n)), y = le(p);
                tot.addAndGet(x.bits.length);
                String m = "";
                if (!x.fmt.equals(y.fmt)) m += " formato";
                if (x.bits.length != y.bits.length || x.pcm.remaining() != y.pcm.remaining()) m += " tamanho";
                if (!forma) {
                    if (!Arrays.equals(x.bits, y.bits)) m += " amostras";
                    if (!x.pcm.equals(y.pcm)) m += " pcm16";
                    if (!x.blocos.equals(y.blocos)) m += " blocos";
                    if (!x.laco.equals(y.laco)) m += " laco";
                }
                if (!m.isEmpty()) ruins.add(n + "\t" + m.trim());
            } catch (Throwable t) { ruins.add(n + "\t" + t); }
        });
        Collections.sort(ruins);
        ruins.forEach(r -> System.out.println("RUIM\t" + r));
        System.out.println("TOTAL\t" + fs.size() + "\t" + tot.get());
    }
}
'''


def roda(*c, **k):
    env = {x: v for x, v in os.environ.items() if x != '_JAVA_OPTIONS'} if c[0] in ('java', 'javac') else None
    return subprocess.run([str(x) for x in c], check=True, capture_output=True, env=env, **k).stdout


def optivorbis(cache):
    """O executavel do OptiVorbis com o conserto do jorbis, compilado uma vez no cache."""
    d = cache / ('optivorbis-' + OV_REV[:8] + '-jorbis')
    exe = d / 'target/release/optivorbis'
    if not exe.exists():
        print('compilando o OptiVorbis...')
        shutil.rmtree(d, ignore_errors=True)
        roda('git', 'clone', '-q', OV_REPO, d)
        roda('git', '-C', d, 'checkout', '-q', OV_REV)
        s = (d / OV_ARQ).read_text()
        assert s.count('.map_or(0, |last_used_entry_index|') == 1
        (d / OV_ARQ).write_text(s.replace('.map_or(0, |last_used_entry_index|', '.map_or(1, |last_used_entry_index|'))
        roda('cargo', 'build', '--release', '--locked', '-p', 'optivorbis_cli', cwd=d)
    return exe


def leitor(cache):
    """Classpath com o leitor de ogg do Minecraft e o ConfereOgg compilado."""
    mc = os.environ.get('MC_JAR') or next((str(p) for p in (RAIZ / 'build/moddev/artifacts').glob('neoforge-*-merged.jar')), None)
    if not mc:
        sys.exit('falta o jar do Minecraft: rode ./gradlew compileJava uma vez ou aponte MC_JAR')
    libs = [str(p) for p in (Path.home() / '.gradle/caches/modules-2').rglob('*.jar')
            if not any(x in p.name for x in ('sources', 'natives', 'neoforge-21', 'parchment'))]
    d = cache / 'java'
    d.mkdir(parents=True, exist_ok=True)
    (d / 'ConfereOgg.java').write_text(JAVA)
    cp = os.pathsep.join([mc, *libs, str(d)])
    roda('javac', '-proc:none', '-cp', cp, '-d', d, d / 'ConfereOgg.java')
    return cp


def confere(cp, antiga, nova, modo):
    """{arquivo: motivo} do que difere, lido pelo leitor do jogo."""
    pasta = cp.split(os.pathsep)[-1]    # o log4j do jogo solta logs/ na pasta de onde roda
    ruins, total = {}, None
    for l in roda('java', '-cp', cp, 'ConfereOgg', Path(antiga).resolve(), Path(nova).resolve(), modo, cwd=pasta).decode().splitlines():
        c = l.split('\t')
        if c[0] == 'RUIM':
            ruins[c[1]] = c[2]
        elif c[0] == 'TOTAL':
            total = c
    if total is None:
        sys.exit('o leitor do jogo nao terminou')
    print(f'{total[1]} arquivos, {total[2]} amostras lidas pelo leitor do jogo, {len(ruins)} diferentes')
    return ruins


def cabecalho(p):
    """(vendor vazio, canais, taxa nominal) sem decodificar."""
    b = p.read_bytes()[:8192]
    i, c = b.index(b'\x01vorbis'), b.index(b'\x03vorbis')
    return b[c + 7:c + 11] == bytes(4), b[i + 11], int.from_bytes(b[i + 20:i + 24], 'little', signed=True)


def reempacota(exe, de, para):
    para.parent.mkdir(parents=True, exist_ok=True)
    roda(exe, '-q', '--vendor_string_action', 'empty', '--comment_fields_action', 'delete',
         '--remuxer_option', 'randomize_stream_serials=false', de, para)


def tabela(pasta, novos):
    t = {}
    for n, p in novos.items():
        v = t.setdefault(n.split('/')[0] if '/' in n else '(raiz)', [0, 0, 0])
        v[0] += 1
        v[1] += (pasta / n).stat().st_size
        v[2] += p.stat().st_size
    for k, (q, a, b) in sorted(t.items(), key=lambda i: i[1][2] - i[1][1]):
        print(f'{k:24}{q:5} arq {a / 1e6:8.3f} -> {b / 1e6:7.3f} MB  -{(a - b) / 1e3:7.1f} KB ({100 * (a - b) / a:.1f}%)')
    a, b = sum(v[1] for v in t.values()), sum(v[2] for v in t.values())
    if a:
        print(f'{"TOTAL":24}{len(novos):5} arq {a / 1e6:8.3f} -> {b / 1e6:7.3f} MB  -{(a - b) / 1e3:7.1f} KB ({100 * (a - b) / a:.1f}%)')


# ---------------------------------------------------------------- com perda

def despeja(cp, de, para):
    """Decodifica a pasta com o leitor do jogo. O ffmpeg nao serve: erra o corte do fim e solta ou come umas amostras."""
    roda('java', '-cp', cp, 'ConfereOgg', de, para, 'pcm', cwd=cp.split(os.pathsep)[-1])


def nivel(x):
    """LUFS integrado e pico em dB."""
    import re
    import numpy as np
    r = subprocess.run(['ffmpeg', '-hide_banner', '-nostats', '-f', 'f32le', '-ar', '44100', '-ac', str(x.shape[1]), '-i', '-',
                        '-af', 'apad=pad_dur=0.5,ebur128', '-f', 'null', '-'], input=x.tobytes(), capture_output=True)
    l = float(re.findall(rb'I:\s+(-?[\d.]+) LUFS', r.stderr)[-1])
    return l, 20 * np.log10(max(abs(x).max(), 1e-9))


def nmr(ref, novo):
    """Relacao ruido/mascara por banda critica, no molde do PEAQ basico: Hann de 2048, bandas de 1/4 de Bark, espalhamento
    de 27 dB/Bark pra baixo e 12 dB/Bark pra cima (o caso alto, menos mascara), recuo de 3 dB (0,25 dB por Bark acima de 12)
    e limiar de audicao com a escala cheia em 92 dB. Devolve (media em dB, fracao de quadros com banda a 1,5 dB ou mais)."""
    import numpy as np
    N, H = 2048, 1024
    f = np.fft.rfftfreq(N, 1 / 44100)
    bark = 7 * np.arcsinh(f / 650)
    ok = (f > 80) & (f < 18000)
    idx = ((bark - bark[ok][0]) * 4).astype(int)
    nb = idx[ok].max() + 1
    zc = bark[ok][0] + (np.arange(nb) + .5) / 4
    d = zc[:, None] - zc[None]                      # linha = banda mascarada
    esp = 10 ** (np.where(d < 0, 27 * d, -12 * d) / 10)
    esp /= esp.sum(1, keepdims=True)                # nunca sobe a mascara alem da energia em volta
    recuo = 10 ** (-np.maximum(3, .25 * zc) / 10)
    kz = np.maximum(650 * np.sinh(zc / 7) / 1000, .02)
    quieto = 10 ** ((3.64 * kz ** -.8 - 6.5 * np.exp(-.6 * (kz - 3.3) ** 2) + 1e-3 * kz ** 4) / 10)
    w = np.hanning(N)
    esc = 10 ** (92 / 10) / (w.sum() / 2) ** 2
    med, ruim = [], 0
    for c in range(ref.shape[1]):
        def bandas(x):
            x = np.pad(x.astype('f8'), (H, N))
            q = np.lib.stride_tricks.sliding_window_view(x, N)[::H] * w
            e = abs(np.fft.rfft(q)) ** 2 * esc
            return np.stack([np.bincount(idx[ok], l[ok], nb) for l in e])
        m = np.maximum(bandas(ref[:, c]) @ esp.T * recuo, quieto)
        r = bandas(novo[:, c] - ref[:, c]) / m
        vivo = bandas(ref[:, c]).sum(1) > 10 ** 2.5
        r = r[vivo] if vivo.any() else r
        med.append(10 * np.log10(max(r.mean(), 1e-9)))
        ruim = max(ruim, float((r.max(1) > 10 ** .15).mean()))
    return max(med), ruim


def recodifica(exe, tmp, n, q):
    """tmp/antes_pcm/n.f32 -> tmp/novo/n, mono na qualidade q."""
    cru = tmp / 'cru' / n
    cru.parent.mkdir(parents=True, exist_ok=True)
    roda('ffmpeg', '-v', 'error', '-y', '-f', 'f32le', '-ar', '44100', '-ac', '1', '-i', tmp / 'antes_pcm' / (n + '.f32'),
         '-c:a', 'libvorbis', '-q:a', q, '-map_metadata', '-1', cru)
    reempacota(exe, cru, tmp / 'novo' / n)


def mede(pasta, tmp, n):
    import numpy as np
    p, fim = pasta / n, tmp / 'novo' / n
    x, y = (np.fromfile(tmp / d / (n + '.f32'), 'f4').reshape(-1, 1) for d in ('antes_pcm', 'novo_pcm'))
    m = dict(n=n, ganho=1 - fim.stat().st_size / p.stat().st_size, bytes=p.stat().st_size - fim.stat().st_size, falha=[])
    if len(y) != len(x):
        m['falha'].append('duracao')
        return m
    (la, pa), (lb, pb) = nivel(x), nivel(y)
    m.update(lufs=lb - la, pico=pb - pa)
    m['nmr'], m['quadros'] = nmr(x, y)
    for nome, ruim in (('ganho', m['ganho'] < GANHO_MIN), ('lufs', abs(lb - la) > NIVEL_MAX + 1e-6), ('pico', abs(pb - pa) > NIVEL_MAX),
                       ('nmr', m['nmr'] > NMR_MEDIA), ('quadros', m['quadros'] > QUADROS_MAX)):
        if ruim:
            m['falha'].append(nome)
    return m


def main():
    a = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    a.add_argument('--pasta', type=Path, default=SONS)
    a.add_argument('--cache', type=Path, default=Path.home() / '.cache/peso-sons')
    a.add_argument('--seco', action='store_true')
    a.add_argument('--com-perda', action='store_true')
    a.add_argument('--aplica', action='store_true')
    a.add_argument('--confere', type=Path)
    a.add_argument('--q', default='4', help='qualidade do libvorbis no --com-perda')
    o = a.parse_args()
    o.cache = o.cache.resolve()
    o.cache.mkdir(parents=True, exist_ok=True)
    cp = leitor(o.cache)
    if o.confere:
        r = confere(cp, o.confere, o.pasta, 'bits')
        for n, m in r.items():
            print(' ', n, m)
        sys.exit(bool(r))
    exe = optivorbis(o.cache)
    todos = [n for n in sorted(p.relative_to(o.pasta).as_posix() for p in o.pasta.rglob('*.ogg')) if not n.startswith(FORA)]
    with tempfile.TemporaryDirectory() as t, ThreadPoolExecutor(os.cpu_count()) as ex:
        tmp = Path(t)
        falta = [n for n in todos if not cabecalho(o.pasta / n)[0]]
        print(f'sem perda: {len(falta)} de {len(todos)} por fazer')
        if falta:
            list(ex.map(lambda n: reempacota(exe, o.pasta / n, tmp / 'sp' / n), falta))
            ruins = confere(cp, o.pasta, tmp / 'sp', 'bits')
            for n, m in ruins.items():
                print('  fica o original:', n, m)
            novos = {n: tmp / 'sp' / n for n in falta if n not in ruins}
            tabela(o.pasta, novos)
            if not o.seco:
                for n, p in novos.items():
                    shutil.copyfile(p, o.pasta / n)
        if o.com_perda:
            # taxa nominal do libvorbis mono: q4 86k, q5 96k, q6 110k. Estereo aqui e q2 (96k) ou q4 (128k): nada a tirar.
            cand = [n for n in todos if cabecalho(o.pasta / n)[1] == 1 and cabecalho(o.pasta / n)[2] > 90000]
            print(f'\ncom perda: {len(cand)} acima de q4')
            for n in cand:
                (tmp / 'antes' / n).parent.mkdir(parents=True, exist_ok=True)
                shutil.copyfile(o.pasta / n, tmp / 'antes' / n)
            despeja(cp, tmp / 'antes', tmp / 'antes_pcm')
            list(ex.map(lambda n: recodifica(exe, tmp, n, o.q), cand))
            despeja(cp, tmp / 'novo', tmp / 'novo_pcm')
            med = list(ex.map(lambda n: mede(o.pasta, tmp, n), cand))
            for m in sorted(med, key=lambda m: -m.get('nmr', 99)):
                print(f"{m['n']:42} -{100 * m['ganho']:4.1f}% nmr {m.get('nmr', 0):6.1f} quadros {100 * m.get('quadros', 0):5.2f}% "
                      f"lufs {m.get('lufs', 0):+.1f} pico {m.get('pico', 0):+.2f}  {'PASSA' if not m['falha'] else ' '.join(m['falha'])}")
            passa = {m['n']: tmp / 'novo' / m['n'] for m in med if not m['falha']}
            print(f'\npassam {len(passa)}')
            if passa:
                for n in set(cand) - set(passa):
                    (tmp / 'novo' / n).unlink()
                ruins = confere(cp, o.pasta, tmp / 'novo', 'forma')
                passa = {n: p for n, p in passa.items() if n not in ruins}
                tabela(o.pasta, passa)
                if o.aplica and not o.seco:
                    for n, p in passa.items():
                        shutil.copyfile(p, o.pasta / n)


if __name__ == '__main__':
    main()
