package io.papermc.paper.structural;

import com.sun.source.tree.BlockTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.ImportTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.SourcePositions;
import com.sun.source.util.TreeScanner;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

final class Anchors extends TreeScanner<Void, String> {

    final Map<String, List<Integer>> positions = new LinkedHashMap<>();
    private final CompilationUnitTree unit;
    private final SourcePositions source;

    Anchors(final CompilationUnitTree unit, final SourcePositions source) {
        this.unit = unit;
        this.source = source;
        this.scan(unit, "");
    }

    private void add(final String name, final int boundary) {
        final List<Integer> matches = this.positions.computeIfAbsent(name, key -> new ArrayList<>());
        if (matches.isEmpty() || matches.getLast() != boundary) {
            matches.add(boundary);
        }
    }

    @Override
    public @Nullable Void scan(final @Nullable Tree tree, final String scope) {
        if (tree == null) {
            return null;
        }
        final long start = this.source.getStartPosition(this.unit, tree);
        final long end = this.source.getEndPosition(this.unit, tree);
        if (start < 0 || end <= start) {
            return super.scan(tree, scope);
        }
        final String name = scope + switch (tree) {
            case ClassTree type -> type.getSimpleName().isEmpty() ? "anonymous" : type.getSimpleName().toString();
            case MethodTree method -> method.getName() + method.getParameters().stream()
                .map(parameter -> parameter.getType().toString()).collect(Collectors.joining(", ", "(", ")"));
            case VariableTree variable -> variable.getName().toString();
            case MethodInvocationTree call -> "call " + (call.getMethodSelect() instanceof MemberSelectTree select
                ? select.getIdentifier() : call.getMethodSelect());
            case MemberSelectTree select -> "access " + select.getIdentifier();
            case IdentifierTree identifier -> "use " + identifier.getName();
            case NewClassTree creation -> "new " + creation.getIdentifier();
            case ImportTree imported -> "import " + imported.getQualifiedIdentifier();
            default -> tree.getKind().name().toLowerCase(Locale.ROOT);
        };
        final int first = (int) this.unit.getLineMap().getLineNumber(start) - 1;
        final int last = (int) this.unit.getLineMap().getLineNumber(end - 1);
        this.add("before " + name, first);
        this.add("after " + name, last);
        if (tree instanceof BlockTree || tree instanceof ClassTree || tree instanceof MethodTree) {
            this.add("head " + name, first + 1);
            this.add("tail " + name, last - 1);
        }
        return super.scan(tree, tree instanceof ClassTree || tree instanceof MethodTree ? name + "/" : scope);
    }
}
