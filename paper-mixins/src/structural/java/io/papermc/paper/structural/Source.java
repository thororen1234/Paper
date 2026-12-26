package io.papermc.paper.structural;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class Source {

    private static final Pattern OCCURRENCE = Pattern.compile(" \\[(\\d+)/(\\d+)]$");

    private record Injection(int start, int end, String code) {
    }

    private final String version;
    private final List<Injection> injections = new ArrayList<>();
    private final Map<String, List<Integer>> positions;

    Source(final String version, final Anchors anchors) {
        this.version = version;
        this.positions = anchors.positions;
    }

    public String version() {
        return this.version;
    }

    public void insert(final String location, final String code) {
        final int index = this.locate(location);
        this.injections.add(new Injection(index, index, code));
    }

    public void replace(final String node, final String code) {
        this.replace("before " + node, "after " + node, code);
    }

    public void replace(final String start, final String end, final String code) {
        final int first = this.locate(start);
        final int last = this.locate(end);
        if (last <= first) {
            throw new IllegalArgumentException("Invalid range from " + start + " to " + end);
        }
        this.injections.add(new Injection(first, last, code));
    }

    private int locate(final String selector) {
        final var suffix = OCCURRENCE.matcher(selector);
        final boolean numbered = suffix.find();
        final String name = numbered ? selector.substring(0, suffix.start()) : selector;
        final List<Integer> matches = this.positions.getOrDefault(name, List.of());
        final int ordinal = numbered ? Integer.parseInt(suffix.group(1)) : 1;
        final int expected = numbered ? Integer.parseInt(suffix.group(2)) : 1;
        if (matches.size() != expected) {
            throw new IllegalArgumentException("Expected " + expected + " matches for " + name + ", found " + matches.size());
        }
        return matches.get(ordinal - 1);
    }

    String render(final List<String> lines) {
        final StringBuilder result = new StringBuilder();
        this.injections.sort(Comparator.comparingInt(Injection::start).thenComparingInt(Injection::end));
        int cursor = 0;
        for (final Injection injection : this.injections) {
            if (injection.start < cursor) {
                throw new IllegalStateException("Overlapping transformations at line " + (injection.start + 1));
            }
            for (; cursor < injection.start; cursor++) {
                result.append(lines.get(cursor)).append('\n');
            }
            result.append(injection.code);
            cursor = injection.end;
        }
        for (; cursor < lines.size(); cursor++) {
            result.append(lines.get(cursor)).append('\n');
        }
        return result.toString();
    }
}
