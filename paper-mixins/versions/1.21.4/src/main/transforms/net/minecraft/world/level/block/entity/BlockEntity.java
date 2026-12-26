package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BlockEntity", """
            static boolean ignoreBlockEntityUpdates; // Paper - Perf: Optimize Hoppers
            // CraftBukkit start - data containers
            private static final org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry();
            public org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer persistentDataContainer;
            // CraftBukkit end
        """);
        source.insert("tail BlockEntity/<init>(BlockEntityType<?>, BlockPos, BlockState)", """
                this.persistentDataContainer = new org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer(DATA_TYPE_REGISTRY); // Paper - always init
        """);
        source.insert("head BlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)", """
                // Paper start - read persistent data container
                this.persistentDataContainer.clear(); // Paper - clear instead of init

                net.minecraft.nbt.Tag persistentDataTag = tag.get("PublicBukkitValues");
                if (persistentDataTag instanceof CompoundTag) {
                    this.persistentDataContainer.putAll((CompoundTag) persistentDataTag);
                }
                // Paper end - read persistent data container
        """);
        source.insert("before BlockEntity/saveWithoutMetadata(HolderLookup.Provider)/return", """
                // CraftBukkit start - store container
                if (this.persistentDataContainer != null && !this.persistentDataContainer.isEmpty()) {
                    compoundTag.put("PublicBukkitValues", this.persistentDataContainer.toTagCompound());
                }
                // CraftBukkit end
        """);
        source.insert("before BlockEntity/saveCustomOnly(HolderLookup.Provider)/return", """
                // Paper start - store PDC here as well
                if (this.persistentDataContainer != null && !this.persistentDataContainer.isEmpty()) {
                    compoundTag.put("PublicBukkitValues", this.persistentDataContainer.toTagCompound());
                }
                // Paper end
        """);
        source.insert("before BlockEntity/setChanged()/use setChanged", """
                    if (ignoreBlockEntityUpdates) return; // Paper - Perf: Optimize Hoppers
        """);
        source.replace("after BlockEntity/fillCrashReportCategory(CrashReportCategory)/not_equal_to", "after BlockEntity/fillCrashReportCategory(CrashReportCategory)/use this [3/4]", """
                    // Paper start - Prevent block entity and entity crashes
                    BlockState block = this.getBlockState();
                    if (block != null) {
                        CrashReportCategory.populateBlockDetails(reportCategory, this.level, this.worldPosition, block);
                    }
                    // Paper end - Prevent block entity and entity crashes
        """);
        source.insert("head BlockEntity/applyComponents(DataComponentMap, DataComponentPatch)", """
                // CraftBukkit start
                this.applyComponentsSet(components, patch);
            }

            public final Set<DataComponentType<?>> applyComponentsSet(DataComponentMap components, DataComponentPatch patch) {
                // CraftBukkit end
        """);
        source.insert("tail BlockEntity/applyComponents(DataComponentMap, DataComponentPatch)", """
                // CraftBukkit start
                set.remove(DataComponents.BLOCK_ENTITY_DATA); // Remove as never actually added by applyImplicitComponents
                return set;
                // CraftBukkit end
        """);
        source.insert("before BlockEntity/ComponentHelper", """
            // CraftBukkit start - add method
            public org.bukkit.inventory.InventoryHolder getOwner() {
                // Paper start
                return getOwner(true);
            }
            public org.bukkit.inventory.InventoryHolder getOwner(boolean useSnapshot) {
                // Paper end
                if (this.level == null) return null;
                org.bukkit.block.Block block = this.level.getWorld().getBlockAt(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ());
                // if (block.getType() == org.bukkit.Material.AIR) return null; // Paper - actually get the tile entity if it still exists
                org.bukkit.block.BlockState state = block.getState(useSnapshot); // Paper
                return state instanceof final org.bukkit.inventory.InventoryHolder inventoryHolder ? inventoryHolder : null;
            }
            // CraftBukkit end

            // Paper start - Sanitize sent data
            public CompoundTag sanitizeSentNbt(CompoundTag tag) {
                tag.remove("PublicBukkitValues");

                return tag;
            }
            // Paper end - Sanitize sent data


        """);
    }
}
