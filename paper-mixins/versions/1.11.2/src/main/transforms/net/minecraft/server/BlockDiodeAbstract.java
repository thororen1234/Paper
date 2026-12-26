package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDiodeAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("before BlockDiodeAbstract/b(World, BlockPosition, IBlockData, Random)/call A", """
                        // CraftBukkit start
                        if (CraftEventFactory.callRedstoneChange(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), 15, 0).getNewCurrent() != 0) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("head BlockDiodeAbstract/b(World, BlockPosition, IBlockData, Random)/block [4/5]", """
                        // CraftBukkit start
                        if (CraftEventFactory.callRedstoneChange(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), 0, 15).getNewCurrent() != 15) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("after BlockDiodeAbstract/a(IBlockData, World, BlockPosition, Block, BlockPosition)/call setAir", """
                    // Paper start - Old TNT cannon behaviors
                    if (world.paperConfig.oldCannonBehaviors) {
                        world.applyPhysics(blockposition.shift(EnumDirection.EAST), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.WEST), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.SOUTH), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.NORTH), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.DOWN), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.UP), this, false);
                        return;
                    }
                    // Paper end
        """);
        source.insert("before BlockDiodeAbstract/postBreak(World, BlockPosition, IBlockData)/array_type", """
                    // Paper start - Old TNT cannon behaviors
                    if (world.paperConfig.oldCannonBehaviors) {
                        world.applyPhysics(blockposition.shift(EnumDirection.EAST), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.WEST), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.NORTH), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.SOUTH), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.DOWN), this, false);
                        world.applyPhysics(blockposition.shift(EnumDirection.UP), this, false);
                        return;
                    }
                    // Paper end
        """);
    }
}
