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
        source.insert("head BlockEntity",
        //? if >= 1.19.4 {
            """
            static boolean ignoreTileUpdates; // Paper
        """);
        //?} else {
        /*    """
            static boolean IGNORE_TILE_UPDATES = false; // Paper
        """);
        *///?}
        source.replace("BlockEntity/tickTimer", """
            public Timing tickTimer = MinecraftTimings.getTileEntityTimings(this); // Paper
        """);
        source.insert("before BlockEntity/LOGGER", """
            public boolean isLoadingStructure = false; // Paper
        """);
        source.insert("tail BlockEntity/<init>(BlockEntityType<?>, BlockPos, BlockState)", """
                this.persistentDataContainer = new CraftPersistentDataContainer(DATA_TYPE_REGISTRY); // Paper - always init
        """);
        source.replace("head BlockEntity/load(CompoundTag)", "after BlockEntity/load(CompoundTag)/assignment", """
                this.persistentDataContainer.clear(); // Paper - clear instead of init
        """);
        source.insert("after BlockEntity/setChanged()/not_equal_to",
        //? if >= 1.19.4 {
            """
                    if (ignoreTileUpdates) return; // Paper
        """);
        //?} else {
        /*    """
                    if (IGNORE_TILE_UPDATES) return; // Paper
        """);
        *///?}
        source.replace("after BlockEntity/fillCrashReportCategory(CrashReportCategory)/not_equal_to", "after BlockEntity/fillCrashReportCategory(CrashReportCategory)/call getBlockState [1/2]", """
                    // Paper start - Prevent TileEntity and Entity crashes
                    BlockState block = this.getBlockState();
                    if (block != null) {
                        CrashReportCategory.populateBlockDetails(crashReportSection, this.level, this.worldPosition, block);
                    }
                    // Paper end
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
        source.insert("tail BlockEntity", """
            // Paper start
            public CompoundTag sanitizeSentNbt(CompoundTag tag) {
                tag.remove("PublicBukkitValues");

                return tag;
            }
            // Paper end

        """);
    }
}
