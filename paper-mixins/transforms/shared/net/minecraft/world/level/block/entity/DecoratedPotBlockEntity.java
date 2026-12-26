package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DecoratedPotBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DecoratedPotBlockEntity/TAG_SHERDS", """

            // CraftBukkit start - add fields and methods
            public List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;

            @Override
            public List<ItemStack> getContents() {
                return java.util.List.of(this.item);
            }

            @Override
            public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.add(player);
            }

            @Override
            public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.remove(player);
            }

            @Override
            public java.util.List<org.bukkit.entity.HumanEntity> getViewers() {
                return this.transaction;
            }

            @Override
            public int getMaxStackSize() {
                return this.maxStack;
            }

            @Override
            public void setMaxStackSize(int size) {
                this.maxStack = size;
            }

            @Override
            public org.bukkit.@Nullable Location getLocation() {
                if (this.level == null) return null;
                return org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.worldPosition, this.level);
            }
            // CraftBukkit end

        """);
        source.replace("before DecoratedPotBlockEntity/saveAdditional(ValueOutput)/call isEmpty", "after DecoratedPotBlockEntity/saveAdditional(ValueOutput)/use ItemStack", """
                if (!this.trySaveLootTable(output) && !this.item.isEmpty()) { // Paper - diff on change - hide unnecessary update data
                    output.store("item", ItemStack.CODEC, this.item); // Paper - diff on change - hide unnecessary update data
        """);
        if (source.version().equals("26.3")) {
            source.replace("DecoratedPotBlockEntity/getUpdateTag(HolderLookup.Provider)/call saveCustomOnly", """
                    // Paper start - hide unnecessary update data
                    // Like chests, decorated pots should not allow clients to inspect their contents without breaking them.
                    final CompoundTag compoundTag = new CompoundTag();
                    if (!this.decorations.equals(PotDecorations.EMPTY)) {
                        compoundTag.store("sherds", PotDecorations.CODEC, registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), this.decorations);
                    }
                    return compoundTag;
                    // Paper end - hide unnecessary update data
            """);
        } else {
            source.replace("DecoratedPotBlockEntity/getUpdateTag(HolderGetter.Provider)/call saveCustomOnly", """
                    // Paper start - hide unnecessary update data
                    // Like chests, decorated pots should not allow clients to inspect their contents without breaking them.
                    final CompoundTag compoundTag = new CompoundTag();
                    if (!this.decorations.equals(PotDecorations.EMPTY)) {
                        compoundTag.store("sherds", PotDecorations.CODEC, registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), this.decorations);
                    }
                    return compoundTag;
                    // Paper end - hide unnecessary update data
            """);
        }
    }
}
