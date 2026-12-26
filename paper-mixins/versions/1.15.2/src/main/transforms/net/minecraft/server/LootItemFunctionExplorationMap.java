package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootItemFunctionExplorationMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LootItemFunctionExplorationMap/a(ItemStack, LootTableInfo)/call c", """
                        // Paper start
                        if (!worldserver.paperConfig.enableTreasureMaps) {
                            /*
                             * NOTE: I fear users will just get a plain map as their "treasure"
                             * This is preferable to disrespecting the config.
                             */
                            return itemstack;
                        }
                        // Paper end
        """);
        source.replace("head LootItemFunctionExplorationMap/b/a(JsonObject, LootItemFunctionExplorationMap, JsonSerializationContext)", "after LootItemFunctionExplorationMap/b/a(JsonObject, LootItemFunctionExplorationMap, JsonSerializationContext)/call a", """
                    super.a(jsonobject, lootitemfunctionexplorationmap, jsonserializationcontext); // Paper - decompile fix
        """);
    }
}
