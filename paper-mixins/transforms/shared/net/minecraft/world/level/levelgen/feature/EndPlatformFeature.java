package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndPlatformFeature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EndPlatformFeature/createEndPlatform(ServerLevelAccessor, BlockPos, boolean)/call mutable", """
                // CraftBukkit start
                createEndPlatform(newLevel, origin, dropResources, null);
            }

            public static void createEndPlatform(final ServerLevelAccessor newLevel, final BlockPos origin, final boolean dropResources, final net.minecraft.world.entity.@org.jspecify.annotations.Nullable Entity entity) {
                org.bukkit.craftbukkit.util.BlockStateListPopulator blockList = new org.bukkit.craftbukkit.util.BlockStateListPopulator(newLevel);
                // CraftBukkit end
        """);
        source.replace("EndPlatformFeature/createEndPlatform(ServerLevelAccessor, BlockPos, boolean)/call is", """
                            if (!blockList.getBlockState(blockPos).is(block)) { // CraftBukkit
        """);
        source.replace("EndPlatformFeature/createEndPlatform(ServerLevelAccessor, BlockPos, boolean)/call destroyBlock", """
                                    blockList.destroyBlock(blockPos, true, null); // CraftBukkit
        """);
        source.replace("EndPlatformFeature/createEndPlatform(ServerLevelAccessor, BlockPos, boolean)/call setBlockAndUpdate", """
                                blockList.setBlock(blockPos, block.defaultBlockState(), Block.UPDATE_ALL); // CraftBukkit
        """);
        source.insert("tail EndPlatformFeature/createEndPlatform(ServerLevelAccessor, BlockPos, boolean)", """

                // CraftBukkit start
                // SPIGOT-7746: Entity will only be null during world generation, which is async, so just generate without event
                if (entity != null) {
                    org.bukkit.World bworld = newLevel.getLevel().getWorld();
                    org.bukkit.event.world.PortalCreateEvent portalEvent = new org.bukkit.event.world.PortalCreateEvent((java.util.List<org.bukkit.block.BlockState>) (java.util.List) blockList.getSnapshotBlocks(), bworld, entity.getBukkitEntity(), org.bukkit.event.world.PortalCreateEvent.CreateReason.END_PLATFORM);
                    newLevel.getLevel().getCraftServer().getPluginManager().callEvent(portalEvent);
                    if (portalEvent.isCancelled()) return;
                }

                if (dropResources) {
                    blockList.placeBlocks(state -> newLevel.destroyBlock(state.getPosition(), true, null));
                } else {
                    blockList.placeBlocks();
                }
                // CraftBukkit end
        """);
    }
}
