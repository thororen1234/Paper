package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneOre implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.11.2 {
            "after use java",
            //?} else {
            /*"after use javax",
            *///?}
            """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityInteractEvent;
        // CraftBukkit end
        """);
        source.replace("head BlockRedstoneOre/attack(World, BlockPosition, EntityHuman)", "before BlockRedstoneOre/attack(World, BlockPosition, EntityHuman)/call attack", """
                this.interact(world, blockposition, entityhuman); // CraftBukkit - add entityhuman
        """);
        source.replace("head BlockRedstoneOre/stepOn(World, BlockPosition, Entity)", "tail BlockRedstoneOre/stepOn(World, BlockPosition, Entity)", """
                // CraftBukkit start
                // this.interact(world, blockposition);
                // super.stepOn(world, blockposition, entity);
                if (entity instanceof EntityHuman) {
                    org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((EntityHuman) entity, org.bukkit.event.block.Action.PHYSICAL, blockposition, null, null, null);
                    if (!event.isCancelled()) {
                        this.interact(world, blockposition, entity); // add entity
                        super.stepOn(world, blockposition, entity);
                    }
                } else {
                    EntityInteractEvent event = new EntityInteractEvent(entity.getBukkitEntity(), world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                    world.getServer().getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        this.interact(world, blockposition, entity); // add entity
                        super.stepOn(world, blockposition, entity);
                    }
                }
                // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.11.2 {
            "before BlockRedstoneOre/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)",
            //?} else {
            /*"before BlockRedstoneOre/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)",
            *///?}
            """

        """);
        source.replace(
            //? if >= 1.11.2 {
            "head BlockRedstoneOre/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)", "before BlockRedstoneOre/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/return",
            //?} else {
            /*"head BlockRedstoneOre/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)", "before BlockRedstoneOre/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/return",
            *///?}
            """
                this.interact(world, blockposition, entityhuman); // CraftBukkit - add entityhuman
        """);
        source.replace("before BlockRedstoneOre/interact(World, BlockPosition)", "head BlockRedstoneOre/interact(World, BlockPosition)", """
            private void interact(World world, BlockPosition blockposition, Entity entity) { // CraftBukkit - add Entity
        """);
        source.insert("after BlockRedstoneOre/interact(World, BlockPosition)/equal_to",
        //? if >= 1.10.2 {
            """
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition, Blocks.LIT_REDSTONE_ORE, 0).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        //?} else {
        /*    """
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition.getX(), blockposition.getY(), blockposition.getZ(), Blocks.LIT_REDSTONE_ORE, 0).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        *///?}
        source.insert("after BlockRedstoneOre/b(World, BlockPosition, IBlockData, Random)/equal_to", """
                    // CraftBukkit start
                    if (CraftEventFactory.callBlockFadeEvent(world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), Blocks.REDSTONE_ORE).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("before BlockRedstoneOre/dropNaturally(World, BlockPosition, IBlockData, float, int)/if", """
                /* CraftBukkit start - Delegated to getExpDrop
        """);
        source.insert("after BlockRedstoneOre/dropNaturally(World, BlockPosition, IBlockData, float, int)/if", """
                // */
        """);
        source.insert("tail BlockRedstoneOre/dropNaturally(World, BlockPosition, IBlockData, float, int)", """
            }

            @Override
            public int getExpDrop(World world, IBlockData data, int i) {
                if (this.getDropType(data, world.random, i) != Item.getItemOf(this)) {
                    int j = 1 + world.random.nextInt(5);

                    return j;
                }
                return 0;
                // CraftBukkit end
        """);
    }
}
