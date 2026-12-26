package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalForcer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PortalForcer/findClosestPortalPosition(BlockPos, boolean, WorldBorder)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper
        """);
        source.insert("before PortalForcer/findClosestPortalPosition(BlockPos, boolean, WorldBorder)/call getPoiManager", """
                // CraftBukkit start
                return this.findClosestPortalPosition(approximateExitPos, worldBorder, toNether ? 16 : 128); // Search Radius
            }

            public Optional<BlockPos> findClosestPortalPosition(final BlockPos approximateExitPos, final WorldBorder worldBorder, final int radius) {
        """);
        if (source.version().equals("26.3")) {
            source.replace("before PortalForcer/findClosestPortalPosition(BlockPos, boolean, WorldBorder)/radius", "after PortalForcer/findClosestPortalPosition(BlockPos, boolean, WorldBorder)/call min", """
                    // int radius = toNether ? 16 : 128;
                    // CraftBukkit end
                    // Paper start - optimise poi lookup
                    //poiManager.ensureLoadedAndValid(this.level, approximateExitPos, radius); // Paper - optimise poi lookup - we can let it load as it reads
                    java.util.List<PoiRecord> records = new java.util.ArrayList<>();
                    ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findClosestPoiDataRecords(
                            poiManager, type -> type.is(PoiTypes.NETHER_PORTAL),
                            (final net.minecraft.core.Holder<net.minecraft.world.entity.ai.village.poi.PoiType> type, final BlockPos pos) -> {
                                if (!worldBorder.isWithinBounds(pos)) {
                                    return false;
                                }
                                // Paper start - Configurable nether ceiling damage
                                if (this.level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER && this.level.paperConfig().environment.netherCeilingVoidDamageHeight.test(v -> pos.getY() >= v)) {
                                    return false;
                                }
                                // Paper end - Configurable nether ceiling damage

                                net.minecraft.world.level.chunk.ChunkAccess lowest = this.level.getChunk(pos.getX() >> 4, pos.getZ() >> 4, net.minecraft.world.level.chunk.status.ChunkStatus.EMPTY);
                                net.minecraft.world.level.levelgen.BelowZeroRetrogen belowZeroRetrogen;
                                if (!lowest.getPersistedStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.FULL)
                                        // check below zero retrogen so that pre 1.17 worlds still load portals (JMP)
                                        && ((belowZeroRetrogen = lowest.getBelowZeroRetrogen()) == null || !belowZeroRetrogen.targetStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.SPAWN))) {
                                    // why would we generate the chunk?
                                    return false;
                                }
                                return lowest.getBlockState(pos).hasProperty(BlockStateProperties.HORIZONTAL_AXIS);
                            },
                            approximateExitPos, radius, Double.MAX_VALUE, PoiManager.Occupancy.ANY, true, records
                    );

                    // this gets us most of the way there, but Vanilla biases lower y values.
                    PoiRecord lowestYRecord = null;
                    for (PoiRecord record : records) {
                        if (lowestYRecord == null) {
                            lowestYRecord = record;
                        } else if (lowestYRecord.getPos().getY() > record.getPos().getY()) {
                            lowestYRecord = record;
                        }
                    }
                    // now we're done
                    return Optional.ofNullable(lowestYRecord == null ? null : lowestYRecord.getPos());
                    // Paper end - optimise poi lookup
            """);
        } else {
            source.replace("before PortalForcer/findClosestPortalPosition(BlockPos, boolean, WorldBorder)/radius", "after PortalForcer/findClosestPortalPosition(BlockPos, boolean, WorldBorder)/call min", """
                    // int radius = toNether ? 16 : 128;
                    // CraftBukkit end
                    // Paper start - optimise poi lookup
                    //poiManager.ensureLoadedAndValid(this.level, approximateExitPos, radius); // Paper - optimise poi lookup - we can let it load as it reads
                    java.util.List<PoiRecord> records = new java.util.ArrayList<>();
                    ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findClosestPoiDataRecords(
                            poiManager, type -> type.is(PoiTypeIds.NETHER_PORTAL),
                            (final net.minecraft.core.Holder<net.minecraft.world.entity.ai.village.poi.PoiType> type, final BlockPos pos) -> {
                                if (!worldBorder.isWithinBounds(pos)) {
                                    return false;
                                }
                                // Paper start - Configurable nether ceiling damage
                                if (this.level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER && this.level.paperConfig().environment.netherCeilingVoidDamageHeight.test(v -> pos.getY() >= v)) {
                                    return false;
                                }
                                // Paper end - Configurable nether ceiling damage

                                net.minecraft.world.level.chunk.ChunkAccess lowest = this.level.getChunk(pos.getX() >> 4, pos.getZ() >> 4, net.minecraft.world.level.chunk.status.ChunkStatus.EMPTY);
                                if (!isGeneratedChunk(lowest)) {
                                    // why would we generate the chunk?
                                    return false;
                                }
                                return lowest.getBlockState(pos).hasProperty(BlockStateProperties.HORIZONTAL_AXIS);
                            },
                            approximateExitPos, radius, Double.MAX_VALUE, PoiManager.Occupancy.ANY, true, records
                    );

                    // this gets us most of the way there, but Vanilla biases lower y values.
                    PoiRecord lowestYRecord = null;
                    for (PoiRecord record : records) {
                        if (lowestYRecord == null) {
                            lowestYRecord = record;
                        } else if (lowestYRecord.getPos().getY() > record.getPos().getY()) {
                            lowestYRecord = record;
                        }
                    }
                    // now we're done
                    return Optional.ofNullable(lowestYRecord == null ? null : lowestYRecord.getPos());
                    // Paper end - optimise poi lookup
                }

                // Paper start - optimise poi lookup
                private static boolean isGeneratedChunk(final net.minecraft.world.level.chunk.ChunkAccess chunk) {
                    if (chunk.getPersistedStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.FULL)) {
                        // Already fully generated; no retrogen exception is needed.
                        return true;
                    }

                    final net.minecraft.world.level.levelgen.RetroGen retroGen = chunk.getRetroGen();
                    if (retroGen == null) {
                        // An incomplete chunk without retrogen has not previously reached FULL.
                        return false;
                    }

                    if (retroGen.targetStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.FULL)) {
                        // Retrogen lowered the persisted status of a previously FULL chunk.
                        return true;
                    }

                    if (!retroGen.hasBelowZeroRetroGen()) {
                        // Only the legacy below-zero upgrade needs the SPAWN exception. Other upgrades of FULL chunks
                        // retain FULL as the target (last checked: 26.4-snapshot-2).
                        return false;
                    }

                    // pre-1.18 FULL chunks get a retrogen target of HEIGHTMAPS, later remapped to SPAWN
                    // there is no way to distinguish a true pre-1.18 SPAWN chunk from a pre-1.18 FULL chunk
                    return retroGen.targetStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.SPAWN);
            """);
            source.insert("after PortalForcer/findClosestPortalPosition(BlockPos, boolean, WorldBorder)", "    // Paper end - optimise poi lookup\n");
        }
        source.insert("before PortalForcer/createPortal(BlockPos, Direction.Axis)/call get", """
                // CraftBukkit start
                return this.createPortal(origin, portalAxis, null, 16);
            }

            public Optional<BlockUtil.FoundRectangle> createPortal(final BlockPos origin, final Direction.Axis portalAxis, final net.minecraft.world.entity.@org.jspecify.annotations.Nullable Entity entity, final int createRadius) {
                // CraftBukkit end
        """);
        source.insert("before PortalForcer/createPortal(BlockPos, Direction.Axis)/edgeDistance", """
                // Paper start - Configurable nether ceiling damage; make sure the max height doesn't exceed the void damage height
                if (this.level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER && this.level.paperConfig().environment.netherCeilingVoidDamageHeight.enabled()) {
                    maxPlaceableY = Math.min(maxPlaceableY, this.level.paperConfig().environment.netherCeilingVoidDamageHeight.intValue() - 1);
                }
                // Paper end - Configurable nether ceiling damage
        """);
        source.replace("PortalForcer/createPortal(BlockPos, Direction.Axis)/call spiralAround", """
                for (BlockPos.MutableBlockPos columnPos : BlockPos.spiralAround(origin, createRadius, Direction.EAST, Direction.SOUTH)) { // CraftBukkit
        """);
        source.insert("before PortalForcer/createPortal(BlockPos, Direction.Axis)/equal_to [4/5]", """
                org.bukkit.craftbukkit.util.BlockStateListPopulator blockList = new org.bukkit.craftbukkit.util.BlockStateListPopulator(this.level); // CraftBukkit - Use BlockStateListPopulator
        """);
        source.replace("PortalForcer/createPortal(BlockPos, Direction.Axis)/use blockState", """
                                blockList.setBlock(mutable, blockState, Block.UPDATE_ALL); // CraftBukkit
        """);
        source.replace("PortalForcer/createPortal(BlockPos, Direction.Axis)/call defaultBlockState [2/3]", """
                            blockList.setBlockAndUpdate(mutable, Blocks.OBSIDIAN.defaultBlockState()); // CraftBukkit
        """);
        source.replace("PortalForcer/createPortal(BlockPos, Direction.Axis)/call setBlock", """
                        blockList.setBlock(mutable, portalBlockState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); // CraftBukkit
        """);
        source.insert("before PortalForcer/createPortal(BlockPos, Direction.Axis)/call of", """
                // CraftBukkit start
                org.bukkit.World bworld = this.level.getWorld();
                org.bukkit.event.world.PortalCreateEvent event = new org.bukkit.event.world.PortalCreateEvent((java.util.List<org.bukkit.block.BlockState>) (java.util.List) blockList.getSnapshotBlocks(), bworld, entity == null ? null : entity.getBukkitEntity(), org.bukkit.event.world.PortalCreateEvent.CreateReason.NETHER_PAIR);

                this.level.getCraftServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return Optional.empty();
                }
                blockList.placeBlocks();
                // CraftBukkit end
        """);
        source.insert("before PortalForcer/canHostFrame(BlockPos, BlockPos.MutableBlockPos, Direction, int)/call isSolid", """
                        // Paper start - Protect Bedrock and End Portal/Frames from being destroyed
                        if (!io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits) {
                            if (!this.level.getBlockState(mutable).isDestroyable()) {
                                return false;
                            }
                        }
                        // Paper end - Protect Bedrock and End Portal/Frames from being destroyed
        """);
    }
}
