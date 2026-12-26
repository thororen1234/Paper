package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenserBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DispenserBlock/dispenseFrom(ServerLevel, BlockPos)/less_than", """
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFailedDispenseEvent(world, pos)) {// Paper - BlockFailedDispenseEvent is called here
        """);
        source.insert(
            //? if >= 1.19.4 {
            "after DispenserBlock/dispenseFrom(ServerLevel, BlockPos)/null_literal",
            //?} else {
            /*"after DispenserBlock/dispenseFrom(ServerLevel, BlockPos)/call gameEvent",
            *///?}
            """
                    } // Paper
        """);
        source.insert("before DispenserBlock/dispenseFrom(ServerLevel, BlockPos)/assignment", """
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockPreDispenseEvent(world, pos, itemstack, i)) return; // Paper - BlockPreDispenseEvent is called here
        """);
    }
}
