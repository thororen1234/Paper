package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockComposter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.craftbukkit.inventory.CraftBlockInventoryHolder; // CraftBukkit
        """);
        source.replace("after BlockComposter/c", "before BlockComposter/i", """
            private static final VoxelShape[] d = (VoxelShape[]) SystemUtils.a((new VoxelShape[9]), (avoxelshape) -> { // CraftBukkit - decompile error
        """);
        source.replace("before BlockComposter/a(IBlockData, GeneratorAccess, BlockPosition)/return", "tail BlockComposter/a(IBlockData, GeneratorAccess, BlockPosition)", """
                // CraftBukkit - empty generatoraccess, blockposition
                return (IWorldInventory) (i == 8 ? new BlockComposter.ContainerOutput(iblockdata, generatoraccess, blockposition, new ItemStack(Items.BONE_MEAL)) : (i < 7 ? new BlockComposter.ContainerInput(iblockdata, generatoraccess, blockposition) : new BlockComposter.ContainerEmpty(generatoraccess, blockposition)));
        """);
        source.insert("after BlockComposter/ContainerInput/<init>(IBlockData, GeneratorAccess, BlockPosition)/call super", """
                    this.bukkitOwner = new CraftBlockInventoryHolder(generatoraccess, blockposition, this); // CraftBukkit
        """);
        source.insert("tail BlockComposter/ContainerOutput/<init>(IBlockData, GeneratorAccess, BlockPosition, ItemStack)", """
                    this.bukkitOwner = new CraftBlockInventoryHolder(generatoraccess, blockposition, this); // CraftBukkit
        """);
        source.replace("head BlockComposter/ContainerOutput/update()/block", "tail BlockComposter/ContainerOutput/update()", """
                    // CraftBukkit start - allow putting items back (eg cancelled InventoryMoveItemEvent)
                    if (this.isEmpty()) {
                        BlockComposter.d(this.blockData, this.generatorAccess, this.blockPosition);
                        this.emptied = true;
                    } else {
                        this.generatorAccess.setTypeAndData(this.blockPosition, this.blockData, 3);
                        this.emptied = false;
                    }
                    // CraftBukkit end
        """);
        source.replace("before BlockComposter/ContainerEmpty/<init>()", "head BlockComposter/ContainerEmpty/<init>()", """
                public ContainerEmpty(GeneratorAccess generatoraccess, BlockPosition blockposition) { // CraftBukkit
        """);
        source.insert("tail BlockComposter/ContainerEmpty/<init>()", """
                    this.bukkitOwner = new CraftBlockInventoryHolder(generatoraccess, blockposition, this); // CraftBukkit
        """);
    }
}
