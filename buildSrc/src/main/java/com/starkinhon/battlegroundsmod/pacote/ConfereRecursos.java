// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.pacote;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.ConfigurableFileTree;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.InputDirectory;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;

// O teste do aperto (roda no build): TODO arquivo de src/main/resources que passou por ele tem que estar no que vai pro jar e voltar
// com os mesmos bytes que o leitor antigo entregava, lido com o código do próprio jogo.
public abstract class ConfereRecursos extends DefaultTask {
    @InputFiles
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract ConfigurableFileTree getRecursos();

    // O que vai pro jar (a saída do processResources).
    @InputDirectory
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract DirectoryProperty getProntos();

    @OutputFile
    public abstract RegularFileProperty getRelatorio();

    @TaskAction
    void confere() throws IOException {
        Path from = getRecursos().getDir().toPath(), to = getProntos().get().getAsFile().toPath();
        Map<String, byte[]> together = null;
        List<String> bad = new ArrayList<>(), lines = new ArrayList<>();
        int n = 0;
        for (var f : getRecursos()) {
            String path = from.relativize(f.toPath()).toString().replace('\\', '/');
            byte[] file = Files.readAllBytes(f.toPath());
            Path packed = to.resolve(path);
            int at = path.indexOf(ApertaRecursos.TOGETHER);
            boolean ok;
            if (at >= 0) {
                if (together == null) {
                    together = Junto.read(Files.newInputStream(to.resolve(path.substring(0, at + 1) + ApertaRecursos.BUNDLE)));
                }
                // só junto: solto também seria o mesmo arquivo duas vezes no jar
                ok = Arrays.equals(file, together.get(path.substring(at + 1))) && !Files.exists(packed);
            } else {
                byte[] b = Files.exists(packed) ? Files.readAllBytes(packed) : new byte[0];
                ok = Aperta.same(file, b);
                lines.add(path + " " + file.length + " " + b.length + " jeito " + Pacote.kind(b));
            }
            if (!ok) {
                bad.add(path);
            }
            n++;
        }
        if (!bad.isEmpty()) {
            throw new GradleException("Não voltaram iguais: " + bad);
        }
        lines.sort(null);
        Files.write(getRelatorio().get().getAsFile().toPath(), lines);
        getLogger().lifecycle("Recursos apertados: {} arquivos voltam iguais aos de src/main/resources", n);
    }
}
