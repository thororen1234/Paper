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
        source.replace("before PortalShape/<init>(Direction.Axis, int, Direction, BlockPos, int, int)", "after PortalShape/<init>(Direction.Axis, int, Direction, BlockPos, int, int)/axis", """
            private PortalShape(Direction.Axis axis, int numPortalBlocks, Direction rightDir, BlockPos bottomLeft, int width, int height, org.bukkit.craftbukkit.util.BlockStateListPopulator blocks) {
                this.blocks = blocks;
                // CraftBukkit end
        """);
        source.insert("head PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)", """
                org.bukkit.craftbukkit.util.BlockStateListPopulator blocks = new org.bukkit.craftbukkit.util.BlockStateListPopulator(((LevelAccessor) level).getMinecraftWorld()); // CraftBukkit
        """);
        source.replace("PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/blockPos", """
                BlockPos blockPos = calculateBottomLeft(level, direction, bottomLeft, blocks); // CraftBukkit
        """);
        source.replace("after PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/null_literal", "tail PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/block [2/5]", """
                    return new PortalShape(axis, 0, direction, bottomLeft, 0, 0, blocks); // CraftBukkit
        """);
        source.replace("PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/i", """
                    int i = calculateWidth(level, blockPos, direction, blocks); // CraftBukkit
        """);
        source.replace("head PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/block [4/5]", "tail PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/block [4/5]", """
                        return new PortalShape(axis, 0, direction, blockPos, 0, 0, blocks); // CraftBukkit
        """);
        source.replace("before PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/i1", "after PortalShape/findAnyShape(BlockGetter, BlockPos, Direction.Axis)/use i1", """
                        int i1 = calculateHeight(level, blockPos, direction, i, mutableInt, blocks); // CraftBukkit
                        return new PortalShape(axis, mutableInt.getValue(), direction, blockPos, i, i1, blocks); // CraftBukkit
        """);
        source.replace("head PortalShape/calculateBottomLeft(BlockGetter, Direction, BlockPos)", "after PortalShape/calculateBottomLeft(BlockGetter, Direction, BlockPos)/pos", """
            private static BlockPos calculateBottomLeft(BlockGetter level, Direction direction, BlockPos pos, org.bukkit.craftbukkit.util.BlockStateListPopulator blocks) { // CraftBukkit
        """);
        source.replace("PortalShape/calculateBottomLeft(BlockGetter, Direction, BlockPos)/i", """
                int i = getDistanceUntilEdgeAboveFrame(level, pos, opposite, blocks) - 1; // CraftBukkit
        """);
        source.replace("before PortalShape/calculateWidth(BlockGetter, BlockPos, Direction)", "after PortalShape/calculateWidth(BlockGetter, BlockPos, Direction)/use level", """
            private static int calculateWidth(BlockGetter level, BlockPos bottomLeft, Direction direction, org.bukkit.craftbukkit.util.BlockStateListPopulator blocks) { // CraftBukkit
                int distanceUntilEdgeAboveFrame = getDistanceUntilEdgeAboveFrame(level, bottomLeft, direction, blocks); // CraftBukkit
        """);
        source.replace("before PortalShape/getDistanceUntilEdgeAboveFrame(BlockGetter, BlockPos, Direction)", "after PortalShape/getDistanceUntilEdgeAboveFrame(BlockGetter, BlockPos, Direction)/pos", """
            private static int getDistanceUntilEdgeAboveFrame(BlockGetter level, BlockPos pos, Direction direction, org.bukkit.craftbukkit.util.BlockStateListPopulator blocks) { // CraftBukkit
        """);
        source.insert("head PortalShape/getDistanceUntilEdgeAboveFrame(BlockGetter, BlockPos, Direction)/block [4/5]", """
                            blocks.setBlock(mutableBlockPos, blockState, 18); // CraftBukkit - lower left / right
        """);
        source.insert("tail PortalShape/getDistanceUntilEdgeAboveFrame(BlockGetter, BlockPos, Direction)/block [2/5]", """
                    blocks.setBlock(mutableBlockPos, blockState1, 18); // CraftBukkit - bottom row
        """);
        source.replace("before PortalShape/calculateHeight(BlockGetter, BlockPos, Direction, int, MutableInt)", "after PortalShape/calculateHeight(BlockGetter, BlockPos, Direction, int, MutableInt)/pos", """
            private static int calculateHeight(BlockGetter level, BlockPos pos, Direction direction, int width, MutableInt portalBlocks, org.bukkit.craftbukkit.util.BlockStateListPopulator blocks) { // CraftBukkit
        """);
        source.replace("before PortalShape/calculateHeight(BlockGetter, BlockPos, Direction, int, MutableInt)/distanceUntilTop", "after PortalShape/calculateHeight(BlockGetter, BlockPos, Direction, int, MutableInt)/conditional_and", """
                int distanceUntilTop = getDistanceUntilTop(level, pos, direction, mutableBlockPos, width, portalBlocks, blocks); // CraftBukkit
                return distanceUntilTop >= 3 && distanceUntilTop <= 21 && hasTopFrame(level, pos, direction, mutableBlockPos, width, distanceUntilTop, blocks) // CraftBukkit
        """);
        source.replace("before PortalShape/hasTopFrame(BlockGetter, BlockPos, Direction, BlockPos.MutableBlockPos, int, int)", "after PortalShape/hasTopFrame(BlockGetter, BlockPos, Direction, BlockPos.MutableBlockPos, int, int)/pos", """
            private static boolean hasTopFrame(BlockGetter level, BlockPos pos, Direction direction, BlockPos.MutableBlockPos checkPos, int width, int distanceUntilTop, org.bukkit.craftbukkit.util.BlockStateListPopulator blocks) { // CraftBukkit
        """);
        source.insert("after PortalShape/hasTopFrame(BlockGetter, BlockPos, Direction, BlockPos.MutableBlockPos, int, int)/if", """
                    blocks.setBlock(mutableBlockPos, level.getBlockState(mutableBlockPos), 18); // CraftBukkit - upper row
        """);
        source.replace("head PortalShape/getDistanceUntilTop(BlockGetter, BlockPos, Direction, BlockPos.MutableBlockPos, int, MutableInt)", "after PortalShape/getDistanceUntilTop(BlockGetter, BlockPos, Direction, BlockPos.MutableBlockPos, int, MutableInt)/pos", """
                BlockGetter level, BlockPos pos, Direction direction, BlockPos.MutableBlockPos checkPos, int width, MutableInt portalBlocks, org.bukkit.craftbukkit.util.BlockStateListPopulator blocks // CraftBukkit
        """);
        source.insert("tail PortalShape/getDistanceUntilTop(BlockGetter, BlockPos, Direction, BlockPos.MutableBlockPos, int, MutableInt)/block [2/7]", """
                    // CraftBukkit start - left and right
                    blocks.setBlock(checkPos.set(pos).move(Direction.UP, i).move(direction, -1), level.getBlockState(checkPos), 18);
                    blocks.setBlock(checkPos.set(pos).move(Direction.UP, i).move(direction, i), level.getBlockState(checkPos), 18);
                    // CraftBukkit end
        """);
        source.replace("before PortalShape/createPortalBlocks(LevelAccessor)", "after PortalShape/createPortalBlocks(LevelAccessor)/level", """
            // CraftBukkit start - return boolean, add entity
            public boolean createPortalBlocks(LevelAccessor level, Entity entity) {
                org.bukkit.World bworld = level.getMinecraftWorld().getWorld();
                // Copy below for loop
        """);
        source.insert("before PortalShape/createPortalBlocks(LevelAccessor)/minus", """
                BlockPos.betweenClosed(this.bottomLeft, this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1))
                    .forEach(pos -> this.blocks.setBlock(pos, blockState, 18));
                org.bukkit.event.world.PortalCreateEvent event = new org.bukkit.event.world.PortalCreateEvent((java.util.List<org.bukkit.block.BlockState>) (java.util.List) this.blocks.getList(), bworld, (entity == null) ? null : entity.getBukkitEntity(), org.bukkit.event.world.PortalCreateEvent.CreateReason.FIRE);
                level.getMinecraftWorld().getServer().server.getPluginManager().callEvent(event);

                if (event.isCancelled()) {
                    return false;
                }
                // CraftBukkit end
        """);
        source.insert("tail PortalShape/createPortalBlocks(LevelAccessor)", """
                return true; // CraftBukkit
        """);
    }
}
