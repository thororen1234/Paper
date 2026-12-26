package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBehaviour implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access context", """
        import net.minecraft.world.item.context.UseOnContext;
        """);
        source.replace("after BlockBehaviour/neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)", "before BlockBehaviour/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", """

            // Paper start - add ItemActionContext param
            @Deprecated
            public void onPlace(BlockState iblockdata, Level world, BlockPos blockposition, BlockState iblockdata1, boolean flag, UseOnContext itemActionContext) {
                this.onPlace(iblockdata, world, blockposition, iblockdata1, flag);
            }
            // Paper end
            /** @deprecated */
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
        """);
        source.insert("after BlockBehaviour/BlockStateBase/<init>(Block, ImmutableMap<Property<?>, Comparable<?>>, MapCodec<BlockState>)", """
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
                // Paper start - starlight
                protected int opacityIfCached = -1;
                // ret -1 if opacity is dynamic, or -1 if the block is conditionally full opaque, else return opacity in [0, 15]
                public final int getOpacityIfCached() {
                    return this.opacityIfCached;
                }

                protected final boolean conditionallyFullOpaque;
                public final boolean isConditionallyFullOpaque() {
                    return this.conditionallyFullOpaque;
                }
                // Paper end - starlight
                private long blockCollisionBehavior = io.papermc.paper.util.CollisionUtil.KNOWN_SPECIAL_BLOCK;

                public final long getBlockCollisionBehavior() {
                    return this.blockCollisionBehavior;
                }
                // Paper end
        """);
        source.insert("after BlockBehaviour/BlockStateBase/initCache()/if", """
                    this.shapeExceedsCube = this.cache == null || this.cache.largeCollisionShape; // Paper - moved from actual method to here
                    this.opacityIfCached = this.cache == null || this.isConditionallyFullOpaque() ? -1 : this.cache.lightBlock; // Paper - starlight - cache opacity for light
        """);
        source.insert("tail BlockBehaviour/BlockStateBase/initCache()", """
                    // Paper start
                    if (io.papermc.paper.util.CollisionUtil.isSpecialCollidingBlock(this)) {
                        this.blockCollisionBehavior = io.papermc.paper.util.CollisionUtil.KNOWN_SPECIAL_BLOCK;
                    } else {
                        try {
                            // There is NOTHING HACKY ABOUT THIS AT ALLLLLLLLLLLLLLL
                            VoxelShape constantShape = this.getCollisionShape(null, null, null);
                            if (constantShape == null) {
                                this.blockCollisionBehavior = io.papermc.paper.util.CollisionUtil.KNOWN_UNKNOWN_BLOCK;
                            } else {
                                constantShape = constantShape.optimize();
                                if (constantShape.isEmpty()) {
                                    this.blockCollisionBehavior = io.papermc.paper.util.CollisionUtil.KNOWN_EMPTY_BLOCK;
                                } else {
                                    final List<net.minecraft.world.phys.AABB> boxes = constantShape.toAabbs();
                                    if (constantShape == net.minecraft.world.phys.shapes.Shapes.getFullUnoptimisedCube() || (boxes.size() == 1 && boxes.get(0).equals(net.minecraft.world.phys.shapes.Shapes.BLOCK_OPTIMISED.aabb))) {
                                        this.blockCollisionBehavior = io.papermc.paper.util.CollisionUtil.KNOWN_FULL_BLOCK;
                                    } else {
                                        this.blockCollisionBehavior = io.papermc.paper.util.CollisionUtil.KNOWN_UNKNOWN_BLOCK;
                                    }
                                }
                            }
                        } catch (final Error error) {
                            throw error;
                        } catch (final Throwable throwable) {
                            this.blockCollisionBehavior = io.papermc.paper.util.CollisionUtil.KNOWN_UNKNOWN_BLOCK;
                        }
                    }
                    // Paper end
        """);
        source.insert("after BlockBehaviour/BlockStateBase/getBlockHolder()", """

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
        source.replace("before BlockBehaviour/BlockStateBase/getFluidState()", "head BlockBehaviour/BlockStateBase/getFluidState()", """
                public final FluidState getFluidState() { // Paper
        """);
        source.replace("before BlockBehaviour/BlockStateBase/isRandomlyTicking()", "head BlockBehaviour/BlockStateBase/isRandomlyTicking()", """
                public final boolean isRandomlyTicking() { // Paper
        """);
    }
}
