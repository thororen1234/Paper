package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrushableBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BrushableBlockEntity/tryLoadLootTable(CompoundTag)/int_literal", "before BrushableBlockEntity/tryLoadLootTable(CompoundTag)/call getLong", """
                    this.lootTable = ResourceLocation.tryParse(nbt.getString("LootTable")); // Paper - Validate ResourceLocation
        """);
    }
}
