package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PortalShape/width", """
            // CraftBukkit start - add field
            private final org.bukkit.craftbukkit.util.BlockStateListPopulator blocks;
        """);
        source.replace("PortalShape/<init>(Direction.Axis, int, Direction, BlockPos, int, int)/axis", """
                final Direction.Axis axis, final int portalBlockCount, final Direction rightDir, final BlockPos bottomLeft, final int width, final int height, final org.bukkit.craftbukkit.util.BlockStateListPopulator blocks
        """);
        source.insert("before PortalShape/<init>(Direction.Axis, int, Direction, BlockPos, int, int)/use axis", """
                this.blocks = blocks;
                // CraftBukkit end
        """);
        source.insert("before PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/rightDir", """
                org.bukkit.craftbukkit.util.BlockStateListPopulator blocks = new org.bukkit.craftbukkit.util.BlockStateListPopulator(((LevelAccessor) level).getMinecraftWorld()); // CraftBukkit
        """);
        source.replace("PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/call calculateBottomLeft", """
                BlockPos bottomLeft = calculateBottomLeft(level, rightDir, pos, blocks); // CraftBukkit
        """);
        source.replace("PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/new PortalShape [1/3]", """
                    return new PortalShape(axis, 0, rightDir, pos, 0, 0, blocks); // CraftBukkit
        """);
        source.replace("PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/call calculateWidth", """
                int width = calculateWidth(level, bottomLeft, rightDir, blocks); // CraftBukkit
        """);
        source.replace("PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/new PortalShape [2/3]", """
                    return new PortalShape(axis, 0, rightDir, bottomLeft, 0, 0, blocks); // CraftBukkit
        """);
        source.replace("before PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/call calculateHeight", "after PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/call intValue", """
                int height = calculateHeight(level, bottomLeft, rightDir, width, portalBlockCountOutput, blocks); // CraftBukkit
                return new PortalShape(axis, portalBlockCountOutput.intValue(), rightDir, bottomLeft, width, height, blocks); // CraftBukkit
        """);
        source.replace("PortalShape/calculateBottomLeft(BlockGetter, Direction, BlockPos)/pos", """
            private static @Nullable BlockPos calculateBottomLeft(final BlockGetter level, final Direction rightDir, BlockPos pos, final org.bukkit.craftbukkit.util.BlockStateListPopulator blocks) { // CraftBukkit
        """);
        source.replace("PortalShape/calculateBottomLeft(BlockGetter, Direction, BlockPos)/call getDistanceUntilEdgeAboveFrame", """
                int edge = getDistanceUntilEdgeAboveFrame(level, pos, leftDir, blocks) - 1; // CraftBukkit
        """);
        source.replace("before PortalShape/calculateWidth(BlockGetter, BlockPos, Direction)", "after PortalShape/calculateWidth(BlockGetter, BlockPos, Direction)/call getDistanceUntilEdgeAboveFrame", """
            private static int calculateWidth(final BlockGetter level, final BlockPos bottomLeft, final Direction rightDir, final org.bukkit.craftbukkit.util.BlockStateListPopulator blocks) { // CraftBukkit
                int width = getDistanceUntilEdgeAboveFrame(level, bottomLeft, rightDir, blocks); // CraftBukkit
        """);
        source.replace("PortalShape/getDistanceUntilEdgeAboveFrame(BlockGetter, BlockPos, Direction)/pos", """
            private static int getDistanceUntilEdgeAboveFrame(final BlockGetter level, final BlockPos pos, final Direction direction, final org.bukkit.craftbukkit.util.BlockStateListPopulator blocks) { // CraftBukkit
        """);
        source.insert("before PortalShape/getDistanceUntilEdgeAboveFrame(BlockGetter, BlockPos, Direction)/use width [3/3]", """
                            blocks.setBlock(blockPos, blockState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); // CraftBukkit - lower left / right
        """);
        source.insert("after PortalShape/getDistanceUntilEdgeAboveFrame(BlockGetter, BlockPos, Direction)/if [3/3]", """
                    blocks.setBlock(blockPos, belowState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); // CraftBukkit - bottom row
        """);
        source.replace("PortalShape/calculateHeight(BlockGetter, BlockPos, Direction, int, MutableInt)/level", """
                final BlockGetter level, final BlockPos bottomLeft, final Direction rightDir, final int width, final MutableInt portalBlockCount, final org.bukkit.craftbukkit.util.BlockStateListPopulator blocks // CraftBukkit
        """);
        source.replace("before PortalShape/calculateHeight(BlockGetter, BlockPos, Direction, int, MutableInt)/call getDistanceUntilTop", "after PortalShape/calculateHeight(BlockGetter, BlockPos, Direction, int, MutableInt)/call hasTopFrame", """
                int height = getDistanceUntilTop(level, bottomLeft, rightDir, pos, width, portalBlockCount, blocks); // CraftBukkit
                return height >= 3 && height <= 21 && hasTopFrame(level, bottomLeft, rightDir, pos, width, height, blocks) ? height : 0; // CraftBukkit
        """);
        source.replace("PortalShape/hasTopFrame(BlockGetter, BlockPos, Direction, BlockPos.MutableBlockPos, int, int)/pos", """
                final BlockGetter level, final BlockPos bottomLeft, final Direction rightDir, final BlockPos.MutableBlockPos pos, final int width, final int height, final org.bukkit.craftbukkit.util.BlockStateListPopulator blocks // CraftBukkit
        """);
        source.insert("after PortalShape/hasTopFrame(BlockGetter, BlockPos, Direction, BlockPos.MutableBlockPos, int, int)/if", """
                    blocks.setBlock(framePos, level.getBlockState(framePos), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); // CraftBukkit - upper row
        """);
        source.replace("PortalShape/getDistanceUntilTop(BlockGetter, BlockPos, Direction, BlockPos.MutableBlockPos, int, MutableInt)/portalBlockCount", """
                final MutableInt portalBlockCount, final org.bukkit.craftbukkit.util.BlockStateListPopulator blocks // CraftBukkit
        """);
        source.insert("after PortalShape/getDistanceUntilTop(BlockGetter, BlockPos, Direction, BlockPos.MutableBlockPos, int, MutableInt)/for_loop [2/2]", """
                    // CraftBukkit start - left and right
                    blocks.setBlock(pos.set(bottomLeft).move(Direction.UP, height).move(rightDir, -1), level.getBlockState(pos), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    blocks.setBlock(pos.set(bottomLeft).move(Direction.UP, height).move(rightDir, width), level.getBlockState(pos), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    // CraftBukkit end
        """);
        source.replace("PortalShape/createPortalBlocks(LevelAccessor)/level", """
            // CraftBukkit start - return boolean, add entity
            public boolean createPortalBlocks(final LevelAccessor level, final Entity entity) {
                org.bukkit.World bworld = level.getMinecraftWorld().getWorld();
                // Copy below for loop
        """);
        source.insert("before PortalShape/createPortalBlocks(LevelAccessor)/call forEach", """
                BlockPos.betweenClosed(this.bottomLeft, this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1))
                    .forEach(pos -> this.blocks.setBlock(pos, portalState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
                org.bukkit.event.world.PortalCreateEvent event = new org.bukkit.event.world.PortalCreateEvent((java.util.List<org.bukkit.block.BlockState>) (java.util.List) this.blocks.getSnapshotBlocks(), bworld, (entity == null) ? null : entity.getBukkitEntity(), org.bukkit.event.world.PortalCreateEvent.CreateReason.FIRE);
                level.getMinecraftWorld().getServer().server.getPluginManager().callEvent(event); // todo the list is not really mutable here unlike other call and the portal frame is included

                if (event.isCancelled()) {
                    return false;
                }
                // CraftBukkit end
        """);
        source.insert("after PortalShape/createPortalBlocks(LevelAccessor)/call forEach", "        return true; // CraftBukkit\n");
    }
}
