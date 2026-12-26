package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTurtleEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapeCollision", """

        // CraftBukkit start
        import org.bukkit.event.entity.EntityInteractEvent;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end
        """);
        source.insert("before BlockTurtleEgg/a(World, BlockPosition, Entity, int)/expression_statement", """
                            // CraftBukkit start - Step on eggs
                            org.bukkit.event.Cancellable cancellable;
                            if (entity instanceof EntityHuman) {
                                cancellable = CraftEventFactory.callPlayerInteractEvent((EntityHuman) entity, org.bukkit.event.block.Action.PHYSICAL, blockposition, null, null, null);
                            } else {
                                cancellable = new EntityInteractEvent(entity.getBukkitEntity(), CraftBlock.at(world, blockposition));
                                world.getServer().getPluginManager().callEvent((EntityInteractEvent) cancellable);
                            }

                            if (cancellable.isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.insert("before BlockTurtleEgg/tick(IBlockData, WorldServer, BlockPosition, Random)/access ENTITY_TURTLE_EGG_CRACK", """
                        // CraftBukkit start - Call BlockGrowEvent
                        if (!CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition, iblockdata.set(BlockTurtleEgg.a, i + 1), 2)) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("BlockTurtleEgg/tick(IBlockData, WorldServer, BlockPosition, Random)/call set", """
                        // worldserver.setTypeAndData(blockposition, (IBlockData) iblockdata.set(BlockTurtleEgg.a, i + 1), 2); // CraftBukkit - handled above
        """);
        source.insert("before BlockTurtleEgg/tick(IBlockData, WorldServer, BlockPosition, Random)/access ENTITY_TURTLE_EGG_HATCH", """
                        // CraftBukkit start - Call BlockFadeEvent
                        if (CraftEventFactory.callBlockFadeEvent(worldserver, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("after BlockTurtleEgg/tick(IBlockData, WorldServer, BlockPosition, Random)/call getX", "after BlockTurtleEgg/tick(IBlockData, WorldServer, BlockPosition, Random)/call addEntity", """
                            worldserver.addEntity(entityturtle, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EGG); // CraftBukkit
        """);
    }
}
