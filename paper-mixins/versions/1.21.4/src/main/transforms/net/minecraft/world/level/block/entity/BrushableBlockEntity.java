package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrushableBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BrushableBlockEntity/dropContent(ServerLevel, Player, ItemStack)/call addFreshEntity", """
                    // CraftBukkit start
                    org.bukkit.block.Block bblock = org.bukkit.craftbukkit.block.CraftBlock.at(this.level, this.worldPosition);
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDropItemEvent(bblock, bblock.getState(), (ServerPlayer) player, java.util.List.of(itemEntity));
                    // CraftBukkit end
        """);
        source.replace("BrushableBlockEntity/tryLoadLootTable(CompoundTag)/call parse", """
                    this.lootTable = net.minecraft.Optionull.map(ResourceLocation.tryParse(tag.getString("LootTable")), rl -> ResourceKey.create(Registries.LOOT_TABLE, rl)); // Paper - Validate ResourceLocation
        """);
    }
}
