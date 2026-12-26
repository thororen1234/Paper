package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataConverterRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DataConverterRegistry/b()/call a", "tail DataConverterRegistry/b()", """
                // CraftBukkit start
                ForkJoinPool pool = new ForkJoinPool(Integer.getInteger("net.minecraft.server.DataConverterRegistry.bootstrapThreads", Math.min(6, Math.max(Runtime.getRuntime().availableProcessors() - 2, 2)))); // Paper - use more reasonable default - 2 is hard minimum to avoid using unlimited threads
                DataFixer fixer = datafixerbuilder.build(pool);
                pool.shutdown();
                return fixer;
                // CraftBukkit end
        """);
        source.insert("before DataConverterRegistry/a(DataFixerBuilder)/new DataConverterCustomNameEntity", """
                // CraftBukkit start
                datafixerbuilder.addFixer(new com.mojang.datafixers.DataFix(schema47, false) {
                    @Override
                    protected com.mojang.datafixers.TypeRewriteRule makeRule() {
                        return this.fixTypeEverywhereTyped("Player CustomName", this.getInputSchema().getType(DataConverterTypes.PLAYER), (typed) -> {
                            return typed.update(DSL.remainderFinder(), (dynamic) -> {
                                return DataConverterCustomNameEntity.a(dynamic);
                            });
                        });
                    }
                });
                // CraftBukkit end
        """);
    }
}
