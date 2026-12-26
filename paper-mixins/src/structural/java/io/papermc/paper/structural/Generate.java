package io.papermc.paper.structural;

import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.Trees;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.tools.Diagnostic;
import javax.tools.ToolProvider;

public final class Generate {

    private Generate() {
    }

    public static void main(final String[] args) throws Exception {
        final String version = args[0];
        final Path vanilla = Path.of(args[1]);
        final Path mixins = Path.of(args[2]);
        final Path output = Path.of(args[3]);
        final List<Path> targets;
        try (var paths = Files.walk(mixins)) {
            targets = paths.filter(path -> path.toString().endsWith(".class"))
                .map(path -> vanilla.resolve(mixins.relativize(path).toString().replaceFirst("\\.class$", ".java")))
                .sorted().toList();
        }
        if (targets.isEmpty()) {
            throw new IllegalStateException("No source transformations in " + mixins);
        }
        final var compiler = ToolProvider.getSystemJavaCompiler();
        try (var files = compiler.getStandardFileManager(null, null, StandardCharsets.UTF_8)) {
            for (int start = 0; start < targets.size(); start += 100) {
                final List<Path> batch = targets.subList(start, Math.min(start + 100, targets.size()));
                final var task = (JavacTask) compiler.getTask(null, files, diagnostic -> {
                    if (diagnostic.getKind() == Diagnostic.Kind.ERROR && !Boolean.getBoolean("paper.allowMalformedVanilla")) {
                        throw new IllegalArgumentException(diagnostic.toString());
                    }
                }, List.of("-proc:none"), null, files.getJavaFileObjectsFromPaths(batch));
                final var positions = Trees.instance(task).getSourcePositions();
                for (final CompilationUnitTree unit : task.parse()) {
                    final Path input = Path.of(unit.getSourceFile().toUri());
                    final Path relative = vanilla.relativize(input);
                    final String name = relative.toString().replace('\\', '.').replace('/', '.').replaceFirst("\\.java$", "");
                    final Class<? extends SourceMixin> type = Class.forName("io.papermc.paper.transforms." + name).asSubclass(SourceMixin.class);
                    final Source source = new Source(new Anchors(unit, positions));
                    final Path destination = output.resolve(relative);
                    Files.createDirectories(destination.getParent());
                    try {
                        type.getConstructor().newInstance().apply(source);
                        Files.writeString(destination, source.render(Files.readAllLines(input)));
                    } catch (final RuntimeException failure) {
                        throw new IllegalStateException("Could not transform " + name + " for " + version, failure);
                    }
                }
            }
        }
        System.out.println("Transformed " + targets.size() + " Java sources for " + version);
    }
}
