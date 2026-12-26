package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPlant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.14.4 {
            "head BlockPlant/updateState(IBlockData, EnumDirection, IBlockData, GeneratorAccess, BlockPosition, BlockPosition)/block", "tail BlockPlant/updateState(IBlockData, EnumDirection, IBlockData, GeneratorAccess, BlockPosition, BlockPosition)",
            //?} else {
            /*"head BlockPlant/updateState(IBlockData, EnumDirection, IBlockData, GeneratorAccess, BlockPosition, BlockPosition)", "tail BlockPlant/updateState(IBlockData, EnumDirection, IBlockData, GeneratorAccess, BlockPosition, BlockPosition)",
            *///?}
            """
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
