package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockCommand", """
        import org.bukkit.event.block.BlockRedstoneEvent; // CraftBukkit

        """);
        source.insert("after BlockCommand/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition, boolean)/flag2", """
                        // CraftBukkit start
                        org.bukkit.block.Block bukkitBlock = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        int old = flag2 ? 15 : 0;
                        int current = flag1 ? 15 : 0;

                        BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(bukkitBlock, old, current);
                        world.getServer().getPluginManager().callEvent(eventRedstone);
                        flag1 = eventRedstone.getNewCurrent() > 0;
                        // CraftBukkit end
        """);
        source.replace("before BlockCommand/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/if", "before BlockCommand/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/type_cast", """
                if (tileentity instanceof TileEntityCommand && (entityhuman.isCreativeAndOp() || (entityhuman.isCreative() && entityhuman.getBukkitEntity().hasPermission("minecraft.commandblock")))) { // Paper - command block permission
        """);
    }
}
