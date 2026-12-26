package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPortal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.9.4 {
            "after use javax",
            //?} else {
            /*"after use java",
            *///?}
            """

        import org.bukkit.event.entity.EntityPortalEnterEvent; // CraftBukkit
        import org.bukkit.event.world.PortalCreateEvent; // CraftBukkit
        """);
        source.replace("after BlockPortal/b(World, BlockPosition, IBlockData, Random)/call b", "before BlockPortal/b(World, BlockPosition, IBlockData, Random)/i", """
                if (world.spigotConfig.enableZombiePigmenPortalSpawns && world.worldProvider.d() && world.getGameRules().getBoolean("doMobSpawning") && random.nextInt(2000) < world.getDifficulty().a()) { // Spigot
        """);
        source.replace("BlockPortal/b(World, BlockPosition, IBlockData, Random)/plus",
        //? if >= 1.9.4 {
            """
                        // CraftBukkit - set spawn reason to NETHER_PORTAL
                        Entity entity = ItemMonsterEgg.spawnCreature(world, EntityTypes.getName(EntityPigZombie.class), (double) blockposition1.getX() + 0.5D, (double) blockposition1.getY() + 1.1D, (double) blockposition1.getZ() + 0.5D, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NETHER_PORTAL);
        """);
        source.replace("head BlockPortal/b(World, BlockPosition)/block [2/5]", "tail BlockPortal/b(World, BlockPosition)/block [2/5]",
        //?} else {
        /*    """
                        // CraftBukkit - set spawn reason to NETHER_PORTAL
                        Entity entity = ItemMonsterEgg.spawnCreature(world, 57, (double) blockposition1.getX() + 0.5D, (double) blockposition1.getY() + 1.1D, (double) blockposition1.getZ() + 0.5D, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NETHER_PORTAL);
        """);
        source.replace("head BlockPortal/e(World, BlockPosition)/block [2/5]", "tail BlockPortal/e(World, BlockPosition)/block [2/5]",
        *///?}
            """
                    // CraftBukkit start - return portalcreator
                    return blockportal_shape.createPortal();
                    // return true;
        """);
        source.replace(
            //? if >= 1.9.4 {
            "head BlockPortal/b(World, BlockPosition)/block [4/5]", "tail BlockPortal/b(World, BlockPosition)/block [4/5]",
            //?} else {
            /*"head BlockPortal/e(World, BlockPosition)/block [4/5]", "tail BlockPortal/e(World, BlockPosition)/block [4/5]",
            *///?}
            """
                        return blockportal_shape1.createPortal();
                        // return true;
                        // CraftBukkit end
        """);
        //? if >= 1.10.2 {
        source.insert("after BlockPortal/a(World, BlockPosition, IBlockData, Entity)/call aX", """
                    if (entity.getWorld().paperConfig.isHopperPushBased && entity instanceof EntityMinecartAbstract) return; // Paper - Mitigates GH-373
                    // CraftBukkit start - Entity in portal
                    EntityPortalEnterEvent event = new EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                    world.getServer().getPluginManager().callEvent(event);
                    // CraftBukkit end
        """);
        //?} else if >= 1.9.4 {
        /*source.insert("after BlockPortal/a(World, BlockPosition, IBlockData, Entity)/call aV", """
                    // CraftBukkit start - Entity in portal
                    EntityPortalEnterEvent event = new EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                    world.getServer().getPluginManager().callEvent(event);
                    // CraftBukkit end
        """);
        *///?} else {
        /*source.insert("before BlockPortal/a(World, BlockPosition, IBlockData, Entity)/call d", """
                    // CraftBukkit start - Entity in portal
                    EntityPortalEnterEvent event = new EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                    world.getServer().getPluginManager().callEvent(event);
                    // CraftBukkit end
        """);
        *///?}
        source.insert("after BlockPortal/Shape/width", """
                java.util.Collection<org.bukkit.block.Block> blocks = new java.util.HashSet<org.bukkit.block.Block>(); // CraftBukkit - add field
        """);
        source.insert("head BlockPortal/Shape/c()", """
                    // CraftBukkit start
                    this.blocks.clear();
                    org.bukkit.World bworld = this.a.getWorld();
                    // CraftBukkit end
        """);
        source.insert("tail BlockPortal/Shape/c()/block [7/13]", """
                                    // CraftBukkit start - add the block to our list
                                } else {
                                    BlockPosition pos = blockposition.shift(this.d);
                                    blocks.add(bworld.getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                                    // CraftBukkit end
        """);
        source.insert("tail BlockPortal/Shape/c()/block [9/13]", """
                                    // CraftBukkit start - add the block to our list
                                } else {
                                    BlockPosition pos = blockposition.shift(this.c);
                                    blocks.add(bworld.getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                                    // CraftBukkit end
        """);
        source.insert("after BlockPortal/Shape/c()/break [4/4]", """
                            // CraftBukkit start - add the block to our list
                        } else {
                            BlockPosition pos = this.position.shift(this.c, i).up(this.height);
                            blocks.add(bworld.getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                            // CraftBukkit end
        """);
        source.replace("before BlockPortal/Shape/createPortal()", "head BlockPortal/Shape/createPortal()", """
                // CraftBukkit start - return boolean
                public boolean createPortal() {
                    org.bukkit.World bworld = this.a.getWorld();

                    // Copy below for loop
                    for (int i = 0; i < this.width; ++i) {
                        BlockPosition blockposition = this.position.shift(this.c, i);

                        for (int j = 0; j < this.height; ++j) {
                            BlockPosition pos = blockposition.up(j);
                            blocks.add(bworld.getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                        }
                    }

                    PortalCreateEvent event = new PortalCreateEvent(blocks, bworld, PortalCreateEvent.CreateReason.FIRE);
                    this.a.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("tail BlockPortal/Shape/createPortal()", """
                    return true; // CraftBukkit
        """);
    }
}
