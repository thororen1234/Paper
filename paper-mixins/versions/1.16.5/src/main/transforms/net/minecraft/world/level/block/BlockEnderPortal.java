package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockEnderPortal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapes", """

        // CraftBukkit start
        import net.minecraft.server.level.EntityPlayer;
        import net.minecraft.world.level.dimension.DimensionManager;
        import org.bukkit.event.entity.EntityPortalEnterEvent;
        import org.bukkit.event.player.PlayerTeleportEvent;
        // CraftBukkit end
        """);
        source.insert("after BlockEnderPortal/a(IBlockData, World, BlockPosition, Entity)/world", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
        """);
        source.replace("after BlockEnderPortal/a(IBlockData, World, BlockPosition, Entity)/call c", "after BlockEnderPortal/a(IBlockData, World, BlockPosition, Entity)/resourcekey", """
                    ResourceKey<World> resourcekey = world.getTypeKey() == DimensionManager.THE_END ? World.OVERWORLD : World.THE_END; // CraftBukkit - SPIGOT-6152: send back to main overworld in custom ends
        """);
        source.replace("BlockEnderPortal/a(IBlockData, World, BlockPosition, Entity)/return", """
                        // return; // CraftBukkit - always fire event in case plugins wish to change it
        """);
        source.replace("BlockEnderPortal/a(IBlockData, World, BlockPosition, Entity)/call b", """
                    // Paper start - move all of this logic into portal tick
                    entity.portalWorld = ((WorldServer)world);
                    entity.portalBlock = blockposition.immutableCopy();
                    // Paper end - move all of this logic into portal tick
        """);
    }
}
