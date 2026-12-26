package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Squid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Squid/<init>(EntityType<? extends Squid>, Level)/call super", "before Squid/<init>(EntityType<? extends Squid>, Level)/plus",
        //? if >= 1.20.4 {
            """
                //this.random.setSeed((long)this.getId()); // Paper - Share random for entities to make them more random
        """);
        //?} else {
        /*    """
                //this.random.setSeed((long) this.getId()); // Paper - we set the random to shared, do not clobber the seed
        """);
        *///?}
    }
}
