package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTallPlant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access EnumDirection", """
        import net.minecraft.server.level.WorldServer;
        """);
        source.insert("head BlockTallPlant/b(World, BlockPosition, IBlockData, EntityHuman)", """
                // CraftBukkit start
                if (((WorldServer)world).hasPhysicsEvent && org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPhysicsEvent(world, blockposition).isCancelled()) { // Paper
                    return;
                }
                // CraftBukkit end
        """);
    }
}
