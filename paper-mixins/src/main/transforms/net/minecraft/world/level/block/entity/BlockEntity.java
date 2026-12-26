package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockEntity/call byNameCodec", """
            static boolean ignoreBlockEntityUpdates; // Paper - Perf: Optimize Hoppers
            // CraftBukkit start - data containers
            private static final org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry();
            public final org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer persistentDataContainer;
            // CraftBukkit end
        """);
        source.insert("after BlockEntity/components", "    public boolean real = true; // Paper - mark block entities that aren't actually in the level\n");
        source.insert("after BlockEntity/<init>(BlockEntityType<?>, BlockPos, BlockState)/access blockState", """
                this.persistentDataContainer = new org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer(DATA_TYPE_REGISTRY); // Paper - always init
        """);
        source.replace("BlockEntity/getPosFromTag(ChunkPos, CompoundTag)/base", """
            public static BlockPos getPosFromTag(final @Nullable ChunkPos base, final CompoundTag entityTag) { // Paper - allow reading non-validated pos from tag - nullable
        """);
        source.insert("before BlockEntity/getPosFromTag(ChunkPos, CompoundTag)/sectionX", """
                if (base != null) { // Paper - allow reading non-validated pos from tag - used to parse block entities on items
        """);
        source.insert("after BlockEntity/getPosFromTag(ChunkPos, CompoundTag)/if", """
                } // Paper - allow reading non-validated pos from tag - used to parse block entities on items
        """);
        source.insert("after BlockEntity/loadAdditional(ValueInput)/input", """
                // Paper start - read persistent data container
                this.persistentDataContainer.clear(); // Paper - clear instead of init

                input.read("PublicBukkitValues", CompoundTag.CODEC)
                    .ifPresent(this.persistentDataContainer::putAll);
                // Paper end - read persistent data container
        """);
        source.insert("after BlockEntity/saveAdditional(ValueOutput)/output", """
                // CraftBukkit start - store container
                if (!this.persistentDataContainer.isEmpty()) {
                    output.store("PublicBukkitValues", CompoundTag.CODEC, this.persistentDataContainer.toTagCompound());
                }
                // CraftBukkit end
        """);
        source.replace("BlockEntity/setChanged()/not_equal_to", """
                if (this.level != null && this.real) { // Paper - don't broadcast for fake block entities
                    if (ignoreBlockEntityUpdates) return; // Paper - Perf: Optimize Hoppers
        """);
        source.insert("before BlockEntity/applyComponents(DataComponentMap, DataComponentPatch)/new HashSet<>", """
                // CraftBukkit start
                this.applyComponentsSet(prototype, patch);
            }

            public final Set<DataComponentType<?>> applyComponentsSet(final DataComponentMap prototype, final DataComponentPatch patch) {
                // CraftBukkit end
        """);
        source.insert("after BlockEntity/applyComponents(DataComponentMap, DataComponentPatch)/call added", """
                // CraftBukkit start
                implicitComponents.remove(DataComponents.BLOCK_ENTITY_DATA); // Remove as never actually added by applyImplicitComponents
                return implicitComponents;
                // CraftBukkit end
        """);
        source.insert("before BlockEntity/BlockEntityPathElement", """
            // CraftBukkit start - add method
            public org.bukkit.inventory.@Nullable InventoryHolder getOwner() {
                return getOwner(true);
            }

            public org.bukkit.inventory.@Nullable InventoryHolder getOwner(boolean useSnapshot) {
                if (this.level == null || !this.real) return null; // Paper - fake block entities have no owner
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(this.level, this.worldPosition);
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
