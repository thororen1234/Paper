package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseFireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BaseFireBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("after BaseFireBlock/entityInside(BlockState, Level, BlockPos, Entity)/boolean_literal", """
                            // Paper start - fix EntityCombustEvent cancellation
                        } else {
                            entity.setRemainingFireTicks(entity.getRemainingFireTicks() - 1);
                            // Paper end - fix EntityCombustEvent cancellation
        """);
        source.insert("after BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/pos",
        //? if >= 1.20.6 {
            """
                // Paper start - UseOnContext param
                this.onPlace(state, world, pos, oldState, notify, null);
            }

            @Override
            protected void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify, @javax.annotation.Nullable net.minecraft.world.item.context.UseOnContext context) {
                // Paper end - UseOnContext param
        """);
        //?} else {
        /*    """
                // Paper start - UseOnContext param
                this.onPlace(state, world, pos, oldState, notify, null);
            }

            @Override
            public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify, net.minecraft.world.item.context.UseOnContext context) {
                // Paper end - UseOnContext param
        """);
        *///?}
        source.replace("before BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call get", "before BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/return", """
                            ((PortalShape) optional.get()).createPortalBlocks(context); // Paper - pass context param
        """);
    }
}
