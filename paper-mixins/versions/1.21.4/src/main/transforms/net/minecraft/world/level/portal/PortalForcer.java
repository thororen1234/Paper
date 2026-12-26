package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalForcer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PortalForcer/findClosestPortalPosition(BlockPos, boolean, WorldBorder)", """
            @io.papermc.paper.annotation.DoNotUse // Paper
        """);
        source.insert("head PortalForcer/findClosestPortalPosition(BlockPos, boolean, WorldBorder)", """
                // CraftBukkit start
                return this.findClosestPortalPosition(exitPos, worldBorder, isNether ? 16 : 128); // Search Radius
            }

            public Optional<BlockPos> findClosestPortalPosition(BlockPos exitPos, WorldBorder worldBorder, int i) {
        """);
        source.replace("before PortalForcer/findClosestPortalPosition(BlockPos, boolean, WorldBorder)/i", "tail PortalForcer/findClosestPortalPosition(BlockPos, boolean, WorldBorder)", """
                // int i = isNether ? 16 : 128;
                // CraftBukkit end
                // Paper start - optimise portals
                java.util.List<PoiRecord> records = new java.util.ArrayList<>();
                io.papermc.paper.util.PoiAccess.findClosestPoiDataRecords(
                    poiManager,
                    type -> type.is(PoiTypes.NETHER_PORTAL),
                    (BlockPos pos) -> {
                        net.minecraft.world.level.chunk.ChunkAccess lowest = this.level.getChunk(pos.getX() >> 4, pos.getZ() >> 4, net.minecraft.world.level.chunk.status.ChunkStatus.EMPTY);
                        if (!lowest.getPersistedStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.FULL)
                            && (lowest.getBelowZeroRetrogen() == null || !lowest.getBelowZeroRetrogen().targetStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.SPAWN))) {
                            // why would we generate the chunk?
                            return false;
                        }
                        if (!worldBorder.isWithinBounds(pos) || (this.level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER && this.level.paperConfig().environment.netherCeilingVoidDamageHeight.test(v -> pos.getY() >= v))) { // Paper - Configurable nether ceiling damage
                            return false;
                        }
                        return lowest.getBlockState(pos).hasProperty(BlockStateProperties.HORIZONTAL_AXIS);
                    },
                    exitPos, i, Double.MAX_VALUE, PoiManager.Occupancy.ANY, true, records
                );

                // this gets us most of the way there, but we bias towards lower y values.
                BlockPos lowestPos = null;
                for (PoiRecord record : records) {
                    if (lowestPos == null) {
                        lowestPos = record.getPos();
                    } else if (lowestPos.getY() > record.getPos().getY()) {
                        lowestPos = record.getPos();
                    }
                }
                // now we're done
                return Optional.ofNullable(lowestPos);
                // Paper end - optimise portals
        """);
        source.insert("head PortalForcer/createPortal(BlockPos, Direction.Axis)", """
                // CraftBukkit start
                return this.createPortal(pos, axis, null, 16);
            }

            public Optional<BlockUtil.FoundRectangle> createPortal(BlockPos pos, Direction.Axis axis, net.minecraft.world.entity.Entity entity, int createRadius) {
                // CraftBukkit end
        """);
        source.insert("before PortalForcer/createPortal(BlockPos, Direction.Axis)/i", """
                // Paper start - Configurable nether ceiling damage; make sure the max height doesn't exceed the void damage height
                if (this.level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER && this.level.paperConfig().environment.netherCeilingVoidDamageHeight.enabled()) {
                    min = Math.min(min, this.level.paperConfig().environment.netherCeilingVoidDamageHeight.intValue() - 1);
                }
                // Paper end - Configurable nether ceiling damage
        """);
        source.replace("PortalForcer/createPortal(BlockPos, Direction.Axis)/access EAST", """
                for (BlockPos.MutableBlockPos mutableBlockPos1 : BlockPos.spiralAround(pos, createRadius, Direction.EAST, Direction.SOUTH)) { // CraftBukkit
        """);
        source.insert("before PortalForcer/createPortal(BlockPos, Direction.Axis)/if [9/11]", """
                org.bukkit.craftbukkit.util.BlockStateListPopulator blockList = new org.bukkit.craftbukkit.util.BlockStateListPopulator(this.level); // CraftBukkit - Use BlockStateListPopulator
        """);
        source.replace("PortalForcer/createPortal(BlockPos, Direction.Axis)/use blockState", """
                                blockList.setBlock(mutableBlockPos, blockState, 3); // CraftBukkit
        """);
        source.replace("before PortalForcer/createPortal(BlockPos, Direction.Axis)/use Blocks [2/3]", "tail PortalForcer/createPortal(BlockPos, Direction.Axis)/block [20/22]", """
                            blockList.setBlock(mutableBlockPos, Blocks.OBSIDIAN.defaultBlockState(), 3); // CraftBukkit
        """);
        source.replace("PortalForcer/createPortal(BlockPos, Direction.Axis)/use blockState1", """
                        blockList.setBlock(mutableBlockPos, blockState1, 18); // CraftBukkit
        """);
        source.insert("before PortalForcer/createPortal(BlockPos, Direction.Axis)/call of", """
                // CraftBukkit start
                org.bukkit.World bworld = this.level.getWorld();
                org.bukkit.event.world.PortalCreateEvent event = new org.bukkit.event.world.PortalCreateEvent((java.util.List<org.bukkit.block.BlockState>) (java.util.List) blockList.getList(), bworld, (entity == null) ? null : entity.getBukkitEntity(), org.bukkit.event.world.PortalCreateEvent.CreateReason.NETHER_PAIR);

                this.level.getCraftServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return Optional.empty();
                }
                blockList.updateList();
                // CraftBukkit end
        """);
        source.insert("before PortalForcer/canHostFrame(BlockPos, BlockPos.MutableBlockPos, Direction, int)/access level", """
                        // Paper start - Protect Bedrock and End Portal/Frames from being destroyed
                        if (!io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits) {
                            if (!this.level.getBlockState(offsetPos).isDestroyable()) {
                                return false;
                            }
                        }
                        // Paper end - Protect Bedrock and End Portal/Frames from being destroyed
        """);
    }
}
