package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTNT implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BlockTNT/wasExploded(World, BlockPosition, Explosion)/call getX", """
                    // Paper start - Old TNT cannon behaviors
                    double y = blockposition.getY();
                    if (!world.paperConfig.oldCannonBehaviors) y += 0.5;
                    EntityTNTPrimed entitytntprimed = new EntityTNTPrimed(world, (double) ((float) blockposition.getX() + 0.5F), y, (double) ((float) blockposition.getZ() + 0.5F), explosion.getSource());
                    // Paper end
        """);
        source.replace("BlockTNT/a(World, BlockPosition, IBlockData, EntityLiving)/plus", """
                        // Paper start - Old TNT cannon behaviors
                        double y = blockposition.getY();
                        if (!world.paperConfig.oldCannonBehaviors) y += 0.5;
                        EntityTNTPrimed entitytntprimed = new EntityTNTPrimed(world, (double) ((float) blockposition.getX() + 0.5F), y, (double) ((float) blockposition.getZ() + 0.5F), entityliving);
                        // Paper end
        """);
        source.insert("before BlockTNT/a(World, BlockPosition, IBlockData, Entity)/call a",
        //? if >= 1.10.2 {
            """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityarrow, blockposition, Blocks.AIR, 0).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        //?} else {
        /*    """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityarrow, blockposition.getX(), blockposition.getY(), blockposition.getZ(), Blocks.AIR, 0).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        *///?}
    }
}
