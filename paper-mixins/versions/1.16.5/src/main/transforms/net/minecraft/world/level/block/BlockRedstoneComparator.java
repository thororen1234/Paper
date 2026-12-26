package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneComparator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access MovingObjectPositionBlock", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("after BlockRedstoneComparator/a(World, EnumDirection, BlockPosition)/world", "after BlockRedstoneComparator/a(World, EnumDirection, BlockPosition)/plus", """
                // CraftBukkit - decompile error
                List<EntityItemFrame> list = world.a(EntityItemFrame.class, new AxisAlignedBB((double) blockposition.getX(), (double) blockposition.getY(), (double) blockposition.getZ(), (double) (blockposition.getX() + 1), (double) (blockposition.getY() + 1), (double) (blockposition.getZ() + 1)), (java.util.function.Predicate<EntityItemFrame>) (entityitemframe) -> {
        """);
        source.insert("head BlockRedstoneComparator/f(World, BlockPosition, IBlockData)/block [4/5]", """
                        // CraftBukkit start
                        if (CraftEventFactory.callRedstoneChange(world, blockposition, 15, 0).getNewCurrent() != 0) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("head BlockRedstoneComparator/f(World, BlockPosition, IBlockData)/block [5/5]", """
                        // CraftBukkit start
                        if (CraftEventFactory.callRedstoneChange(world, blockposition, 0, 15).getNewCurrent() != 15) {
                            return;
                        }
                        // CraftBukkit end
        """);
    }
}
