package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenserBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/less_than", """
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFailedDispenseEvent(world, pos)) { // Paper - Add BlockFailedDispenseEvent
        """);
        source.insert("after DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call of", """
                        } // Paper - Add BlockFailedDispenseEvent
        """);
        source.insert("before DispenserBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/assignment", """
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockPreDispenseEvent(world, pos, itemstack, i)) return; // Paper - Add BlockPreDispenseEvent
        """);
    }
}
