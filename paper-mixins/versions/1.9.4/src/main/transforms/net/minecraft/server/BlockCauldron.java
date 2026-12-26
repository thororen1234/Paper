package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCauldron implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.event.block.CauldronLevelChangeEvent; // CraftBukkit
        """);
        source.insert("after BlockCauldron/a(World, BlockPosition, IBlockData, Entity)/greater_than", """
                    // CraftBukkit start
                    if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entity, CauldronLevelChangeEvent.ChangeReason.EXTINGUISH)) {
                        return;
                    }
        """);
        source.replace("BlockCauldron/a(World, BlockPosition, IBlockData, Entity)/minus", """
                    // this.a(world, blockposition, iblockdata, i - 1);
                    // CraftBukkit end
        """);
        source.insert("after BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/less_than", """
                            // CraftBukkit start
                            if (!this.changeLevel(world, blockposition, iblockdata, 3, entityhuman, CauldronLevelChangeEvent.ChangeReason.BUCKET_EMPTY)) {
                                return true;
                            }
        """);
        source.replace("after BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/access K", "tail BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/block [5/29]", """
                            // this.a(world, blockposition, iblockdata, 3);
                            // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/if [7/24]", """
                            // CraftBukkit start
                            if (!this.changeLevel(world, blockposition, iblockdata, 0, entityhuman, CauldronLevelChangeEvent.ChangeReason.BUCKET_FILL)) {
                                return true;
                            }
        """);
        source.replace("after BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/call b [2/5]", "tail BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/block [8/29]", """
                            // this.a(world, blockposition, iblockdata, 0);
                            // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/if [12/24]", """
                                // CraftBukkit start
                                if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_FILL)) {
                                    return true;
                                }
        """);
        source.replace("BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/minus [1/3]", """
                                // this.a(world, blockposition, iblockdata, i - 1);
                                // CraftBukkit end
        """);
        source.insert("after BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/call d", """
                                    // CraftBukkit start
                                    if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.ARMOR_WASH)) {
                                        return true;
                                    }
        """);
        source.replace("before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/minus [2/3]", "before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/access M", """
                                    // this.a(world, blockposition, iblockdata, i - 1);
                                    // CraftBukkit end
        """);
        source.replace("head BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/block [28/29]", "after BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, ItemStack, EnumDirection, float, float, float)/minus [3/3]", """
                                        this.changeLevel(world, blockposition, iblockdata, i - 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.BANNER_WASH); // CraftBukkit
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
                world.setTypeAndData(blockposition, iblockdata.set(BlockCauldron.LEVEL, newLevel), 2);
        """);
        source.insert("tail BlockCauldron/a(World, BlockPosition, IBlockData, int)", """
                return true;
                // CraftBukkit end
        """);
        source.replace("after BlockCauldron/h(World, BlockPosition)/call get", "after BlockCauldron/h(World, BlockPosition)/call setTypeAndData", """
                            a(world, blockposition, iblockdata.a((IBlockState) BlockCauldron.LEVEL), 2); // CraftBukkit
        """);
    }
}
