package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootItemConditionRandomChanceWithLooting implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LootItemConditionRandomChanceWithLooting/a(Random, LootTableInfo)/if", """
                // CraftBukkit start - only use lootingModifier if set by Bukkit
                if (loottableinfo.lootingMod > org.bukkit.loot.LootContext.DEFAULT_LOOT_MODIFIER) {
                    i = loottableinfo.lootingMod;
                }
                // CraftBukkit end
        """);
    }
}
