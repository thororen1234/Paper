package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalRemoveBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.event.entity.EntityInteractEvent;
        // CraftBukkit end
        """);
        source.insert("after PathfinderGoalRemoveBlock/h", """
            private World world; // Paper
        """);
        source.insert("tail PathfinderGoalRemoveBlock/<init>(Block, EntityCreature, double, int)", """
                this.world = entitycreature.world; // Paper
        """);
        source.insert("before PathfinderGoalRemoveBlock/e()/call setAir", """
                        // CraftBukkit start - Step on eggs
                        EntityInteractEvent event = new EntityInteractEvent(this.entity.getBukkitEntity(), CraftBlock.at(world, blockposition1));
                        world.getServer().getPluginManager().callEvent((EntityInteractEvent) event);

                        if (event.isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("after PathfinderGoalRemoveBlock/a(BlockPosition, IBlockAccess)/modifiers", "head PathfinderGoalRemoveBlock/a(BlockPosition, IBlockAccess)/block [2/5]", """
                Block block = world.getBlockIfLoaded(blockposition); // Paper
                if (block == null) return null; // Paper
                if (block == this.f) { // Paper
        """);
        source.replace("before PathfinderGoalRemoveBlock/a(BlockPosition, IBlockAccess)/if [2/2]", "head PathfinderGoalRemoveBlock/a(BlockPosition, IBlockAccess)/block [5/5]", """
                        if (world.getBlockIfLoaded(blockposition1) == this.f) { // Paper
        """);
        source.replace("head PathfinderGoalRemoveBlock/a(IWorldReader, BlockPosition)", "after PathfinderGoalRemoveBlock/a(IWorldReader, BlockPosition)/call getBlock", """
                Block block = world.getBlockIfLoaded(blockposition); // Paper
                if (block == null) return false; // Paper
        """);
    }
}
