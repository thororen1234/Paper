package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access spigotmc", """
        import co.aikar.timings.MinecraftTimings; // Paper
        import co.aikar.timings.Timing; // Paper
        """);
        source.insert("head BlockEntity", """
            static boolean ignoreTileUpdates; // Paper - Perf: Optimize Hoppers
        """);
        source.replace("BlockEntity/tickTimer", """
            public Timing tickTimer = MinecraftTimings.getTileEntityTimings(this); // Paper
        """);
        source.insert("tail BlockEntity/<init>(BlockEntityType<?>, BlockPos, BlockState)", """
                this.persistentDataContainer = new CraftPersistentDataContainer(DATA_TYPE_REGISTRY); // Paper - always init
        """);
        source.replace("head BlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)", "after BlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)/assignment", """
                this.persistentDataContainer.clear(); // Paper - clear instead of init
        """);
        source.insert("before BlockEntity/saveCustomOnly(HolderLookup.Provider)/return", """
                // Paper start - store PDC here as well
                if (this.persistentDataContainer != null && !this.persistentDataContainer.isEmpty()) {
                    nbttagcompound.put("PublicBukkitValues", this.persistentDataContainer.toTagCompound());
                }
                // Paper end
        """);
        source.insert("after BlockEntity/setChanged()/not_equal_to", """
                    if (ignoreTileUpdates) return; // Paper - Perf: Optimize Hoppers
        """);
        source.replace("after BlockEntity/fillCrashReportCategory(CrashReportCategory)/not_equal_to", "after BlockEntity/fillCrashReportCategory(CrashReportCategory)/call getBlockState [1/2]", """
                    // Paper start - Prevent block entity and entity crashes
                    BlockState block = this.getBlockState();
                    if (block != null) {
                        CrashReportCategory.populateBlockDetails(crashReportSection, this.level, this.worldPosition, block);
                    }
                    // Paper end - Prevent block entity and entity crashes
        """);
        source.insert("head BlockEntity/getOwner()", """
                // Paper start
                return getOwner(true);
            }
            public InventoryHolder getOwner(boolean useSnapshot) {
                // Paper end
        """);
        source.replace("BlockEntity/getOwner()/state", """
                org.bukkit.block.Block block = this.level.getWorld().getBlockAt(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ());
                // if (block.getType() == org.bukkit.Material.AIR) return null; // Paper - actually get the tile entity if it still exists
                org.bukkit.block.BlockState state = block.getState(useSnapshot); // Paper
        """);
        source.replace("after BlockEntity/getOwner()", "before BlockEntity/ComponentHelper", """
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
