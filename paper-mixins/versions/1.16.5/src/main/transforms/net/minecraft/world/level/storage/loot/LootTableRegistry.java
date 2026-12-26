package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootTableRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LootTableRegistry/d", """
            public Map<LootTable, MinecraftKey> lootTableToKey = ImmutableMap.of(); // CraftBukkit
        """);
        source.replace("LootTableRegistry/a(Map<MinecraftKey, JsonElement>, IResourceManager, GameProfilerFiller)/function", """
                Function<MinecraftKey, net.minecraft.world.level.storage.loot.predicates.LootItemCondition> function = lootpredicatemanager::a; // CraftBukkit - decompile error
        """);
        source.insert("tail LootTableRegistry/a(Map<MinecraftKey, JsonElement>, IResourceManager, GameProfilerFiller)", """
                // CraftBukkit start - build a reversed registry map
                ImmutableMap.Builder<LootTable, MinecraftKey> lootTableToKeyBuilder = ImmutableMap.builder();
                this.keyToLootTable.forEach((lootTable, key) -> lootTableToKeyBuilder.put(key, lootTable));
                this.lootTableToKey = lootTableToKeyBuilder.build();
                // CraftBukkit end
        """);
    }
}
