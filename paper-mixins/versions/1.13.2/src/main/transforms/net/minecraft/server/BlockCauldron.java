package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCauldron implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.block.CauldronLevelChangeEvent; // CraftBukkit
        """);
        source.insert("after BlockCauldron/a(IBlockData, World, BlockPosition, Entity)/greater_than", """
                    // CraftBukkit start
                    if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entity, CauldronLevelChangeEvent.ChangeReason.EXTINGUISH)) {
                        return;
                    }
        """);
        source.replace("BlockCauldron/a(IBlockData, World, BlockPosition, Entity)/minus", """
                    // this.a(world, blockposition, iblockdata, i - 1);
                    // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/if [4/30]", """
                            // CraftBukkit start
                            if (!this.changeLevel(world, blockposition, iblockdata, 3, entityhuman, CauldronLevelChangeEvent.ChangeReason.BUCKET_EMPTY)) {
                                return true;
                            }
        """);
        source.replace("after BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/access FILL_CAULDRON", "before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/access ITEM_BUCKET_EMPTY", """
                            // this.a(world, blockposition, iblockdata, 3);
                            // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/if [7/30]", """
                            // CraftBukkit start
                            if (!this.changeLevel(world, blockposition, iblockdata, 0, entityhuman, CauldronLevelChangeEvent.ChangeReason.BUCKET_FILL)) {
                                return true;
                            }
        """);
        source.replace("after BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/call a [6/26]", "before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/access ITEM_BUCKET_FILL", """
                            // this.a(world, blockposition, iblockdata, 0);
                            // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/if [12/30]", """
                                // CraftBukkit start
                                if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_FILL)) {
                                    return true;
                                }
        """);
        source.replace("after BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/access ITEM_BOTTLE_FILL", "after BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/minus [1/4]", """
                                // this.a(world, blockposition, iblockdata, i - 1);
                                // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/if [18/30]", """
                                // CraftBukkit start
                                if (!this.changeLevel(world, blockposition, iblockdata, i + 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY)) {
                                    return true;
                                }
        """);
        source.replace("BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/plus", """
                                // this.a(world, blockposition, iblockdata, i + 1);
                                // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/call g", """
                                    // CraftBukkit start
                                    if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.ARMOR_WASH)) {
                                        return true;
                                    }
        """);
        source.replace("after BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/call g", "before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/access CLEAN_ARMOR", """
                                    // this.a(world, blockposition, iblockdata, i - 1);
                                    // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/call cloneItemStack", """
                                    // CraftBukkit start
                                    if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.BANNER_WASH)) {
                                        return true;
                                    }
        """);
        source.replace("BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/minus [3/4]", """
                                        // this.a(world, blockposition, iblockdata, i - 1);
                                        // CraftBukkit end
        """);
        source.insert("before BlockCauldron/a(World, BlockPosition, IBlockData, int)", """
            // CraftBukkit start
        """);
        source.replace("head BlockCauldron/a(World, BlockPosition, IBlockData, int)", "after BlockCauldron/a(World, BlockPosition, IBlockData, int)/call set", """
                this.changeLevel(world, blockposition, iblockdata, i, null, CauldronLevelChangeEvent.ChangeReason.UNKNOWN);
            }

            private boolean changeLevel(World world, BlockPosition blockposition, IBlockData iblockdata, int i, Entity entity, CauldronLevelChangeEvent.ChangeReason reason) {
                int newLevel = Integer.valueOf(MathHelper.clamp(i, 0, 3));
                CauldronLevelChangeEvent event = new CauldronLevelChangeEvent(
                        world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()),
                        (entity == null) ? null : entity.getBukkitEntity(), reason, iblockdata.get(BlockCauldron.LEVEL), newLevel
                );
                world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return false;
                }
                world.setTypeAndData(blockposition, (IBlockData) iblockdata.set(BlockCauldron.LEVEL, event.getNewLevel()), 2);
        """);
        source.insert("tail BlockCauldron/a(World, BlockPosition, IBlockData, int)", """
                return true;
                // CraftBukkit end
        """);
        source.replace("BlockCauldron/c(World, BlockPosition)/call a", """
                            this.a(world, blockposition, (IBlockData) iblockdata.a((IBlockState) BlockCauldron.LEVEL), 2); // CraftBukkit
        """);
    }
}
