package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalForcer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PortalForcer/findPortalAround(BlockPos, boolean, WorldBorder)/return", "tail PortalForcer/findPortalAround(BlockPos, boolean, WorldBorder)", """
                return this.findPortalAround(pos, worldBorder, destIsNether ? level.paperConfig.portalCreateRadius : level.paperConfig.portalSearchRadius); // Search Radius // Paper - search Radius
        """);
        source.replace("before PortalForcer/findPortalAround(BlockPos, WorldBorder, int)/call ensureLoadedAndValid", "after PortalForcer/findPortalAround(BlockPos, WorldBorder, int)/optional", """
                // Paper start - optimise portals
                Optional<PoiRecord> optional;
                java.util.List<PoiRecord> records = new java.util.ArrayList<>();
                io.papermc.paper.util.PoiAccess.findClosestPoiDataRecords(
                    villageplace,
                    (PoiType type) -> {
                        return type == PoiType.NETHER_PORTAL;
                    },
                    (BlockPos pos) -> {
                        net.minecraft.world.level.chunk.ChunkAccess lowest = this.level.getChunk(pos.getX() >> 4, pos.getZ() >> 4, net.minecraft.world.level.chunk.ChunkStatus.EMPTY);
                        if (!lowest.getStatus().isOrAfter(net.minecraft.world.level.chunk.ChunkStatus.FULL)
                            && (lowest.getBelowZeroRetrogen() == null || !lowest.getBelowZeroRetrogen().targetStatus().isOrAfter(net.minecraft.world.level.chunk.ChunkStatus.HEIGHTMAPS))) {
                            // why would we generate the chunk?
                            return false;
                        }
                        if (!worldborder.isWithinBounds(pos)) {
                            return false;
                        }
                        return lowest.getBlockState(pos).hasProperty(BlockStateProperties.HORIZONTAL_AXIS);
                    },
                    blockposition, i, Double.MAX_VALUE, PoiManager.Occupancy.ANY, true, records
                );

                // this gets us most of the way there, but we bias towards lower y values.
                PoiRecord lowestYRecord = null;
                for (PoiRecord record : records) {
                    if (lowestYRecord == null) {
                        lowestYRecord = record;
                    } else if (lowestYRecord.getPos().getY() > record.getPos().getY()) {
                        lowestYRecord = record;
                    }
                }
                // now we're done
                optional = Optional.ofNullable(lowestYRecord);
                // Paper end - optimise portals
        """);
        source.insert("after PortalForcer/canHostFrame(BlockPos, BlockPos.MutableBlockPos, Direction, int)/plus", """
                        // Paper start - prevent destroying unbreakable blocks
                        if (!com.destroystokyo.paper.PaperConfig.allowBlockPermanentBreakingExploits) {
                            if (!this.level.getBlockState(temp).isDestroyable()) {
                                return false;
                            }
                        }
                        // Paper end - prevent destroying unbreakable blocks
        """);
    }
}
