package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.15.2 {
        source.replace("BlockChest/anonymous/a(TileEntityChest, TileEntityChest)/anonymous", """
                    return Optional.of(new DoubleInventory(tileentitychest, tileentitychest1, inventorylargechest)); // CraftBukkit
        """);
        source.insert("after BlockChest/k",
        //?} else {
        /*source.replace("BlockChest/anonymous/b(TileEntityChest, TileEntityChest)/anonymous", """
                    return new DoubleInventory(tileentitychest, tileentitychest1, inventorylargechest); // CraftBukkit
        """);
        source.insert("after BlockChest/j",
        *///?}
            """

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
                    return (IChatBaseComponent) (tileentitychest.hasCustomName() ? tileentitychest.getScoreboardDisplayName() : (tileentitychest1.hasCustomName() ? tileentitychest1.getScoreboardDisplayName() : new ChatMessage("container.chestDouble", new Object[0])));
                }
            };
            // CraftBukkit end
        """);
        //? if >= 1.15.2 {
        source.replace("head BlockChest/a(IBlockData, World, BlockPosition, boolean)", "after BlockChest/a(IBlockData, World, BlockPosition, boolean)/bipredicate", """
                BiPredicate<GeneratorAccess, BlockPosition> bipredicate; // CraftBukkit - decompile error
        """);
        //?} else {
        /*source.replace("after BlockChest/getInventory(IBlockData, GeneratorAccess, BlockPosition, boolean, BlockChest.ChestFinder<T>)/call j", "after BlockChest/getInventory(IBlockData, GeneratorAccess, BlockPosition, boolean, BlockChest.ChestFinder<T>)/iblockdata1", """
                        // Paper start - don't load chunks if the other side of the chest is in unloaded chunk
                        IBlockData iblockdata1 = generatoraccess.getTypeIfLoaded(blockposition1);
                        if (iblockdata1 == null) {
                            return null;
                        }
                        // Paper end
        """);
        *///?}
        source.insert("head BlockChest/b(GeneratorAccess, BlockPosition)", """
                // Paper start - Option to disable chest cat detection
                if (((World) generatoraccess).paperConfig.disableChestCatDetection) {
                    return false;
                }
                // Paper end
        """);
    }
}
