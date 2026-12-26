package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrushableBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "BrushableBlockEntity/tryLoadLootTable(CompoundTag)/call parse",
            //?} else if >= 1.21.1 {
            /*"after BrushableBlockEntity/tryLoadLootTable(CompoundTag)/int_literal", "after BrushableBlockEntity/tryLoadLootTable(CompoundTag)/call parse",
            *///?} else {
            /*"after BrushableBlockEntity/tryLoadLootTable(CompoundTag)/int_literal", "after BrushableBlockEntity/tryLoadLootTable(CompoundTag)/call create",
            *///?}
            """
                    this.lootTable = net.minecraft.Optionull.map(ResourceLocation.tryParse(nbt.getString("LootTable")), rl -> ResourceKey.create(Registries.LOOT_TABLE, rl)); // Paper - Validate ResourceLocation
        """);
    }
}
