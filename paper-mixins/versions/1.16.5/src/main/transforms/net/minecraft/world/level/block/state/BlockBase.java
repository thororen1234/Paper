package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.insert("after access context", """
        import net.minecraft.world.item.context.ItemActionContext;
        """);
        source.insert("before BlockBase/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)", """
            // Paper start - add ItemActionContext param
        """);
        source.replace("head BlockBase/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)", "after BlockBase/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)", """
            public void onPlace(IBlockData iblockdata, World world, BlockPosition blockposition, IBlockData iblockdata1, boolean flag, ItemActionContext itemActionContext) {
                this.onPlace(iblockdata, world, blockposition, iblockdata1, flag);
            }
            // Paper end
            @Deprecated
            public void onPlace(IBlockData iblockdata, World world, BlockPosition blockposition, IBlockData iblockdata1, boolean flag) {
                org.spigotmc.AsyncCatcher.catchOp("block onPlace"); // Spigot
            }
        """);
        source.insert("before BlockBase/remove(IBlockData, World, BlockPosition, IBlockData, boolean)/if", """
                org.spigotmc.AsyncCatcher.catchOp("block remove"); // Spigot
        """);
        source.replace("head BlockBase/a(IBlockData, BlockActionContext)/block", "tail BlockBase/a(IBlockData, BlockActionContext)", """
                return this.material.isReplaceable() && (blockactioncontext.getItemStack().isEmpty() || blockactioncontext.getItemStack().getItem() != this.getItem()) && (iblockdata.isDestroyable() || (blockactioncontext.getEntity() != null && blockactioncontext.getEntity().abilities.canInstantlyBuild)); // Paper
        """);
        source.insert("after BlockBase/BlockData/<init>(Block, ImmutableMap<IBlockState<?>, Comparable<?>>, MapCodec<IBlockData>)", """
                // Paper start - impl cached craft block data, lazy load to fix issue with loading at the wrong time
                private org.bukkit.craftbukkit.block.data.CraftBlockData cachedCraftBlockData;

                public org.bukkit.craftbukkit.block.data.CraftBlockData createCraftBlockData() {
                    if (cachedCraftBlockData == null) cachedCraftBlockData = org.bukkit.craftbukkit.block.data.CraftBlockData.createData(getBlockData());
                    return (org.bukkit.craftbukkit.block.data.CraftBlockData) cachedCraftBlockData.clone();
                }
                // Paper end

                // Paper start
                protected boolean isTicking;
                protected Fluid fluid;
                // Paper end
        """);
        source.insert("head BlockBase/BlockData/a()", """
                    this.fluid = this.getBlock().d(this.p()); // Paper - moved from getFluid()
                    this.isTicking = this.getBlock().isTicking(this.p()); // Paper - moved from isTicking()
        """);
        source.replace("after BlockBase/BlockData/getBlock()", "before BlockBase/BlockData/getMaterial()", """
                // Paper start
                public final boolean isDestroyable() {
                    return getBlock().isDestroyable();
                }
                // Paper end
        """);
        source.replace("before BlockBase/BlockData/d()", "head BlockBase/BlockData/d()", """
                public final boolean d() { // Paper
        """);
        source.replace("before BlockBase/BlockData/e()", "head BlockBase/BlockData/e()", """
                public final boolean e() { // Paper
        """);
        source.replace("before BlockBase/BlockData/f()", "head BlockBase/BlockData/f()", """
                public final int f() { // Paper
        """);
        source.replace("before BlockBase/BlockData/isAir()", "head BlockBase/BlockData/isAir()", """
                public final boolean isAir() { // Paper
        """);
        source.replace("head BlockBase/BlockData/getPushReaction()", "tail BlockBase/BlockData/getPushReaction()", """
                    return !isDestroyable() ? EnumPistonReaction.BLOCK : this.getBlock().getPushReaction(this.p()); // Paper
        """);
        source.replace("before BlockBase/BlockData/l()", "head BlockBase/BlockData/l()", """
                public final boolean l() { // Paper
        """);
        source.insert("before BlockBase/BlockData/b(IBlockAccess, BlockPosition, VoxelShapeCollision)", """
                public final VoxelShape getCollisionShape(IBlockAccess iblockaccess, BlockPosition blockposition, VoxelShapeCollision voxelshapecollision) { return this.b(iblockaccess, blockposition, voxelshapecollision); } // Paper - OBFHELPER
        """);
        source.insert("before BlockBase/BlockData/a(Block)", """
                public final boolean isSameInstance(Block block) { return a(block); } // Paper - OBFHELPER
        """);
        source.replace("before BlockBase/BlockData/getFluid()", "tail BlockBase/BlockData/getFluid()", """
                public final Fluid getFluid() { // Paper
                    return this.fluid; // Paper - moved into init
        """);
        source.replace("before BlockBase/BlockData/isTicking()", "tail BlockBase/BlockData/isTicking()", """
                public final boolean isTicking() { // Paper
                    return this.isTicking; // Paper - moved into init
        """);
        source.insert("tail BlockBase/BlockData/p()", """
                public final IBlockData getBlockData() { return p(); } // Paper - OBFHELPER
        """);
    }
}
