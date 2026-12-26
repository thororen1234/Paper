package io.papermc.paper.transforms.net.minecraft.util.datafix;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataFixers implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before DataFixers/addFixers(DataFixerBuilder, FileFixerUpper.Builder)/new EntityCustomNameToComponentFix", """
                    // CraftBukkit start
                    // API allows setting player custom names, so we need to convert them.
                    // This does *not* handle upgrades in any other version, but generally those shouldn't need conversion.
                    fixerUpper.addFixer(new DataFix(v1458, false) {
                        @Override
                        protected TypeRewriteRule makeRule() {
                            return this.fixTypeEverywhereTyped("Player CustomName", this.getInputSchema().getType(References.PLAYER), typed -> {
                                return typed.update(DSL.remainderFinder(), dynamic -> {
                                    final String customName = dynamic.get("CustomName").asString("");
                                    if (customName.isEmpty()) {
                                        return dynamic.remove("CustomName");
                                    }
                                    return dynamic.set("CustomName", LegacyComponentDataFixUtils.createPlainTextComponent(dynamic.getOps(), customName));
                                });
                            });
                        }
                    });
                    // CraftBukkit end
            """);
        } else {
            source.insert("before DataFixers/addFixers(DataFixerBuilder, FileFixerUpper.Builder)/new EntityCustomNameToComponentFix", """
                    // CraftBukkit start
                    // API allows setting player custom names, so we need to convert them.
                    // This does *not* handle upgrades in any other version, but generally those shouldn't need conversion.
                    fixerUpper.addFixer(new com.mojang.datafixers.DataFix(v1458, false) {
                        @Override
                        protected com.mojang.datafixers.TypeRewriteRule makeRule() {
                            return this.fixTypeEverywhereTyped("Player CustomName", this.getInputSchema().getType(References.PLAYER), typed -> {
                                return typed.update(com.mojang.datafixers.DSL.remainderFinder(), dynamic -> {
                                    final String customName = dynamic.get("CustomName").asString("");
                                    if (customName.isEmpty()) {
                                        return dynamic.remove("CustomName");
                                    }
                                    return dynamic.set("CustomName", LegacyComponentDataFixUtils.createPlainTextComponent(dynamic.getOps(), customName));
                                });
                            });
                        }
                    });
                    // CraftBukkit end
            """);
        }
    }
}
