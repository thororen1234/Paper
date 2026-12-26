package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AgeableMob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head AgeableMob/ageUp(int, boolean)",
        //? if >= 1.20.4 {
            """
                if (this.ageLocked) return; // Paper - Honor ageLock
        """);
        //?} else if >= 1.18.2 {
        /*    """
                if (this.ageLocked) return; // Paper - GH-1459
        """);
        *///?} else {
        /*    """
                if (ageLocked) return; // Paper - GH-1459
        """);
        *///?}
    }
}
