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
        source.insert("before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/if [4/27]", """
                            // CraftBukkit start
                            if (!this.changeLevel(world, blockposition, iblockdata, 3, entityhuman, CauldronLevelChangeEvent.ChangeReason.BUCKET_EMPTY)) {
                                return true;
                            }
        """);
        source.replace(
            //? if >= 1.12.2 {
            "after BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/access I", "before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/access Q",
            //?} else {
            /*"after BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/access I", "before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/access N",
            *///?}
            """
                            // this.a(world, blockposition, iblockdata, 3);
                            // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/if [7/27]", """
                            // CraftBukkit start
                            if (!this.changeLevel(world, blockposition, iblockdata, 0, entityhuman, CauldronLevelChangeEvent.ChangeReason.BUCKET_FILL)) {
                                return true;
                            }
        """);
        source.replace(
            //? if >= 1.12.2 {
            "after BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/call b [3/8]", "before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/access S",
            //?} else {
            /*"after BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/call b [3/8]", "before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/access P",
            *///?}
            """
                            // this.a(world, blockposition, iblockdata, 0);
                            // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/if [12/27]", """
                                // CraftBukkit start
                                if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_FILL)) {
                                    return true;
                                }
        """);
        source.replace(
            //? if >= 1.12.2 {
            "after BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/access N", "after BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/minus [1/3]",
            //?} else {
            /*"BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/minus [1/3]",
            *///?}
            """
                                // this.a(world, blockposition, iblockdata, i - 1);
                                // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/if [18/27]", """
                                // CraftBukkit start
                                if (!this.changeLevel(world, blockposition, iblockdata, i + 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY)) {
                                    return true;
                                }
        """);
        source.replace("BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/plus", """
                                // this.a(world, blockposition, iblockdata, i + 1);
                                // CraftBukkit end
        """);
        source.insert("after BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/call e_", """
                                    // CraftBukkit start
                                    if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.ARMOR_WASH)) {
                                        return true;
                                    }
        """);
        source.replace(
            //? if >= 1.12.2 {
            "before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/minus [2/3]", "before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/access K",
            //?} else {
            /*"BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/minus [2/3]",
            *///?}
            """
                                    // this.a(world, blockposition, iblockdata, i - 1);
                                    // CraftBukkit end
        """);
        source.insert("before BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/call cloneItemStack", """
                                    // CraftBukkit start
                                    if (!this.changeLevel(world, blockposition, iblockdata, i - 1, entityhuman, CauldronLevelChangeEvent.ChangeReason.BANNER_WASH)) {
                                        return true;
                                    }
        """);
        source.replace("BlockCauldron/interact(World, BlockPosition, IBlockData, EntityHuman, EnumHand, EnumDirection, float, float, float)/minus [3/3]", """
                                        // this.a(world, blockposition, iblockdata, i - 1);
                                        // CraftBukkit end
        """);
        source.insert("before BlockCauldron/a(World, BlockPosition, IBlockData, int)", """
            // CraftBukkit start
        """);
        source.replace("head BlockCauldron/a(World, BlockPosition, IBlockData, int)", "after BlockCauldron/a(World, BlockPosition, IBlockData, int)/call set",
        //? if >= 1.12.2 {
            """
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
                world.setTypeAndData(blockposition, iblockdata.set(BlockCauldron.LEVEL, event.getNewLevel()), 2);
        """);
        //?} else {
        /*    """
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
        *///?}
        source.insert("tail BlockCauldron/a(World, BlockPosition, IBlockData, int)", """
                return true;
                // CraftBukkit end
        """);
        source.replace("after BlockCauldron/h(World, BlockPosition)/call get", "after BlockCauldron/h(World, BlockPosition)/call setTypeAndData", """
                            this.a(world, blockposition, iblockdata.a((IBlockState) BlockCauldron.LEVEL), 2); // CraftBukkit
        """);
    }
}
