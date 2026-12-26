package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalForcer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PortalForcer/findPortalAround(BlockPos, boolean, WorldBorder)/return", "tail PortalForcer/findPortalAround(BlockPos, boolean, WorldBorder)", """
                return this.findPortalAround(pos, worldBorder, destIsNether ? level.paperConfig().environment.portalCreateRadius : level.paperConfig().environment.portalSearchRadius); // Search Radius // Paper - Configurable portal search radius
        """);
        source.replace("before PortalForcer/findPortalAround(BlockPos, WorldBorder, int)/call ensureLoadedAndValid", "after PortalForcer/findPortalAround(BlockPos, WorldBorder, int)/optional", """
                // Paper start - optimise portals
                Optional<PoiRecord> optional;
                java.util.List<PoiRecord> records = new java.util.ArrayList<>();
                io.papermc.paper.util.PoiAccess.findClosestPoiDataRecords(
                    villageplace,
                    type -> type.is(PoiTypes.NETHER_PORTAL),
                    (BlockPos pos) -> {
                        net.minecraft.world.level.chunk.ChunkAccess lowest = this.level.getChunk(pos.getX() >> 4, pos.getZ() >> 4, net.minecraft.world.level.chunk.status.ChunkStatus.EMPTY);
                        if (!lowest.getStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.FULL)
                            && (lowest.getBelowZeroRetrogen() == null || !lowest.getBelowZeroRetrogen().targetStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.SPAWN))) {
                            // why would we generate the chunk?
                            return false;
                        }
                        if (!worldborder.isWithinBounds(pos) || (this.level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER && this.level.paperConfig().environment.netherCeilingVoidDamageHeight.test(v -> pos.getY() >= v))) { // Paper - Configurable nether ceiling damage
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
        source.insert("after PortalForcer/createPortal(BlockPos, Direction.Axis, net.minecraft.world.entity.Entity, int)/i", """
                // Paper start - Configurable nether ceiling damage; make sure the max height doesn't exceed the void damage height
                if (this.level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER && this.level.paperConfig().environment.netherCeilingVoidDamageHeight.enabled()) {
                    i = Math.min(i, this.level.paperConfig().environment.netherCeilingVoidDamageHeight.intValue() - 1);
                }
                // Paper end - Configurable nether ceiling damage
        """);
        source.insert("after PortalForcer/canHostFrame(BlockPos, BlockPos.MutableBlockPos, Direction, int)/plus", """
                        // Paper start - Protect Bedrock and End Portal/Frames from being destroyed
                        if (!io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits) {
                            if (!this.level.getBlockState(temp).isDestroyable()) {
                                return false;
                            }
                        }
                        // Paper end - Protect Bedrock and End Portal/Frames from being destroyed
        """);
    }
}
