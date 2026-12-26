package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataConverterRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.15.2 {
        source.insert("before DataConverterRegistry/a()", """
            public static DataFixer getDataFixer() { return a(); } // Paper - OBFHELPER
        """);
        //?}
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
