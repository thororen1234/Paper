package io.papermc.paper.transforms.net.minecraft.util.datafix;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataFixers implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DataFixers/addFixers(DataFixerBuilder)/new EntityCustomNameToComponentFix", """
                // CraftBukkit start
                builder.addFixer(new com.mojang.datafixers.DataFix(schema45, false) {
                    @Override
                    protected com.mojang.datafixers.TypeRewriteRule makeRule() {
                        return this.fixTypeEverywhereTyped("Player CustomName", this.getInputSchema().getType(References.PLAYER), (typed) -> {
                            return typed.update(DSL.remainderFinder(), (dynamic) -> {
                                return EntityCustomNameToComponentFix.fixTagCustomName(dynamic);
                            });
                        });
                    }
                });
                // CraftBukkit end
        """);
    }
}
