package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBehaviour implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access context", """
        import net.minecraft.world.item.context.UseOnContext;
        """);
        source.insert("before BlockBehaviour/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", """
            // Paper start - add ItemActionContext param
            @Deprecated
            public void onPlace(BlockState iblockdata, Level world, BlockPos blockposition, BlockState iblockdata1, boolean flag, UseOnContext itemActionContext) {
                this.onPlace(iblockdata, world, blockposition, iblockdata1, flag);
            }
            // Paper end
        """);
        source.replace("head BlockBehaviour/canBeReplaced(BlockState, BlockPlaceContext)/block", "tail BlockBehaviour/canBeReplaced(BlockState, BlockPlaceContext)", """
                return this.material.isReplaceable() && (context.getItemInHand().isEmpty() || !context.getItemInHand().is(this.asItem())) && (state.isDestroyable() || (context.getPlayer() != null && context.getPlayer().getAbilities().instabuild)); // Paper
        """);
        source.replace("before BlockBehaviour/BlockStateBase/lightEmission", "before BlockBehaviour/BlockStateBase/isAir", """
                private final int lightEmission; public final int getEmittedLight() { return this.lightEmission; } // Paper - OBFHELPER
                private final boolean useShapeForLightOcclusion; public final boolean isTransparentOnSomeFaces() { return this.useShapeForLightOcclusion; } // Paper - OBFHELPER
        """);
        source.replace("BlockBehaviour/BlockStateBase/canOcclude", """
                private final boolean canOcclude; public final boolean isOpaque() { return this.canOcclude; } // Paper - OBFHELPER
        """);
        source.insert("tail BlockBehaviour/BlockStateBase/<init>(Block, ImmutableMap<Property<?>, Comparable<?>>, MapCodec<BlockState>)", """
                    this.conditionallyFullOpaque = this.isOpaque() & this.isTransparentOnSomeFaces(); // Paper
                }
                // Paper start - impl cached craft block data, lazy load to fix issue with loading at the wrong time
                private org.bukkit.craftbukkit.block.data.CraftBlockData cachedCraftBlockData;

                public org.bukkit.craftbukkit.block.data.CraftBlockData createCraftBlockData() {
                    if (cachedCraftBlockData == null) cachedCraftBlockData = org.bukkit.craftbukkit.block.data.CraftBlockData.createData(asState());
                    return (org.bukkit.craftbukkit.block.data.CraftBlockData) cachedCraftBlockData.clone();
                }
                // Paper end

                // Paper start
                protected boolean shapeExceedsCube = true;
                public final boolean shapeExceedsCube() {
                    return this.shapeExceedsCube;
                }
                // Paper end
                // Paper start
                protected boolean isTicking;
                protected FluidState fluid;
                // Paper end
                // Paper start
                protected int opacityIfCached = -1;
                // ret -1 if opacity is dynamic, or -1 if the block is conditionally full opaque, else return opacity in [0, 15]
                public final int getOpacityIfCached() {
                    return this.opacityIfCached;
        """);
        source.insert("before BlockBehaviour/BlockStateBase/initCache()", """
                protected final boolean conditionallyFullOpaque;
                public final boolean isConditionallyFullOpaque() {
                    return this.conditionallyFullOpaque;
                }
                // Paper end

        """);
        source.insert("head BlockBehaviour/BlockStateBase/initCache()", """
                    this.fluid = this.getBlock().getFluidState(this.asState()); // Paper - moved from getFluid()
                    this.isTicking = this.getBlock().isRandomlyTicking(this.asState()); // Paper - moved from isTicking()
        """);
        source.replace("after BlockBehaviour/BlockStateBase/initCache()/if", "tail BlockBehaviour/BlockStateBase/initCache()", """
                    this.shapeExceedsCube = this.cache == null || this.cache.largeCollisionShape; // Paper - moved from actual method to here
                    this.opacityIfCached = this.cache == null || this.isConditionallyFullOpaque() ? -1 : this.cache.lightBlock; // Paper - cache opacity for light
                    // TODO optimise light
        """);
        source.replace("after BlockBehaviour/BlockStateBase/getBlock()", "before BlockBehaviour/BlockStateBase/getMaterial()", """
                // Paper start
                public final boolean isDestroyable() {
                    return getBlock().isDestroyable();
                }
                // Paper end
        """);
        source.replace("before BlockBehaviour/BlockStateBase/hasLargeCollisionShape()", "tail BlockBehaviour/BlockStateBase/hasLargeCollisionShape()", """
                public final boolean hasLargeCollisionShape() { // Paper
                    return this.shapeExceedsCube; // Paper - moved into shape cache init
        """);
        source.replace("before BlockBehaviour/BlockStateBase/useShapeForLightOcclusion()", "head BlockBehaviour/BlockStateBase/useShapeForLightOcclusion()", """
                public final boolean useShapeForLightOcclusion() { // Paper
        """);
        source.replace("before BlockBehaviour/BlockStateBase/getLightEmission()", "head BlockBehaviour/BlockStateBase/getLightEmission()", """
                public final int getLightEmission() { // Paper
        """);
        source.replace("before BlockBehaviour/BlockStateBase/isAir()", "head BlockBehaviour/BlockStateBase/isAir()", """
                public final boolean isAir() { // Paper
        """);
        source.replace("head BlockBehaviour/BlockStateBase/getPistonPushReaction()", "tail BlockBehaviour/BlockStateBase/getPistonPushReaction()", """
                    return !isDestroyable() ? PushReaction.BLOCK : this.getBlock().getPistonPushReaction(this.asState()); // Paper
        """);
        source.replace("before BlockBehaviour/BlockStateBase/canOcclude()", "head BlockBehaviour/BlockStateBase/canOcclude()", """
                public final boolean canOcclude() { // Paper
        """);
        source.replace("before BlockBehaviour/BlockStateBase/getFluidState()", "tail BlockBehaviour/BlockStateBase/getFluidState()", """
                public final FluidState getFluidState() { // Paper
                    return this.fluid; // Paper - moved into init
        """);
        source.replace("before BlockBehaviour/BlockStateBase/isRandomlyTicking()", "tail BlockBehaviour/BlockStateBase/isRandomlyTicking()", """
                public final boolean isRandomlyTicking() { // Paper
                    return this.isTicking; // Paper - moved into init
        """);
    }
}
