package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockComposter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockComposter", """
        // CraftBukkit start
        import net.minecraft.world.entity.Entity;
        import org.bukkit.craftbukkit.inventory.CraftBlockInventoryHolder;
        import org.bukkit.craftbukkit.util.DummyGeneratorAccess;
        // CraftBukkit end

        """);
        source.replace("after BlockComposter/c", "before BlockComposter/i", """
            private static final VoxelShape[] d = (VoxelShape[]) SystemUtils.a((new VoxelShape[9]), (avoxelshape) -> { // CraftBukkit - decompile error
        """);
        source.replace("BlockComposter/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call d", """
                    d(iblockdata, world, blockposition, (Entity) null); // CraftBukkit - no event for players
        """);
        source.replace("before BlockComposter/a(IBlockData, WorldServer, ItemStack, BlockPosition)", "head BlockComposter/a(IBlockData, WorldServer, ItemStack, BlockPosition)", """
            public static IBlockData a(IBlockData iblockdata, WorldServer worldserver, ItemStack itemstack, BlockPosition blockposition, Entity entity) { // CraftBukkit
        """);
        source.replace("BlockComposter/a(IBlockData, WorldServer, ItemStack, BlockPosition)/call b", """
                    // CraftBukkit start
                    double rand = worldserver.getRandom().nextDouble();
                    IBlockData iblockdata1 = b(iblockdata, DummyGeneratorAccess.INSTANCE, blockposition, itemstack, rand);
                    if (iblockdata == iblockdata1 || org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition, iblockdata1).isCancelled()) {
                        return iblockdata;
                    }
                    iblockdata1 = b(iblockdata, (GeneratorAccess) worldserver, blockposition, itemstack, rand);
                    // CraftBukkit end
        """);
        source.replace("before BlockComposter/d(IBlockData, World, BlockPosition)", "head BlockComposter/d(IBlockData, World, BlockPosition)", """
            // CraftBukkit start
            public static IBlockData d(IBlockData iblockdata, World world, BlockPosition blockposition, Entity entity) {
                if (entity != null) {
                    IBlockData iblockdata1 = d(iblockdata, DummyGeneratorAccess.INSTANCE, blockposition);
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition, iblockdata1).isCancelled()) {
                        return iblockdata;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("head BlockComposter/b(IBlockData, GeneratorAccess, BlockPosition, ItemStack)", """
                // CraftBukkit start
                return b(iblockdata, generatoraccess, blockposition, itemstack, generatoraccess.getRandom().nextDouble());
            }

            private static IBlockData b(IBlockData iblockdata, GeneratorAccess generatoraccess, BlockPosition blockposition, ItemStack itemstack, double rand) {
                // CraftBukkit end
        """);
        source.replace("BlockComposter/b(IBlockData, GeneratorAccess, BlockPosition, ItemStack)/not_equal_to", """
                if ((i != 0 || f <= 0.0F) && rand >= (double) f) {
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
