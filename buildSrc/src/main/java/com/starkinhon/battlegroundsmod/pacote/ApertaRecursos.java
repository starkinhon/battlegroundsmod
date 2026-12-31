// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.pacote;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicLong;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.ConfigurableFileTree;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileType;
import org.gradle.api.tasks.CacheableTask;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.ChangeType;
import org.gradle.work.FileChange;
import org.gradle.work.Incremental;
import org.gradle.work.InputChanges;

// Guarda os arquivos pesados de src/main/resources bem mais apertados, pro jar. Só refaz os que mudaram.
@CacheableTask
public abstract class ApertaRecursos extends DefaultTask {
    // Os arquivos desta pasta vão todos num só (Junto): são muitos, parecidos, e o jogo lê todos de uma vez.
    static final String TOGETHER = "/blocky/", BUNDLE = "blocky/tudo.bin";

    @Incremental
    @InputFiles
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract ConfigurableFileTree getRecursos();

    @OutputDirectory
    public abstract DirectoryProperty getSaida();

    @TaskAction
    void aperta(InputChanges changes) throws IOException {
        long start = System.nanoTime();
        Path out = getSaida().get().getAsFile().toPath();
        List<FileChange> list = new ArrayList<>();
        boolean together = false;
        for (FileChange c : changes.getFileChanges(getRecursos())) {
            if (c.getFileType() == FileType.DIRECTORY) {
                continue;
            }
            String path = path(c);
            if (path.contains(TOGETHER)) {
                together = true;
            } else if (c.getChangeType() == ChangeType.REMOVED) {
                Files.deleteIfExists(out.resolve(path));
            } else {
                list.add(c);
            }
        }
        AtomicLong before = new AtomicLong(), after = new AtomicLong();
        // No maximo 4 de cada vez: cada arena aberta ocupa muita memoria, e num PC de muitos nucleos todas juntas nao cabem.
        ForkJoinPool pool = new ForkJoinPool(Math.min(4, Runtime.getRuntime().availableProcessors()));
        try {
            pool.submit(() -> list.parallelStream().forEach(c -> {
                try {
                    byte[] file = Files.readAllBytes(c.getFile().toPath()), packed = Aperta.pack(path(c), file);
                    before.addAndGet(file.length);
                    after.addAndGet(packed.length);
                    write(out.resolve(path(c)), packed);
                } catch (IOException e) {
                    throw new UncheckedIOException(c.getNormalizedPath(), e);
                }
            })).join();
        } finally {
            pool.shutdown();
        }
        if (together) {
            TreeMap<String, byte[]> files = new TreeMap<>();
            String home = null;
            Path root = getRecursos().getDir().toPath();
            for (File f : getRecursos()) {
                String path = root.relativize(f.toPath()).toString().replace('\\', '/');
                int at = path.indexOf(TOGETHER);
                if (at >= 0) {
                    home = path.substring(0, at + 1);
                    files.put(path.substring(at + 1), Files.readAllBytes(f.toPath()));
                }
            }
            if (files.isEmpty()) {
                if (Files.exists(out)) {
                    try (var all = Files.walk(out)) {
                        for (Path p : all.filter(p -> p.toString().replace('\\', '/').endsWith("/" + BUNDLE)).toList()) {
                            Files.delete(p);
                        }
                    }
                }
            } else {
                byte[] packed = Aperta.bundle(files);
                files.values().forEach(b -> before.addAndGet(b.length));
                after.addAndGet(packed.length);
                write(out.resolve(home + BUNDLE), packed);
            }
        }
        getLogger().lifecycle("Recursos apertados: {} KB viraram {} KB em {} s", before.get() / 1024, after.get() / 1024, (System.nanoTime() - start) / 1_000_000_000);
    }

    // sempre com barras (no Windows também)
    private static String path(FileChange c) {
        return c.getNormalizedPath().replace('\\', '/');
    }

    private static void write(Path to, byte[] b) throws IOException {
        Files.createDirectories(to.getParent());
        Files.write(to, b);
    }
}
