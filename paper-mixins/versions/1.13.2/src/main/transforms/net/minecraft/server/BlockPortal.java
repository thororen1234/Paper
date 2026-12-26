package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPortal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.event.entity.EntityPortalEnterEvent;
        import org.bukkit.event.world.PortalCreateEvent;
        // CraftBukkit end
        """);
        source.replace("head BlockPortal/a(IBlockData, World, BlockPosition, Random)", "before BlockPortal/a(IBlockData, World, BlockPosition, Random)/i", """
                if (world.spigotConfig.enableZombiePigmenPortalSpawns && world.worldProvider.isOverworld() && world.getGameRules().getBoolean("doMobSpawning") && random.nextInt(2000) < world.getDifficulty().a()) { // Spigot
        """);
        source.replace("BlockPortal/a(IBlockData, World, BlockPosition, Random)/entity", """
                        // CraftBukkit - set spawn reason to NETHER_PORTAL
                        Entity entity = EntityTypes.ZOMBIE_PIGMAN.spawnCreature(world, (NBTTagCompound) null, (IChatBaseComponent) null, (EntityHuman) null, blockposition1.up(), false, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NETHER_PORTAL);
        """);
        source.replace("after BlockPortal/a(GeneratorAccess, BlockPosition)/not_equal_to", "tail BlockPortal/a(GeneratorAccess, BlockPosition)/block [2/3]", """
                    // CraftBukkit start - return portalcreator
                    return blockportal_shape.createPortal();
                    // return true;
                    // CraftBukkit end
        """);
        source.insert("after BlockPortal/a(IBlockData, World, BlockPosition, Entity)/call bm", """
                    // CraftBukkit start - Entity in portal
                    EntityPortalEnterEvent event = new EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                    world.getServer().getPluginManager().callEvent(event);
                    // CraftBukkit end
        """);
        source.insert("after BlockPortal/Shape/width", """
                java.util.Collection<org.bukkit.block.Block> blocks = new java.util.HashSet<org.bukkit.block.Block>(); // CraftBukkit - add field
        """);
        source.insert("head BlockPortal/Shape/c()", """
                    // CraftBukkit start
                    this.blocks.clear();
                    // CraftBukkit end
        """);
        source.insert("tail BlockPortal/Shape/c()/block [7/13]", """
                                    // CraftBukkit start - add the block to our list
                                } else {
                                    BlockPosition pos = blockposition.shift(this.d);
                                    blocks.add(CraftBlock.at(this.a, pos));
                                    // CraftBukkit end
        """);
        source.insert("tail BlockPortal/Shape/c()/block [9/13]", """
                                    // CraftBukkit start - add the block to our list
                                } else {
                                    BlockPosition pos = blockposition.shift(this.c);
                                    blocks.add(CraftBlock.at(this.a, pos));
                                    // CraftBukkit end
        """);
        source.insert("after BlockPortal/Shape/c()/break [4/4]", """
                            // CraftBukkit start - add the block to our list
                        } else {
                            BlockPosition pos = this.position.shift(this.c, i).up(this.height);
                            blocks.add(CraftBlock.at(this.a, pos));
                            // CraftBukkit end
        """);
        source.replace("before BlockPortal/Shape/createPortal()", "head BlockPortal/Shape/createPortal()", """
                // CraftBukkit start - return boolean
                public boolean createPortal() {
                    org.bukkit.World bworld = this.a.getMinecraftWorld().getWorld();

                    // Copy below for loop
                    for (int i = 0; i < this.width; ++i) {
                        BlockPosition blockposition = this.position.shift(this.c, i);

                        for (int j = 0; j < this.height; ++j) {
                            BlockPosition pos = blockposition.up(j);
                            blocks.add(bworld.getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                        }
                    }

                    PortalCreateEvent event = new PortalCreateEvent(blocks, bworld, PortalCreateEvent.CreateReason.FIRE);
                    this.a.getMinecraftWorld().getMinecraftServer().server.getPluginManager().callEvent(event);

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
