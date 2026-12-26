package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockChest/c", "after BlockChest/d", """
            public static final BlockStateEnum<BlockPropertyChestType> c = BlockProperties.aF; public static final BlockStateEnum<BlockPropertyChestType> CHEST_TYPE_PROPERTY = c; // Paper - OBFHELPER
            public static final BlockStateBoolean d = BlockProperties.C; public static final BlockStateBoolean waterlogged() { return d; } // Paper OBFHELPER
        """);
        source.replace("BlockChest/anonymous/a(TileEntityChest, TileEntityChest)/anonymous", """
                    return Optional.of(new DoubleInventory(tileentitychest, tileentitychest1, inventorylargechest)); // CraftBukkit
        """);
        source.insert("after BlockChest/k", """

            // CraftBukkit start
            public static class DoubleInventory implements ITileInventory {

                private final TileEntityChest tileentitychest;
                private final TileEntityChest tileentitychest1;
                public final InventoryLargeChest inventorylargechest;

                public DoubleInventory(TileEntityChest tileentitychest, TileEntityChest tileentitychest1, InventoryLargeChest inventorylargechest) {
                    this.tileentitychest = tileentitychest;
                    this.tileentitychest1 = tileentitychest1;
                    this.inventorylargechest = inventorylargechest;
                }

                @Nullable
                @Override
                public Container createMenu(int i, PlayerInventory playerinventory, EntityHuman entityhuman) {
                    if (tileentitychest.e(entityhuman) && tileentitychest1.e(entityhuman)) {
                        tileentitychest.d(playerinventory.player);
                        tileentitychest1.d(playerinventory.player);
                        return ContainerChest.b(i, playerinventory, inventorylargechest);
                    } else {
                        return null;
                    }
                }

                @Override
                public IChatBaseComponent getScoreboardDisplayName() {
                    return (IChatBaseComponent) (tileentitychest.hasCustomName() ? tileentitychest.getScoreboardDisplayName() : (tileentitychest1.hasCustomName() ? tileentitychest1.getScoreboardDisplayName() : new ChatMessage("container.chestDouble")));
                }
            };
            // CraftBukkit end
        """);
        source.replace("after BlockChest/remove(IBlockData, World, BlockPosition, IBlockData, boolean)/call a", "after BlockChest/remove(IBlockData, World, BlockPosition, IBlockData, boolean)/tileentity", """
                    TileEntity tileentity = world.getTileEntity(blockposition, !iblockdata1.isSameInstance(Blocks.WATER)); // Paper - Don't validate TE - Fix console spam when removing chests in water
        """);
        source.replace("head BlockChest/a(IBlockData, World, BlockPosition, boolean)", "after BlockChest/a(IBlockData, World, BlockPosition, boolean)/bipredicate", """
                BiPredicate<GeneratorAccess, BlockPosition> bipredicate; // CraftBukkit - decompile error
        """);
        source.insert("head BlockChest/b(GeneratorAccess, BlockPosition)", """
                // Paper start - Option to disable chest cat detection
                if (((World) generatoraccess).paperConfig.disableChestCatDetection) {
                    return false;
                }
                // Paper end
        """);
    }
}
