package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPlant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access EnumDirection", """
        import net.minecraft.server.level.WorldServer;
        """);
        source.replace("head BlockPlant/updateState(IBlockData, EnumDirection, IBlockData, GeneratorAccess, BlockPosition, BlockPosition)/block", "tail BlockPlant/updateState(IBlockData, EnumDirection, IBlockData, GeneratorAccess, BlockPosition, BlockPosition)", """
                // CraftBukkit start
                if (!iblockdata.canPlace(generatoraccess, blockposition)) {
                    if (!(generatoraccess instanceof WorldServer && ((WorldServer) generatoraccess).hasPhysicsEvent) || !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPhysicsEvent(generatoraccess, blockposition).isCancelled()) { // Paper
                        return Blocks.AIR.getBlockData();
                    }
                }
                return super.updateState(iblockdata, enumdirection, iblockdata1, generatoraccess, blockposition, blockposition1);
                // CraftBukkit end
        """);
    }
}
