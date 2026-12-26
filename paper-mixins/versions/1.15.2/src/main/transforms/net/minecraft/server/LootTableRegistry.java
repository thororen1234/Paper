package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootTableRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LootTableRegistry/c", """
            public Map<LootTable, MinecraftKey> lootTableToKey = ImmutableMap.of(); // CraftBukkit
        """);
        source.replace("LootTableRegistry/a(Map<MinecraftKey, JsonObject>, IResourceManager, GameProfilerFiller)/function", """
                Function<MinecraftKey, LootItemCondition> function = lootpredicatemanager::a; // CraftBukkit - decompile error
        """);
        source.insert("tail LootTableRegistry/a(Map<MinecraftKey, JsonObject>, IResourceManager, GameProfilerFiller)", """
                // CraftBukkit start - build a reversed registry map
                ImmutableMap.Builder<LootTable, MinecraftKey> lootTableToKeyBuilder = ImmutableMap.builder();
                this.c.forEach((lootTable, key) -> lootTableToKeyBuilder.put(key, lootTable)); // PAIL rename keyToLootTable
                this.lootTableToKey = lootTableToKeyBuilder.build();
                // CraftBukkit end
        """);
    }
}
