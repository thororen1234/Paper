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
        source.replace("before BlockEntity", "head BlockEntity", """
        public abstract class BlockEntity implements net.minecraft.server.KeyedObject { // Paper
        """);
        source.replace("BlockEntity/tickTimer", """
            public Timing tickTimer = MinecraftTimings.getTileEntityTimings(this); // Paper
        """);
        source.insert("before BlockEntity/type", """
            public boolean isLoadingStructure = false; // Paper
        """);
        source.insert("tail BlockEntity/<init>(BlockEntityType<?>, BlockPos, BlockState)", """
                this.persistentDataContainer = new CraftPersistentDataContainer(DATA_TYPE_REGISTRY); // Paper - always init
        """);
        source.insert("after BlockEntity/<init>(BlockEntityType<?>, BlockPos, BlockState)", """

            // Paper start
            private String tileEntityKeyString = null;
            private ResourceLocation tileEntityKey = null;

            @Override
            public ResourceLocation getMinecraftKey() {
                if (tileEntityKey == null) {
                    tileEntityKey = BlockEntityType.getKey(this.type);
                    tileEntityKeyString = tileEntityKey != null ? tileEntityKey.toString() : null;
                }
                return tileEntityKey;
            }

            @Override
            public String getMinecraftKeyString() {
                getMinecraftKey(); // Try to load if it doesn't exists.
                return tileEntityKeyString;
            }
            static boolean IGNORE_TILE_UPDATES = false;
            // Paper end
        """);
        source.replace("head BlockEntity/load(CompoundTag)", "after BlockEntity/load(CompoundTag)/assignment", """
                this.persistentDataContainer.clear(); // Paper - clear instead of init
        """);
        source.insert("after BlockEntity/setChanged()/not_equal_to", """
                    if (IGNORE_TILE_UPDATES) return; // Paper
        """);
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
        source.replace("after BlockEntity/getOwner()/call getX", "after BlockEntity/getOwner()/state", """
                // if (block.getType() == org.bukkit.Material.AIR) return null; // Paper - actually get the tile entity if it still exists
                org.bukkit.block.BlockState state = block.getState(useSnapshot); // Paper
        """);
    }
}
