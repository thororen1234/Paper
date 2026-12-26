package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockConcretePowder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockConcretePowder", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.block.CraftBlockState;
        import org.bukkit.event.block.BlockFormEvent;
        // CraftBukkit end

        """);
        source.replace("BlockConcretePowder/a(World, BlockPosition, IBlockData, IBlockData, EntityFallingBlock)/int_literal", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(world, blockposition, this.a, 3); // CraftBukkit
        """);
        source.replace("before BlockConcretePowder/getPlacedState(BlockActionContext)/return", "tail BlockConcretePowder/getPlacedState(BlockActionContext)", """
                // CraftBukkit start
                if (!canHarden(world, blockposition, iblockdata)) {
                    return super.getPlacedState(blockactioncontext);
                }

                // TODO: An event factory call for methods like this
                CraftBlockState blockState = CraftBlockState.getBlockState(world, blockposition);
                blockState.setData(this.a);

                BlockFormEvent event = new BlockFormEvent(blockState.getBlock(), blockState);
                world.getMinecraftServer().server.getPluginManager().callEvent(event);

                if (!event.isCancelled()) {
                    return blockState.getHandle();
                }

                return super.getPlacedState(blockactioncontext);
                // CraftBukkit end
        """);
        source.replace("head BlockConcretePowder/updateState(IBlockData, EnumDirection, IBlockData, GeneratorAccess, BlockPosition, BlockPosition)/block", "tail BlockConcretePowder/updateState(IBlockData, EnumDirection, IBlockData, GeneratorAccess, BlockPosition, BlockPosition)", """
                // CraftBukkit start
                if (a((IBlockAccess) generatoraccess, blockposition)) {
                    // Suppress during worldgen
                    if (!(generatoraccess instanceof World)) {
                        return this.a;
                    }
                    CraftBlockState blockState = CraftBlockState.getBlockState(generatoraccess, blockposition);
                    blockState.setData(this.a);

                    BlockFormEvent event = new BlockFormEvent(blockState.getBlock(), blockState);
                    ((World) generatoraccess).getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        return blockState.getHandle();
                    }
                }

                return super.updateState(iblockdata, enumdirection, iblockdata1, generatoraccess, blockposition, blockposition1);
                // CraftBukkit end
        """);
    }
}
