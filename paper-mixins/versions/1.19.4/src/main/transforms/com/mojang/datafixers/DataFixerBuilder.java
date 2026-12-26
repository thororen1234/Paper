package io.papermc.paper.transforms.com.mojang.datafixers;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataFixerBuilder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DataFixerBuilder/fixerVersions", """
            private final int minDataFixPrecacheVersion; // Paper
        """);
        source.insert("head DataFixerBuilder/<init>(int)", """
                minDataFixPrecacheVersion = Integer.getInteger("Paper.minPrecachedDatafixVersion", dataVersion+1) * 10; // Paper - default to precache nothing - mojang stores versions * 10 to allow for 'sub versions'
        """);
        source.insert("before DataFixerBuilder/buildOptimized(Set<DSL.TypeReference>, Executor)/schema", """
                    if (versionKey < minDataFixPrecacheVersion) continue; // Paper
        """);
    }
}
