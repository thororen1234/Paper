package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndPlatformFeature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EndPlatformFeature/createEndPlatform(ServerLevelAccessor, BlockPos, boolean)", """
                // CraftBukkit start
                createEndPlatform(level, pos, dropBlocks, null);
            }
            public static void createEndPlatform(ServerLevelAccessor level, BlockPos pos, boolean dropBlocks, net.minecraft.world.entity.Entity entity) {
                org.bukkit.craftbukkit.util.BlockStateListPopulator blockList = new org.bukkit.craftbukkit.util.BlockStateListPopulator(level);
                // CraftBukkit end
        """);
        source.replace("EndPlatformFeature/createEndPlatform(ServerLevelAccessor, BlockPos, boolean)/call is", """
                            // CraftBukkit start
                            if (!blockList.getBlockState(blockPos).is(block)) {
        """);
        source.replace("EndPlatformFeature/createEndPlatform(ServerLevelAccessor, BlockPos, boolean)/null_literal", """
                                    blockList.destroyBlock(blockPos, true, null);
        """);
        source.replace("EndPlatformFeature/createEndPlatform(ServerLevelAccessor, BlockPos, boolean)/call setBlock", """
                                blockList.setBlock(blockPos, block.defaultBlockState(), 3);
                                // CraftBukkit end
        """);
        source.insert("tail EndPlatformFeature/createEndPlatform(ServerLevelAccessor, BlockPos, boolean)", """

                // CraftBukkit start
                // SPIGOT-7746: Entity will only be null during world generation, which is async, so just generate without event
                if (entity != null) {
                    org.bukkit.World bworld = level.getLevel().getWorld();
                    org.bukkit.event.world.PortalCreateEvent portalEvent = new org.bukkit.event.world.PortalCreateEvent((java.util.List<org.bukkit.block.BlockState>) (java.util.List) blockList.getList(), bworld, entity.getBukkitEntity(), org.bukkit.event.world.PortalCreateEvent.CreateReason.END_PLATFORM);
                    level.getLevel().getCraftServer().getPluginManager().callEvent(portalEvent);
                    if (portalEvent.isCancelled()) return;
                }

                // SPIGOT-7856: End platform not dropping items after replacing blocks
                if (dropBlocks) {
                    blockList.getList().forEach((state) -> level.destroyBlock(state.getPosition(), true, null));
                }
                blockList.updateList();
                // CraftBukkit end
        """);
    }
}
