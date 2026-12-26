package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LayeredCauldronBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper
        """);
        source.replace("after LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/call mayInteract", "before LayeredCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/return", """
                        if (!this.handleEntityOnFireInsideWithEvent(state, world, pos, entity)) { // Paper - fix powdered snow cauldron extinguishing entities
        """);
        source.insert("before LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)", """
            @Deprecated // Paper - use #handleEntityOnFireInsideWithEvent
        """);
        source.insert("after LayeredCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)", """
            // Paper start
            protected boolean handleEntityOnFireInsideWithEvent(BlockState state, Level world, BlockPos pos, Entity entity) {
                return LayeredCauldronBlock.lowerFillLevel(state, world, pos, entity, CauldronLevelChangeEvent.ChangeReason.EXTINGUISH);
            }
            // Paper end
        """);
        source.replace("before LayeredCauldronBlock/changeLevel(BlockState, Level, BlockPos, BlockState, Entity, CauldronLevelChangeEvent.ChangeReason)", "head LayeredCauldronBlock/changeLevel(BlockState, Level, BlockPos, BlockState, Entity, CauldronLevelChangeEvent.ChangeReason)", """
            public static boolean changeLevel(BlockState iblockdata, Level world, BlockPos blockposition, BlockState newBlock, @javax.annotation.Nullable Entity entity, CauldronLevelChangeEvent.ChangeReason reason) { // Paper - entity is nullable
        """);
    }
}
