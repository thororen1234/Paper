package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalForcer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PortalForcer/findClosestPortalPosition(BlockPos, boolean, WorldBorder)", """
            @io.papermc.paper.annotation.DoNotUse // Paper
        """);
        source.replace("before PortalForcer/findClosestPortalPosition(BlockPos, WorldBorder, int)/call ensureLoadedAndValid", "after PortalForcer/findClosestPortalPosition(BlockPos, WorldBorder, int)/stream", """
                // Paper start - optimise portals
                Optional<PoiRecord> optional;
                java.util.List<PoiRecord> records = new java.util.ArrayList<>();
                io.papermc.paper.util.PoiAccess.findClosestPoiDataRecords(
                    villageplace,
                    type -> type.is(PoiTypes.NETHER_PORTAL),
                    (BlockPos pos) -> {
                        net.minecraft.world.level.chunk.ChunkAccess lowest = this.level.getChunk(pos.getX() >> 4, pos.getZ() >> 4, net.minecraft.world.level.chunk.status.ChunkStatus.EMPTY);
                        if (!lowest.getPersistedStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.FULL)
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
        """);
        source.replace("before PortalForcer/findClosestPortalPosition(BlockPos, WorldBorder, int)/call requireNonNull", "tail PortalForcer/findClosestPortalPosition(BlockPos, WorldBorder, int)", """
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
