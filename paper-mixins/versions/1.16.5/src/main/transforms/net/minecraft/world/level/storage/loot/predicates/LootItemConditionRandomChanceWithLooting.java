package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot.predicates;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootItemConditionRandomChanceWithLooting implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LootItemConditionRandomChanceWithLooting/test(LootTableInfo)/if", """
                // CraftBukkit start - only use lootingModifier if set by Bukkit
                if (loottableinfo.hasContextParameter(LootContextParameters.LOOTING_MOD)) {
                    i = loottableinfo.getContextParameter(LootContextParameters.LOOTING_MOD);
                }
                // CraftBukkit end
        """);
    }
}
