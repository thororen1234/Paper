package io.papermc.paper.transforms.net.minecraft.world.entity.ambient;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Bat/isPushable()", "head Bat/isPushable()/block",
        //? if >= 1.20.4 {
            """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        //?} else {
        /*    """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper
        """);
        *///?}
    }
}
