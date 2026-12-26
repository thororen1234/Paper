package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTurtleEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.craftbukkit.block.CraftBlock;

        // CraftBukkit start
        import org.bukkit.event.entity.EntityInteractEvent;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end
        """);
        source.insert("after BlockTurtleEgg/a(World, BlockPosition, Entity, int)/equal_to", """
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
        source.insert(
            //? if >= 1.14.4 {
            "before BlockTurtleEgg/tick(IBlockData, World, BlockPosition, Random)/access ENTITY_TURTLE_EGG_CRACK",
            //?} else {
            /*"before BlockTurtleEgg/a(IBlockData, World, BlockPosition, Random)/access ENTITY_TURTLE_EGG_CRACK",
            *///?}
            """
                        // CraftBukkit start - Call BlockGrowEvent
                        if (!CraftEventFactory.handleBlockGrowEvent(world, blockposition, iblockdata.set(BlockTurtleEgg.a, i + 1), 2)) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.14.4 {
            "BlockTurtleEgg/tick(IBlockData, World, BlockPosition, Random)/call set",
            //?} else {
            /*"BlockTurtleEgg/a(IBlockData, World, BlockPosition, Random)/call set",
            *///?}
            """
                        // world.setTypeAndData(blockposition, (IBlockData) iblockdata.set(BlockTurtleEgg.a, i + 1), 2); // CraftBukkit - handled above
        """);
        source.insert(
            //? if >= 1.14.4 {
            "before BlockTurtleEgg/tick(IBlockData, World, BlockPosition, Random)/access ENTITY_TURTLE_EGG_HATCH",
            //?} else {
            /*"before BlockTurtleEgg/a(IBlockData, World, BlockPosition, Random)/access ENTITY_TURTLE_EGG_HATCH",
            *///?}
            """
                        // CraftBukkit start - Call BlockFadeEvent
                        if (CraftEventFactory.callBlockFadeEvent(world, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        //? if >= 1.14.4 {
        source.replace("after BlockTurtleEgg/tick(IBlockData, World, BlockPosition, Random)/call getX", "after BlockTurtleEgg/tick(IBlockData, World, BlockPosition, Random)/call addEntity",
        //?} else {
        /*source.replace("BlockTurtleEgg/a(IBlockData, World, BlockPosition, Random)/entityturtle", """
                                EntityTurtle entityturtle = EntityTypes.TURTLE.create(world); // Paper
        """);
        source.replace("after BlockTurtleEgg/a(IBlockData, World, BlockPosition, Random)/call getX", "after BlockTurtleEgg/a(IBlockData, World, BlockPosition, Random)/call addEntity",
        *///?}
            """
                                world.addEntity(entityturtle, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EGG); // CraftBukkit
        """);
    }
}
