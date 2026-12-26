package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCauldron implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockCauldron", """
        import org.bukkit.event.block.CauldronLevelChangeEvent; // CraftBukkit

        """);
        source.insert("before BlockCauldron/a(IBlockData, World, BlockPosition, Entity)/i", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
        """);
        source.insert("after BlockCauldron/a(IBlockData, World, BlockPosition, Entity)/call locY", """
                    // CraftBukkit start
                    if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entity, CauldronLevelChangeEvent.ChangeReason.EXTINGUISH)) {
                        return;
                    }
        """);
        source.replace("BlockCauldron/a(IBlockData, World, BlockPosition, Entity)/minus", """
                    // this.a(world, blockposition, iblockdata, i - 1);
                    // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/if [4/30]", """
                            // CraftBukkit start
                            if (!this.changeLevel(world, blockposition, iblockdata, 3, entityhuman, CauldronLevelChangeEvent.ChangeReason.BUCKET_EMPTY)) {
                                return EnumInteractionResult.SUCCESS;
                            }
        """);
        source.replace("after BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/access FILL_CAULDRON", "before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/access ITEM_BUCKET_EMPTY", """
                            // this.a(world, blockposition, iblockdata, 3);
                            // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/if [7/30]", """
                            // CraftBukkit start
                            if (!this.changeLevel(world, blockposition, iblockdata, 0, entityhuman, CauldronLevelChangeEvent.ChangeReason.BUCKET_FILL)) {
                                return EnumInteractionResult.SUCCESS;
                            }
        """);
        source.replace("after BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call a [6/27]", "before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/access ITEM_BUCKET_FILL", """
                            // this.a(world, blockposition, iblockdata, 0);
                            // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/if [12/30]", """
                                // CraftBukkit start
                                if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_FILL)) {
                                    return EnumInteractionResult.SUCCESS;
                                }
        """);
        source.replace("after BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/access ITEM_BOTTLE_FILL", "after BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/minus [1/4]", """
                                // this.a(world, blockposition, iblockdata, i - 1);
                                // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/if [18/30]", """
                                // CraftBukkit start
                                if (!this.changeLevel(world, blockposition, iblockdata, i + 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY)) {
                                    return EnumInteractionResult.SUCCESS;
                                }
        """);
        source.replace("BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/plus", """
                                // this.a(world, blockposition, iblockdata, i + 1);
                                // CraftBukkit end
        """);
        source.insert("head BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/block [25/36]", """
                                    // CraftBukkit start
                                    if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.ARMOR_WASH)) {
                                        return EnumInteractionResult.SUCCESS;
                                    }
        """);
        source.replace("before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/minus [2/4]", "before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/access CLEAN_ARMOR", """
                                    // this.a(world, blockposition, iblockdata, i - 1);
                                    // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call cloneItemStack", """
                                    // CraftBukkit start
                                    if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.BANNER_WASH)) {
                                        return EnumInteractionResult.SUCCESS;
                                    }
        """);
        source.replace("BlockCauldron/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/minus [3/4]", """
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
