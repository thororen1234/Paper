package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DropperBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before DropperBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call levelEvent",
            //?} else {
            /*"after DropperBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/less_than",
            *///?}
            """
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFailedDispenseEvent(world, pos)) // Paper - Add BlockFailedDispenseEvent
        """);
        source.insert("before DropperBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call dispense", """
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockPreDispenseEvent(world, pos, itemstack, i)) return; // Paper - Add BlockPreDispenseEvent
        """);
    }
}
