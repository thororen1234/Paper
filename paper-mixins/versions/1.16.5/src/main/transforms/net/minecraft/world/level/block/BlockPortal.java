package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPortal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Entity", """
        import net.minecraft.world.entity.EntityInsentient;
        """);
        source.insert("after access VoxelShapeCollision", """

        // CraftBukkit start
        import org.bukkit.event.entity.EntityPortalEnterEvent;
        // CraftBukkit end
        """);
        source.replace("after BlockPortal/tick(IBlockData, WorldServer, BlockPosition, Random)/random", "after BlockPortal/tick(IBlockData, WorldServer, BlockPosition, Random)/less_than", """
                if (worldserver.spigotConfig.enableZombiePigmenPortalSpawns && worldserver.getDimensionManager().isNatural() && worldserver.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING) && random.nextInt(2000) < worldserver.getDifficulty().a()) { // Spigot
        """);
        source.replace("BlockPortal/tick(IBlockData, WorldServer, BlockPosition, Random)/entity", """
                        // CraftBukkit - set spawn reason to NETHER_PORTAL
                        Entity entity = EntityTypes.ZOMBIFIED_PIGLIN.spawnCreature(worldserver, (NBTTagCompound) null, (IChatBaseComponent) null, (EntityHuman) null, blockposition.up(), EnumMobSpawn.STRUCTURE, false, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NETHER_PORTAL);
        """);
        source.insert("after BlockPortal/tick(IBlockData, WorldServer, BlockPosition, Random)/call resetPortalCooldown", """
                            entity.fromNetherPortal = true; // Paper
                            if (worldserver.paperConfig.nerfNetherPortalPigmen) ((EntityInsentient) entity).aware = false; // Paper
        """);
        source.insert("before BlockPortal/a(IBlockData, World, BlockPosition, Entity)/if", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
        """);
        source.insert("before BlockPortal/a(IBlockData, World, BlockPosition, Entity)/call d", """
                    // CraftBukkit start - Entity in portal
                    EntityPortalEnterEvent event = new EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                    world.getServer().getPluginManager().callEvent(event);
                    // CraftBukkit end
        """);
    }
}
