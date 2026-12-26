package io.papermc.paper.transforms.com.mojang.datafixers;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataFixerBuilder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DataFixerBuilder/fixerVersions", """
            private final int minDataFixPrecacheVersion; // Paper - Perf: Cache DataFixerUpper Rewrite Rules on demand
        """);
        source.insert("head DataFixerBuilder/<init>(int)", """
                minDataFixPrecacheVersion = Integer.getInteger("Paper.minPrecachedDatafixVersion", dataVersion+1) * 10; // Paper - Perf: default to precache nothing - mojang stores versions * 10 to allow for 'sub versions'
        """);
        //? if >= 1.21.1 {
        source.insert("before DataFixerBuilder/Result/optimize(Set<DSL.TypeReference>, Executor)/schema", """
                        if (versionKey < minDataFixPrecacheVersion) continue; // Paper - Perf: Cache DataFixerUpper Rewrite Rules on demand
        """);
        //?} else {
        /*source.insert("before DataFixerBuilder/buildOptimized(Set<DSL.TypeReference>, Executor)/schema", """
                    if (versionKey < minDataFixPrecacheVersion) continue; // Paper - Perf: Cache DataFixerUpper Rewrite Rules on demand
        """);
        *///?}
    }
}
