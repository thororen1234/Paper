package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot.functions;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootItemFunctionExplorationMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LootItemFunctionExplorationMap/a(ItemStack, LootTableInfo)/worldserver", "after LootItemFunctionExplorationMap/a(ItemStack, LootTableInfo)/blockposition", """
                        // Paper start
                        if (!worldserver.paperConfig.enableTreasureMaps) {
                            /*
                             * NOTE: I fear users will just get a plain map as their "treasure"
                             * This is preferable to disrespecting the config.
                             */
                            return itemstack;
                        }
                        // Paper end
                        BlockPosition blockposition = worldserver.a(this.e, new BlockPosition(vec3d), this.h, !worldserver.paperConfig.treasureMapsAlreadyDiscovered && this.i); // Paper
        """);
        source.replace("head LootItemFunctionExplorationMap/b/a(JsonObject, LootItemFunctionExplorationMap, JsonSerializationContext)", "after LootItemFunctionExplorationMap/b/a(JsonObject, LootItemFunctionExplorationMap, JsonSerializationContext)/call a", """
                    super.a(jsonobject, lootitemfunctionexplorationmap, jsonserializationcontext); // Paper - decompile fix
        """);
    }
}
