package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneOre implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityInteractEvent;
        // CraftBukkit end
        """);
        source.replace("head BlockRedstoneOre/attack(IBlockData, World, BlockPosition, EntityHuman)", "before BlockRedstoneOre/attack(IBlockData, World, BlockPosition, EntityHuman)/call attack", """
                interact(iblockdata, world, blockposition, entityhuman); // CraftBukkit - add entityhuman
        """);
        source.replace("head BlockRedstoneOre/stepOn(World, BlockPosition, Entity)", "tail BlockRedstoneOre/stepOn(World, BlockPosition, Entity)", """
                // CraftBukkit start
                // interact(world.getType(blockposition), world, blockposition);
                // super.stepOn(world, blockposition, entity);
                if (entity instanceof EntityHuman) {
                    org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((EntityHuman) entity, org.bukkit.event.block.Action.PHYSICAL, blockposition, null, null, null);
                    if (!event.isCancelled()) {
                        interact(world.getType(blockposition), world, blockposition, entity); // add entity
                        super.stepOn(world, blockposition, entity);
                    }
                } else {
                    EntityInteractEvent event = new EntityInteractEvent(entity.getBukkitEntity(), world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                    world.getServer().getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        interact(world.getType(blockposition), world, blockposition, entity); // add entity
                        super.stepOn(world, blockposition, entity);
                    }
                }
                // CraftBukkit end
        """);
        source.replace("head BlockRedstoneOre/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)", "before BlockRedstoneOre/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/return", """
                interact(iblockdata, world, blockposition, entityhuman); // CraftBukkit - add entityhuman
        """);
        source.replace("before BlockRedstoneOre/interact(IBlockData, World, BlockPosition)", "head BlockRedstoneOre/interact(IBlockData, World, BlockPosition)", """
            private static void interact(IBlockData iblockdata, World world, BlockPosition blockposition, Entity entity) { // CraftBukkit - add Entity
        """);
        source.insert("after BlockRedstoneOre/interact(IBlockData, World, BlockPosition)/call get", """
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition, iblockdata.set(BlockRedstoneOre.a, true)).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("after BlockRedstoneOre/a(IBlockData, World, BlockPosition, Random)/call get", """
                    // CraftBukkit start
                    if (CraftEventFactory.callBlockFadeEvent(world, blockposition, iblockdata.set(BlockRedstoneOre.a, false)).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("before BlockRedstoneOre/dropNaturally(IBlockData, World, BlockPosition, float, int)/if", """
                /* CraftBukkit start - Delegated to getExpDrop
        """);
        source.insert("after BlockRedstoneOre/dropNaturally(IBlockData, World, BlockPosition, float, int)/if", """
                // */
        """);
        source.insert("tail BlockRedstoneOre/dropNaturally(IBlockData, World, BlockPosition, float, int)", """
            }

            @Override
            public int getExpDrop(IBlockData iblockdata, World world, BlockPosition blockposition, int enchantmentLevel) {
                if (this.getDropType(iblockdata, world, blockposition, enchantmentLevel) != this) {
                    int j = 1 + world.random.nextInt(5);

                    return j;
                }
                return 0;
                // CraftBukkit end
        """);
    }
}
