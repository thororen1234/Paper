package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseFireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access item", """
        import net.minecraft.world.item.context.UseOnContext;
        """);
        source.insert("after BaseFireBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper
        """);
        source.insert("before BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", """
            // Paper start - ItemActionContext param
            @Override public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) { this.onPlace(state, world, pos, oldState, notify, null); }
        """);
        source.replace("head BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", "after BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call is", """
            public void onPlace(BlockState iblockdata, Level world, BlockPos blockposition, BlockState iblockdata1, boolean flag, UseOnContext itemActionContext) {
                // Paper end
                if (!iblockdata1.is(iblockdata.getBlock())) {
        """);
        source.replace("BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/optional", """
                        Optional<PortalShape> optional = PortalShape.findEmptyPortalShape((LevelAccessor) world, blockposition, Direction.Axis.X);
        """);
        source.replace("before BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call get", "before BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/return", """
                            ((PortalShape) optional.get()).createPortal(itemActionContext); // Paper - pass ItemActionContext param
        """);
        source.replace("before BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call canSurvive", "after BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call fireExtinguished", """
                    if (!iblockdata.canSurvive(world, blockposition)) {
                        fireExtinguished(world, blockposition); // CraftBukkit - fuel block broke
        """);
    }
}
