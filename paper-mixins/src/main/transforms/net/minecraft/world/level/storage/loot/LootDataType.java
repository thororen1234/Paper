package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootDataType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LootDataType/runValidation(ValidationContextSource, ResourceKey<T>, T)/call validate", """
                // CraftBukkit start
                if (value instanceof LootTable lootTable) {
                    lootTable.craftLootTable = new org.bukkit.craftbukkit.CraftLootTable(org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(key.identifier()), lootTable);
                }
                // CraftBukkit end
        """);
    }
}
